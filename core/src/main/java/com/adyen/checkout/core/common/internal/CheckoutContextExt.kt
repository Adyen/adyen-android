/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 26/5/2026.
 */

// These extensions intentionally share their names with the properties they read. The subtypes declare those properties
// as internal members, and they cannot be pulled up into CheckoutContext because members of an interface are always
// public. Inside each branch below the receiver is smart cast to the subtype, and a member always takes precedence over
// an extension, so each getter reads the member rather than itself. Note that this only holds while the members exist:
// removing or renaming one would make the branch resolve to this extension instead, which the compiler accepts and
// which recurses until the stack overflows.
@file:Suppress("MemberExtensionConflict")

package com.adyen.checkout.core.common.internal

import androidx.annotation.RestrictTo
import androidx.annotation.VisibleForTesting
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethod
import com.adyen.checkout.core.components.paymentmethod.PaymentMethods
import com.adyen.checkout.core.components.paymentmethod.RegularPaymentMethod
import com.adyen.checkout.core.components.paymentmethod.StoredPaymentMethod
import com.adyen.checkout.core.components.paymentmethod.internal.storedPaymentMethodResponses
import com.adyen.checkout.core.components.paymentmethod.internal.toPaymentMethods

internal val CheckoutContext.checkoutAttemptId: String
    get() = when (this) {
        is CheckoutContext.Sessions -> checkoutAttemptId
        is CheckoutContext.Advanced -> checkoutAttemptId
        is CheckoutContext.ActionOnly -> checkoutAttemptId
    }

@get:RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
val CheckoutContext.publicKey: String?
    get() = when (this) {
        is CheckoutContext.Sessions -> publicKey
        is CheckoutContext.Advanced -> publicKey
        is CheckoutContext.ActionOnly -> publicKey
    }

/**
 * The `/paymentMethods` response of this context. `null` when the context has none, which is the case for an
 * action-only context and for a session without payment methods.
 *
 * Everything this context exposes about its payment methods derives from this, so it all stays in sync.
 */
@VisibleForTesting
internal val CheckoutContext.paymentMethodsResponse: PaymentMethodsResponse?
    get() = when (this) {
        is CheckoutContext.Advanced -> paymentMethodsResponse
        is CheckoutContext.Sessions -> checkoutSession.sessionSetupResponse.paymentMethods
        is CheckoutContext.ActionOnly -> null
    }

/**
 * Creates the [PaymentMethods] that a [CheckoutContext] exposes, from its [paymentMethodsResponse].
 */
internal fun CheckoutContext.createPaymentMethods(): PaymentMethods = paymentMethodsResponse.toPaymentMethods()

/**
 * The regular payment methods of this context, as they appear in the `/paymentMethods` response. Empty when no
 * regular payment methods are available.
 */
@VisibleForTesting
internal val CheckoutContext.regularPaymentMethodResponses: List<RegularPaymentMethodResponse>
    get() = paymentMethodsResponse?.paymentMethods.orEmpty()

/**
 * The stored payment methods of this context, in the order of the `/paymentMethods` response. When several share an
 * id, only the first one is kept, the same as in [CheckoutContext.paymentMethods]. Empty when no stored payment methods
 * are available.
 */
@get:RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
val CheckoutContext.storedPaymentMethodResponses: List<StoredPaymentMethodResponse>
    get() = paymentMethodsResponse.storedPaymentMethodResponses()

/**
 * Finds the response of the regular payment method in this context that has the same id as [paymentMethod].
 *
 * Returns `null` when no regular payment method in this context has that id.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
fun CheckoutContext.findPaymentMethodResponse(paymentMethod: RegularPaymentMethod): RegularPaymentMethodResponse? {
    return regularPaymentMethodResponses.firstOrNull { it.id == paymentMethod.id }
}

/**
 * Finds the response of the stored payment method in this context that has the same id as [paymentMethod].
 *
 * Returns `null` when no stored payment method in this context has that id.
 */
@VisibleForTesting
internal fun CheckoutContext.findPaymentMethodResponse(
    paymentMethod: StoredPaymentMethod,
): StoredPaymentMethodResponse? {
    return storedPaymentMethodResponses.firstOrNull { it.id == paymentMethod.id }
}

/**
 * Finds the response of the payment method in this context that has the same id as [paymentMethod].
 *
 * Returns `null` when no payment method of the same kind in this context has that id.
 */
internal fun CheckoutContext.findPaymentMethodResponse(paymentMethod: PaymentMethod): PaymentMethodResponse? {
    return when (paymentMethod) {
        is RegularPaymentMethod -> findPaymentMethodResponse(paymentMethod)
        is StoredPaymentMethod -> findPaymentMethodResponse(paymentMethod)
        else -> {
            adyenLog(CheckoutLogLevel.WARN) { "Unknown payment method: $paymentMethod" }
            null
        }
    }
}

/**
 * Creates a copy of this context with a different [checkoutConfiguration], keeping the subtype and all of its other
 * values.
 *
 * The copy of each subtype is internal, since a [CheckoutContext] is only ever meant to come out of [Checkout.setup].
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
fun CheckoutContext.withCheckoutConfiguration(checkoutConfiguration: CheckoutConfiguration): CheckoutContext {
    return when (this) {
        is CheckoutContext.Advanced -> copy(checkoutConfiguration = checkoutConfiguration)
        is CheckoutContext.Sessions -> copy(checkoutConfiguration = checkoutConfiguration)
        is CheckoutContext.ActionOnly -> copy(checkoutConfiguration = checkoutConfiguration)
    }
}
