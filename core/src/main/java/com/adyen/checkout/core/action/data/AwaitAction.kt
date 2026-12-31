/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 14/7/2025.
 */
package com.adyen.checkout.core.action.data

import com.adyen.checkout.core.common.internal.model.getStringOrNull
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
public data class AwaitAction(
    override val type: ActionType,
    override val paymentData: String?,
    override val paymentMethodType: PaymentMethodType?,
    val url: String?,
) : Action() {

    public companion object {
        public val ACTION_TYPE: ActionType = ActionType.AWAIT
        private const val URL = "url"

        @JvmField
        public val SERIALIZER: Serializer<AwaitAction> = object : Serializer<AwaitAction>() {
            override fun serialize(modelObject: AwaitAction): JSONObject {
                return JSONObject().apply {
                    putOpt(TYPE, modelObject.type.value)
                    putOpt(PAYMENT_DATA, modelObject.paymentData)
                    putOpt(PAYMENT_METHOD_TYPE, modelObject.paymentMethodType?.value)
                    putOpt(URL, modelObject.url)
                }
            }

            override fun deserialize(jsonObject: JSONObject): AwaitAction {
                return AwaitAction(
                    type = ActionType(jsonObject.getString(TYPE)),
                    paymentData = jsonObject.getStringOrNull(PAYMENT_DATA),
                    paymentMethodType = jsonObject.getStringOrNull(PAYMENT_METHOD_TYPE)?.let(::PaymentMethodType),
                    url = jsonObject.getStringOrNull(URL),
                )
            }
        }
    }
}
