/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 12/11/2026.
 */

package com.adyen.checkout.core.components

import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyExhaustive

/**
 * The severity levels of the SDK logs, ordered from most to least verbose. Used with [Checkout.setLogLevel].
 *
 * [OFF] disables logging entirely.
 */
@IntentionallyExhaustive(
    description = "This is considered input only.",
    reason = ExemptionReason.API_DESIGN,
)
public enum class CheckoutLogLevel {
    VERBOSE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    ASSERT,
    OFF,
}
