/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 5/11/2025.
 */

package com.adyen.checkout.example.ui.v6

import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.paymentmethod.RegularPaymentMethod
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

internal suspend fun List<RegularPaymentMethod>.filterAvailablePaymentMethods(
    context: CheckoutContext,
): List<RegularPaymentMethod> = coroutineScope {
    map { paymentMethod ->
        async { paymentMethod to Checkout.isPaymentMethodAvailable(paymentMethod.type, context) }
    }
        .awaitAll()
        .filter { it.second }
        .map { it.first }
}
