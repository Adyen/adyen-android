/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 20/4/2026.
 */

package com.adyen.checkout.core.components

import com.adyen.checkout.core.action.data.ActionData
import com.adyen.checkout.core.common.internal.ApiExemption
import com.adyen.checkout.core.components.data.BeforeSubmitData
import com.adyen.checkout.core.error.CheckoutError
import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString

/**
 * Callbacks used during a payment using the sessions flow.
 *
 * @param onAction Called when the SDK is about to handle an action. Display the [CheckoutAction] Composable to let the
 * shopper proceed with the flow.
 * @param onComplete Called when the payment is completed.
 * @param onFailure Called when an error occurs.
 * @param onBeforeSubmit Called after component validation and before the SDK submits the sessions `/payments` request.
 * Return [BeforeSubmitResult.Proceed] to continue, optionally with modified shopper data or patched session data.
 * Return [BeforeSubmitResult.Abort] to stop submission without triggering [onFailure].
 */
@IntentionallyWithoutEqualsHashCodeOrToString(
    description = ApiExemption.HOLDS_CALLBACKS,
    reason = ExemptionReason.API_DESIGN,
)
public class SessionCheckoutCallbacks(
    internal val onAction: (actionData: ActionData) -> Unit,
    internal val onComplete: (result: SessionCheckoutResult) -> Unit,
    internal val onFailure: (CheckoutError) -> Unit,
    internal val onBeforeSubmit: (suspend (data: BeforeSubmitData) -> BeforeSubmitResult)? = null,
    additionalCallbacksBlock: CheckoutCallbacks.() -> Unit = {},
) : CheckoutCallbacks(additionalCallbacksBlock)
