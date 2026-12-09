/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 3/12/2026.
 */

package com.adyen.checkout.core.common

/**
 * The funding source of a card, as it appears in the `/paymentMethods` response.
 *
 * Use one of the predefined funding sources to compare against. Other values from the response are kept as they are.
 *
 * @param value The funding source, for example `credit` or `debit`.
 */
@JvmInline
value class CardFundingSource(val value: String) {

    companion object {
        val CREDIT = CardFundingSource("credit")
        val DEBIT = CardFundingSource("debit")
    }
}
