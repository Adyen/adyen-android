/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 26/11/2025.
 */

package com.adyen.checkout.card.internal.ui.state

import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.components.internal.ui.state.model.RequirementPolicy
import com.adyen.checkout.core.components.internal.ui.state.model.TextInputComponentState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.arguments
import org.junit.jupiter.params.provider.MethodSource

internal class CardValidationUtilsTest {

    @Nested
    @DisplayName("when validating holder name and")
    inner class ValidateHolderNameTest {

        @Test
        fun `holder name is required and blank, then result should be invalid`() {
            val textInputComponentState = TextInputComponentState(
                text = "",
                requirementPolicy = RequirementPolicy.Required,
            )
            val validation = CardValidationUtils.validateHolderName(textInputComponentState)
            assertEquals(CardHolderNameValidation.INVALID_BLANK, validation)
        }

        @Test
        fun `holder name is required and whitespace only, then result should be invalid`() {
            val textInputComponentState = TextInputComponentState(
                text = "   ",
                requirementPolicy = RequirementPolicy.Required,
            )
            val validation = CardValidationUtils.validateHolderName(textInputComponentState)
            assertEquals(CardHolderNameValidation.INVALID_BLANK, validation)
        }

        @Test
        fun `holder name is required and not blank, then result should be valid`() {
            val textInputComponentState = TextInputComponentState(
                text = "J. Smith",
                requirementPolicy = RequirementPolicy.Required,
            )
            val validation = CardValidationUtils.validateHolderName(textInputComponentState)
            assertEquals(CardHolderNameValidation.VALID, validation)
        }

        @Test
        fun `holder name is optional and blank, then result should be valid`() {
            val textInputComponentState = TextInputComponentState(
                text = "",
                requirementPolicy = RequirementPolicy.Optional,
            )
            val validation = CardValidationUtils.validateHolderName(textInputComponentState)
            assertEquals(CardHolderNameValidation.VALID, validation)
        }

        @Test
        fun `holder name is not required and not blank, then result should be valid`() {
            val textInputComponentState = TextInputComponentState(
                text = "hidden",
                requirementPolicy = RequirementPolicy.Hidden,
            )
            val validation = CardValidationUtils.validateHolderName(textInputComponentState)
            assertEquals(CardHolderNameValidation.VALID, validation)
        }
    }

    @ParameterizedTest
    @MethodSource("securityCodeSource")
    fun `when validating security code then result should match expected value`(
        securityCode: String,
        requirementPolicy: RequirementPolicy,
        cardBrand: CardBrand?,
        expectedValidation: CardSecurityCodeValidation,
    ) {
        // GIVEN
        val textInputComponentState = TextInputComponentState(
            text = securityCode,
            requirementPolicy = requirementPolicy,
        )

        // WHEN
        val validation = CardValidationUtils.validateSecurityCode(textInputComponentState, cardBrand)

        // THEN
        assertEquals(expectedValidation, validation)
    }

    @ParameterizedTest
    @MethodSource("socialSecurityNumberSource")
    fun `when validating social security number then result should match expected value`(
        socialSecurityNumber: String,
        requirementPolicy: RequirementPolicy,
        expectedValidation: CardSocialSecurityNumberValidation,
    ) {
        val textInputComponentState = TextInputComponentState(
            text = socialSecurityNumber,
            requirementPolicy = requirementPolicy,
        )
        val validation = CardValidationUtils.validateSocialSecurityNumber(textInputComponentState)
        assertEquals(expectedValidation, validation)
    }

    @ParameterizedTest
    @MethodSource("kcpBirthDateOrTaxNumberSource")
    fun `when validating KCP birth date or tax number then result should match expected value`(
        kcpBirthDateOrTaxNumber: String,
        requirementPolicy: RequirementPolicy,
        expectedValidation: KCPBirthDateOrTaxNumberValidation,
    ) {
        val textInputComponentState = TextInputComponentState(
            text = kcpBirthDateOrTaxNumber,
            requirementPolicy = requirementPolicy,
        )
        val validation = CardValidationUtils.validateKCPBirthDateOrTaxNumber(textInputComponentState)
        assertEquals(expectedValidation, validation)
    }

