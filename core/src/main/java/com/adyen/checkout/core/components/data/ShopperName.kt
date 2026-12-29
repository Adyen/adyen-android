/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 12/5/2025.
 */

package com.adyen.checkout.core.components.data

import com.adyen.checkout.core.common.internal.model.ModelObject
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

/**
 * The name of the shopper.
 *
 * @property firstName The first name of the shopper.
 * @property lastName The last name of the shopper.
 */
@Parcelize
public data class ShopperName(
    val firstName: String,
    val lastName: String,
) : ModelObject() {

    override fun toString(): String = "ShopperName(...)"

    public companion object {
        private const val FIRST_NAME = "firstName"
        private const val LAST_NAME = "lastName"

        @JvmField
        public val SERIALIZER: Serializer<ShopperName> = object : Serializer<ShopperName>() {
            override fun serialize(modelObject: ShopperName): JSONObject {
                return JSONObject().apply {
                    put(FIRST_NAME, modelObject.firstName)
                    put(LAST_NAME, modelObject.lastName)
                }
            }

            override fun deserialize(jsonObject: JSONObject): ShopperName {
                return ShopperName(
                    firstName = jsonObject.getString(FIRST_NAME),
                    lastName = jsonObject.getString(LAST_NAME),
                )
            }
        }
    }
}
