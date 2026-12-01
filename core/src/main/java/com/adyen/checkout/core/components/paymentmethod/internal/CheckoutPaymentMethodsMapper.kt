/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod.internal

import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.paymentmethod.CheckoutPaymentMethods

private const val REGULAR_PAYMENT_METHOD_ID_PREFIX = "regular-"

internal fun PaymentMethodsResponse?.toCheckoutPaymentMethods() = CheckoutPaymentMethods(
    regular = this?.paymentMethods.orEmpty().mapIndexed { index, response ->
        DefaultRegularPaymentMethod(
            id = REGULAR_PAYMENT_METHOD_ID_PREFIX + index,
            type = response.type,
            name = response.name,
        )
    },
    stored = this?.storedPaymentMethods.orEmpty().map { response ->
        DefaultStoredPaymentMethod(
            id = response.id,
            type = response.type,
            name = response.name,
        )
    },
)
