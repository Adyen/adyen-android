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

internal class StatusResponseTest {

    @Test
    fun `when serializing then all fields are serialized`() {
        val response = StatusResponse(
            type = "complete",
            payload = "payload",
            resultCode = "authorised",
        )

        val actual = StatusResponse.SERIALIZER.serialize(response)

        val expected = JSONObject()
            .put("type", "complete")
            .put("payload", "payload")
            .put("resultCode", "authorised")
        assertEquals(expected.toString(), actual.toString())
    }

    @Test
    fun `when deserializing then all fields are deserialized`() {
        val json = JSONObject()
            .put("type", "complete")
            .put("payload", "payload")
            .put("resultCode", "authorised")

        val actual = StatusResponse.SERIALIZER.deserialize(json)

        val expected = StatusResponse(
            type = "complete",
            payload = "payload",
            resultCode = "authorised",
        )
        assertEquals(expected, actual)
    }

    @Test
    fun `when deserializing with missing keys then fields are null`() {
        val json = JSONObject()

        val actual = StatusResponse.SERIALIZER.deserialize(json)

        assertEquals(StatusResponse(type = null, payload = null, resultCode = null), actual)
    }
}
