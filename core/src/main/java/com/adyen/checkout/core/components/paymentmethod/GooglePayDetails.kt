/*
 * Copyright (c) 2019 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by caiof on 4/7/2019.
 */
package com.adyen.checkout.core.components.paymentmethod

import com.adyen.checkout.core.common.internal.model.getStringOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
public data class GooglePayDetails(
    override val type: String,
    override val sdkData: String?,
    val googlePayToken: String?,
    val googlePayCardNetwork: String?,
    val threeDS2SdkVersion: String?,
) : PaymentMethodDetails() {

    public companion object {
        private const val GOOGLE_PAY_TOKEN = "googlePayToken"
        private const val GOOGLE_PAY_CARD_NETWORK = "googlePayCardNetwork"
        private const val THREEDS2_SDK_VERSION = "threeDS2SdkVersion"

        @JvmField
        public val SERIALIZER: Serializer<GooglePayDetails> = object : Serializer<GooglePayDetails>() {
            override fun serialize(modelObject: GooglePayDetails): JSONObject {
                return JSONObject().apply {
                    putOpt(TYPE, modelObject.type)
                    putOpt(SDK_DATA, modelObject.sdkData)
                    putOpt(GOOGLE_PAY_TOKEN, modelObject.googlePayToken)
                    putOpt(GOOGLE_PAY_CARD_NETWORK, modelObject.googlePayCardNetwork)
                    putOpt(THREEDS2_SDK_VERSION, modelObject.threeDS2SdkVersion)
                }
            }

            override fun deserialize(jsonObject: JSONObject): GooglePayDetails {
                return GooglePayDetails(
                    type = jsonObject.getString(TYPE),
                    sdkData = jsonObject.getStringOrNull(SDK_DATA),
                    googlePayToken = jsonObject.getStringOrNull(GOOGLE_PAY_TOKEN),
                    googlePayCardNetwork = jsonObject.getStringOrNull(GOOGLE_PAY_CARD_NETWORK),
                    threeDS2SdkVersion = jsonObject.getStringOrNull(THREEDS2_SDK_VERSION),
                )
            }
        }
    }
}
