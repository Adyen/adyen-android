/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 29/1/2026.
 */

package com.adyen.checkout.core.error

/**
 * Represents an error that occurred during the checkout process.
 *
 * @param code A unique code identifying the type of error. See [ErrorCode] for standard codes.
 * @param message A human-readable description of the error.
 * @param cause The underlying exception that caused this error, if any.
 */
public data class CheckoutError(
    val code: String,
    val message: String?,
    val cause: Throwable? = null,
) {

    /**
     * Standard error codes for checkout errors.
     */
    public object ErrorCode {
        // Checkout Configuration Errors
        public const val INVALID_CLIENT_KEY: String = "InvalidClientKey"
        public const val INVALID_LOCALE: String = "InvalidLocale"
        public const val INVALID_CURRENCY_CODE: String = "InvalidCurrencyCode"
        public const val INVALID_AMOUNT_VALUE: String = "InvalidAmountValue"
        public const val INVALID_CONFIGURATION: String = "InvalidConfiguration"

        // Session Setup Errors
        public const val SESSION_SETUP_FAILURE: String = "SessionSetupFailure"

        // General Errors
        public const val CANCELLED: String = "Cancelled"
        public const val HTTP: String = "HttpError"
        public const val PAYMENT_METHOD_FAILURE: String = "PaymentMethodFailure"
        public const val GENERIC: String = "Generic"
    }
}
