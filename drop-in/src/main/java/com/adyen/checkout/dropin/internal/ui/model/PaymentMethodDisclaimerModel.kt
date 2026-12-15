/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 10/12/2026.
 */

package com.adyen.checkout.dropin.internal.ui.model

internal data class PaymentMethodDisclaimerModel(
    val text: String,
    val link: Link?,
) {
    data class Link(
        val url: String,
        val start: Int,
        val end: Int,
    )
}
