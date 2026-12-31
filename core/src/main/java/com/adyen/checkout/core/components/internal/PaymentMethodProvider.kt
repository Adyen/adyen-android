/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 13/6/2025.
 */

package com.adyen.checkout.core.components.internal

import androidx.annotation.RestrictTo
import androidx.annotation.VisibleForTesting
import com.adyen.checkout.core.analytics.internal.AnalyticsManager
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.common.internal.helper.runSuspendCatching
import com.adyen.checkout.core.components.CheckoutAdditionalCallback
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.internal.data.provider.SdkDataProvider
import com.adyen.checkout.core.components.internal.ui.GenericPaymentComponentFactory
import com.adyen.checkout.core.components.internal.ui.PaymentComponent
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import kotlinx.coroutines.CoroutineScope
import java.util.concurrent.ConcurrentHashMap

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object PaymentMethodProvider : PaymentMethodAvailabilityCheck {

    private val factories = ConcurrentHashMap<String, PaymentComponentFactory<*>>()
    private val storedFactories = ConcurrentHashMap<String, StoredPaymentComponentFactory<*>>()

    public fun register(
        type: PaymentMethodType,
        factory: ComponentFactory,
    ) {
        if (factory is PaymentComponentFactory<*>) {
            factories[type.value] = factory
        }

        if (factory is StoredPaymentComponentFactory<*>) {
            storedFactories[type.value] = factory
        }
    }

    @Suppress("LongParameterList")
    internal fun getPaymentComponent(
        paymentMethod: RegularPaymentMethodResponse,
        coroutineScope: CoroutineScope,
        analyticsManager: AnalyticsManager,
        sdkDataProvider: SdkDataProvider,
        params: CheckoutParams,
        additionalCallbacks: Set<CheckoutAdditionalCallback>,
    ): PaymentComponent? {
        return resolveFactory(paymentMethod)?.create(
            paymentMethod = paymentMethod,
            coroutineScope = coroutineScope,
            analyticsManager = analyticsManager,
            sdkDataProvider = sdkDataProvider,
            params = params,
            additionalCallbacks = additionalCallbacks,
        )
    }

    override suspend fun isAvailable(
        paymentMethod: RegularPaymentMethodResponse,
        params: CheckoutParams,
    ): Boolean {
        return when (val factory = resolveFactory(paymentMethod)) {
            null -> false
            is PaymentMethodAvailabilityCheck -> runAvailabilityCheck(factory, paymentMethod, params)
            else -> true
        }
    }

    /**
     * Returns whether the SDK can create a component for [storedPaymentMethod], which is the case when a stored
     * factory is registered for its type.
     */
    internal fun isAvailable(storedPaymentMethod: StoredPaymentMethodResponse): Boolean {
        return storedFactories.containsKey(storedPaymentMethod.type)
    }

    private suspend fun runAvailabilityCheck(
        availabilityCheck: PaymentMethodAvailabilityCheck,
        paymentMethod: RegularPaymentMethodResponse,
        params: CheckoutParams,
    ): Boolean {
        return runSuspendCatching {
            availabilityCheck.isAvailable(paymentMethod, params)
        }.getOrElse { e ->
            adyenLog(CheckoutLogLevel.ERROR, e) {
                "Availability check failed for payment method ${paymentMethod.type}."
            }
            false
        }
    }

    private fun resolveFactory(paymentMethod: RegularPaymentMethodResponse): PaymentComponentFactory<*>? {
        return factories[paymentMethod.type] ?: if (paymentMethod is GenericPaymentMethodResponse) {
            GenericPaymentComponentFactory
        } else {
            null
        }
    }

    internal fun getStoredPaymentComponent(
        storedPaymentMethod: StoredPaymentMethodResponse,
        coroutineScope: CoroutineScope,
        analyticsManager: AnalyticsManager,
        sdkDataProvider: SdkDataProvider,
        params: CheckoutParams,
    ): PaymentComponent? {
        val txVariant = storedPaymentMethod.type

        return storedFactories[txVariant]?.create(
            storedPaymentMethod = storedPaymentMethod,
            coroutineScope = coroutineScope,
            analyticsManager = analyticsManager,
            sdkDataProvider = sdkDataProvider,
            params = params,
        )
    }

    /**
     * Clears all registered factories. Should only be used in tests.
     */
    @VisibleForTesting
    internal fun clear() {
        factories.clear()
        storedFactories.clear()
    }

    /**
     * Returns the number of registered factories. Should only be used in tests.
     */
    @VisibleForTesting
    internal fun getFactoriesCount(): Int {
        return factories.size
    }

    /**
     * Returns the number of registered factories. Should only be used in tests.
     */
    @VisibleForTesting
    internal fun getStoredFactoriesCount(): Int {
        return storedFactories.size
    }
}
