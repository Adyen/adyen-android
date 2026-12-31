/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod.internal

import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.CardFundingSource
import com.adyen.checkout.core.components.data.model.paymentmethod.BCMCPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredBCMCPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.CardPaymentMethod
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.components.paymentmethod.PaymentMethods
import com.adyen.checkout.core.components.paymentmethod.RegularPaymentMethod
import com.adyen.checkout.core.components.paymentmethod.StoredCardPaymentMethod
import com.adyen.checkout.core.components.paymentmethod.StoredPaymentMethod

internal fun PaymentMethodsResponse?.toPaymentMethods() = PaymentMethods(
    regular = this?.paymentMethods.orEmpty().map { it.toPaymentMethod() },
    stored = storedPaymentMethodResponses().map { it.toPaymentMethod() },
)

/**
 * The stored payment methods of this response, keeping only the first one of those that share an id.
 */
internal fun PaymentMethodsResponse?.storedPaymentMethodResponses(): List<StoredPaymentMethodResponse> =
    this?.storedPaymentMethods.orEmpty().distinctBy { it.id }

private fun RegularPaymentMethodResponse.toPaymentMethod(): RegularPaymentMethod = when (this) {
    is CardPaymentMethodResponse -> CardPaymentMethod(
        id = id,
        type = PaymentMethodType(type),
        name = name,
        brands = brands.map(::CardBrand),
        fundingSource = fundingSource?.let(::CardFundingSource),
    )

    is BCMCPaymentMethodResponse -> CardPaymentMethod(
        id = id,
        type = PaymentMethodType(type),
        name = name,
        brands = brands.map(::CardBrand),
        fundingSource = fundingSource?.let(::CardFundingSource),
    )

    else -> DefaultRegularPaymentMethod(id = id, type = PaymentMethodType(type), name = name)
}

private fun StoredPaymentMethodResponse.toPaymentMethod(): StoredPaymentMethod = when (this) {
    is StoredCardPaymentMethodResponse -> StoredCardPaymentMethod(
        id = id,
        type = PaymentMethodType(type),
        name = name,
        brand = CardBrand(brand),
        lastFour = lastFour,
        expiryMonth = expiryMonth,
        expiryYear = expiryYear,
    )

    is StoredBCMCPaymentMethodResponse -> StoredCardPaymentMethod(
        id = id,
        type = PaymentMethodType(type),
        name = name,
        brand = CardBrand(brand),
        lastFour = lastFour,
        expiryMonth = expiryMonth,
        expiryYear = expiryYear,
    )

    else -> DefaultStoredPaymentMethod(id = id, type = PaymentMethodType(type), name = name)
}
