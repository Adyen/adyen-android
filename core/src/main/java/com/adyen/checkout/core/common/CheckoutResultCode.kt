/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 12/6/2026.
 */

package com.adyen.checkout.core.common

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * Represents the result code of a checkout operation.
 *
 * This is a type-safe wrapper around the result code string returned by the Adyen backend. Well-known values are
 * provided as constants in the [companion object][CheckoutResultCode.Companion].
 *
 * For more information about result codes and their meanings, see the
 * [Adyen documentation](https://docs.adyen.com/online-payments/build-your-integration/payment-result-codes).
 *
 * @property value The raw result code string as returned by the backend.
 */
@Parcelize
@JvmInline
public value class CheckoutResultCode(public val value: String) : Parcelable {
    public companion object {
        public val AUTHENTICATION_NOT_REQUIRED: CheckoutResultCode = CheckoutResultCode("AuthenticationNotRequired")
        public val AUTHENTICATION_FINISHED: CheckoutResultCode = CheckoutResultCode("AuthenticationFinished")
        public val CHALLENGE_SHOPPER: CheckoutResultCode = CheckoutResultCode("ChallengeShopper")
        public val IDENTIFY_SHOPPER: CheckoutResultCode = CheckoutResultCode("IdentifyShopper")
        public val REDIRECT_SHOPPER: CheckoutResultCode = CheckoutResultCode("RedirectShopper")
        public val RECEIVED: CheckoutResultCode = CheckoutResultCode("Received")
        public val PENDING: CheckoutResultCode = CheckoutResultCode("Pending")
        public val PRESENT_TO_SHOPPER: CheckoutResultCode = CheckoutResultCode("PresentToShopper")
        public val PARTIALLY_AUTHORISED: CheckoutResultCode = CheckoutResultCode("PartiallyAuthorised")
        public val AUTHORISED: CheckoutResultCode = CheckoutResultCode("Authorised")
        public val CANCELLED: CheckoutResultCode = CheckoutResultCode("Cancelled")
        public val ERROR: CheckoutResultCode = CheckoutResultCode("Error")
        public val REFUSED: CheckoutResultCode = CheckoutResultCode("Refused")
    }
}
