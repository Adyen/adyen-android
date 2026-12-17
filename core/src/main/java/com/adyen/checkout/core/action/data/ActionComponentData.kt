/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 25/7/2025.
 */
package com.adyen.checkout.core.action.data

import com.adyen.checkout.core.common.internal.model.JSONObjectParceler
import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.common.internal.model.getStringOrNull
import kotlinx.parcelize.Parcelize
import kotlinx.parcelize.WriteWith
import org.json.JSONObject

/**
 * Class containing the whole request data expected by the /payments/details endpoint. Use
 * [ActionComponentData.SERIALIZER] to serialize it to a [JSONObject].
 */
@Parcelize
public data class ActionComponentData(
    val paymentData: String? = null,
    val details: @WriteWith<JSONObjectParceler> JSONObject? = null,
) : ModelObject() {

    public companion object {
        private const val PAYMENT_DATA = "paymentData"
        private const val DETAILS = "details"

        @JvmField
        public val SERIALIZER: Serializer<ActionComponentData> = object : Serializer<ActionComponentData>() {
            override fun serialize(modelObject: ActionComponentData): JSONObject {
                return JSONObject().apply {
                    putOpt(PAYMENT_DATA, modelObject.paymentData)
                    putOpt(DETAILS, modelObject.details)
                }
            }

            override fun deserialize(jsonObject: JSONObject): ActionComponentData {
                return ActionComponentData(
                    paymentData = jsonObject.getStringOrNull(PAYMENT_DATA),
                    details = jsonObject.optJSONObject(DETAILS),
                )
            }
        }
    }
}
