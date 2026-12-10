/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 22/1/2026.
 */

package com.adyen.checkout.core.components.data.model.paymentmethod

import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.common.internal.model.ModelUtils.deserializeOptList
import com.adyen.checkout.core.common.internal.model.ModelUtils.serializeOptList
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

/**
 * Object that parses and holds the response data from the /paymentMethods endpoint.
 * Use [PaymentMethodsResponse.SERIALIZER] to deserialize this class from your JSON response.
 */
@Parcelize
public data class PaymentMethodsResponse(
    val storedPaymentMethods: List<StoredPaymentMethodResponse>? = null,
    val paymentMethods: List<RegularPaymentMethodResponse>? = null,
) : ModelObject() {

    public companion object {
        private const val STORED_PAYMENT_METHODS = "storedPaymentMethods"
        private const val PAYMENT_METHODS = "paymentMethods"

        @JvmField
        public val SERIALIZER: Serializer<PaymentMethodsResponse> = object : Serializer<PaymentMethodsResponse>() {
            override fun serialize(modelObject: PaymentMethodsResponse): JSONObject {
                return JSONObject().apply {
                    putOpt(
                        STORED_PAYMENT_METHODS,
                        serializeOptList(modelObject.storedPaymentMethods, StoredPaymentMethodResponse.SERIALIZER),
                    )
                    putOpt(
                        PAYMENT_METHODS,
                        serializeOptList(
                            modelObject.paymentMethods,
                            RegularPaymentMethodResponse.SERIALIZER,
                        ),
                    )
                }
            }

            override fun deserialize(jsonObject: JSONObject): PaymentMethodsResponse {
                return PaymentMethodsResponse(
                    storedPaymentMethods = deserializeOptList(
                        jsonObject.optJSONArray(STORED_PAYMENT_METHODS),
                        StoredPaymentMethodResponse.SERIALIZER,
                    ),
                    paymentMethods = deserializeOptList(
                        jsonObject.optJSONArray(PAYMENT_METHODS),
                        RegularPaymentMethodResponse.SERIALIZER,
                    ),
                )
            }
        }
    }
}
