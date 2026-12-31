/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/3/2026.
 */

package com.adyen.checkout.dropin.internal.helper

import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.components.paymentmethod.internal.PaymentMethodTypeSupport

internal class PaymentMethodSupportCheck {

    fun isSupported(paymentMethod: RegularPaymentMethodResponse): Boolean {
        // Only checks if the payment method type is explicitly not supported. This allows unknown redirect payment
        // methods to be supported.
        return PaymentMethodType(paymentMethod.type) !in PaymentMethodTypeSupport.UNSUPPORTED_PAYMENT_METHODS
    }

    fun isSupported(paymentMethod: StoredPaymentMethodResponse): Boolean {
        return paymentMethod.id.isNotEmpty() &&
            PaymentMethodType(paymentMethod.type) in PaymentMethodTypeSupport.SUPPORTED_STORED_PAYMENT_METHODS &&
            paymentMethod.supportedShopperInteractions.contains(SHOPPER_INTERACTION_ECOMMERCE)
    }

    companion object {
        private const val SHOPPER_INTERACTION_ECOMMERCE = "Ecommerce"
    }
}
