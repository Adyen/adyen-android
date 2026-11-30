/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod.internal

import com.adyen.checkout.core.components.paymentmethod.RegularPaymentMethod
import kotlinx.parcelize.Parcelize

@Parcelize
internal data class DefaultRegularPaymentMethod(
    override val id: String,
    override val type: String,
    override val name: String,
) : RegularPaymentMethod()
