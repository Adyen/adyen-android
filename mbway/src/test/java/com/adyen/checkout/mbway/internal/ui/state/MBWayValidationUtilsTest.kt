/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 21/12/2026.
 */

package com.adyen.checkout.mbway.internal.ui.state

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class MBWayValidationUtilsTest {

    @Test
    fun `when the number has only digits and a valid length, then it is valid`() {
        assertTrue(MBWayValidationUtils.isPhoneNumberValid(callingCode = "+351", number = "912345678"))
    }

    @ParameterizedTest
    @ValueSource(strings = ["912 345 678", "91234asdad5678", "+351912345678", "912-345-678"])
    fun `when the number has other characters than digits, then it is not valid`(number: String) {
        assertFalse(MBWayValidationUtils.isPhoneNumberValid(callingCode = "+351", number = number))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "912", "912345678901"])
    fun `when the number is too short or too long, then it is not valid`(number: String) {
        assertFalse(MBWayValidationUtils.isPhoneNumberValid(callingCode = "+351", number = number))
    }
}
