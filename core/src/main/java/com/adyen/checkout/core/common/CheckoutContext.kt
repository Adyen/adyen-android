/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 22/7/2025.
 */

package com.adyen.checkout.core.common

import android.os.Parcelable
import com.adyen.checkout.core.action.data.Action
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethods
import com.adyen.checkout.core.components.paymentmethod.internal.toPaymentMethods
import com.adyen.checkout.core.sessions.CheckoutSession
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize

/**
 * Holds the initialized state of a checkout flow.
 *
 * An instance is created by one of the [Checkout.setup] functions and then passed to a
 * [CheckoutController] to drive the payment. Each subtype represents a specific integration flow.
 */
sealed interface CheckoutContext : Parcelable {

    /**
     * The [CheckoutConfiguration] used to set up this checkout.
     */
    val checkoutConfiguration: CheckoutConfiguration

    /**
     * The payment methods available in this checkout.
     *
     * Empty for an [ActionOnly] checkout, which only handles an action.
     */
    val paymentMethods: PaymentMethods

    /**
     * Checkout context for the sessions flow, created from a session response returned by the
     * `/sessions` endpoint.
     */
    @Parcelize
    @ConsistentCopyVisibility
    data class Sessions internal constructor(
        val checkoutSession: CheckoutSession,
        override val checkoutConfiguration: CheckoutConfiguration,
        internal val checkoutAttemptId: String,
        internal val publicKey: String?,
    ) : CheckoutContext {

        @IgnoredOnParcel
        override val paymentMethods: PaymentMethods =
            checkoutSession.sessionSetupResponse.paymentMethods.toPaymentMethods()
    }

    /**
     * Checkout context for the advanced flow, created from the available payment
     * methods returned by the `/paymentMethods` endpoint.
     */
    @Parcelize
    @ConsistentCopyVisibility
    data class Advanced internal constructor(
        internal val paymentMethodsResponse: PaymentMethodsResponse,
        override val checkoutConfiguration: CheckoutConfiguration,
        internal val checkoutAttemptId: String,
        internal val publicKey: String?,
    ) : CheckoutContext {

        @IgnoredOnParcel
        override val paymentMethods: PaymentMethods = paymentMethodsResponse.toPaymentMethods()
    }

    /**
     * Checkout context for the action-only flow, created from a standalone [Action] that needs to
     * be handled.
     */
    @Parcelize
    @ConsistentCopyVisibility
    data class ActionOnly internal constructor(
        internal val action: Action,
        override val checkoutConfiguration: CheckoutConfiguration,
        internal val checkoutAttemptId: String,
        internal val publicKey: String?,
    ) : CheckoutContext {

        @IgnoredOnParcel
        override val paymentMethods: PaymentMethods = PaymentMethods(regular = emptyList(), stored = emptyList())
    }
}

/**
 * Returns the regular payment methods available for this checkout context.
 *
 * Returns an empty list when no regular payment methods are available.
 */
fun CheckoutContext.getPaymentMethods(): List<RegularPaymentMethodResponse> = when (this) {
    is CheckoutContext.Advanced -> paymentMethodsResponse.paymentMethods.orEmpty()
    is CheckoutContext.Sessions -> checkoutSession.sessionSetupResponse.paymentMethods?.paymentMethods.orEmpty()
    is CheckoutContext.ActionOnly -> emptyList()
}

/**
 * Returns the stored payment methods available for this checkout context.
 *
 * Returns an empty list when no stored payment methods are available.
 */
fun CheckoutContext.getStoredPaymentMethods(): List<StoredPaymentMethodResponse> = when (this) {
    is CheckoutContext.Advanced -> paymentMethodsResponse.storedPaymentMethods.orEmpty()
    is CheckoutContext.Sessions -> checkoutSession.sessionSetupResponse.paymentMethods?.storedPaymentMethods.orEmpty()
    is CheckoutContext.ActionOnly -> emptyList()
}
