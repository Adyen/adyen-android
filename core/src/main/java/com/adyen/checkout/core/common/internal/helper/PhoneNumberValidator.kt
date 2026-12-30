/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 29/12/2026.
 */

package com.adyen.checkout.core.common.internal.helper

import androidx.annotation.RestrictTo

/**
 * Validator for phone numbers.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object PhoneNumberValidator {

    // TODO - Check if this regex still holds up. Phone numbers can be longer than 14 digits for example
    private val PHONE_NUMBER_REGEX = Regex("^\\D*(\\d\\D*){9,14}$")

    /**
     * Returns whether [phoneNumber] has between 9 and 14 digits. Other characters, such as a leading `+`, spaces or
     * separators, are allowed and not counted.
     *
     * @param phoneNumber The phone number to validate, including the country calling code.
     */
    public fun isPhoneNumberValid(phoneNumber: String): Boolean = PHONE_NUMBER_REGEX.matches(phoneNumber)
}
