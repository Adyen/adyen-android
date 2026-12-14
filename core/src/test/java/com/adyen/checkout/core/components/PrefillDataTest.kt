/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 11/12/2026.
 */

package com.adyen.checkout.core.components

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

internal class PrefillDataTest {

    @Test
    fun `when prefill data is created without values, then every value is null`() {
        val prefillData = PrefillData()

        assertNull(prefillData.shopperName)
        assertNull(prefillData.shopperEmail)
        assertNull(prefillData.phoneNumber)
        assertNull(prefillData.billingAddress)
        assertNull(prefillData.socialSecurityNumber)
    }

    @Test
    fun `when prefill data is converted to a string, then it does not contain its values`() {
        val text = createPrefillData().toString()

        assertFalse(text.contains("Jane"))
        assertFalse(text.contains("jane@example.com"))
        assertFalse(text.contains("912345678"))
        assertFalse(text.contains("1011 DJ"))
        assertFalse(text.contains("12345678909"))
    }

    @Test
    fun `when the nested types are converted to a string, then they do not contain their values`() {
        val prefillData = createPrefillData()

        val text = listOf(prefillData.shopperName, prefillData.phoneNumber, prefillData.billingAddress)
            .joinToString()

        assertFalse(text.contains("Jane"))
        assertFalse(text.contains("Doe"))
        assertFalse(text.contains("912345678"))
        assertFalse(text.contains("Simon Carmiggeltstraat"))
        assertFalse(text.contains("1011 DJ"))
        assertFalse(text.contains("Amsterdam"))
    }

    @Test
    fun `when two prefill data have the same values, then they are equal`() {
        val first = createPrefillData()
        val second = createPrefillData()

        assertEquals(first, second)
        assertEquals(first.hashCode(), second.hashCode())
        assertEquals(first.shopperName, second.shopperName)
        assertEquals(first.phoneNumber, second.phoneNumber)
        assertEquals(first.billingAddress, second.billingAddress)
    }

    @Test
    fun `when two prefill data have different values, then they are not equal`() {
        val first = createPrefillData()
        val second = PrefillData(shopperEmail = "john@example.com")

        assertNotEquals(first, second)
    }

    private fun createPrefillData() = PrefillData(
        shopperName = PrefillData.ShopperName(firstName = "Jane", lastName = "Doe"),
        shopperEmail = "jane@example.com",
        phoneNumber = PrefillData.PhoneNumber(callingCode = "+351", number = "912345678"),
        billingAddress = PrefillData.Address(
            street = "Simon Carmiggeltstraat",
            houseNumberOrName = "6-50",
            postalCode = "1011 DJ",
            city = "Amsterdam",
            stateOrProvince = "NH",
            country = "NL",
        ),
        socialSecurityNumber = "12345678909",
    )
}
