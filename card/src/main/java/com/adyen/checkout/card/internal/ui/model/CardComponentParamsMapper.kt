/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 22/10/2025.
 */

package com.adyen.checkout.card.internal.ui.model

import androidx.annotation.VisibleForTesting
import com.adyen.checkout.card.BillingAddressMode
import com.adyen.checkout.card.CardConfiguration
import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.CheckoutFieldVisibility
import com.adyen.checkout.core.common.internal.AdditionalSessionParams
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.CheckoutLogLevel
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

    /**
     * Check which set of supported cards to pass to the component.
     * Priority is: Custom -> PaymentMethod.brands -> Default
     */
    private fun getSupportedCardBrands(
        cardConfiguration: CardConfiguration?,
        paymentMethod: CardPaymentMethodResponse?
    ): List<CardBrand> {
        val supportedCardBrands = cardConfiguration?.supportedCardBrands
        return when {
            !supportedCardBrands.isNullOrEmpty() -> {
                adyenLog(CheckoutLogLevel.VERBOSE) { "Reading supportedCardTypes from configuration" }
                supportedCardBrands
            }

            paymentMethod?.brands?.isNotEmpty() == true -> {
                adyenLog(CheckoutLogLevel.VERBOSE) { "Reading supportedCardTypes from API brands" }
                paymentMethod.brands.map {
                    CardBrand(txVariant = it)
                }
            }

            else -> {
                adyenLog(CheckoutLogLevel.VERBOSE) { "Falling back to CardConfiguration.DEFAULT_SUPPORTED_CARDS_LIST" }
                DEFAULT_SUPPORTED_CARDS_LIST
            }
        }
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
        @VisibleForTesting
        internal val DEFAULT_SUPPORTED_CARDS_LIST: List<CardBrand> = listOf(
            CardBrand.VISA,
            CardBrand.AMERICAN_EXPRESS,
            CardBrand.MASTERCARD,
        )

        private const val DEBIT_FUNDING_SOURCE = "debit"
    }
}
