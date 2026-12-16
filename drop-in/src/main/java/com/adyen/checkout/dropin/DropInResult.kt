/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/11/2025.
 */

package com.adyen.checkout.dropin

import android.os.Parcelable
import com.adyen.checkout.core.common.CheckoutResultCode
import kotlinx.parcelize.Parcelize

/**
 * The result of Drop-in, delivered to the [DropInResultCallback] when Drop-in closes.
 *
 * More results might be added later, so always handle a result of a type you don't check for.
 */
abstract class DropInResult internal constructor() : Parcelable {

    // TODO - Reconsider result type

    /**
     * The payment finished. This does not mean it succeeded: check [resultCode] to find out whether the payment was,
     * for example, authorised or refused.
     *
     * @param resultCode The result code of the payment.
     */
    @Parcelize
    @ConsistentCopyVisibility
    data class Completed internal constructor(val resultCode: CheckoutResultCode) : DropInResult()

    // TODO - Replace type after error propagation

    /**
     * An error stopped the payment.
     *
     * @param error A description of the error. Intended for logging, not for showing to the shopper.
     */
    @Parcelize
    @ConsistentCopyVisibility
    data class Failed internal constructor(val error: String) : DropInResult()

    /**
     * The shopper closed Drop-in before the payment finished.
     */
    @Parcelize
    class Cancelled : DropInResult()
}
