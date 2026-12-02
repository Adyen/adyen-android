/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 23/6/2026.
 */

package com.adyen.checkout.core.components.internal

import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.internal.findPaymentMethodResponse
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethod
import com.adyen.checkout.core.components.paymentmethod.RegularPaymentMethod
import com.adyen.checkout.core.components.paymentmethod.StoredPaymentMethod

internal object PaymentMethodResolver {

    fun resolve(
        paymentMethod: PaymentMethod,
        context: CheckoutContext,
    ): PaymentMethodResponse? {
        return when (paymentMethod) {
            is RegularPaymentMethod -> context.findPaymentMethodResponse(paymentMethod)
            is StoredPaymentMethod -> context.findPaymentMethodResponse(paymentMethod)
            else -> {
                adyenLog(CheckoutLogLevel.WARN) { "Unknown payment method: $paymentMethod" }
                null
            }
        }
    }
}
