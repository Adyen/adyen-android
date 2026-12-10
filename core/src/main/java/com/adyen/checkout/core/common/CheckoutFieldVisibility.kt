/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by neelam on 8/12/2026.
 */

package com.adyen.checkout.core.common

import kotlinx.library.watchdog.IntentionallyExhaustive

/**
 * Used to show or hide input fields.
 */
@IntentionallyExhaustive(description = "This is considered as input only")
public enum class CheckoutFieldVisibility {
    SHOW,
    HIDE,
}
