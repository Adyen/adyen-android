/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 23/6/2026.
 */

package com.adyen.checkout.core.components.internal

import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.data.model.SessionSetupResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.Locale

internal class PaymentMethodResolverTest {

    @Nested
    inner class PaymentMethodModelTest {

        @Test
        fun `when regular payment method is in the context, then its response is returned`() {
            val expected = GenericPaymentMethodResponse(type = "scheme", name = "Card")
            val context = advancedContext(PaymentMethodsResponse(paymentMethods = listOf(expected)))

            val result = PaymentMethodResolver.resolve(
                paymentMethod = context.paymentMethods.regular.single(),
                context = context,
            )

            assertEquals(expected, result)
        }

        @Test
        fun `when stored payment method is in the context, then its response is returned`() {
            val expected = StoredUnsupportedPaymentMethodResponse(
                type = "scheme",
                name = "Card",
                id = "test_id",
                supportedShopperInteractions = emptyList(),
            )
            val context = sessionsContext(PaymentMethodsResponse(storedPaymentMethods = listOf(expected)))

            val result = PaymentMethodResolver.resolve(
                paymentMethod = context.paymentMethods.stored.single(),
                context = context,
            )

            assertEquals(expected, result)
        }
    }

    private fun advancedContext(paymentMethods: PaymentMethodsResponse) = CheckoutContext.Advanced(
        paymentMethodsResponse = paymentMethods,
        checkoutConfiguration = CheckoutConfiguration(
            environment = Environment.TEST,
            clientKey = TEST_CLIENT_KEY,
            shopperLocale = Locale.US,
        ),
        checkoutAttemptId = "",
        publicKey = null,
    )

    private fun sessionsContext(paymentMethods: PaymentMethodsResponse?) = CheckoutContext.Sessions(
        checkoutSession = CheckoutSession(
            sessionSetupResponse = SessionSetupResponse(
                id = "test_session_id",
                sessionData = "test_session_data",
                amount = null,
                expiresAt = "2026-12-31T23:59:59Z",
                paymentMethods = paymentMethods,
                returnUrl = null,
                configuration = null,
                shopperLocale = null,
            ),
            order = null,
            environment = Environment.TEST,
            clientKey = TEST_CLIENT_KEY,
        ),
        checkoutConfiguration = CheckoutConfiguration(
            environment = Environment.TEST,
            clientKey = TEST_CLIENT_KEY,
            shopperLocale = Locale.US,
        ),
        checkoutAttemptId = "",
        publicKey = null,
    )

    companion object {
        private const val TEST_CLIENT_KEY = "test_qwertyuiopasdfghjklzxcvbnm"
    }
}
