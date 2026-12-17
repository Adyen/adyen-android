/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 12/5/2025.
 */

package com.adyen.checkout.core.sessions.internal.data.model

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.common.internal.model.ModelUtils
import com.adyen.checkout.core.common.internal.model.getStringOrNull
import com.adyen.checkout.core.components.data.OrderRequest
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@Parcelize
public data class SessionSetupRequest(
    val sessionData: String,
    val order: OrderRequest?,
) : ModelObject() {

    public companion object {
        private const val SESSION_DATA = "sessionData"
        private const val ORDER = "order"

        @JvmField
        public val SERIALIZER: Serializer<SessionSetupRequest> = object : Serializer<SessionSetupRequest>() {
            override fun serialize(modelObject: SessionSetupRequest): JSONObject {
                return JSONObject().apply {
                    putOpt(SESSION_DATA, modelObject.sessionData)
                    putOpt(ORDER, ModelUtils.serializeOpt(modelObject.order, OrderRequest.SERIALIZER))
                }
            }

            override fun deserialize(jsonObject: JSONObject): SessionSetupRequest {
                return SessionSetupRequest(
                    sessionData = jsonObject.getStringOrNull(SESSION_DATA).orEmpty(),
                    order = ModelUtils.deserializeOpt(jsonObject.optJSONObject(ORDER), OrderRequest.SERIALIZER),
                )
            }
        }
    }
}
