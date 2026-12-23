/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 13/5/2026.
 */

package com.adyen.checkout.card.internal.ui.state

import com.adyen.checkout.card.internal.ui.model.BillingAddressParams
import com.adyen.checkout.card.internal.ui.model.CVCVisibility
import com.adyen.checkout.card.internal.ui.model.CardComponentParams
import com.adyen.checkout.card.internal.ui.model.CardPrefillParams
import com.adyen.checkout.card.internal.ui.model.InstallmentModel
import com.adyen.checkout.card.internal.ui.model.InstallmentOptionsParams
import com.adyen.checkout.card.internal.ui.model.InstallmentParams
import com.adyen.checkout.card.internal.ui.model.InstallmentPlan
import com.adyen.checkout.card.internal.ui.model.StoredCVCVisibility
import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.CheckoutFieldVisibility
import com.adyen.checkout.core.components.internal.ui.state.model.RequirementPolicy
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertInstanceOf
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class CardComponentStateFactoryTest {

    // region form
    @Test
    fun `when a field is hidden by configuration, then it is left out of the field order`() {
        val state = createFactory(showCardholderName = false).createInitialState()

        assertFalse(state.form.elements.map { it.id }.contains(CardFormElementId.HOLDER_NAME))
    }

    @Test
    fun `when a field is shown by configuration, then it is part of the field order`() {
        val state = createFactory(showCardholderName = true).createInitialState()

        assertTrue(state.form.elements.map { it.id }.contains(CardFormElementId.HOLDER_NAME))
    }
    // endregion

    // region securityCode
    @Test
    fun `when cvcVisibility is ALWAYS_SHOW, then securityCode is Required`() {
        val state = createFactory(cvcVisibility = CVCVisibility.ALWAYS_SHOW).createInitialState()

        assertEquals(RequirementPolicy.Required, state.securityCode.requirementPolicy)
    }

    @Test
    fun `when cvcVisibility is HIDE_FIRST, then securityCode is Hidden`() {
        val state = createFactory(cvcVisibility = CVCVisibility.HIDE_FIRST).createInitialState()

        assertEquals(RequirementPolicy.Hidden, state.securityCode.requirementPolicy)
    }

    @Test
    fun `when cvcVisibility is ALWAYS_HIDE, then securityCode is Hidden`() {
        val state = createFactory(cvcVisibility = CVCVisibility.ALWAYS_HIDE).createInitialState()

        assertEquals(RequirementPolicy.Hidden, state.securityCode.requirementPolicy)
    }
    // endregion

    // region holderName
    @Test
    fun `when showCardholderName is true, then holderName is Required`() {
        val state = createFactory(showCardholderName = true).createInitialState()

        assertEquals(RequirementPolicy.Required, state.holderName.requirementPolicy)
    }

    @Test
    fun `when showCardholderName is false, then holderName is Hidden`() {
        val state = createFactory(showCardholderName = false).createInitialState()

        assertEquals(RequirementPolicy.Hidden, state.holderName.requirementPolicy)
    }

    @Test
    fun `when a holder name is prefilled and the field is shown, then holderName has the prefilled text`() {
        val state = createFactory(
            showCardholderName = true,
            prefillParams = createPrefillParams(holderName = "J. Smith"),
        ).createInitialState()

        assertEquals("J. Smith", state.holderName.text)
    }

    @Test
    fun `when a holder name is prefilled and the field is hidden, then holderName is empty`() {
        val state = createFactory(
            showCardholderName = false,
            prefillParams = createPrefillParams(holderName = "J. Smith"),
        ).createInitialState()

        assertEquals("", state.holderName.text)
    }

    @Test
    fun `when the prefilled holder name is blank, then holderName is empty`() {
        val state = createFactory(
            showCardholderName = true,
            prefillParams = createPrefillParams(holderName = "  "),
        ).createInitialState()

        assertEquals("", state.holderName.text)
    }

    @Test
    fun `when the prefill params have no holder name, then holderName is empty`() {
        val state = createFactory(
            showCardholderName = true,
            prefillParams = createPrefillParams(holderName = null),
        ).createInitialState()

        assertEquals("", state.holderName.text)
    }

    @Test
    fun `when no holder name is prefilled, then holderName is empty`() {
        val state = createFactory(showCardholderName = true, prefillParams = null).createInitialState()

        assertEquals("", state.holderName.text)
    }
    // endregion

    // region socialSecurityNumber
    @Test
    fun `when socialSecurityNumberVisibility is SHOW, then socialSecurityNumber is Required`() {
        val state = createFactory(socialSecurityNumberVisibility = CheckoutFieldVisibility.SHOW).createInitialState()

        assertEquals(RequirementPolicy.Required, state.socialSecurityNumber.requirementPolicy)
    }

    @Test
    fun `when socialSecurityNumberVisibility is HIDE, then socialSecurityNumber is Hidden`() {
        val state = createFactory(socialSecurityNumberVisibility = CheckoutFieldVisibility.HIDE).createInitialState()

        assertEquals(RequirementPolicy.Hidden, state.socialSecurityNumber.requirementPolicy)
    }

    @ParameterizedTest
    @ValueSource(strings = ["12345678909", "12345678000195"])
    fun `when a valid social security number is prefilled and the field is shown, then it is prefilled`(
        prefilled: String,
    ) {
        val state = createFactory(
            socialSecurityNumberVisibility = CheckoutFieldVisibility.SHOW,
            prefillParams = createPrefillParams(socialSecurityNumber = prefilled),
        ).createInitialState()

        assertEquals(prefilled, state.socialSecurityNumber.text)
    }

    @ParameterizedTest
    @ValueSource(strings = ["123.456.789-09", "123 456 789 09", "abc", "12345", "123456789012345", ""])
    fun `when the prefilled social security number is not valid, then socialSecurityNumber is empty`(
        prefilled: String,
    ) {
        val state = createFactory(
            socialSecurityNumberVisibility = CheckoutFieldVisibility.SHOW,
            prefillParams = createPrefillParams(socialSecurityNumber = prefilled),
        ).createInitialState()

        assertEquals("", state.socialSecurityNumber.text)
    }

    @Test
    fun `when a social security number is prefilled and the field is hidden, then socialSecurityNumber is empty`() {
        val state = createFactory(
            socialSecurityNumberVisibility = CheckoutFieldVisibility.HIDE,
            prefillParams = createPrefillParams(socialSecurityNumber = "12345678909"),
        ).createInitialState()

        assertEquals("", state.socialSecurityNumber.text)
    }
    // endregion

    // region koreanAuthentication
    @Test
    fun `when koreanAuthenticationVisibility is SHOW, then kcp fields are Required`() {
        val state = createFactory(koreanAuthenticationVisibility = CheckoutFieldVisibility.SHOW).createInitialState()

        assertEquals(RequirementPolicy.Required, state.kcpBirthDateOrTaxNumber.requirementPolicy)
        assertEquals(RequirementPolicy.Required, state.kcpCardPassword.requirementPolicy)
    }

    @Test
    fun `when koreanAuthenticationVisibility is HIDE, then kcp fields are Hidden`() {
        val state = createFactory(koreanAuthenticationVisibility = CheckoutFieldVisibility.HIDE).createInitialState()

        assertEquals(RequirementPolicy.Hidden, state.kcpBirthDateOrTaxNumber.requirementPolicy)
        assertEquals(RequirementPolicy.Hidden, state.kcpCardPassword.requirementPolicy)
    }
    // endregion

    // region postalCode
    @Test
    fun `when the billing address mode is postal code, then postalCode is Required`() {
        val billingAddressParams = BillingAddressParams.PostalCode(hideForCardBrands = setOf(CardBrand.JCB))
        val state = createFactory(billingAddressParams = billingAddressParams).createInitialState()

        assertEquals(RequirementPolicy.Required, state.postalCode.requirementPolicy)
    }

    @Test
    fun `when the billing address mode is none, then postalCode is Hidden`() {
        val state = createFactory(billingAddressParams = BillingAddressParams.None).createInitialState()

        assertEquals(RequirementPolicy.Hidden, state.postalCode.requirementPolicy)
    }

    @Test
    fun `when the billing address mode is full, then postalCode is Hidden`() {
        val billingAddressParams = BillingAddressParams.Full(emptySet(), emptySet())
        val state = createFactory(billingAddressParams = billingAddressParams).createInitialState()

        assertEquals(RequirementPolicy.Hidden, state.postalCode.requirementPolicy)
    }

    @Test
    fun `when a postal code is prefilled and the billing address mode is postal code, then it is prefilled`() {
        val state = createFactory(
            billingAddressParams = BillingAddressParams.PostalCode(hideForCardBrands = emptySet()),
            prefillParams = createPrefillParams(postalCode = "1011 DJ"),
        ).createInitialState()

        assertEquals("1011 DJ", state.postalCode.text)
    }

    @ParameterizedTest
    @ValueSource(strings = ["12345678901", "  "])
    fun `when the prefilled postal code is not valid, then postalCode is empty`(prefilled: String) {
        val state = createFactory(
            billingAddressParams = BillingAddressParams.PostalCode(hideForCardBrands = emptySet()),
            prefillParams = createPrefillParams(postalCode = prefilled),
        ).createInitialState()

        assertEquals("", state.postalCode.text)
    }

    @Test
    fun `when a postal code is prefilled and the billing address mode is none, then postalCode is empty`() {
        val state = createFactory(
            billingAddressParams = BillingAddressParams.None,
            prefillParams = createPrefillParams(postalCode = "1011 DJ"),
        ).createInitialState()

        assertEquals("", state.postalCode.text)
    }

    @Test
    fun `when a postal code is prefilled and the billing address mode is full, then postalCode is empty`() {
        val state = createFactory(
            billingAddressParams = BillingAddressParams.Full(emptySet(), emptySet()),
            prefillParams = createPrefillParams(postalCode = "1011 DJ"),
        ).createInitialState()

        assertEquals("", state.postalCode.text)
    }
    // endregion

    // region billingAddress
    @Test
    fun `when the billing address mode is full, then the billing address row is visible`() {
        val billingAddressParams = BillingAddressParams.Full(emptySet(), setOf(CardBrand.JCB))
        val state = createFactory(billingAddressParams = billingAddressParams).createInitialState()

        assertTrue(state.billingAddress.isVisible)
    }

    @Test
    fun `when the billing address mode is none, then the billing address row is hidden`() {
        val state = createFactory(billingAddressParams = BillingAddressParams.None).createInitialState()

        assertFalse(state.billingAddress.isVisible)
    }

    @Test
    fun `when the billing address mode is postal code, then the billing address row is hidden`() {
        val billingAddressParams = BillingAddressParams.PostalCode(hideForCardBrands = emptySet())
        val state = createFactory(billingAddressParams = billingAddressParams).createInitialState()

        assertFalse(state.billingAddress.isVisible)
    }
    // endregion

    // region storePayment
    @Test
    fun `when showStorePaymentMethod is true, then isStorePaymentFieldVisible is true`() {
        val state = createFactory(showStorePaymentMethod = true).createInitialState()

        assertTrue(state.isStorePaymentFieldVisible)
    }

    @Test
    fun `when showStorePaymentMethod is false, then isStorePaymentFieldVisible is false`() {
        val state = createFactory(showStorePaymentMethod = false).createInitialState()

        assertFalse(state.isStorePaymentFieldVisible)
    }

    @Test
    fun `when initial state is created, then storePaymentMethod is false`() {
        val state = createFactory().createInitialState()

        assertFalse(state.storePaymentMethod)
    }
    // endregion

    // region supportedCardBrands
    @Test
    fun `when supportedCardBrands is set, then state contains those brands`() {
        val brands = listOf(CardBrand.VISA, CardBrand.MASTERCARD)
        val state = createFactory(supportedCardBrands = brands).createInitialState()

        assertEquals(brands, state.supportedCardBrands)
    }
    // endregion

    // region showSupportedCardBrandLogos
    @Test
    fun `when showSupportedCardBrandLogos is true, then state has showSupportedCardBrandLogos true`() {
        val state = createFactory(showSupportedCardBrandLogos = true).createInitialState()

        assertTrue(state.showSupportedCardBrandLogos)
    }

    @Test
    fun `when showSupportedCardBrandLogos is false, then state has showSupportedCardBrandLogos false`() {
        val state = createFactory(showSupportedCardBrandLogos = false).createInitialState()

        assertFalse(state.showSupportedCardBrandLogos)
    }
    // endregion

    // region defaults
    @Test
    fun `when initial state is created, then isLoading is false`() {
        val state = createFactory().createInitialState()

        assertFalse(state.isLoading)
    }

    @Test
    fun `when initial state is created, then cardBrandState is NoBrandsDetected`() {
        val state = createFactory().createInitialState()

        assertEquals(CardBrandState.NoBrandsDetected, state.cardBrandState)
    }
    // endregion

    // region installments
    @Test
    fun `when initial state is created and installmentParams is provided, then installmentState is populated`() {
        val installmentParams = InstallmentParams(
            defaultOptions = InstallmentOptionsParams(
                values = listOf(2, 3),
                plans = listOf(InstallmentPlan.REGULAR)
            ),
            showInstallmentAmount = true
        )
        val state = createFactory(installmentParams = installmentParams).createInitialState()

        assertEquals(3, state.installmentState.installmentOptions.size) // OneTime, 2, 3
        assertEquals(InstallmentModel.OneTime, state.installmentState.selectedInstallment)
    }

    @Test
    fun `when initial state is created and installmentParams has preselectedValue, then selectedInstallment is set`() {
        val installmentParams = InstallmentParams(
            defaultOptions = InstallmentOptionsParams(
                values = listOf(2, 3),
                plans = listOf(InstallmentPlan.REGULAR),
                preselectedValue = 3
            ),
            showInstallmentAmount = true
        )
        val state = createFactory(installmentParams = installmentParams).createInitialState()

        assertEquals(3, state.installmentState.installmentOptions.size)
        assertInstanceOf<InstallmentModel.Regular>(state.installmentState.selectedInstallment)
        assertEquals(3, state.installmentState.selectedInstallment.numberOfInstallments)
    }
    // endregion

    private fun createPrefillParams(
        holderName: String? = null,
        socialSecurityNumber: String? = null,
        postalCode: String? = null,
    ) = CardPrefillParams(
        holderName = holderName,
        socialSecurityNumber = socialSecurityNumber,
        postalCode = postalCode,
    )

    @Suppress("LongParameterList")
    private fun createFactory(
        showCardholderName: Boolean = false,
        supportedCardBrands: List<CardBrand> = emptyList(),
        showStorePaymentMethod: Boolean = false,
        showSupportedCardBrandLogos: Boolean = true,
        socialSecurityNumberVisibility: CheckoutFieldVisibility = CheckoutFieldVisibility.HIDE,
        koreanAuthenticationVisibility: CheckoutFieldVisibility = CheckoutFieldVisibility.HIDE,
        billingAddressParams: BillingAddressParams = BillingAddressParams.None,
        cvcVisibility: CVCVisibility = CVCVisibility.ALWAYS_SHOW,
        installmentParams: InstallmentParams = InstallmentParams(),
        prefillParams: CardPrefillParams? = null,
    ) = CardComponentStateFactory(
        componentParams = CardComponentParams(
            showCardholderName = showCardholderName,
            supportedCardBrands = supportedCardBrands,
            showStorePaymentMethod = showStorePaymentMethod,
            showSupportedCardBrandLogos = showSupportedCardBrandLogos,
            socialSecurityNumberVisibility = socialSecurityNumberVisibility,
            koreanAuthenticationVisibility = koreanAuthenticationVisibility,
            billingAddressParams = billingAddressParams,
            cvcVisibility = cvcVisibility,
            storedCVCVisibility = StoredCVCVisibility.SHOW,
            showCardScanner = true,
            installmentParams = installmentParams,
            prefillParams = prefillParams,
        ),
    )
}
