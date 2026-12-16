/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 16/12/2026.
 */

package com.adyen.checkout.dropin.internal.helper

import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.TestCheckoutContext
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.data.model.SessionSetupResponse

/**
 * Creates a [CheckoutContext.Sessions] whose session holds [paymentMethods], the only context Drop-in supports.
 *
 * Creates every value again on each call, so equality can't rely on shared instances.
 */
internal fun testSessionsCheckoutContext(
    paymentMethods: PaymentMethodsResponse,
    checkoutConfiguration: CheckoutConfiguration,
): CheckoutContext.Sessions = TestCheckoutContext.sessions(
    checkoutSession = CheckoutSession(
        sessionSetupResponse = SessionSetupResponse(
            id = "session-id",
            sessionData = "session-data",
            amount = null,
            expiresAt = "2026-10-16T12:00:00Z",
            paymentMethods = paymentMethods,
            returnUrl = null,
            configuration = null,
            shopperLocale = null,
        ),
        order = null,
        environment = Environment.TEST,
        clientKey = checkoutConfiguration.clientKey,
    ),
    checkoutConfiguration = checkoutConfiguration,
)
