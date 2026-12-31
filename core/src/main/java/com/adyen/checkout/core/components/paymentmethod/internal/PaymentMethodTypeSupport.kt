/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 31/12/2026.
 */

package com.adyen.checkout.core.components.paymentmethod.internal

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object PaymentMethodTypeSupport {

    public val SUPPORTED_STORED_PAYMENT_METHODS: List<PaymentMethodType> = listOf(
        PaymentMethodType.ACH,
        PaymentMethodType.BLIK,
        PaymentMethodType.CASH_APP_PAY,
        PaymentMethodType.PAY_BY_BANK_US,
        PaymentMethodType.PAY_TO,
        PaymentMethodType.SCHEME,
        PaymentMethodType.TWINT,
    )

    // Payment methods that are explicitly unsupported
    public val UNSUPPORTED_PAYMENT_METHODS: List<PaymentMethodType> = listOf(
        PaymentMethodType.AFTER_PAY,
        PaymentMethodType.BCMC_QR,
        PaymentMethodType.DOKU,
        PaymentMethodType.DOKU_ALFMART,
        PaymentMethodType.DOKU_ATM_MANDIRI_VA,
        PaymentMethodType.DOKU_BCA_VA,
        PaymentMethodType.DOKU_BNI_VA,
        PaymentMethodType.DOKU_BRI_VA,
        PaymentMethodType.DOKU_CIMB_VA,
        PaymentMethodType.DOKU_DANAMON_VA,
        PaymentMethodType.DOKU_INDOMARET,
        PaymentMethodType.DOKU_MANDIRI_VA,
        PaymentMethodType.DOKU_PERMATA_LITE_ATM,
        PaymentMethodType.DOKU_SINARMAS_VA,
        PaymentMethodType.DOKU_WALLET,
        PaymentMethodType.DRAGONPAY_EBANKING,
        PaymentMethodType.DRAGONPAY_OTC_BANKING,
        PaymentMethodType.DRAGONPAY_OTC_NON_BANKING,
        PaymentMethodType.DRAGONPAY_OTC_PHILIPPINES,
        PaymentMethodType.OXXO,
        PaymentMethodType.WECHAT_PAY_MINI_PROGRAM,
        PaymentMethodType.WECHAT_PAY_QR,
        PaymentMethodType.WECHAT_PAY_WEB,
    )
}
