/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 21/1/2025.
 */

package com.adyen.checkout.core.components.data.model.paymentmethod

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.common.internal.model.ModelObject
import java.util.UUID

/**
 * Abstract parent class for [RegularPaymentMethodResponse] and [StoredPaymentMethodResponse].
 */
public abstract class PaymentMethodResponse
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
constructor() : ModelObject() {

    /**
     * Identifies this payment method among the other payment methods of the same response. For a stored payment method
     * this is the id from the response. For a regular payment method it is assigned by the SDK when the response is
     * deserialized.
     */
    public abstract val id: String
    public abstract val type: String
    public abstract val name: String

    public companion object {
        public const val ID: String = "id"
        public const val TYPE: String = "type"
        public const val NAME: String = "name"
    }
}

internal fun newPaymentMethodResponseId(): String = UUID.randomUUID().toString()
