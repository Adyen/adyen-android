/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 */

package com.adyen.checkout.example.data.api

import com.adyen.checkout.example.data.storage.KeyValueStorage
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import java.net.HttpURLConnection.HTTP_UNAUTHORIZED

internal class NetlifyAuthenticationInterceptor(
    private val keyValueStorage: KeyValueStorage,
    private val netlifyLoginService: NetlifyLoginService,
    private val serverHost: String,
) : Interceptor {

    private var session: Session? = null

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val password = keyValueStorage.getNetlifyPassword()?.takeIf { keyValueStorage.isNetlifyAuthenticationEnabled() }
        if (password == null) clearSession()

        return if (password != null && request.url.host == serverHost) {
            proceedWithCookie(chain, request, password)
        } else {
            chain.proceed(request)
        }
    }

    private fun proceedWithCookie(chain: Interceptor.Chain, request: Request, password: String): Response {
        val cookie = getCookie(password, rejectedCookie = null)
        val response = chain.proceed(request.withCookie(cookie))
        if (response.code != HTTP_UNAUTHORIZED) return response

        response.close()
        return chain.proceed(request.withCookie(getCookie(password, rejectedCookie = cookie)))
    }

    @Synchronized
    private fun getCookie(password: String, rejectedCookie: String?): String {
        session?.takeIf { it.password == password && it.cookie != rejectedCookie }?.let { return it.cookie }
        return netlifyLoginService.login(password).also { session = Session(password, it) }
    }

    @Synchronized
    private fun clearSession() {
        session = null
    }

    private fun Request.withCookie(cookie: String) = newBuilder().header(COOKIE_HEADER, cookie).build()

    private data class Session(val password: String, val cookie: String)

    companion object {
        const val COOKIE_HEADER = "Cookie"
    }
}
