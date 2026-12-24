/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 */

package com.adyen.checkout.example.data.api

import okhttp3.FormBody
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.HttpURLConnection.HTTP_MOVED_TEMP

internal class NetlifyLoginService(
    private val loginUrl: HttpUrl,
    private val okHttpClient: OkHttpClient,
) {

    @Throws(IOException::class)
    fun login(password: String): String {
        val body = FormBody.Builder()
            .add("form-name", FORM_NAME)
            .add("password", password)
            .build()
        val request = Request.Builder().url(loginUrl).post(body).build()

        okHttpClient.newCall(request).execute().use { response ->
            val cookie = response.headers("Set-Cookie").firstOrNull()?.substringBefore(';')
            if (response.code != HTTP_MOVED_TEMP || cookie.isNullOrBlank()) {
                throw IOException("Netlify login failed with HTTP ${response.code}, check the Netlify password")
            }
            return cookie
        }
    }

    companion object {
        private const val FORM_NAME = "form 1"
    }
}
