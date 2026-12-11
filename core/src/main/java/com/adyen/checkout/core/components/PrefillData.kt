/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 11/12/2026.
 */

package com.adyen.checkout.core.components

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Data about the shopper that is used to prefill the input fields of the payment methods.
 *
 * The values are only used for prefilling. A value is prefilled when a payment method shows an input field for it and
 * the value is a valid input for that field. The shopper can still edit the prefilled values, and a value is only
 * part of the payment when the shopper submits its input field.
 *
 * @property shopperName The name of the shopper.
 * @property shopperEmail The email address of the shopper.
 * @property phoneNumber The phone number of the shopper.
 * @property billingAddress The billing address of the shopper.
 * @property socialSecurityNumber The social security number of the shopper, for example the CPF or CNPJ in Brazil.
 */
@Parcelize
public data class PrefillData @JvmOverloads constructor(
    public val shopperName: ShopperName? = null,
    public val shopperEmail: String? = null,
    public val phoneNumber: PhoneNumber? = null,
    public val billingAddress: Address? = null,
    public val socialSecurityNumber: String? = null,
) : Parcelable {

    override fun toString(): String = "PrefillData(...)"

    /**
     * The name of the shopper.
     *
     * @property firstName The first name of the shopper.
     * @property lastName The last name of the shopper.
     */
    @Parcelize
    public data class ShopperName(
        public val firstName: String,
        public val lastName: String,
    ) : Parcelable {

        override fun toString(): String = "ShopperName(...)"
    }

    /**
     * A phone number split into the country calling code and the number.
     *
     * @property callingCode The country calling code in E.123 international notation, for example `+351`.
     * @property number The phone number without the calling code.
     */
    @Parcelize
    public data class PhoneNumber(
        public val callingCode: String,
        public val number: String,
    ) : Parcelable {

        override fun toString(): String = "PhoneNumber(...)"
    }

    /**
     * An address of the shopper. Every value is optional, so that a part of an address can be prefilled.
     *
     * @property street The name of the street.
     * @property houseNumberOrName The number or name of the house.
     * @property postalCode The postal code.
     * @property city The name of the city.
     * @property stateOrProvince The ISO 3166-2 code of the state or province, for example `NH`.
     * @property country The ISO 3166-1 alpha-2 code of the country, for example `NL`.
     */
    @Parcelize
    public data class Address @JvmOverloads constructor(
        public val street: String? = null,
        public val houseNumberOrName: String? = null,
        public val postalCode: String? = null,
        public val city: String? = null,
        public val stateOrProvince: String? = null,
        public val country: String? = null,
    ) : Parcelable {

        override fun toString(): String = "Address(...)"
    }
}
