/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 22/10/2025.
 */

package com.adyen.checkout.card.internal.ui.model

import com.adyen.checkout.card.BillingAddressMode
import com.adyen.checkout.card.CardConfiguration
import com.adyen.checkout.card.internal.helper.getSupportedCardBrands
import com.adyen.checkout.core.common.CheckoutFieldVisibility
import com.adyen.checkout.core.common.internal.AdditionalSessionParams
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.components.PrefillData
import com.adyen.checkout.core.components.data.model.Amount
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse

// TODO - Card Component Mapper Tests.
internal class CardComponentParamsMapper {

    fun mapToParams(
        params: CheckoutParams,
        paymentMethod: CardPaymentMethodResponse?,
    ): CardComponentParams {
        val cardConfiguration = params.getConfiguration<CardConfiguration>()
        return CardComponentParams(
            showCardholderName = cardConfiguration?.showCardholderName ?: false,
            supportedCardBrands = getSupportedCardBrands(cardConfiguration, paymentMethod),
            showStorePaymentMethod = getStorePaymentFieldVisible(params.additionalSessionParams, cardConfiguration),
            showSupportedCardBrandLogos = cardConfiguration?.showSupportedCardBrandLogos ?: true,
            socialSecurityNumberVisibility = cardConfiguration?.socialSecurityNumberVisibility
                ?: CheckoutFieldVisibility.HIDE,
            koreanAuthenticationVisibility = cardConfiguration?.koreanAuthenticationVisibility
                ?: CheckoutFieldVisibility.HIDE,
            billingAddressParams = cardConfiguration?.billingAddressMode.toBillingAddressParams(),
            cvcVisibility = if (cardConfiguration?.showSecurityCode == false) {
                CVCVisibility.ALWAYS_HIDE
            } else {
                CVCVisibility.ALWAYS_SHOW
            },
            storedCVCVisibility = if (cardConfiguration?.showSecurityCodeForStoredCard == false) {
                StoredCVCVisibility.HIDE
            } else {
                StoredCVCVisibility.SHOW
            },
            showCardScanner = cardConfiguration?.showCardScanner ?: true,
            installmentParams = makeInstallmentParams(
                sessionParams = params.additionalSessionParams,
                cardConfiguration = cardConfiguration,
                amount = params.amount,
                paymentMethod = paymentMethod,
            ),
            prefillParams = makePrefillParams(params.prefillData, cardConfiguration?.prefillData),
        )
    }

    private fun makePrefillParams(
        prefillData: PrefillData?,
        cardPrefillData: CardConfiguration.PrefillData?,
    ): CardPrefillParams? {
        if (prefillData == null && cardPrefillData == null) return null
        return CardPrefillParams(
            holderName = cardPrefillData?.holderName,
            socialSecurityNumber = prefillData?.socialSecurityNumber,
            postalCode = prefillData?.billingAddress?.postalCode,
        )
    }

    private fun BillingAddressMode?.toBillingAddressParams(): BillingAddressParams = when (this) {
        is BillingAddressMode.Full -> BillingAddressParams.Full(supportedCountryCodes, hideForCardBrands)
        is BillingAddressMode.PostalCode -> BillingAddressParams.PostalCode(hideForCardBrands)
        is BillingAddressMode.None, null -> BillingAddressParams.None
    }

    private fun getStorePaymentFieldVisible(
        sessionParams: AdditionalSessionParams?,
        cardConfiguration: CardConfiguration?,
    ): Boolean {
        return sessionParams?.enableStoreDetails ?: cardConfiguration?.showStorePaymentMethod ?: true
    }

    private fun makeInstallmentParams(
        sessionParams: AdditionalSessionParams?,
        cardConfiguration: CardConfiguration?,
        amount: Amount?,
        paymentMethod: CardPaymentMethodResponse?,
    ): InstallmentParams? {
        return when {
            paymentMethod?.fundingSource.equals(DEBIT_FUNDING_SOURCE, ignoreCase = true) -> null
            // if sessionParams.installmentOptions is null we want installmentParams to be also null
            sessionParams != null -> sessionParams.installmentConfiguration?.mapToInstallmentParams(amount)
            else -> cardConfiguration?.installmentConfiguration?.mapToInstallmentParams(amount)
        }
    }

    companion object {
        private const val DEBIT_FUNDING_SOURCE = "debit"
    }
}
