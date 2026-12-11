/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 12/11/2026.
 */

package com.adyen.checkout.core.components

/**
 * The severity levels of the SDK logs, ordered from most to least verbose. Used with [Checkout.setLogLevel].
 *
 * [OFF] disables logging entirely.
 */
public enum class CheckoutLogLevel {
    VERBOSE,
    DEBUG,
    INFO,
    WARN,
    ERROR,
    ASSERT,
    OFF,
}
