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
import com.adyen.checkout.core.components.paymentmethod.PaymentMethod
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.data.model.SessionSetupResponse
import org.json.JSONArray
import org.json.JSONObject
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
        fun `when copying a context then its payment method ids are kept`() {
            val context = advancedContext(deserializedPaymentMethods())

            val actual = context.withCheckoutConfiguration(createConfiguration(showSubmitButton = true))

            assertEquals(context.paymentMethods, actual.paymentMethods)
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
            val context = advancedContext(paymentMethodsWithStored)

            assertEquals(paymentMethodsWithStored, context.paymentMethodsResponse)
        }

        @Test
        fun `when context is sessions then the payment methods response of the session is returned`() {
            val context = sessionsContext(paymentMethodsWithStored)

            assertEquals(paymentMethodsWithStored, context.paymentMethodsResponse)
        }

        @Test
        fun `when context is action only then there is no payment methods response`() {
            val context = actionOnlyContext()

            assertNull(context.paymentMethodsResponse)
        }

        @Test
        fun `when the payment methods response has payment methods then they are returned`() {
            val context = advancedContext(paymentMethodsWithStored)

            assertEquals(paymentMethodsWithStored.paymentMethods, context.regularPaymentMethodResponses)
            assertEquals(paymentMethodsWithStored.storedPaymentMethods, context.storedPaymentMethodResponses)
        }

        @Test
        fun `when stored responses share an id then only the first is returned`() {
            val first = storedPaymentMethodResponse(id = "same-id", name = "First")
            val other = storedPaymentMethodResponse(id = "other-id", name = "Other")
            val second = storedPaymentMethodResponse(id = "same-id", name = "Second")
            val context = advancedContext(PaymentMethodsResponse(storedPaymentMethods = listOf(first, other, second)))

            assertEquals(listOf(first, other), context.storedPaymentMethodResponses)
        }

        @Test
        fun `when there is no payment methods response or it has no lists then the responses are empty`() {
            val contexts = listOf(
                sessionsContext(paymentMethods = null),
                advancedContext(PaymentMethodsResponse()),
            )

            contexts.forEach { context ->
                assertTrue(context.regularPaymentMethodResponses.isEmpty())
                assertTrue(context.storedPaymentMethodResponses.isEmpty())
            }
        }
    }

    @Nested
    inner class FindPaymentMethodResponseTest {

        @Test
        fun `when regular payment method is in advanced context then its response is returned`() {
            val context = advancedContext(paymentMethodsWithStored)
            val paymentMethod = context.paymentMethods.regular[1]

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(paymentMethodsWithStored.paymentMethods?.get(1), result)
        }

        @Test
        fun `when regular payment method is in sessions context then its response is returned`() {
            val context = sessionsContext(paymentMethodsWithStored)
            val paymentMethod = context.paymentMethods.regular[1]

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(paymentMethodsWithStored.paymentMethods?.get(1), result)
        }

        @Test
        fun `when regular payment method id is unknown then null is returned`() {
            val paymentMethod = advancedContext(paymentMethodsWithStored).paymentMethods.regular[1]
            val context = advancedContext(paymentMethods)

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertNull(result)
        }

        @Test
        fun `when regular payment method comes from another context at the same position then null is returned`() {
            val paymentMethod = advancedContext(paymentMethods).paymentMethods.regular.single()
            val cards = GenericPaymentMethodResponse(id = "cards-id", type = "scheme", name = "Cards")
            val context = advancedContext(PaymentMethodsResponse(paymentMethods = listOf(cards)))

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertNull(result)
        }

        @Test
        fun `when regular payment method comes from another context built from the same json then null is returned`() {
            val paymentMethod = advancedContext(deserializedPaymentMethods()).paymentMethods.regular.single()
            val context = advancedContext(deserializedPaymentMethods())

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertNull(result)
        }

        @Test
        fun `when regular payment methods share a type then the response with the same id is returned`() {
            val givex = GenericPaymentMethodResponse(id = "givex-id", type = "giftcard", name = "Givex")
            val svs = GenericPaymentMethodResponse(id = "svs-id", type = "giftcard", name = "SVS")
            val context = advancedContext(PaymentMethodsResponse(paymentMethods = listOf(givex, svs)))
            val paymentMethod = context.paymentMethods.regular[1]

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(svs, result)
        }

        @Test
        fun `when stored payment method is in advanced context then its response is returned`() {
            val context = advancedContext(paymentMethodsWithStored)
            val paymentMethod = context.paymentMethods.stored.single()

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(paymentMethodsWithStored.storedPaymentMethods?.single(), result)
        }

        @Test
        fun `when stored payment method is in sessions context then its response is returned`() {
            val context = sessionsContext(paymentMethodsWithStored)
            val paymentMethod = context.paymentMethods.stored.single()

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(paymentMethodsWithStored.storedPaymentMethods?.single(), result)
        }

        @Test
        fun `when stored payment method id is unknown then null is returned`() {
            val paymentMethod = advancedContext(paymentMethodsWithStored).paymentMethods.stored.single()
            val context = advancedContext(
                PaymentMethodsResponse(storedPaymentMethods = listOf(storedResponse(id = "other-id", type = "scheme"))),
            )

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertNull(result)
        }

        @Test
        fun `when stored payment method comes from another context then the response with its id is returned`() {
            val paymentMethod = advancedContext(paymentMethodsWithStored).paymentMethods.stored.single()
            val expected = storedResponse(id = "stored-card", type = "scheme")
            val context = advancedContext(PaymentMethodsResponse(storedPaymentMethods = listOf(expected)))

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(expected, result)
        }

        @Test
        fun `when a payment method is a regular payment method then the response with its id is returned`() {
            val context = advancedContext(paymentMethodsWithStored)
            val paymentMethod: PaymentMethod = context.paymentMethods.regular[1]

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(paymentMethodsWithStored.paymentMethods?.get(1), result)
        }

        @Test
        fun `when a payment method is a stored payment method then the response with its id is returned`() {
            val context = sessionsContext(paymentMethodsWithStored)
            val paymentMethod: PaymentMethod = context.paymentMethods.stored.single()

            val result = context.findPaymentMethodResponse(paymentMethod)

            assertEquals(paymentMethodsWithStored.storedPaymentMethods?.single(), result)
        }

        @Test
        fun `when context is action only then null is returned`() {
            val source = advancedContext(paymentMethodsWithStored)
            val context = actionOnlyContext()

            assertNull(context.findPaymentMethodResponse(source.paymentMethods.regular.first()))
            assertNull(context.findPaymentMethodResponse(source.paymentMethods.stored.single()))
        }

        private fun storedResponse(id: String, type: String) = StoredUnsupportedPaymentMethodResponse(
            type = type,
            name = "Stored",
            id = id,
            supportedShopperInteractions = emptyList(),
        )
    }

    private val paymentMethods = PaymentMethodsResponse(
        paymentMethods = listOf(GenericPaymentMethodResponse(id = "ideal-id", type = "ideal", name = "iDEAL")),
    )

    private val paymentMethodsWithStored = PaymentMethodsResponse(
        paymentMethods = listOf(
            GenericPaymentMethodResponse(id = "ideal-id", type = "ideal", name = "iDEAL"),
            GenericPaymentMethodResponse(id = "cards-id", type = "scheme", name = "Cards"),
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

    // Deserialized like a response from the backend, so every call assigns new ids.
    private fun deserializedPaymentMethods() = PaymentMethodsResponse.SERIALIZER.deserialize(
        JSONObject().put(
            "paymentMethods",
            JSONArray().put(JSONObject().put("type", "scheme").put("name", "Cards")),
        ),
    )

    private fun storedPaymentMethodResponse(id: String, name: String) = StoredUnsupportedPaymentMethodResponse(
        type = "scheme",
        name = name,
        id = id,
        supportedShopperInteractions = emptyList(),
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
        paymentMethodType = PaymentMethodType.SCHEME,
        method = null,
        url = null,
        nativeRedirectData = null,
    )

    private fun advancedContext(paymentMethods: PaymentMethodsResponse) = CheckoutContext.Advanced(
        paymentMethodsResponse = paymentMethods,
        checkoutConfiguration = createConfiguration(showSubmitButton = null),
        checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
        publicKey = TEST_PUBLIC_KEY,
    )

    private fun sessionsContext(paymentMethods: PaymentMethodsResponse?) = CheckoutContext.Sessions(
        checkoutSession = createCheckoutSession(paymentMethods),
        checkoutConfiguration = createConfiguration(showSubmitButton = null),
        checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
        publicKey = TEST_PUBLIC_KEY,
    )

    private fun actionOnlyContext() = CheckoutContext.ActionOnly(
        action = action,
        checkoutConfiguration = createConfiguration(showSubmitButton = null),
        checkoutAttemptId = TEST_CHECKOUT_ATTEMPT_ID,
        publicKey = TEST_PUBLIC_KEY,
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
