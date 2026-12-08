/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 14/7/2025.
 */
package com.adyen.checkout.core.action.data

/**
 * Helper class with a list of all the currently supported Actions on Components and Drop-In.
 */
public object ActionTypes {
    public const val AWAIT: String = "await"
    public const val REDIRECT: String = "redirect"
    public const val NATIVE_REDIRECT: String = "nativeRedirect"
    public const val THREEDS2: String = "threeDS2"
}
