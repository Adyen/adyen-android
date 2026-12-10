/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 16/5/2025.
 */

package com.adyen.checkout.core.components.paymentmethod

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.components.data.PaymentComponentData

/**
 * The current state of a PaymentComponent.
 */
// TODO - Remove PaymentComponentState because we don't want to expose it any longer
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public interface PaymentComponentState<PaymentMethodDetailsT : PaymentMethodDetails> {

    /**
     * @return The data that was collected by the component.
     */
    public val data: PaymentComponentData<PaymentMethodDetailsT>

    /**
     * @return If the component UI data is valid.
     */
    public val isValid: Boolean
}
