/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 28/12/2026.
 */

package com.adyen.checkout.core.components.data

import org.json.JSONException
import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class ShopperNameTest {

    @Test
    fun `when serializing then only first and last name are serialized`() {
        val shopperName = ShopperName(firstName = "Jane", lastName = "Doe")

        val actual = ShopperName.SERIALIZER.serialize(shopperName)

        val expected = JSONObject()
            .put("firstName", "Jane")
            .put("lastName", "Doe")
        assertEquals(expected.toString(), actual.toString())
    }

    @Test
    fun `when deserializing then first and last name are deserialized`() {
        val json = JSONObject()
            .put("firstName", "Jane")
            .put("lastName", "Doe")

        val actual = ShopperName.SERIALIZER.deserialize(json)

        assertEquals(ShopperName(firstName = "Jane", lastName = "Doe"), actual)
    }

    @Test
    fun `when deserializing with infix and gender then they are ignored`() {
        val json = JSONObject()
            .put("firstName", "Jane")
            .put("infix", "van")
            .put("lastName", "Doe")
            .put("gender", "FEMALE")

        val actual = ShopperName.SERIALIZER.deserialize(json)

        assertEquals(ShopperName(firstName = "Jane", lastName = "Doe"), actual)
    }

    @ParameterizedTest
    @ValueSource(strings = ["firstName", "lastName"])
    fun `when deserializing with a missing name then JSONException is thrown`(missingKey: String) {
        val json = JSONObject()
            .put("firstName", "Jane")
            .put("lastName", "Doe")
        json.remove(missingKey)

        assertThrows(JSONException::class.java) {
            ShopperName.SERIALIZER.deserialize(json)
        }
    }

    @Test
    fun `when shopper name is converted to a string then it does not contain the names`() {
        val shopperName = ShopperName(firstName = "Jane", lastName = "Doe")

        val text = shopperName.toString()

        assertFalse(text.contains("Jane"))
        assertFalse(text.contains("Doe"))
    }
}
