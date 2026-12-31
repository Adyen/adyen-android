/*
 * Copyright (c) 2024 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 4/10/2024.
 */

package com.adyen.checkout.core.common.helper

import com.adyen.checkout.core.common.CardBrand
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.arguments
import org.junit.jupiter.params.provider.MethodSource

internal class CardSecurityCodeValidatorTest {

    @ParameterizedTest
    @MethodSource("securityCodeValidationSource")
    fun `when validateSecurityCode is called, then expected validation result is returned`(
        securityCodeInput: String,
        cardBrand: CardBrand? = null,
        expectedValidationResult: CardSecurityCodeValidationResult
    ) {
        val actualResult = CardSecurityCodeValidator.validateSecurityCode(securityCodeInput, cardBrand)
        assertEquals(expectedValidationResult.javaClass, actualResult.javaClass)
    }

    companion object {
        // CardBrand is a value class, so the test method takes a String on the JVM. Pass the raw brand value.
        @JvmStatic
        fun securityCodeValidationSource() = listOf(
            arguments(
                "",
                CardBrand.VISA.value,
                CardSecurityCodeValidationResult.Invalid(),
            ),
            arguments(
                "7",
                CardBrand.VISA.value,
                CardSecurityCodeValidationResult.Invalid(),
            ),
            arguments(
                "12",
                CardBrand.VISA.value,
                CardSecurityCodeValidationResult.Invalid(),
            ),
            arguments(
                "737",
                CardBrand.VISA.value,
                CardSecurityCodeValidationResult.Valid(),
            ),
            arguments(
                "8689",
                CardBrand.VISA.value,
                CardSecurityCodeValidationResult.Invalid(),
            ),
            arguments(
                "123456",
                CardBrand.VISA.value,
                CardSecurityCodeValidationResult.Invalid(),
            ),
            arguments(
                "737",
                CardBrand.AMERICAN_EXPRESS.value,
                CardSecurityCodeValidationResult.Invalid(),
            ),
            arguments(
                "8689",
                CardBrand.AMERICAN_EXPRESS.value,
                CardSecurityCodeValidationResult.Valid(),
            ),
            arguments(
                "1%y",
                null,
                CardSecurityCodeValidationResult.Invalid(),
            ),
        )
    }
}
