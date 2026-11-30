/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod

import android.os.Parcelable

/**
 * A payment method that is available for the shopper to pay with.
 *
 * Either a [RegularPaymentMethod] or a [StoredPaymentMethod]. More specific types might be added in the future, so
 * always handle unknown subtypes when checking the type of a payment method.
 */
abstract class PaymentMethod internal constructor() : Parcelable {

    /**
     * Identifies this payment method among the other payment methods of the same checkout.
     *
     * For a [StoredPaymentMethod] this is the id of the stored payment method, as it appears in the
     * `/paymentMethods` response. For a [RegularPaymentMethod] it is assigned by the SDK: treat it as an opaque
     * value and do not rely on its format.
     */
    abstract val id: String

    /**
     * The type of the payment method, as it appears in the `/paymentMethods` response, e.g. `scheme`.
     */
    abstract val type: String

    /**
     * The name of the payment method, as it appears in the `/paymentMethods` response.
     */
    abstract val name: String
}
