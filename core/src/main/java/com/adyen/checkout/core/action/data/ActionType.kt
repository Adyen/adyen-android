/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 31/12/2026.
 */

package com.adyen.checkout.core.action.data

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * The type of an [Action], as it appears in the `/payments` response.
 *
 * Use one of the predefined types to compare against. Other values from the response are kept as they are, so always
 * handle types that are not predefined.
 *
 * @param value The type of the action, for example `redirect` or `threeDS2`.
 */
@Parcelize
@JvmInline
public value class ActionType(public val value: String) : Parcelable {

    public companion object {

        /**
         * The shopper is redirected to a URL in a web context.
         */
        public val REDIRECT: ActionType = ActionType("redirect")

        /**
         * The shopper is redirected to a native app.
         */
        public val NATIVE_REDIRECT: ActionType = ActionType("nativeRedirect")

        /**
         * A 3D Secure 2 flow is executed.
         */
        public val THREEDS2: ActionType = ActionType("threeDS2")

        /**
         * The shopper is redirected to a third party SDK.
         */
        public val SDK: ActionType = ActionType("sdk")

        /**
         * A QR code is presented to the shopper.
         */
        public val QR_CODE: ActionType = ActionType("qrCode")

        /**
         * The SDK waits for the shopper to complete the payment out of band.
         */
        public val AWAIT: ActionType = ActionType("await")

        /**
         * A voucher is presented to the shopper.
         */
        public val VOUCHER: ActionType = ActionType("voucher")
    }
}
