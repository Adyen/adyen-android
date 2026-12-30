/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 29/12/2026.
 */

package com.adyen.checkout.core.components.data

import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

internal class AddressTest {

    @Test
    fun `when serializing then all fields are serialized`() {
        val address = createAddress()

        val actual = Address.SERIALIZER.serialize(address)

        val expected = JSONObject()
            .put("city", "Amsterdam")
            .put("country", "NL")
            .put("houseNumberOrName", "6")
            .put("postalCode", "1011 DJ")
            .put("stateOrProvince", "NH")
            .put("street", "Simon Carmiggeltstraat")
        assertEquals(expected.toString(), actual.toString())
    }

    @Test
    fun `when serializing with null fields then they are left out`() {
        val address = Address(
            city = null,
            country = "NL",
            houseNumberOrName = null,
            postalCode = "1011 DJ",
            stateOrProvince = null,
            street = null,
        )

        val actual = Address.SERIALIZER.serialize(address)

        val expected = JSONObject()
            .put("country", "NL")
            .put("postalCode", "1011 DJ")
        assertEquals(expected.toString(), actual.toString())
    }

    @Test
    fun `when deserializing then all fields are deserialized`() {
        val json = JSONObject()
            .put("city", "Amsterdam")
            .put("country", "NL")
            .put("houseNumberOrName", "6")
            .put("postalCode", "1011 DJ")
            .put("stateOrProvince", "NH")
            .put("street", "Simon Carmiggeltstraat")

        val actual = Address.SERIALIZER.deserialize(json)

        assertEquals(createAddress(), actual)
    }

    @Test
    fun `when deserializing with missing keys then fields are null`() {
        val json = JSONObject()

        val actual = Address.SERIALIZER.deserialize(json)

        val expected = Address(
            city = null,
            country = null,
            houseNumberOrName = null,
            postalCode = null,
            stateOrProvince = null,
            street = null,
        )
        assertEquals(expected, actual)
    }

    @Test
    fun `when address is converted to a string then it does not contain its values`() {
        val text = createAddress().toString()

        assertFalse(text.contains("Amsterdam"))
        assertFalse(text.contains("NL"))
        assertFalse(text.contains("1011 DJ"))
        assertFalse(text.contains("NH"))
        assertFalse(text.contains("Simon Carmiggeltstraat"))
    }

    private fun createAddress() = Address(
        city = "Amsterdam",
        country = "NL",
        houseNumberOrName = "6",
        postalCode = "1011 DJ",
        stateOrProvince = "NH",
        street = "Simon Carmiggeltstraat",
    )
}
