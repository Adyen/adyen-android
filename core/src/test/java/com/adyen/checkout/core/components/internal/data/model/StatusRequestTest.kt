/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 28/12/2026.
 */

package com.adyen.checkout.core.components.internal.data.model

import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class StatusRequestTest {

    @Test
    fun `when serializing then all fields are serialized`() {
        val request = StatusRequest(paymentData = "paymentData")

        val actual = StatusRequest.SERIALIZER.serialize(request)

        val expected = JSONObject()
            .put("paymentData", "paymentData")
        assertEquals(expected.toString(), actual.toString())
    }

    @Test
    fun `when deserializing then all fields are deserialized`() {
        val json = JSONObject()
            .put("paymentData", "paymentData")

        val actual = StatusRequest.SERIALIZER.deserialize(json)

        val expected = StatusRequest(paymentData = "paymentData")
        assertEquals(expected, actual)
    }

    @Test
    fun `when deserializing with missing keys then fields are null`() {
        val json = JSONObject()

        val actual = StatusRequest.SERIALIZER.deserialize(json)

        assertEquals(StatusRequest(paymentData = null), actual)
    }
}
