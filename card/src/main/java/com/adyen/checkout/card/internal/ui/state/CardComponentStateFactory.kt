/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 13/10/2025.
 */

package com.adyen.checkout.card.internal.ui.state

import com.adyen.checkout.card.internal.ui.model.CVCVisibility
import com.adyen.checkout.card.internal.ui.model.CardComponentParams
import com.adyen.checkout.card.internal.ui.model.InstallmentModel
import com.adyen.checkout.card.internal.ui.model.getPostalCodeRequirementPolicy
import com.adyen.checkout.card.internal.ui.model.isBillingAddressVisible
import com.adyen.checkout.card.internal.ui.model.mapToInstallmentModels
import com.adyen.checkout.core.common.CheckoutFieldVisibility
import com.adyen.checkout.core.components.internal.ui.state.ComponentStateFactory
import com.adyen.checkout.core.components.internal.ui.state.model.PickerInputComponentState
import com.adyen.checkout.core.components.internal.ui.state.model.RequirementPolicy
import com.adyen.checkout.core.components.internal.ui.state.model.TextInputComponentState

internal class CardComponentStateFactory(
    private val componentParams: CardComponentParams,
) : ComponentStateFactory<CardComponentState> {

    override fun createInitialState(): CardComponentState {
        val installmentOptions = componentParams.installmentParams
            ?.mapToInstallmentModels()
            ?: emptyList()

        return CardComponentState(
            cardNumber = TextInputComponentState(),
            expiryDate = TextInputComponentState(),
            securityCode = TextInputComponentState(
                requirementPolicy = getSecurityCodeRequirementPolicy(),
            ),
            holderName = TextInputComponentState(
                text = getPrefilledHolderName(),
                requirementPolicy = getHolderNameRequirementPolicy(),
            ),
            socialSecurityNumber = TextInputComponentState(
                requirementPolicy = getSocialSecurityNumberRequirementPolicy(),
            ),
            kcpBirthDateOrTaxNumber = TextInputComponentState(
                requirementPolicy = getKcpBirthDateOrTaxNumberRequirementPolicy(),
            ),
            kcpCardPassword = TextInputComponentState(
                requirementPolicy = getKcpCardPasswordRequirementPolicy(),
            ),
            postalCode = TextInputComponentState(
                requirementPolicy = componentParams.billingAddressParams.getPostalCodeRequirementPolicy(),
            ),
            billingAddress = BillingAddressState(
                isVisible = componentParams.billingAddressParams.isBillingAddressVisible(),
                address = PickerInputComponentState(),
            ),
            storePaymentMethod = false,
            isStorePaymentFieldVisible = componentParams.showStorePaymentMethod,
            supportedCardBrands = componentParams.supportedCardBrands,
            showSupportedCardBrandLogos = componentParams.showSupportedCardBrandLogos,
            isLoading = false,
            isCardScanningAvailable = false,
            cardBrandState = CardBrandState.NoBrandsDetected,
            networkBinLookupState = null,
            installmentState = InstallmentState(
                installmentOptions = installmentOptions,
                selectedInstallment = getPreselectedInstallment(installmentOptions),
            ),
        )
    }

    private fun getSecurityCodeRequirementPolicy(): RequirementPolicy =
        when (componentParams.cvcVisibility) {
            CVCVisibility.ALWAYS_SHOW -> RequirementPolicy.Required
            CVCVisibility.HIDE_FIRST -> RequirementPolicy.Hidden
            CVCVisibility.ALWAYS_HIDE -> RequirementPolicy.Hidden
        }

    private fun getHolderNameRequirementPolicy(): RequirementPolicy =
        when (componentParams.showCardholderName) {
            true -> RequirementPolicy.Required
            false -> RequirementPolicy.Hidden
        }

    /** The holder name field accepts any text, so the prefilled holder name is used as it is. */
    private fun getPrefilledHolderName(): String =
        componentParams.prefillParams?.holderName?.takeIf { componentParams.showCardholderName }.orEmpty()

    private fun getSocialSecurityNumberRequirementPolicy(): RequirementPolicy =
        when (componentParams.socialSecurityNumberVisibility) {
            CheckoutFieldVisibility.SHOW -> RequirementPolicy.Required
            CheckoutFieldVisibility.HIDE -> RequirementPolicy.Hidden
        }

    private fun getKcpBirthDateOrTaxNumberRequirementPolicy(): RequirementPolicy =
        when (componentParams.koreanAuthenticationVisibility) {
            CheckoutFieldVisibility.SHOW -> RequirementPolicy.Required
            CheckoutFieldVisibility.HIDE -> RequirementPolicy.Hidden
        }

    private fun getKcpCardPasswordRequirementPolicy(): RequirementPolicy =
        when (componentParams.koreanAuthenticationVisibility) {
            CheckoutFieldVisibility.SHOW -> RequirementPolicy.Required
            CheckoutFieldVisibility.HIDE -> RequirementPolicy.Hidden
        }

    private fun getPreselectedInstallment(installmentOptions: List<InstallmentModel>): InstallmentModel? {
        val preselectedNumberOfInstallments = componentParams.installmentParams
            ?.defaultOptions
            ?.preselectedValue
            ?: return installmentOptions.firstOrNull()

        return installmentOptions.firstOrNull {
            it is InstallmentModel.Regular && it.numberOfInstallments == preselectedNumberOfInstallments
        } ?: installmentOptions.firstOrNull()
    }
}
