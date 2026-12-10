/*
 * Copyright (c) 2020 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by caiof on 6/11/2020.
 */
package com.adyen.checkout.core.components.data.model

import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.common.internal.model.getBooleanOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
public data class Issuer(
    val id: String,
    val name: String,
    val isDisabled: Boolean = false,
) : ModelObject() {

    public companion object {
        private const val ID = "id"
        private const val NAME = "name"
        private const val DISABLED = "disabled"

        @JvmField
        public val SERIALIZER: Serializer<Issuer> = object : Serializer<Issuer>() {
            override fun serialize(modelObject: Issuer): JSONObject {
                return JSONObject().apply {
                    put(ID, modelObject.id)
                    put(NAME, modelObject.name)
                    putOpt(DISABLED, modelObject.isDisabled)
                }
            }

            override fun deserialize(jsonObject: JSONObject): Issuer {
                return Issuer(
                    id = jsonObject.getString(ID),
                    name = jsonObject.getString(NAME),
                    isDisabled = jsonObject.getBooleanOrNull(DISABLED) ?: false,
                )
            }
        }
    }
}
