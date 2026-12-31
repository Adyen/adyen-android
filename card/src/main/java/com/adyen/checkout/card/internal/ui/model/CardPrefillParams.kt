/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 11/12/2026.
 */

package com.adyen.checkout.card.internal.ui.model

internal data class CardPrefillParams(
    val holderName: String?,
    val socialSecurityNumber: String?,
    val postalCode: String?,
) {

    override fun toString(): String = "CardPrefillParams(...)"
}
