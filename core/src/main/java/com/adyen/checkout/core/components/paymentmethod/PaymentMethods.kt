/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod

/**
 * The payment methods available in a checkout.
 *
 * Both lists keep the order of the `/paymentMethods` response, and are empty when no payment methods of that kind
 * are available.
 *
 * @property regular The payment methods the shopper can pay with by entering new payment details.
 * @property stored The payment methods the shopper has stored before.
 */
@ConsistentCopyVisibility
data class PaymentMethods internal constructor(
    val regular: List<RegularPaymentMethod>,
    val stored: List<StoredPaymentMethod>,
)
