/*
 * Copyright (c) 2024 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 26/8/2024.
 */

package com.adyen.checkout.example.ui.settings.model

internal enum class SettingsIdentifier {
    MERCHANT_ACCOUNT,
    AMOUNT,
    THREE_DS_MODE,
    SHOPPER_REFERENCE,
    INTEGRATION_REGION,
    SHOPPER_LOCALE,
    SHOPPER_EMAIL,
    ADDRESS_MODE,
    INSTALLMENTS_MODE,
    SHOW_INSTALLMENT_AMOUNT,
    SHOW_CARD_SCANNER,
    SPLIT_CARD_FUNDING_SOURCES,
    REMOVE_STORED_PAYMENT_METHOD,
    DROP_IN_REDIRECT_HANDLING,
    INSTANT_PAYMENT_METHOD_TYPE,
    ANALYTICS_MODE,
    UI_THEME,
    INTEGRATION_FLOW,
    ON_BEFORE_SUBMIT_MODE,
    NETLIFY_AUTHENTICATION_ENABLED,
    NETLIFY_PASSWORD,
}
