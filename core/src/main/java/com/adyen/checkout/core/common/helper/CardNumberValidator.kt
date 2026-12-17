/*
 * Copyright (c) 2024 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 4/10/2024.
 */

package com.adyen.checkout.core.common.helper

import com.adyen.checkout.core.common.internal.helper.StringUtil
import com.adyen.checkout.core.common.internal.properties.CardNumberProperties.CARD_NUMBER_MAXIMUM_LENGTH
import com.adyen.checkout.core.common.internal.properties.CardNumberProperties.CARD_NUMBER_MINIMUM_LENGTH

/**
 * Validates card numbers.
 *
 * Use this when building a custom card UI to validate the card number independently of the built-in
 * card component.
 */
public object CardNumberValidator {

    // Luhn Check
    private const val RADIX = 10
    private const val FIVE_DIGIT = 5

    /**
     * Validate card number, executing a Luhn check.
     *
     * @param number Card number.
     *
     * @return Validation result.
     */
    public fun validateCardNumber(number: String): CardNumberValidationResult {
        return validateCardNumber(number, true)
    }

    /**
     * Validate card number, without executing a Luhn check.
     *
     * @param number Card number.
     *
     * @return Validation result.
     */
    public fun validateCardNumberWithoutLuhnCheck(number: String): CardNumberValidationResult {
        return validateCardNumber(number, false)
    }

    private fun validateCardNumber(number: String, enableLuhnCheck: Boolean): CardNumberValidationResult {
        val normalizedNumber = StringUtil.normalize(number)
        val length = normalizedNumber.length
        return when {
            !StringUtil.isDigitsAndSeparatorsOnly(normalizedNumber) ->
                CardNumberValidationResult.Invalid.IllegalCharacters()

            length > CARD_NUMBER_MAXIMUM_LENGTH -> CardNumberValidationResult.Invalid.TooLong()
            length < CARD_NUMBER_MINIMUM_LENGTH -> CardNumberValidationResult.Invalid.TooShort()
            enableLuhnCheck && !isLuhnChecksumValid(normalizedNumber) ->
                CardNumberValidationResult.Invalid.LuhnCheck()

            else -> CardNumberValidationResult.Valid()
        }
    }

    @Suppress("MagicNumber")
    private fun isLuhnChecksumValid(normalizedNumber: String): Boolean {
        var s1 = 0
        var s2 = 0
        val reverse = normalizedNumber.reversed()
        for (i in reverse.indices) {
            val digit = Character.digit(reverse[i], RADIX)
            if (i % 2 == 0) {
                s1 += digit
            } else {
                s2 += 2 * digit
                if (digit >= FIVE_DIGIT) {
                    s2 -= 9
                }
            }
        }
        return (s1 + s2) % 10 == 0
    }
}
