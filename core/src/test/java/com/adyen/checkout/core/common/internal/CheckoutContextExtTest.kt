/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 2/9/2026.
 */

package com.adyen.checkout.core.common.internal

import com.adyen.checkout.core.action.data.RedirectAction
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.data.model.SessionSetupResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test

internal class CheckoutContextExtTest {

    @Nested
    inner class WithCheckoutConfigurationTest {

        @Test
        fun `when copying advanced context then configuration is replaced and everything else is kept`() {
            val context = CheckoutContext.Advanced(
                paymentMethodsResponse = paymentMethods,
                checkoutConfiguration = createConfiguration(showSubmitButton = false),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )

            val actual = context.withCheckoutConfiguration(createConfiguration(showSubmitButton = true))

            val expected = CheckoutContext.Advanced(
                paymentMethodsResponse = paymentMethods,
                checkoutConfiguration = createConfiguration(showSubmitButton = true),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )
            assertEquals(expected, actual)
        }

        @Test
        fun `when copying sessions context then configuration is replaced and everything else is kept`() {
            val context = CheckoutContext.Sessions(
                checkoutSession = checkoutSession,
                checkoutConfiguration = createConfiguration(showSubmitButton = false),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )

            val actual = context.withCheckoutConfiguration(createConfiguration(showSubmitButton = true))

            val expected = CheckoutContext.Sessions(
                checkoutSession = checkoutSession,
                checkoutConfiguration = createConfiguration(showSubmitButton = true),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )
            assertEquals(expected, actual)
        }

        @Test
        fun `when copying action only context then configuration is replaced and everything else is kept`() {
            val context = CheckoutContext.ActionOnly(
                action = action,
                checkoutConfiguration = createConfiguration(showSubmitButton = false),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )

            val actual = context.withCheckoutConfiguration(createConfiguration(showSubmitButton = true))

            val expected = CheckoutContext.ActionOnly(
                action = action,
                checkoutConfiguration = createConfiguration(showSubmitButton = true),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )
            assertEquals(expected, actual)
        }
    }

    @Nested
    inner class PaymentMethodResponsesTest {

        @Test
        fun `when context is advanced then its payment methods response is returned`() {
            val context = CheckoutContext.Advanced(
                paymentMethodsResponse = paymentMethodsWithStored,
                checkoutConfiguration = createConfiguration(showSubmitButton = null),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )

            assertEquals(paymentMethodsWithStored, context.paymentMethodsResponse)
        }

        @Test
        fun `when context is sessions then the payment methods response of the session is returned`() {
            val context = CheckoutContext.Sessions(
                checkoutSession = createCheckoutSession(paymentMethodsWithStored),
                checkoutConfiguration = createConfiguration(showSubmitButton = null),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )

            assertEquals(paymentMethodsWithStored, context.paymentMethodsResponse)
        }

        @Test
        fun `when context is action only then there is no payment methods response`() {
            val context = CheckoutContext.ActionOnly(
                action = action,
                checkoutConfiguration = createConfiguration(showSubmitButton = null),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )

            assertNull(context.paymentMethodsResponse)
        }

        @Test
        fun `when the payment methods response has payment methods then they are returned`() {
            val context = CheckoutContext.Advanced(
                paymentMethodsResponse = paymentMethodsWithStored,
                checkoutConfiguration = createConfiguration(showSubmitButton = null),
                checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                publicKey = TEST_PUBLIC_KEY,
            )

            assertEquals(paymentMethodsWithStored.paymentMethods, context.regularPaymentMethodResponses)
            assertEquals(paymentMethodsWithStored.storedPaymentMethods, context.storedPaymentMethodResponses)
        }

        @Test
        fun `when there is no payment methods response or it has no lists then the responses are empty`() {
            val contexts = listOf(
                CheckoutContext.Sessions(
                    checkoutSession = createCheckoutSession(paymentMethods = null),
                    checkoutConfiguration = createConfiguration(showSubmitButton = null),
                    checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                    publicKey = TEST_PUBLIC_KEY,
                ),
                CheckoutContext.Advanced(
                    paymentMethodsResponse = PaymentMethodsResponse(),
                    checkoutConfiguration = createConfiguration(showSubmitButton = null),
                    checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
                    publicKey = TEST_PUBLIC_KEY,
                ),
            )

            contexts.forEach { context ->
                assertTrue(context.regularPaymentMethodResponses.isEmpty())
                assertTrue(context.storedPaymentMethodResponses.isEmpty())
            }
        }
    }

    private val paymentMethods = PaymentMethodsResponse(
        paymentMethods = listOf(GenericPaymentMethodResponse(type = "ideal", name = "iDEAL")),
    )

    private val paymentMethodsWithStored = PaymentMethodsResponse(
        paymentMethods = listOf(
            GenericPaymentMethodResponse(type = "ideal", name = "iDEAL"),
            GenericPaymentMethodResponse(type = "scheme", name = "Cards"),
        ),
        storedPaymentMethods = listOf(
            StoredUnsupportedPaymentMethodResponse(
                type = "scheme",
                name = "Stored card",
                id = "stored-card",
                supportedShopperInteractions = emptyList(),
            ),
        ),
    )

    private val checkoutSession = createCheckoutSession(paymentMethods = null)

    private fun createCheckoutSession(paymentMethods: PaymentMethodsResponse?) = CheckoutSession(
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
    )

    private val action = RedirectAction(
        type = RedirectAction.ACTION_TYPE,
        paymentData = null,
        paymentMethodType = "scheme",
        method = null,
        url = null,
        nativeRedirectData = null,
    )

    private fun createConfiguration(showSubmitButton: Boolean?) = CheckoutConfiguration(
        environment = Environment.TEST,
        clientKey = TEST_CLIENT_KEY,
        showSubmitButton = showSubmitButton,
    )

    companion object {
        private const val TEST_CLIENT_KEY = "test_qwertyuiopasdfgh"
        private const val TEST_CHECKOUT_ATTEMPT_ID = "test_checkout_attempt_id"
        private const val TEST_PUBLIC_KEY = "test_public_key"
    }
}
