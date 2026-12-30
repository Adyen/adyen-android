/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 12/5/2025.
 */

package com.adyen.checkout.core.components.data

import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.common.internal.model.getStringOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

/**
 * A postal address of the shopper, for example the billing or the delivery address.
 *
 * @property city The name of the city.
 * @property country The ISO 3166-1 alpha-2 code of the country, for example `NL`.
 * @property houseNumberOrName The number or name of the house.
 * @property postalCode The postal code.
 * @property stateOrProvince The ISO 3166-2 code of the state or province, for example `NH`.
 * @property street The name of the street.
 */
@Parcelize
public data class Address(
    val city: String?,
    val country: String?,
    val houseNumberOrName: String?,
    val postalCode: String?,
    val stateOrProvince: String?,
    val street: String?,
) : ModelObject() {

    override fun toString(): String = "Address(...)"

    public companion object {
        private const val CITY = "city"
        private const val COUNTRY = "country"
        private const val HOUSE_NUMBER_OR_NAME = "houseNumberOrName"
        private const val POSTAL_CODE = "postalCode"
        private const val STATE_OR_PROVINCE = "stateOrProvince"
        private const val STREET = "street"
        public const val ADDRESS_NULL_PLACEHOLDER: String = "null"
        public const val ADDRESS_COUNTRY_NULL_PLACEHOLDER: String = "ZZ"

        @JvmField
        public val SERIALIZER: Serializer<Address> = object : Serializer<Address>() {
            override fun serialize(modelObject: Address): JSONObject {
                return JSONObject().apply {
                    putOpt(CITY, modelObject.city)
                    putOpt(COUNTRY, modelObject.country)
                    putOpt(HOUSE_NUMBER_OR_NAME, modelObject.houseNumberOrName)
                    putOpt(POSTAL_CODE, modelObject.postalCode)
                    putOpt(STATE_OR_PROVINCE, modelObject.stateOrProvince)
                    putOpt(STREET, modelObject.street)
                }
            }

            override fun deserialize(jsonObject: JSONObject): Address {
                return Address(
                    city = jsonObject.getStringOrNull(CITY),
                    country = jsonObject.getStringOrNull(COUNTRY),
                    houseNumberOrName = jsonObject.getStringOrNull(HOUSE_NUMBER_OR_NAME),
                    postalCode = jsonObject.getStringOrNull(POSTAL_CODE),
                    stateOrProvince = jsonObject.getStringOrNull(STATE_OR_PROVINCE),
                    street = jsonObject.getStringOrNull(STREET),
                )
            }
        }
    }
}
