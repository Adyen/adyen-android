/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 21/12/2026.
 */

package com.adyen.checkout.mbway.internal.ui.state

import com.adyen.checkout.core.common.internal.helper.PhoneNumberValidator

internal object MBWayValidationUtils {

    /**
     * Returns whether [number] is a valid phone number for the country with the given [callingCode]. The number can
     * only have digits, like the input of the phone number field.
     */
    fun isPhoneNumberValid(callingCode: String, number: String): Boolean {
        // TODO - The digits only check is new. It was added so that a prefilled number with other characters, which
        //  the phone number field rejects, is not valid. Evaluate it when the validation is aligned between the
        //  platforms.
        val hasOnlyDigits = number.all { it.isDigit() }
        return hasOnlyDigits && PhoneNumberValidator.isPhoneNumberValid(callingCode + number)
    }
}
