/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 31/12/2026.
 */

package com.adyen.checkout.core.components.paymentmethod

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * The type of a payment method, as it appears in the `/paymentMethods` response, also known as `txVariant`.
 *
 * Use one of the predefined types to compare against. Other values from the response are kept as they are, so always
 * handle types that are not predefined.
 *
 * @param value The type of the payment method, for example `scheme` or `ideal`.
 */
@Parcelize
@JvmInline
public value class PaymentMethodType(public val value: String) : Parcelable {

    public companion object {
        // Type of the payment method as received by the paymentMethods/ API
        public val ACH: PaymentMethodType = PaymentMethodType("ach")
        public val BACS: PaymentMethodType = PaymentMethodType("directdebit_GB")
        public val BCMC: PaymentMethodType = PaymentMethodType("bcmc")
        public val BLIK: PaymentMethodType = PaymentMethodType("blik")
        public val BOLETOBANCARIO: PaymentMethodType = PaymentMethodType("boletobancario")
        public val BOLETOBANCARIO_BANCODOBRASIL: PaymentMethodType = PaymentMethodType("boletobancario_bancodobrasil")
        public val BOLETOBANCARIO_BRADESCO: PaymentMethodType = PaymentMethodType("boletobancario_bradesco")
        public val BOLETOBANCARIO_HSBC: PaymentMethodType = PaymentMethodType("boletobancario_hsbc")
        public val BOLETOBANCARIO_ITAU: PaymentMethodType = PaymentMethodType("boletobancario_itau")
        public val BOLETOBANCARIO_SANTANDER: PaymentMethodType = PaymentMethodType("boletobancario_santander")
        public val BOLETO_PRIMEIRO_PAY: PaymentMethodType = PaymentMethodType("primeiropay_boleto")
        public val CASH_APP_PAY: PaymentMethodType = PaymentMethodType("cashapp")
        public val DOTPAY: PaymentMethodType = PaymentMethodType("dotpay")
        public val ENTERCASH: PaymentMethodType = PaymentMethodType("entercash")
        public val EPS: PaymentMethodType = PaymentMethodType("eps")
        public val GIFTCARD: PaymentMethodType = PaymentMethodType("giftcard")
        public val GOOGLE_PAY: PaymentMethodType = PaymentMethodType("googlepay")
        public val GOOGLE_PAY_LEGACY: PaymentMethodType = PaymentMethodType("paywithgoogle")
        public val IDEAL: PaymentMethodType = PaymentMethodType("ideal")
        public val MB_WAY: PaymentMethodType = PaymentMethodType("mbway")
        public val MEAL_VOUCHER_FR_GROUPEUP: PaymentMethodType = PaymentMethodType("mealVoucher_FR_groupeup")
        public val MEAL_VOUCHER_FR_NATIXIS: PaymentMethodType = PaymentMethodType("mealVoucher_FR_natixis")
        public val MEAL_VOUCHER_FR_SODEXO: PaymentMethodType = PaymentMethodType("mealVoucher_FR_sodexo")
        public val MEAL_VOUCHER_FR: PaymentMethodType = PaymentMethodType("mealVoucher_FR")
        public val MOLPAY_MALAYSIA: PaymentMethodType = PaymentMethodType("molpay_ebanking_fpx_MY")
        public val MOLPAY_THAILAND: PaymentMethodType = PaymentMethodType("molpay_ebanking_TH")
        public val MOLPAY_VIETNAM: PaymentMethodType = PaymentMethodType("molpay_ebanking_VN")
        public val ONLINE_BANKING_CZ: PaymentMethodType = PaymentMethodType("onlineBanking_CZ")
        public val ONLINE_BANKING_PL: PaymentMethodType = PaymentMethodType("onlineBanking_PL")
        public val ONLINE_BANKING_SK: PaymentMethodType = PaymentMethodType("onlineBanking_SK")
        public val OPEN_BANKING: PaymentMethodType = PaymentMethodType("openbanking_UK")
        public val PAY_BY_BANK: PaymentMethodType = PaymentMethodType("paybybank")
        public val PAY_BY_BANK_US: PaymentMethodType = PaymentMethodType("paybybank_AIS_DD")
        public val PAY_TO: PaymentMethodType = PaymentMethodType("payto")
        public val SCHEME: PaymentMethodType = PaymentMethodType("scheme")
        public val SEPA: PaymentMethodType = PaymentMethodType("sepadirectdebit")
        public val TWINT: PaymentMethodType = PaymentMethodType("twint")
        public val UPI: PaymentMethodType = PaymentMethodType("upi")
        public val UPI_INTENT: PaymentMethodType = PaymentMethodType("upi_intent")
        public val UPI_COLLECT: PaymentMethodType = PaymentMethodType("upi_collect")
        public val UPI_QR: PaymentMethodType = PaymentMethodType("upi_qr")

        // Payment methods that do not need a payment component, but only an action component
        public val DUIT_NOW: PaymentMethodType = PaymentMethodType("duitnow")
        public val MULTIBANCO: PaymentMethodType = PaymentMethodType("multibanco")
        public val PAYPAL: PaymentMethodType = PaymentMethodType("paypal")
        public val PAY_NOW: PaymentMethodType = PaymentMethodType("paynow")
        public val PIX: PaymentMethodType = PaymentMethodType("pix")
        public val PROMPT_PAY: PaymentMethodType = PaymentMethodType("promptpay")
        public val WECHAT_PAY_SDK: PaymentMethodType = PaymentMethodType("wechatpaySDK")

        // Voucher payment methods that are not yet supported
        public val DOKU: PaymentMethodType = PaymentMethodType("doku")
        public val DOKU_ALFMART: PaymentMethodType = PaymentMethodType("doku_alfamart")
        public val DOKU_ATM_MANDIRI_VA: PaymentMethodType = PaymentMethodType("doku_atm_mandiri_va")
        public val DOKU_BCA_VA: PaymentMethodType = PaymentMethodType("doku_bca_va")
        public val DOKU_BNI_VA: PaymentMethodType = PaymentMethodType("doku_bni_va")
        public val DOKU_BRI_VA: PaymentMethodType = PaymentMethodType("doku_bri_va")
        public val DOKU_CIMB_VA: PaymentMethodType = PaymentMethodType("doku_cimb_va")
        public val DOKU_DANAMON_VA: PaymentMethodType = PaymentMethodType("doku_danamon_va")
        public val DOKU_INDOMARET: PaymentMethodType = PaymentMethodType("doku_indomaret")
        public val DOKU_MANDIRI_VA: PaymentMethodType = PaymentMethodType("doku_mandiri_va")
        public val DOKU_PERMATA_LITE_ATM: PaymentMethodType = PaymentMethodType("doku_permata_lite_atm")
        public val DOKU_SINARMAS_VA: PaymentMethodType = PaymentMethodType("doku_sinarmas_va")
        public val DOKU_WALLET: PaymentMethodType = PaymentMethodType("doku_wallet")
        public val DRAGONPAY_EBANKING: PaymentMethodType = PaymentMethodType("dragonpay_ebanking")
        public val DRAGONPAY_OTC_BANKING: PaymentMethodType = PaymentMethodType("dragonpay_otc_banking")
        public val DRAGONPAY_OTC_NON_BANKING: PaymentMethodType = PaymentMethodType("dragonpay_otc_non_banking")
        public val DRAGONPAY_OTC_PHILIPPINES: PaymentMethodType = PaymentMethodType("dragonpay_otc_philippines")
        public val ECONTEXT_ATM: PaymentMethodType = PaymentMethodType("econtext_atm")
        public val ECONTEXT_ONLINE: PaymentMethodType = PaymentMethodType("econtext_online")
        public val ECONTEXT_SEVEN_ELEVEN: PaymentMethodType = PaymentMethodType("econtext_seven_eleven")
        public val ECONTEXT_STORES: PaymentMethodType = PaymentMethodType("econtext_stores")
        public val OXXO: PaymentMethodType = PaymentMethodType("oxxo")

        // Payment methods that might be interpreted as redirect, but are actually not supported
        public val AFTER_PAY: PaymentMethodType = PaymentMethodType("afterpay_default")
        public val BCMC_QR: PaymentMethodType = PaymentMethodType("bcmc_mobile_QR")
        public val WECHAT_PAY_MINI_PROGRAM: PaymentMethodType = PaymentMethodType("wechatpayMiniProgram")
        public val WECHAT_PAY_QR: PaymentMethodType = PaymentMethodType("wechatpayQR")
        public val WECHAT_PAY_WEB: PaymentMethodType = PaymentMethodType("wechatpayWeb")
    }
}
