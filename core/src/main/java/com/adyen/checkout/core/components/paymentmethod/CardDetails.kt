/*
 * Copyright (c) 2019 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by caiof on 29/5/2019.
 */

package com.adyen.checkout.core.components.paymentmethod

import com.adyen.checkout.core.common.internal.model.getStringOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
public data class CardDetails(
    override val type: String,
    override val sdkData: String?,
    val encryptedCardNumber: String?,
    val encryptedExpiryMonth: String?,
    val encryptedExpiryYear: String?,
    val encryptedSecurityCode: String?,
    val encryptedPassword: String?,
    val holderName: String?,
    val taxNumber: String?,
    val brand: String?,
    val fundingSource: String?,
) : PaymentMethodDetails() {

    public companion object {
        public const val PAYMENT_METHOD_TYPE: String = PaymentMethodTypes.SCHEME
        private const val ENCRYPTED_CARD_NUMBER = "encryptedCardNumber"
        private const val ENCRYPTED_EXPIRY_MONTH = "encryptedExpiryMonth"
        private const val ENCRYPTED_EXPIRY_YEAR = "encryptedExpiryYear"
        private const val ENCRYPTED_SECURITY_CODE = "encryptedSecurityCode"
        private const val HOLDER_NAME = "holderName"
        private const val ENCRYPTED_PASSWORD = "encryptedPassword"
        private const val TAX_NUMBER = "taxNumber"
        private const val BRAND = "brand"
        private const val FUNDING_SOURCE = "fundingSource"

        @JvmField
        public val SERIALIZER: Serializer<CardDetails> = object : Serializer<CardDetails>() {
            override fun serialize(modelObject: CardDetails): JSONObject {
                return JSONObject().apply {
                    putOpt(TYPE, modelObject.type)
                    putOpt(SDK_DATA, modelObject.sdkData)
                    putOpt(ENCRYPTED_CARD_NUMBER, modelObject.encryptedCardNumber)
                    putOpt(ENCRYPTED_EXPIRY_MONTH, modelObject.encryptedExpiryMonth)
                    putOpt(ENCRYPTED_EXPIRY_YEAR, modelObject.encryptedExpiryYear)
                    putOpt(ENCRYPTED_SECURITY_CODE, modelObject.encryptedSecurityCode)
                    putOpt(HOLDER_NAME, modelObject.holderName)
                    putOpt(ENCRYPTED_PASSWORD, modelObject.encryptedPassword)
                    putOpt(TAX_NUMBER, modelObject.taxNumber)
                    putOpt(BRAND, modelObject.brand)
                    putOpt(FUNDING_SOURCE, modelObject.fundingSource)
                }
            }

            override fun deserialize(jsonObject: JSONObject): CardDetails {
                return CardDetails(
                    type = jsonObject.getString(TYPE),
                    sdkData = jsonObject.getStringOrNull(SDK_DATA),
                    encryptedCardNumber = jsonObject.getStringOrNull(ENCRYPTED_CARD_NUMBER),
                    encryptedExpiryMonth = jsonObject.getStringOrNull(ENCRYPTED_EXPIRY_MONTH),
                    encryptedExpiryYear = jsonObject.getStringOrNull(ENCRYPTED_EXPIRY_YEAR),
                    encryptedSecurityCode = jsonObject.getStringOrNull(ENCRYPTED_SECURITY_CODE),
                    encryptedPassword = jsonObject.getStringOrNull(ENCRYPTED_PASSWORD),
                    holderName = jsonObject.getStringOrNull(HOLDER_NAME),
                    taxNumber = jsonObject.getStringOrNull(TAX_NUMBER),
                    brand = jsonObject.getStringOrNull(BRAND),
                    fundingSource = jsonObject.getStringOrNull(FUNDING_SOURCE),
                )
            }
        }
    }
}
