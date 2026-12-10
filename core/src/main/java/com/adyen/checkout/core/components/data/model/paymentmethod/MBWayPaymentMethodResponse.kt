/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 25/2/2025.
 */

package com.adyen.checkout.core.components.data.model.paymentmethod

import kotlinx.parcelize.Parcelize
import org.json.JSONObject

/**
 * Payment method model for MB Way.
 */
@Parcelize
public data class MBWayPaymentMethodResponse(
    override val id: String,
    override val type: String,
    override val name: String,
) : RegularPaymentMethodResponse() {

    public companion object {
        @JvmField
        public val SERIALIZER: Serializer<MBWayPaymentMethodResponse> =
            object : Serializer<MBWayPaymentMethodResponse>() {
                override fun serialize(modelObject: MBWayPaymentMethodResponse): JSONObject {
                    return JSONObject().apply {
                        put(TYPE, modelObject.type)
                        put(NAME, modelObject.name)
                    }
                }

                override fun deserialize(jsonObject: JSONObject): MBWayPaymentMethodResponse {
                    return MBWayPaymentMethodResponse(
                        id = newPaymentMethodResponseId(),
                        type = jsonObject.getString(TYPE),
                        name = jsonObject.getString(NAME),
                    )
                }
            }
    }
}
