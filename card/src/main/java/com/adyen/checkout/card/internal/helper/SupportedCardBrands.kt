/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by erenb on 22/12/2026.
 */

package com.adyen.checkout.card.internal.helper

import androidx.annotation.RestrictTo
import com.adyen.checkout.card.CardConfiguration
import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse

private const val TAG = "SupportedCardBrands"

/**
 * Returns the card brands the card component supports.
 * Priority is: configured brands (even if empty) -> payment method brands.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public fun getSupportedCardBrands(
    cardConfiguration: CardConfiguration?,
    paymentMethod: CardPaymentMethodResponse?,
): List<CardBrand> {
    val configuredCardBrands = cardConfiguration?.supportedCardBrands
    if (configuredCardBrands != null) {
        adyenLog(CheckoutLogLevel.VERBOSE, TAG) { "Reading supportedCardBrands from configuration" }
        return configuredCardBrands
    }
    adyenLog(CheckoutLogLevel.VERBOSE, TAG) { "Reading supportedCardBrands from API brands" }
    return paymentMethod?.brands.orEmpty().map { CardBrand(txVariant = it) }
}
