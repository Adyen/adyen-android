/*
 * Copyright (c) 2019 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by caiof on 4/6/2019.
 */
package com.adyen.checkout.core.action.data

import com.adyen.checkout.core.common.internal.model.getStringOrNull
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
public data class RedirectAction(
    override val type: ActionType,
    override val paymentData: String?,
    override val paymentMethodType: PaymentMethodType?,
    val method: String?,
    val url: String?,
    val nativeRedirectData: String?,
) : Action() {

    public companion object {
        public val ACTION_TYPE: ActionType = ActionType.REDIRECT
        private const val METHOD = "method"
        private const val URL = "url"
        private const val NATIVE_REDIRECT_DATA = "nativeRedirectData"

        @JvmField
        public val SERIALIZER: Serializer<RedirectAction> = object : Serializer<RedirectAction>() {
            override fun serialize(modelObject: RedirectAction): JSONObject {
                return JSONObject().apply {
                    putOpt(TYPE, modelObject.type.value)
                    putOpt(PAYMENT_DATA, modelObject.paymentData)
                    putOpt(PAYMENT_METHOD_TYPE, modelObject.paymentMethodType?.value)
                    putOpt(METHOD, modelObject.method)
                    putOpt(URL, modelObject.url)
                    putOpt(NATIVE_REDIRECT_DATA, modelObject.nativeRedirectData)
                }
            }

            override fun deserialize(jsonObject: JSONObject): RedirectAction {
                return RedirectAction(
                    type = ActionType(jsonObject.getString(TYPE)),
                    paymentData = jsonObject.getStringOrNull(PAYMENT_DATA),
                    paymentMethodType = jsonObject.getStringOrNull(PAYMENT_METHOD_TYPE)?.let(::PaymentMethodType),
                    method = jsonObject.getStringOrNull(METHOD),
                    url = jsonObject.getStringOrNull(URL),
                    nativeRedirectData = jsonObject.getStringOrNull(NATIVE_REDIRECT_DATA),
                )
            }
        }
    }
}
