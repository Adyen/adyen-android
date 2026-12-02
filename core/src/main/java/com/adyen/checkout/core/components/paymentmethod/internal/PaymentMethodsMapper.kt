/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod.internal

import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethods

internal fun PaymentMethodsResponse?.toPaymentMethods() = PaymentMethods(
    regular = this?.paymentMethods.orEmpty().map { response ->
        DefaultRegularPaymentMethod(
            id = response.id,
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