    @ParameterizedTest
    @MethodSource("kcpCardPasswordSource")
    fun `when validating KCP card password then result should match expected value`(
        kcpCardPassword: String,
        requirementPolicy: RequirementPolicy,
        expectedValidation: KCPCardPasswordValidation,
    ) {
        val textInputComponentState = TextInputComponentState(
            text = kcpCardPassword,
            requirementPolicy = requirementPolicy,
        )
        val validation = CardValidationUtils.validateKCPCardPassword(textInputComponentState)
        assertEquals(expectedValidation, validation)
    }

    @ParameterizedTest
    @MethodSource("postalCodeSource")
    fun `when validating postal code then result should match expected value`(
        postalCode: String,
        requirementPolicy: RequirementPolicy,
        expectedValidation: CardPostalCodeValidation,
    ) {
        val textInputComponentState = TextInputComponentState(
            text = postalCode,
            requirementPolicy = requirementPolicy,
        )
        val validation = CardValidationUtils.validatePostalCode(textInputComponentState)
        assertEquals(expectedValidation, validation)
    }

    companion object {

        // CardBrand is a value class, so the test method takes a String on the JVM. Pass the raw brand value.
        @JvmStatic
        fun securityCodeSource() = listOf(
            // securityCode, requirementPolicy, cardBrand, expectedValidation
            // required and empty (normalized whitespace counts as empty)
            arguments("", RequirementPolicy.Required, null, CardSecurityCodeValidation.INVALID_EMPTY),
            arguments("   ", RequirementPolicy.Required, null, CardSecurityCodeValidation.INVALID_EMPTY),
            // required and incomplete: too short, too long, or illegal characters
            arguments("1", RequirementPolicy.Required, null, CardSecurityCodeValidation.INVALID_INCOMPLETE),
            arguments("12", RequirementPolicy.Required, null, CardSecurityCodeValidation.INVALID_INCOMPLETE),
            arguments("12345", RequirementPolicy.Required, null, CardSecurityCodeValidation.INVALID_INCOMPLETE),
            arguments("12a", RequirementPolicy.Required, null, CardSecurityCodeValidation.INVALID_INCOMPLETE),
            // valid lengths depend on the brand
            arguments("123", RequirementPolicy.Required, null, CardSecurityCodeValidation.VALID),
            arguments("123", RequirementPolicy.Required, "visa", CardSecurityCodeValidation.VALID),
            arguments(
                "123",
                RequirementPolicy.Required,
                "amex",
                CardSecurityCodeValidation.INVALID_INCOMPLETE,
            ),
            arguments("1234", RequirementPolicy.Required, "amex", CardSecurityCodeValidation.VALID),
            // hidden fields are never validated, even with bad content
            arguments("", RequirementPolicy.Hidden, null, CardSecurityCodeValidation.VALID),
            arguments("xyz", RequirementPolicy.Hidden, null, CardSecurityCodeValidation.VALID),
            // optional empty is valid, optional partial input is validated
            arguments("", RequirementPolicy.Optional, null, CardSecurityCodeValidation.VALID),
            arguments("   ", RequirementPolicy.Optional, null, CardSecurityCodeValidation.VALID),
            arguments("1", RequirementPolicy.Optional, null, CardSecurityCodeValidation.INVALID_INCOMPLETE),
            arguments("123", RequirementPolicy.Optional, null, CardSecurityCodeValidation.VALID),
        )

        @JvmStatic
        fun socialSecurityNumberSource() = listOf(
            // socialSecurityNumber, requirementPolicy, expectedValidation
            arguments("", RequirementPolicy.Required, CardSocialSecurityNumberValidation.INVALID),
            // invalid length
            arguments("12", RequirementPolicy.Required, CardSocialSecurityNumberValidation.INVALID),
            arguments("12345678", RequirementPolicy.Required, CardSocialSecurityNumberValidation.INVALID),
            arguments("123456781231435", RequirementPolicy.Required, CardSocialSecurityNumberValidation.INVALID),
            // valid 11 digits
            arguments("83487634763", RequirementPolicy.Required, CardSocialSecurityNumberValidation.VALID),
            // valid 14 digits
            arguments("54213431264783", RequirementPolicy.Required, CardSocialSecurityNumberValidation.VALID),
            // hidden
            arguments("", RequirementPolicy.Hidden, CardSocialSecurityNumberValidation.VALID),
            // optional
            arguments("", RequirementPolicy.Optional, CardSocialSecurityNumberValidation.VALID),
            arguments("78324538473847", RequirementPolicy.Optional, CardSocialSecurityNumberValidation.VALID),
            arguments("12", RequirementPolicy.Optional, CardSocialSecurityNumberValidation.INVALID),
        )

        @JvmStatic
        fun kcpBirthDateOrTaxNumberSource() = listOf(
            // kcpBirthDateOrTaxNumber, requirementPolicy, expectedValidation
            arguments("", RequirementPolicy.Required, KCPBirthDateOrTaxNumberValidation.INVALID),
            // invalid length
            arguments("12", RequirementPolicy.Required, KCPBirthDateOrTaxNumberValidation.INVALID),
            arguments("12345678", RequirementPolicy.Required, KCPBirthDateOrTaxNumberValidation.INVALID),
            // invalid format
            arguments("123456", RequirementPolicy.Required, KCPBirthDateOrTaxNumberValidation.INVALID),
            // valid 6 digit yyMMdd format
            arguments("251210", RequirementPolicy.Required, KCPBirthDateOrTaxNumberValidation.VALID),
            // valid 10 digits
            arguments("1234567890", RequirementPolicy.Required, KCPBirthDateOrTaxNumberValidation.VALID),
            // hidden
            arguments("", RequirementPolicy.Hidden, KCPBirthDateOrTaxNumberValidation.VALID),
            // optional
            arguments("", RequirementPolicy.Optional, KCPBirthDateOrTaxNumberValidation.VALID),
            arguments("251210", RequirementPolicy.Optional, KCPBirthDateOrTaxNumberValidation.VALID),
            arguments("12", RequirementPolicy.Optional, KCPBirthDateOrTaxNumberValidation.INVALID),
        )

        @JvmStatic
        fun kcpCardPasswordSource() = listOf(
            // kcpCardPassword, requirementPolicy, expectedValidation
            arguments("", RequirementPolicy.Required, KCPCardPasswordValidation.INVALID),
            // invalid length
            arguments("1", RequirementPolicy.Required, KCPCardPasswordValidation.INVALID),
            arguments("123", RequirementPolicy.Required, KCPCardPasswordValidation.INVALID),
            // valid 2 digits
            arguments("12", RequirementPolicy.Required, KCPCardPasswordValidation.VALID),
            // hidden
            arguments("", RequirementPolicy.Hidden, KCPCardPasswordValidation.VALID),
            // optional
            arguments("", RequirementPolicy.Optional, KCPCardPasswordValidation.VALID),
            arguments("25", RequirementPolicy.Optional, KCPCardPasswordValidation.VALID),
            arguments("1", RequirementPolicy.Optional, KCPCardPasswordValidation.INVALID),
        )

        @JvmStatic
        fun postalCodeSource() = listOf(
            // postalCode, requirementPolicy, expectedValidation
            arguments("", RequirementPolicy.Required, CardPostalCodeValidation.INVALID_BLANK),
            arguments(" ", RequirementPolicy.Required, CardPostalCodeValidation.INVALID_BLANK),
            // valid
            arguments("12345", RequirementPolicy.Required, CardPostalCodeValidation.VALID),
            arguments("1234567890", RequirementPolicy.Required, CardPostalCodeValidation.VALID),
            // too long (max 10)
            arguments("12345678901", RequirementPolicy.Required, CardPostalCodeValidation.INVALID_TOO_LONG),
            // hidden
            arguments("", RequirementPolicy.Hidden, CardPostalCodeValidation.VALID),
            arguments("12345678901", RequirementPolicy.Hidden, CardPostalCodeValidation.VALID),
            // optional
            arguments("", RequirementPolicy.Optional, CardPostalCodeValidation.VALID),
            arguments("12345", RequirementPolicy.Optional, CardPostalCodeValidation.VALID),
            arguments("12345678901", RequirementPolicy.Optional, CardPostalCodeValidation.INVALID_TOO_LONG),
        )
    }
}
