/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by neelam on 8/12/2026.
 */

package com.adyen.checkout.core.common

import com.adyen.checkout.core.common.internal.ApiExemption
import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyExhaustive

/**
 * Used to show or hide input fields.
 */
@IntentionallyExhaustive(
    description = ApiExemption.INPUT_ONLY,
    reason = ExemptionReason.API_DESIGN,
)
public enum class CheckoutFieldVisibility {
    SHOW,
    HIDE,
}
