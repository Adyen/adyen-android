/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 2/12/2026.
 */

package com.adyen.checkout.core.components.paymentmethod

import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.CardFundingSource

/**
 * A card payment method, including card-like payment methods such as Bancontact.
 *
 * Check [type] to tell a card scheme ([PaymentMethodType.SCHEME]) from Bancontact ([PaymentMethodType.BCMC]).
 *
 * @property brands The supported card brands, in the order of the `/paymentMethods` response.
 * @property fundingSource The funding source of the card, such as [CardFundingSource.CREDIT] or
 * [CardFundingSource.DEBIT], when the response splits cards by funding source. `null` otherwise.
 */
@ConsistentCopyVisibility
public data class CardPaymentMethod internal constructor(
    override val id: String,
    override val type: PaymentMethodType,
    override val name: String,
    val brands: List<CardBrand>,
    val fundingSource: CardFundingSource?,
) : RegularPaymentMethod()
