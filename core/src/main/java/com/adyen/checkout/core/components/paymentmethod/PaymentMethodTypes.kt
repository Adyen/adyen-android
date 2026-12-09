/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 12/5/2025.
 */

package com.adyen.checkout.core.components.paymentmethod

/**
 * Helper class with a list of all the currently supported Payment Methods on Components and Drop-In.
 */
public object PaymentMethodTypes {

    // Placeholder value if the type is not found.
    public const val UNKNOWN: String = "unknown"

    // Type of the payment method as received by the paymentMethods/ API
    public const val ACH: String = "ach"
    public const val BACS: String = "directdebit_GB"
    public const val BCMC: String = "bcmc"
    public const val BLIK: String = "blik"
    public const val BOLETOBANCARIO: String = "boletobancario"
    public const val BOLETOBANCARIO_BANCODOBRASIL: String = "boletobancario_bancodobrasil"
    public const val BOLETOBANCARIO_BRADESCO: String = "boletobancario_bradesco"
    public const val BOLETOBANCARIO_HSBC: String = "boletobancario_hsbc"
    public const val BOLETOBANCARIO_ITAU: String = "boletobancario_itau"
    public const val BOLETOBANCARIO_SANTANDER: String = "boletobancario_santander"
    public const val BOLETO_PRIMEIRO_PAY: String = "primeiropay_boleto"
    public const val CASH_APP_PAY: String = "cashapp"
    public const val DOTPAY: String = "dotpay"
    public const val ENTERCASH: String = "entercash"
    public const val EPS: String = "eps"
    public const val GIFTCARD: String = "giftcard"
    public const val GOOGLE_PAY: String = "googlepay"
    public const val GOOGLE_PAY_LEGACY: String = "paywithgoogle"
    public const val IDEAL: String = "ideal"
    public const val MB_WAY: String = "mbway"
    public const val MEAL_VOUCHER_FR_GROUPEUP: String = "mealVoucher_FR_groupeup"
    public const val MEAL_VOUCHER_FR_NATIXIS: String = "mealVoucher_FR_natixis"
    public const val MEAL_VOUCHER_FR_SODEXO: String = "mealVoucher_FR_sodexo"
    public const val MEAL_VOUCHER_FR: String = "mealVoucher_FR"
    public const val MOLPAY_MALAYSIA: String = "molpay_ebanking_fpx_MY"
    public const val MOLPAY_THAILAND: String = "molpay_ebanking_TH"
    public const val MOLPAY_VIETNAM: String = "molpay_ebanking_VN"
    public const val ONLINE_BANKING_CZ: String = "onlineBanking_CZ"
    public const val ONLINE_BANKING_PL: String = "onlineBanking_PL"
    public const val ONLINE_BANKING_SK: String = "onlineBanking_SK"
    public const val OPEN_BANKING: String = "openbanking_UK"
    public const val PAY_BY_BANK: String = "paybybank"
    public const val PAY_BY_BANK_US: String = "paybybank_AIS_DD"
    public const val PAY_TO: String = "payto"
    public const val SCHEME: String = "scheme"
    public const val SEPA: String = "sepadirectdebit"
    public const val TWINT: String = "twint"
    public const val UPI: String = "upi"
    public const val UPI_INTENT: String = "upi_intent"
    public const val UPI_COLLECT: String = "upi_collect"
    public const val UPI_QR: String = "upi_qr"

    // Payment methods that do not need a payment component, but only an action component
    public const val DUIT_NOW: String = "duitnow"
    public const val MULTIBANCO: String = "multibanco"
    public const val PAYPAL: String = "paypal"
    public const val PAY_NOW: String = "paynow"
    public const val PIX: String = "pix"
    public const val PROMPT_PAY: String = "promptpay"
    public const val WECHAT_PAY_SDK: String = "wechatpaySDK"

    // Voucher payment methods that are not yet supported
    public const val DOKU: String = "doku"
    public const val DOKU_ALFMART: String = "doku_alfamart"
    public const val DOKU_ATM_MANDIRI_VA: String = "doku_atm_mandiri_va"
    public const val DOKU_BCA_VA: String = "doku_bca_va"
    public const val DOKU_BNI_VA: String = "doku_bni_va"
    public const val DOKU_BRI_VA: String = "doku_bri_va"
    public const val DOKU_CIMB_VA: String = "doku_cimb_va"
    public const val DOKU_DANAMON_VA: String = "doku_danamon_va"
    public const val DOKU_INDOMARET: String = "doku_indomaret"
    public const val DOKU_MANDIRI_VA: String = "doku_mandiri_va"
    public const val DOKU_PERMATA_LITE_ATM: String = "doku_permata_lite_atm"
    public const val DOKU_SINARMAS_VA: String = "doku_sinarmas_va"
    public const val DOKU_WALLET: String = "doku_wallet"
    public const val DRAGONPAY_EBANKING: String = "dragonpay_ebanking"
    public const val DRAGONPAY_OTC_BANKING: String = "dragonpay_otc_banking"
    public const val DRAGONPAY_OTC_NON_BANKING: String = "dragonpay_otc_non_banking"
    public const val DRAGONPAY_OTC_PHILIPPINES: String = "dragonpay_otc_philippines"
    public const val ECONTEXT_ATM: String = "econtext_atm"
    public const val ECONTEXT_ONLINE: String = "econtext_online"
    public const val ECONTEXT_SEVEN_ELEVEN: String = "econtext_seven_eleven"
    public const val ECONTEXT_STORES: String = "econtext_stores"
    public const val OXXO: String = "oxxo"

