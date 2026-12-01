/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 */

package com.adyen.checkout.core.common

import com.adyen.checkout.core.action.data.RedirectAction
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.internal.toPaymentMethods
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.data.model.SessionSetupResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.util.Locale

internal class CheckoutContextTest {

    @Test
    fun `when advanced context has payment methods then returns them`() {
        val expected = listOf(GenericPaymentMethodResponse(type = "scheme", name = "Cards"))
        val context = advancedContext(PaymentMethodsResponse(paymentMethods = expected))

        val result = context.getPaymentMethods()

        assertEquals(expected, result)
    }

    @Test
    fun `when advanced context has stored payment methods then returns them`() {
        val expected = listOf(
            StoredUnsupportedPaymentMethodResponse(
                type = "scheme",
                name = "Stored card",
                id = "stored-card",
                supportedShopperInteractions = emptyList(),
            ),
        )
        val context = advancedContext(PaymentMethodsResponse(storedPaymentMethods = expected))

        val result = context.getStoredPaymentMethods()

        assertEquals(expected, result)
    }

    @Test
    fun `when sessions context has payment methods then returns them in order`() {
        val expected = listOf(
            GenericPaymentMethodResponse(type = "ideal", name = "iDEAL"),
            GenericPaymentMethodResponse(type = "scheme", name = "Cards"),
        )
        val context = sessionsContext(PaymentMethodsResponse(paymentMethods = expected))

        val result = context.getPaymentMethods()

        assertEquals(expected, result)
    }

    @Test
    fun `when sessions context has stored payment methods then returns them`() {
        val expected = listOf(
            StoredUnsupportedPaymentMethodResponse(
                type = "scheme",
                name = "Stored card",
                id = "stored-card",
                supportedShopperInteractions = emptyList(),
            ),
        )
        val context = sessionsContext(PaymentMethodsResponse(storedPaymentMethods = expected))

        val result = context.getStoredPaymentMethods()

        assertEquals(expected, result)
    }

    @Test
    fun `when sessions context has no payment methods then returns empty lists`() {
        val context = sessionsContext(paymentMethods = null)

        val paymentMethods = context.getPaymentMethods()
        val storedPaymentMethods = context.getStoredPaymentMethods()

        assertTrue(paymentMethods.isEmpty())
        assertTrue(storedPaymentMethods.isEmpty())
    }

    @Test
    fun `when sessions context has empty payment method lists then returns empty lists`() {
        val context = sessionsContext(
            PaymentMethodsResponse(
                paymentMethods = emptyList(),
                storedPaymentMethods = emptyList(),
            ),
        )

        val paymentMethods = context.getPaymentMethods()
        val storedPaymentMethods = context.getStoredPaymentMethods()

        assertTrue(paymentMethods.isEmpty())
        assertTrue(storedPaymentMethods.isEmpty())
    }

    @Test
    fun `when advanced context has null payment method lists then returns empty lists`() {
        val context = advancedContext(PaymentMethodsResponse())

        val paymentMethods = context.getPaymentMethods()
        val storedPaymentMethods = context.getStoredPaymentMethods()

        assertTrue(paymentMethods.isEmpty())
        assertTrue(storedPaymentMethods.isEmpty())
    }

    @Test
    fun `when action only context is used then returns empty lists`() {
        val context = CheckoutContext.ActionOnly(
            action = RedirectAction(
                type = "redirect",
                paymentData = "payment-data",
                paymentMethodType = "scheme",
                method = null,
                url = null,
                nativeRedirectData = null,
            ),
            checkoutConfiguration = checkoutConfiguration(),
            checkoutAttemptId = "",
            publicKey = null,
        )

        val paymentMethods = context.getPaymentMethods()
        val storedPaymentMethods = context.getStoredPaymentMethods()

        assertTrue(paymentMethods.isEmpty())
        assertTrue(storedPaymentMethods.isEmpty())
    }

    @Test
    fun `when advanced context has payment methods then paymentMethods contains them`() {
        val response = PaymentMethodsResponse(
            paymentMethods = listOf(GenericPaymentMethodResponse(type = "scheme", name = "Cards")),
            storedPaymentMethods = listOf(storedResponse()),
        )
        val context = advancedContext(response)

        val result = context.paymentMethods

        assertEquals(response.toPaymentMethods(), result)
    }

    @Test
    fun `when paymentMethods is accessed repeatedly then the same instance is returned`() {
        val context = advancedContext(
            PaymentMethodsResponse(
                paymentMethods = listOf(GenericPaymentMethodResponse(type = "scheme", name = "Cards")),
            ),
        )

        assertSame(context.paymentMethods, context.paymentMethods)
    }

    @Test
    fun `when sessions context has payment methods then paymentMethods contains them`() {
        val response = PaymentMethodsResponse(
            paymentMethods = listOf(
                GenericPaymentMethodResponse(type = "ideal", name = "iDEAL"),
                GenericPaymentMethodResponse(type = "scheme", name = "Cards"),
            ),
            storedPaymentMethods = listOf(storedResponse()),
        )
        val context = sessionsContext(response)

        val result = context.paymentMethods

        assertEquals(response.toPaymentMethods(), result)
    }

    @Test
    fun `when sessions context has no payment methods then paymentMethods is empty`() {
        val context = sessionsContext(paymentMethods = null)

        val result = context.paymentMethods

        assertTrue(result.regular.isEmpty())
        assertTrue(result.stored.isEmpty())
    }

    @Test
    fun `when action only context is used then paymentMethods is empty`() {
        val context = CheckoutContext.ActionOnly(
            action = RedirectAction(
                type = "redirect",
                paymentData = "payment-data",
                paymentMethodType = "scheme",
                method = null,
                url = null,
                nativeRedirectData = null,
            ),
            checkoutConfiguration = checkoutConfiguration(),
            checkoutAttemptId = "",
            publicKey = null,
        )

        val result = context.paymentMethods

        assertTrue(result.regular.isEmpty())
        assertTrue(result.stored.isEmpty())
    }

    private fun storedResponse() = StoredUnsupportedPaymentMethodResponse(
        type = "scheme",
        name = "Stored card",
        id = "stored-card",
        supportedShopperInteractions = emptyList(),
    )

    private fun advancedContext(paymentMethods: PaymentMethodsResponse) = CheckoutContext.Advanced(
        paymentMethodsResponse = paymentMethods,
        checkoutConfiguration = checkoutConfiguration(),
        checkoutAttemptId = "",
        publicKey = null,
    )

    private fun sessionsContext(paymentMethods: PaymentMethodsResponse?) = CheckoutContext.Sessions(
        checkoutSession = CheckoutSession(
            sessionSetupResponse = SessionSetupResponse(
                id = "session-id",
                sessionData = "session-data",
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
        checkoutConfiguration = checkoutConfiguration(),
        checkoutAttemptId = "",
        publicKey = null,
    )

    private fun checkoutConfiguration() = CheckoutConfiguration(
        environment = Environment.TEST,
        clientKey = TEST_CLIENT_KEY,
        shopperLocale = Locale.US,
    )

    private companion object {
        const val TEST_CLIENT_KEY = "test_qwertyuiopasdfghjklzxcvbnm"
    }
}
