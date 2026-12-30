/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 29/12/2026.
 */

package com.adyen.checkout.core.common.internal.helper

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class PhoneNumberValidatorTest {

    @ParameterizedTest
    @ValueSource(strings = ["123456789", "12345678901234", "+351912345678", "+351 912 345 678", "(020) 123-4567"])
    fun `when the phone number has between 9 and 14 digits then it is valid`(phoneNumber: String) {
        assertTrue(PhoneNumberValidator.isPhoneNumberValid(phoneNumber))
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "abc", "12345678", "+351912", "123456789012345"])
    fun `when the phone number has less than 9 or more than 14 digits then it is not valid`(phoneNumber: String) {
        assertFalse(PhoneNumberValidator.isPhoneNumberValid(phoneNumber))
    }
}
