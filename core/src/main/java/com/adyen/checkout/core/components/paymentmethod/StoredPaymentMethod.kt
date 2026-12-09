/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod

/**
 * A payment method the shopper has stored before, such as a saved card.
 */
public abstract class StoredPaymentMethod internal constructor() : PaymentMethod()
