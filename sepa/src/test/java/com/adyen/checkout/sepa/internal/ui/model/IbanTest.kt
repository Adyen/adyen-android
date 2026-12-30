/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 */

package com.adyen.checkout.sepa.internal.ui.model

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class IbanTest {

    // Example IBANs from the SWIFT IBAN registry.
    @ParameterizedTest
    @ValueSource(
        strings = [
            "AT611904300234573201",
            "BE68539007547034",
            "CY17002001280000001200527600",
            "DE89370400440532013000",
            "ES9121000418450200051332",
            "FR1420041010050500013M02606",
            "GB29NWBK60161331926819",
            "IT60X0542811101000000123456",
            "KW81CBKU0000000000001234560101",
            "NL91ABNA0417164300",
        ],
    )
    fun `when a valid IBAN is parsed, then it is accepted`(value: String) {
        val iban = Iban.parse(value)

        assertNotNull(iban, "$value should be a valid IBAN")
        assertEquals(value, iban?.value)
    }

    @ParameterizedTest
    @ValueSource(strings = ["CY17 0020 0128 0000 0012 0052 7600", "KW81 CBKU 0000 0000 0000 1234 5601 01"])
    fun `when a formatted IBAN is parsed, then spaces are ignored`(value: String) {
        assertNotNull(Iban.parse(value))
    }
}
