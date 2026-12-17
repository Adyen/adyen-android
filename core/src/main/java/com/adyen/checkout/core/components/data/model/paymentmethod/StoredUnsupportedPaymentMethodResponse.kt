/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 27/1/2025.
 */

package com.adyen.checkout.core.components.data.model.paymentmethod

import com.adyen.checkout.core.common.internal.model.JsonUtils.parseStringList
import com.adyen.checkout.core.common.internal.model.JsonUtils.serializeStringList
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

/**
 * Stored payment method model for unsupported stored payment methods.
 *
 * This is used when a stored payment method type is explicitly not supported by the SDK.
 * It contains only the base fields.
 */
@Parcelize
public data class StoredUnsupportedPaymentMethodResponse(
    override val type: String,
    override val name: String,
    override val id: String,
    override val supportedShopperInteractions: List<String>,
) : StoredPaymentMethodResponse() {

    public companion object {
        @JvmField
        public val SERIALIZER: Serializer<StoredUnsupportedPaymentMethodResponse> =
            object : Serializer<StoredUnsupportedPaymentMethodResponse>() {
                override fun serialize(modelObject: StoredUnsupportedPaymentMethodResponse): JSONObject {
                    return JSONObject().apply {
                        put(TYPE, modelObject.type)
                        put(NAME, modelObject.name)
                        put(ID, modelObject.id)
                        put(
                            SUPPORTED_SHOPPER_INTERACTIONS,
                            serializeStringList(modelObject.supportedShopperInteractions),
                        )
                    }
                }

                override fun deserialize(jsonObject: JSONObject): StoredUnsupportedPaymentMethodResponse {
                    return StoredUnsupportedPaymentMethodResponse(
                        type = jsonObject.getString(TYPE),
                        name = jsonObject.getString(NAME),
                        id = jsonObject.getString(ID),
                        supportedShopperInteractions = parseStringList(
                            jsonObject.getJSONArray(SUPPORTED_SHOPPER_INTERACTIONS),
                        ),
                    )
                }
            }
    }
}
