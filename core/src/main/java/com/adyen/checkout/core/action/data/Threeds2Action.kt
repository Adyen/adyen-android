/*
 * Copyright (c) 2020 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 9/12/2020.
 */
package com.adyen.checkout.core.action.data

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.common.internal.model.getStringOrNull
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
public data class Threeds2Action(
    override val type: ActionType,
    override val paymentData: String?,
    override val paymentMethodType: PaymentMethodType?,
    val token: String?,
    val subtype: String?,
    val authorisationToken: String?,
) : Action() {

    public companion object {
        public val ACTION_TYPE: ActionType = ActionType.THREEDS2

        private const val TOKEN = "token"
        private const val SUBTYPE = "subtype"
        private const val AUTHORISATION_TOKEN = "authorisationToken"

        @JvmField
        public val SERIALIZER: Serializer<Threeds2Action> = object : Serializer<Threeds2Action>() {
            override fun serialize(modelObject: Threeds2Action): JSONObject {
                return JSONObject().apply {
                    putOpt(TYPE, modelObject.type.value)
                    putOpt(PAYMENT_DATA, modelObject.paymentData)
                    putOpt(PAYMENT_METHOD_TYPE, modelObject.paymentMethodType?.value)
                    putOpt(TOKEN, modelObject.token)
                    putOpt(SUBTYPE, modelObject.subtype)
                    putOpt(AUTHORISATION_TOKEN, modelObject.authorisationToken)
                }
            }

            override fun deserialize(jsonObject: JSONObject): Threeds2Action {
                return Threeds2Action(
                    type = ActionType(jsonObject.getString(TYPE)),
                    token = jsonObject.getStringOrNull(TOKEN),
                    subtype = jsonObject.getStringOrNull(SUBTYPE),
                    authorisationToken = jsonObject.getStringOrNull(AUTHORISATION_TOKEN),
                    paymentData = jsonObject.getStringOrNull(PAYMENT_DATA),
                    paymentMethodType = jsonObject.getStringOrNull(PAYMENT_METHOD_TYPE)?.let(::PaymentMethodType),
                )
            }
        }
    }

    @ConsistentCopyVisibility
    public data class SubType private constructor(val value: String) {

        public companion object {
            public val FINGERPRINT: SubType = SubType("fingerprint")
            public val CHALLENGE: SubType = SubType("challenge")

            @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
            public fun parse(value: String): SubType {
                return when (value) {
                    FINGERPRINT.value -> FINGERPRINT
                    CHALLENGE.value -> CHALLENGE
                    else -> throw IllegalArgumentException("No Subtype matches the value of: $value")
                }
            }
        }
    }
}
