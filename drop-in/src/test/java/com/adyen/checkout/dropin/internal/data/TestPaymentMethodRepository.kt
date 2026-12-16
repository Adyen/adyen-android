/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 6/3/2026.
 */

package com.adyen.checkout.dropin.internal.data

import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.internal.findPaymentMethodResponse
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.RegularPaymentMethod
import com.adyen.checkout.dropin.internal.helper.testSessionsCheckoutContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * The payment method models can only be created by core, so they are taken from a checkout context built from
 * [paymentMethodResponses].
 */
internal class TestPaymentMethodRepository(
    storedMethods: List<StoredPaymentMethodResponse> = emptyList(),
    paymentMethodResponses: List<RegularPaymentMethodResponse> = emptyList(),
) : PaymentMethodRepository {

    private val checkoutContext = testSessionsCheckoutContext(
        paymentMethods = PaymentMethodsResponse(paymentMethods = paymentMethodResponses),
        checkoutConfiguration = CheckoutConfiguration(environment = Environment.TEST, clientKey = CLIENT_KEY),
    )

    override val paymentMethods: List<RegularPaymentMethod> = checkoutContext.paymentMethods.regular

    private val _storedPaymentMethods = MutableStateFlow(storedMethods)
    override val storedPaymentMethods: StateFlow<List<StoredPaymentMethodResponse>> = _storedPaymentMethods

    override val storedPaymentMethodIdsBeingRemoved: StateFlow<Set<String>> = MutableStateFlow(emptySet())

    override val storedPaymentMethodRemovalFailures: SharedFlow<String> = MutableSharedFlow()

    override fun findPaymentMethodResponse(paymentMethod: RegularPaymentMethod): RegularPaymentMethodResponse? =
        checkoutContext.findPaymentMethodResponse(paymentMethod)

    override suspend fun removeStoredPaymentMethod(id: String): Result<Unit> {
        val current = _storedPaymentMethods.value
        if (current.none { it.id == id }) {
            return Result.failure(IllegalArgumentException("No stored payment method found with id $id"))
        }
        _storedPaymentMethods.value = current.filterNot { it.id == id }
        return Result.success(Unit)
    }

    private companion object {
        private const val CLIENT_KEY = "test_qwertyuiopasdfgh"
    }
}
