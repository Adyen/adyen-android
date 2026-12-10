/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by robertsc on 17/4/2026.
 */

package com.adyen.checkout.core.components

import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyExhaustive

@IntentionallyExhaustive(
    description = "This is considered input only.",
    reason = ExemptionReason.API_DESIGN,
)
public sealed interface AdditionalDetailsResult {

    /** Indicates the additional-details exchange has completed and carries a final `resultCode`. */
    public data class Completion(val resultCode: String) : AdditionalDetailsResult
}
