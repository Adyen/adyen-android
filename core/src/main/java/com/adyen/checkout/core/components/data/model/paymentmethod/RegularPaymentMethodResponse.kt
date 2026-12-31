/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 21/1/2025.
 */

package com.adyen.checkout.core.components.data.model.paymentmethod

import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.components.paymentmethod.internal.PaymentMethodTypeSupport
import org.json.JSONObject

/**
 * Abstract class representing a payment method from the /paymentMethods API response.
 *
 * Specific payment method types extend this class with their own fields.
 * Explicitly unsupported payment methods are deserialized as [UnsupportedPaymentMethodResponse],
 * while other unknown types fall back to [GenericPaymentMethodResponse].
 */
public abstract class RegularPaymentMethodResponse internal constructor() : PaymentMethodResponse() {

    public companion object {

        @JvmField
        public val SERIALIZER: Serializer<RegularPaymentMethodResponse> =
            object : Serializer<RegularPaymentMethodResponse>() {
                override fun serialize(modelObject: RegularPaymentMethodResponse): JSONObject {
                    val serializer = getChildSerializer(modelObject.type)
                    return serializer.serialize(modelObject)
                }

                override fun deserialize(jsonObject: JSONObject): RegularPaymentMethodResponse {
                    val type = jsonObject.getString(TYPE)
                    val serializer = getChildSerializer(type)
                    return serializer.deserialize(jsonObject)
                }
            }

        @Suppress("CyclomaticComplexMethod")
        private fun getChildSerializer(paymentMethodType: String): Serializer<RegularPaymentMethodResponse> {
            val serializer = when (PaymentMethodType(paymentMethodType)) {
                PaymentMethodType.SCHEME -> CardPaymentMethodResponse.SERIALIZER
                PaymentMethodType.BCMC -> BCMCPaymentMethodResponse.SERIALIZER
                PaymentMethodType.DOTPAY,
                PaymentMethodType.EPS,
                PaymentMethodType.ENTERCASH,
                PaymentMethodType.OPEN_BANKING,
                PaymentMethodType.MOLPAY_MALAYSIA,
                PaymentMethodType.MOLPAY_THAILAND,
                PaymentMethodType.MOLPAY_VIETNAM,
                PaymentMethodType.ONLINE_BANKING_PL -> IssuerListPaymentMethodResponse.SERIALIZER

                PaymentMethodType.ONLINE_BANKING_CZ,
                PaymentMethodType.ONLINE_BANKING_SK -> OnlineBankingPaymentMethodResponse.SERIALIZER

                PaymentMethodType.SEPA -> SEPADirectDebitPaymentMethodResponse.SERIALIZER
                PaymentMethodType.BACS -> BACSDirectDebitPaymentMethodResponse.SERIALIZER
                PaymentMethodType.ACH -> ACHDirectDebitPaymentMethodResponse.SERIALIZER
                PaymentMethodType.GOOGLE_PAY,
                PaymentMethodType.GOOGLE_PAY_LEGACY -> GooglePayPaymentMethodResponse.SERIALIZER

                PaymentMethodType.WECHAT_PAY_SDK -> WeChatPayPaymentMethodResponse.SERIALIZER
                PaymentMethodType.MB_WAY -> MBWayPaymentMethodResponse.SERIALIZER
                PaymentMethodType.BLIK -> BLIKPaymentMethodResponse.SERIALIZER
                PaymentMethodType.GIFTCARD -> GiftCardPaymentMethodResponse.SERIALIZER
                PaymentMethodType.MEAL_VOUCHER_FR,
                PaymentMethodType.MEAL_VOUCHER_FR_SODEXO,
                PaymentMethodType.MEAL_VOUCHER_FR_NATIXIS,
                PaymentMethodType.MEAL_VOUCHER_FR_GROUPEUP -> MealVoucherPaymentMethodResponse.SERIALIZER

                PaymentMethodType.ECONTEXT_ATM,
                PaymentMethodType.ECONTEXT_ONLINE,
                PaymentMethodType.ECONTEXT_SEVEN_ELEVEN,
                PaymentMethodType.ECONTEXT_STORES -> EContextPaymentMethodResponse.SERIALIZER

                PaymentMethodType.BOLETOBANCARIO,
                PaymentMethodType.BOLETOBANCARIO_BANCODOBRASIL,
                PaymentMethodType.BOLETOBANCARIO_BRADESCO,
                PaymentMethodType.BOLETOBANCARIO_HSBC,
                PaymentMethodType.BOLETOBANCARIO_ITAU,
                PaymentMethodType.BOLETOBANCARIO_SANTANDER,
                PaymentMethodType.BOLETO_PRIMEIRO_PAY -> BoletoPaymentMethodResponse.SERIALIZER

                PaymentMethodType.CASH_APP_PAY -> CashAppPayPaymentMethodResponse.SERIALIZER
                PaymentMethodType.TWINT -> TwintPaymentMethodResponse.SERIALIZER
                PaymentMethodType.PAY_BY_BANK -> PayByBankPaymentMethodResponse.SERIALIZER
                PaymentMethodType.PAY_BY_BANK_US -> PayByBankUSPaymentMethodResponse.SERIALIZER
                PaymentMethodType.PAY_TO -> PayToPaymentMethodResponse.SERIALIZER
                PaymentMethodType.UPI,
                PaymentMethodType.UPI_INTENT,
                PaymentMethodType.UPI_COLLECT,
                PaymentMethodType.UPI_QR -> UPIPaymentMethodResponse.SERIALIZER

                in PaymentMethodTypeSupport.UNSUPPORTED_PAYMENT_METHODS -> UnsupportedPaymentMethodResponse.SERIALIZER
                else -> GenericPaymentMethodResponse.SERIALIZER
            }

            @Suppress("UNCHECKED_CAST")
            return serializer as Serializer<RegularPaymentMethodResponse>
        }
    }
}
