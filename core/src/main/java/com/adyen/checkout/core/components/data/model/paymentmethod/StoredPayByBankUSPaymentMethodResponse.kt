package com.adyen.checkout.core.components.data.model.paymentmethod

import com.adyen.checkout.core.common.internal.model.JsonUtils.parseStringList
import com.adyen.checkout.core.common.internal.model.JsonUtils.serializeStringList
import com.adyen.checkout.core.common.internal.model.getStringOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
public data class StoredPayByBankUSPaymentMethodResponse(
    override val type: String,
    override val name: String,
    override val id: String,
    override val supportedShopperInteractions: List<String>,
    val label: String?,
) : StoredPaymentMethodResponse() {

    public companion object {
        private const val LABEL = "label"

        @JvmField
        public val SERIALIZER: Serializer<StoredPayByBankUSPaymentMethodResponse> =
            object : Serializer<StoredPayByBankUSPaymentMethodResponse>() {
                override fun serialize(modelObject: StoredPayByBankUSPaymentMethodResponse): JSONObject {
                    return JSONObject().apply {
                        put(TYPE, modelObject.type)
                        put(NAME, modelObject.name)
                        put(ID, modelObject.id)
                        put(
                            SUPPORTED_SHOPPER_INTERACTIONS,
                            serializeStringList(modelObject.supportedShopperInteractions),
                        )
                        putOpt(LABEL, modelObject.label)
                    }
                }

                override fun deserialize(jsonObject: JSONObject): StoredPayByBankUSPaymentMethodResponse {
                    return StoredPayByBankUSPaymentMethodResponse(
                        type = jsonObject.getString(TYPE),
                        name = jsonObject.getString(NAME),
                        id = jsonObject.getString(ID),
                        supportedShopperInteractions = parseStringList(
                            jsonObject.getJSONArray(SUPPORTED_SHOPPER_INTERACTIONS),
                        ),
                        label = jsonObject.getStringOrNull(LABEL),
                    )
                }
            }
    }
}
