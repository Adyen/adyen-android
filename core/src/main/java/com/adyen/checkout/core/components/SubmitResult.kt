/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by robertsc on 17/4/2026.
 */

package com.adyen.checkout.core.components

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.common.internal.ApiExemption
import com.adyen.checkout.core.components.data.OrderResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyExhaustive
import com.adyen.checkout.core.action.data.Action as ActionResponse

/**
 * Represents the outcome of a checkout operation.
 */
@IntentionallyExhaustive(
    description = ApiExemption.INPUT_ONLY,
    reason = ExemptionReason.API_DESIGN,
)
public sealed interface SubmitResult {

    /** Indicates the payment process has completed and carries a final `resultCode`. */
    public data class Completion(val resultCode: String) : SubmitResult

    /** Indicates that an additional action is required from the shopper. */
    public data class Action(val action: ActionResponse) : SubmitResult

    /**
     * Indicates the SDK should re-prompt the shopper. Loops back into the next `onSubmit()`.
     *
     * @param errorMessage Optional shopper-facing message the SDK can surface before re-prompting.
     */
    public data class Retry(val errorMessage: String? = null) : SubmitResult

    /**
     * Indicates that a partial payment has been made.
     *
     * Not available in alpha01.
     */
    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    public data class PartialPayment(
        val order: OrderResponse,
        val paymentMethods: PaymentMethodsResponse,
    ) : SubmitResult
}
