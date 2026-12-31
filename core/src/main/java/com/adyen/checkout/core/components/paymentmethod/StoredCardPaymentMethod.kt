/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 2/12/2026.
 */

package com.adyen.checkout.core.components.paymentmethod

import com.adyen.checkout.core.common.CardBrand

/**
 * A card the shopper has stored before, including a stored Bancontact card.
 *
 * @property brand The brand of the stored card, such as [CardBrand.VISA] or [CardBrand.BCMC].
 * @property lastFour The last four digits of the card number.
 * @property expiryMonth The expiry month of the card, such as `03`.
 * @property expiryYear The expiry year of the card, such as `2030`.
 */
@ConsistentCopyVisibility
public data class StoredCardPaymentMethod internal constructor(
    override val id: String,
    override val type: PaymentMethodType,
    override val name: String,
    val brand: CardBrand,
    val lastFour: String,
    val expiryMonth: String,
    val expiryYear: String,
) : StoredPaymentMethod()
