/*
 * Copyright (c) 2021 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 29/4/2021.
 */

package com.adyen.checkout.authentication.internal.data.model

import com.adyen.checkout.core.action.data.Action
import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.common.internal.model.ModelUtils
import com.adyen.checkout.core.common.internal.model.getStringOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
internal data class SubmitFingerprintResponse(
    val action: Action?,
    val type: String?,
    val details: String?
) : ModelObject() {

    companion object {
        private const val ACTION = "action"
        private const val TYPE = "type"
        private const val DETAILS = "details"

        @JvmField
        val SERIALIZER: Serializer<SubmitFingerprintResponse> = object : Serializer<SubmitFingerprintResponse>() {
            override fun serialize(modelObject: SubmitFingerprintResponse): JSONObject {
                return JSONObject().apply {
                    putOpt(ACTION, modelObject.action)
                    putOpt(TYPE, modelObject.type)
                    putOpt(DETAILS, modelObject.details)
                }
            }

            override fun deserialize(jsonObject: JSONObject): SubmitFingerprintResponse {
                return SubmitFingerprintResponse(
                    action = ModelUtils.deserializeOpt(jsonObject.optJSONObject(ACTION), Action.SERIALIZER),
                    type = jsonObject.getStringOrNull(TYPE),
                    details = jsonObject.getStringOrNull(DETAILS)
                )
            }
        }
    }
}
