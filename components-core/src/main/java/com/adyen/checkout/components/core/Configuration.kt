/*
 * Copyright (c) 2020 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by caiof on 6/11/2020.
 */
package com.adyen.checkout.components.core

import com.adyen.checkout.core.exception.ModelSerializationException
import com.adyen.checkout.core.internal.data.model.ModelObject
import com.adyen.checkout.core.internal.data.model.getStringOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONException
import org.json.JSONObject

@Parcelize
data class Configuration(
    var merchantId: String? = null,
    var gatewayMerchantId: String? = null,
    var intent: String? = null,
    var koreanAuthenticationRequired: String? = null,
    var clientId: String? = null,
    var scopeId: String? = null,
    var disclaimerMessage: String? = null,
    var disclaimerLinkText: String? = null,
    var disclaimerLink: String? = null,
) : ModelObject() {

    companion object {

        // Google Pay
        private const val MERCHANT_ID = "merchantId"
        private const val GATEWAY_MERCHANT_ID = "gatewayMerchantId"

        // PayPal
        private const val INTENT = "intent"

        // Card
        private const val KOREAN_AUTHENTICATION_REQUIRED = "koreanAuthenticationRequired"

        // Cash App Pay
        private const val CLIENT_ID = "clientId"
        private const val SCOPE_ID = "scopeId"

        // Disclaimer
        private const val DISCLAIMER_MESSAGE = "disclaimerMessage"
        private const val DISCLAIMER_LINK_TEXT = "disclaimerLinkText"
        private const val DISCLAIMER_LINK = "disclaimerLink"

        @JvmField
        val SERIALIZER: Serializer<Configuration> = object : Serializer<Configuration> {
            override fun serialize(modelObject: Configuration): JSONObject {
                return try {
                    JSONObject().apply {
                        putOpt(MERCHANT_ID, modelObject.merchantId)
                        putOpt(GATEWAY_MERCHANT_ID, modelObject.gatewayMerchantId)
                        putOpt(INTENT, modelObject.intent)
                        putOpt(KOREAN_AUTHENTICATION_REQUIRED, modelObject.koreanAuthenticationRequired)
                        putOpt(CLIENT_ID, modelObject.clientId)
                        putOpt(SCOPE_ID, modelObject.scopeId)
                        putOpt(DISCLAIMER_MESSAGE, modelObject.disclaimerMessage)
                        putOpt(DISCLAIMER_LINK_TEXT, modelObject.disclaimerLinkText)
                        putOpt(DISCLAIMER_LINK, modelObject.disclaimerLink)
                    }
                } catch (e: JSONException) {
                    throw ModelSerializationException(PaymentMethod::class.java, e)
                }
            }

            override fun deserialize(jsonObject: JSONObject): Configuration {
                return Configuration(
                    merchantId = jsonObject.getStringOrNull(MERCHANT_ID),
                    gatewayMerchantId = jsonObject.getStringOrNull(GATEWAY_MERCHANT_ID),
                    intent = jsonObject.getStringOrNull(INTENT),
                    koreanAuthenticationRequired = jsonObject.getStringOrNull(KOREAN_AUTHENTICATION_REQUIRED),
                    clientId = jsonObject.getStringOrNull(CLIENT_ID),
                    scopeId = jsonObject.getStringOrNull(SCOPE_ID),
                    disclaimerMessage = jsonObject.getStringOrNull(DISCLAIMER_MESSAGE),
                    disclaimerLinkText = jsonObject.getStringOrNull(DISCLAIMER_LINK_TEXT),
                    disclaimerLink = jsonObject.getStringOrNull(DISCLAIMER_LINK),
                )
            }
        }
    }
}
