/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/11/2025.
 */

package com.adyen.checkout.dropin

/**
 * Receives the result of Drop-in. Pass it to [DropIn.registerForResult] or [rememberLauncherForDropInResult].
 */
fun interface DropInResultCallback {

    /**
     * Called when Drop-in closes.
     *
     * @param result The [DropInResult] describing how Drop-in ended.
     */
    fun onDropInResult(result: DropInResult)
}