    // Payment methods that might be interpreted as redirect, but are actually not supported
    public const val AFTER_PAY: String = "afterpay_default"
    public const val BCMC_QR: String = "bcmc_mobile_QR"
    public const val WECHAT_PAY_MINI_PROGRAM: String = "wechatpayMiniProgram"
    public const val WECHAT_PAY_QR: String = "wechatpayQR"
    public const val WECHAT_PAY_WEB: String = "wechatpayWeb"

    // List of all payment method types.
    public val SUPPORTED_PAYMENT_METHODS: List<String> = listOf(
        ACH,
        BACS,
        BCMC,
        BLIK,
        BOLETOBANCARIO,
        BOLETOBANCARIO_BANCODOBRASIL,
        BOLETOBANCARIO_BRADESCO,
        BOLETOBANCARIO_HSBC,
        BOLETOBANCARIO_ITAU,
        BOLETOBANCARIO_SANTANDER,
        BOLETO_PRIMEIRO_PAY,
        CASH_APP_PAY,
        DOTPAY,
        DUIT_NOW,
        ECONTEXT_ATM,
        ECONTEXT_ONLINE,
        ECONTEXT_SEVEN_ELEVEN,
        ECONTEXT_STORES,
        ENTERCASH,
        EPS,
        GIFTCARD,
        GOOGLE_PAY,
        GOOGLE_PAY_LEGACY,
        IDEAL,
        MB_WAY,
        MEAL_VOUCHER_FR_GROUPEUP,
        MEAL_VOUCHER_FR_NATIXIS,
        MEAL_VOUCHER_FR_SODEXO,
        MOLPAY_MALAYSIA,
        MOLPAY_THAILAND,
        MOLPAY_VIETNAM,
        MULTIBANCO,
        ONLINE_BANKING_CZ,
        ONLINE_BANKING_PL,
        ONLINE_BANKING_SK,
        OPEN_BANKING,
        PAYPAL,
        PAY_BY_BANK,
        PAY_BY_BANK_US,
        PAY_NOW,
        PAY_TO,
        PIX,
        PROMPT_PAY,
        SCHEME,
        SEPA,
        TWINT,
        UPI,
        UPI_COLLECT,
        UPI_INTENT,
        UPI_QR,
        WECHAT_PAY_SDK,
    )

    public val SUPPORTED_STORED_PAYMENT_METHODS: List<String> = listOf(
        ACH,
        BLIK,
        CASH_APP_PAY,
        PAY_BY_BANK_US,
        PAY_TO,
        SCHEME,
        TWINT,
    )

    // Payment methods that do not need a payment component, but only an action component
    @Suppress("unused")
    @Deprecated(
        """
        This list is no longer relevant nor maintained. To check which payment methods are supported by the 
        InstantPayComponent use InstantPayComponent.PROVIDER.isPaymentMethodSupported.""",
    )
    public val SUPPORTED_ACTION_ONLY_PAYMENT_METHODS: List<String> = listOf(
        DUIT_NOW,
        PAY_NOW,
        PIX,
        PROMPT_PAY,
        TWINT,
        WECHAT_PAY_SDK,
        MULTIBANCO,
    )

    // Payment methods that are explicitly unsupported
    public val UNSUPPORTED_PAYMENT_METHODS: List<String> = listOf(
        AFTER_PAY,
        BCMC_QR,
        DOKU,
        DOKU_ALFMART,
        DOKU_ATM_MANDIRI_VA,
        DOKU_BCA_VA,
        DOKU_BNI_VA,
        DOKU_BRI_VA,
        DOKU_CIMB_VA,
        DOKU_DANAMON_VA,
        DOKU_INDOMARET,
        DOKU_MANDIRI_VA,
        DOKU_PERMATA_LITE_ATM,
        DOKU_SINARMAS_VA,
        DOKU_WALLET,
        DRAGONPAY_EBANKING,
        DRAGONPAY_OTC_BANKING,
        DRAGONPAY_OTC_NON_BANKING,
        DRAGONPAY_OTC_PHILIPPINES,
        OXXO,
        WECHAT_PAY_MINI_PROGRAM,
        WECHAT_PAY_QR,
        WECHAT_PAY_WEB,
    )
}
