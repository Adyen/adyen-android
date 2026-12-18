/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 20/4/2026.
 */

package com.adyen.checkout.core.components

import com.adyen.checkout.core.action.data.ActionComponentData
import com.adyen.checkout.core.action.data.ActionData
import com.adyen.checkout.core.common.internal.ApiExemption
import com.adyen.checkout.core.components.data.PaymentComponentData
import com.adyen.checkout.core.error.CheckoutError
import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString

/**
 * Callbacks used during a payment using the advanced flow.
 *
 * @param onSubmit Called after component validation, when the shopper submits the payment. Make a network call to the
 * `/payments` endpoint of the Checkout API through your server, and return the result as a [SubmitResult].
 * @param onAction Called when the SDK is about to handle an action. Display the [CheckoutAction] Composable to let the
 * shopper proceed with the flow.
 * @param onAdditionalDetails Called when additional details are required to complete the payment (for example after
 * an action). Make a network call to the `/payments/details` endpoint of the Checkout API through your server, and
 * return the result as an [AdditionalDetailsResult].
 * @param onFailure Called when an error occurs.
 * @param onComplete Called when the payment is completed.
 * @param additionalCallbacksBlock An optional block to register payment-method-specific [CheckoutAdditionalCallback]s.
 */
@IntentionallyWithoutEqualsHashCodeOrToString(
    description = ApiExemption.HOLDS_CALLBACKS,
    reason = ExemptionReason.API_DESIGN,
)
public class AdvancedCheckoutCallbacks(
    internal val onSubmit: suspend (data: PaymentComponentData<*>) -> SubmitResult,
    internal val onAction: (actionData: ActionData) -> Unit,
    internal val onAdditionalDetails: suspend (data: ActionComponentData) -> AdditionalDetailsResult,
    internal val onFailure: (CheckoutError) -> Unit,
    internal val onComplete: (result: AdvancedCheckoutResult) -> Unit = {},
    additionalCallbacksBlock: CheckoutCallbacks.() -> Unit = {},
) : CheckoutCallbacks(additionalCallbacksBlock)
