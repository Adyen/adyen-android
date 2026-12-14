/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 14/12/2026.
 */

package com.adyen.checkout.core.components.internal

import androidx.annotation.RestrictTo

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public data class PrefillParams(
    val shopperName: ShopperName?,
    val shopperEmail: String?,
    val phoneNumber: PhoneNumber?,
    val billingAddress: Address?,
    val socialSecurityNumber: String?,
) {

    override fun toString(): String = "PrefillParams(...)"

    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    public data class ShopperName(
        val firstName: String,
        val lastName: String,
    ) {

        override fun toString(): String = "ShopperName(...)"
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    public data class PhoneNumber(
        val callingCode: String,
        val number: String,
    ) {

        override fun toString(): String = "PhoneNumber(...)"
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    public data class Address(
        val street: String?,
        val houseNumberOrName: String?,
        val postalCode: String?,
        val city: String?,
        val stateOrProvince: String?,
        val country: String?,
    ) {

        override fun toString(): String = "Address(...)"
    }
}
