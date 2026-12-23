/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 */

package com.adyen.checkout.example.data.api

import com.adyen.checkout.example.data.storage.KeyValueStorage
import okhttp3.Interceptor
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.io.IOException

internal class ServerAuthenticationInterceptorTest {

    private val keyValueStorage: KeyValueStorage = mock()
    private val serverLoginService: ServerLoginService = mock()
    private val chain: Interceptor.Chain = mock()

    private val interceptor = ServerAuthenticationInterceptor(
        keyValueStorage = keyValueStorage,
        serverLoginService = serverLoginService,
        serverHost = SERVER_HOST,
    )

    @BeforeEach
    fun setUp() {
        whenever(keyValueStorage.isServerAuthenticationEnabled()) doReturn true
        whenever(keyValueStorage.getServerPassword()) doReturn PASSWORD
        whenever(serverLoginService.login(PASSWORD)) doReturn COOKIE
        givenResponseCodes(200)
    }

    @Test
    fun `when toggle is off then request is passed on unchanged without login`() {
        whenever(keyValueStorage.isServerAuthenticationEnabled()) doReturn false

        interceptor.intercept(chain)

        assertNull(proceededRequests().single().header("Cookie"))
        verify(serverLoginService, never()).login(any())
    }

    @Test
    fun `when there is no password then request is passed on unchanged without login`() {
        whenever(keyValueStorage.getServerPassword()) doReturn null

        interceptor.intercept(chain)

        assertNull(proceededRequests().single().header("Cookie"))
        verify(serverLoginService, never()).login(any())
    }

    @Test
    fun `when request is for another host then request is passed on unchanged without login`() {
        whenever(chain.request()) doReturn Request.Builder().url("https://other.example.com/api/sessions").build()

        interceptor.intercept(chain)

        assertNull(proceededRequests().single().header("Cookie"))
        verify(serverLoginService, never()).login(any())
    }

    @Test
    fun `when toggle is on and there is a password then cookie is added`() {
        val response = interceptor.intercept(chain)

        assertEquals(COOKIE, proceededRequests().single().header("Cookie"))
        assertEquals(200, response.code)
    }

    @Test
    fun `when several requests are made then the cookie is reused`() {
        interceptor.intercept(chain)
        interceptor.intercept(chain)

        verify(serverLoginService, times(1)).login(PASSWORD)
        assertEquals(listOf(COOKIE, COOKIE), proceededRequests(times = 2).map { it.header("Cookie") })
    }

    @Test
    fun `when server responds with 401 then login is done again and request is retried once`() {
        whenever(serverLoginService.login(PASSWORD)).thenReturn(COOKIE, NEW_COOKIE)
        givenResponseCodes(401, 200)

        val response = interceptor.intercept(chain)

        assertEquals(200, response.code)
        verify(serverLoginService, times(2)).login(PASSWORD)
        assertEquals(listOf(COOKIE, NEW_COOKIE), proceededRequests(times = 2).map { it.header("Cookie") })
    }

    @Test
    fun `when server responds with 401 after retry then the 401 is returned without another retry`() {
        givenResponseCodes(401, 401)

        val response = interceptor.intercept(chain)

        assertEquals(401, response.code)
        verify(chain, times(2)).proceed(any())
    }

    @Test
    fun `when login fails then exception is thrown and request is not sent`() {
        whenever(serverLoginService.login(PASSWORD)).thenThrow(IOException("Wrong password"))

        assertThrows<IOException> { interceptor.intercept(chain) }

        verify(chain, never()).proceed(any())
    }

    @Test
    fun `when password changes then login is done again`() {
        whenever(serverLoginService.login(NEW_PASSWORD)) doReturn NEW_COOKIE

        interceptor.intercept(chain)
        whenever(keyValueStorage.getServerPassword()) doReturn NEW_PASSWORD
        interceptor.intercept(chain)

        verify(serverLoginService).login(NEW_PASSWORD)
        assertEquals(NEW_COOKIE, proceededRequests(times = 2).last().header("Cookie"))
    }

    @Test
    fun `when toggle is turned off then cookie is dropped`() {
        interceptor.intercept(chain)
        whenever(keyValueStorage.isServerAuthenticationEnabled()) doReturn false
        interceptor.intercept(chain)
        whenever(keyValueStorage.isServerAuthenticationEnabled()) doReturn true
        interceptor.intercept(chain)

        verify(serverLoginService, times(2)).login(PASSWORD)
    }

    private fun givenResponseCodes(vararg codes: Int) {
        whenever(chain.request()) doReturn Request.Builder().url("https://$SERVER_HOST/api/sessions").build()
        val remainingCodes = codes.toMutableList()
        whenever(chain.proceed(any())).thenAnswer { invocation ->
            val code = if (remainingCodes.size > 1) remainingCodes.removeAt(0) else remainingCodes.first()
            Response.Builder()
                .request(invocation.getArgument(0))
                .protocol(Protocol.HTTP_1_1)
                .code(code)
                .message("")
                .build()
        }
    }

    private fun proceededRequests(times: Int = 1): List<Request> {
        val captor = argumentCaptor<Request>()
        verify(chain, times(times)).proceed(captor.capture())
        return captor.allValues
    }

    companion object {
        private const val SERVER_HOST = "checkout-web-dev.adyen.com"
        private const val PASSWORD = "password"
        private const val NEW_PASSWORD = "new-password"
        private const val COOKIE = "nf_ab=cookie"
        private const val NEW_COOKIE = "nf_ab=new-cookie"
    }
}
