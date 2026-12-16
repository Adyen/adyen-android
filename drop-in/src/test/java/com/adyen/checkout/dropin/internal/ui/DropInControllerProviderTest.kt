/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 2/9/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import com.adyen.checkout.core.action.data.ActionData
import com.adyen.checkout.core.action.data.ActionTypes
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.TestCheckoutContext
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.SessionCheckoutCallbacks
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.internal.CheckoutControllerFactory
import com.adyen.checkout.core.components.paymentmethod.PaymentMethod
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodTypes
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.data.model.SessionSetupResponse
import com.adyen.checkout.dropin.dropIn
import com.adyen.checkout.dropin.internal.helper.RedirectConfigurationChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoInteractions

internal class DropInControllerProviderTest {

    @Test
    fun `when configuration hides the submit button then context enforces it`() {
        val checkoutContext = createCheckoutContext(showSubmitButton = false)

        val actual = checkoutContext.withSubmitButtonEnforced()

        assertEquals(true, actual.checkoutConfiguration.showSubmitButton)
    }

    @Test
    fun `when configuration does not set the submit button then context enforces it`() {
        val checkoutContext = createCheckoutContext(showSubmitButton = null)

        val actual = checkoutContext.withSubmitButtonEnforced()

        assertEquals(true, actual.checkoutConfiguration.showSubmitButton)
    }

    @Test
    fun `when enforcing the submit button then the rest of the configuration is kept`() {
        val checkoutContext = createCheckoutContext(showSubmitButton = false)

        val actual = checkoutContext.withSubmitButtonEnforced()

        assertEquals(createCheckoutContext(showSubmitButton = true), actual)
    }

    @Test
    fun `when a controller is provided, then it is created by the injected controller factory`() {
        val controller = mock<CheckoutController>()
        val controllerFactory = sessionsControllerFactory(controller)
        val checkoutContext = createCheckoutContext(showSubmitButton = null, paymentMethods = CARD_RESPONSE)
        val paymentMethod = checkoutContext.paymentMethods.regular.single()

        val result = createProvider(checkoutContext, controllerFactory).provide(
            paymentFlowType = DropInPaymentFlowType.RegularPaymentMethod(paymentMethod.id),
            coroutineScope = CoroutineScope(Dispatchers.Unconfined),
            onAction = {},
        )

        assertSame(controller, result)
        verifySessionsControllerCreated(controllerFactory, paymentMethod)
    }

    @Test
    fun `when payment methods share a type, then the controller is created for the one with the id of the flow`() {
        val controllerFactory = sessionsControllerFactory(mock())
        val checkoutContext = createCheckoutContext(
            showSubmitButton = null,
            paymentMethods = PaymentMethodsResponse(
                paymentMethods = listOf(
                    GenericPaymentMethodResponse(id = "givex-id", type = PaymentMethodTypes.GIFTCARD, name = "Givex"),
                    GenericPaymentMethodResponse(id = "svs-id", type = PaymentMethodTypes.GIFTCARD, name = "SVS"),
                ),
            ),
        )
        val paymentMethod = checkoutContext.paymentMethods.regular[1]

        createProvider(checkoutContext, controllerFactory).provide(
            paymentFlowType = DropInPaymentFlowType.RegularPaymentMethod(paymentMethod.id),
            coroutineScope = CoroutineScope(Dispatchers.Unconfined),
            onAction = {},
        )

        verifySessionsControllerCreated(controllerFactory, paymentMethod)
    }

    @Test
    fun `when no payment method has the id of the flow, then an error is thrown`() {
        val controllerFactory = sessionsControllerFactory(mock())
        val checkoutContext = createCheckoutContext(showSubmitButton = null, paymentMethods = CARD_RESPONSE)
        val provider = createProvider(checkoutContext, controllerFactory)

        assertThrows<IllegalStateException> {
            provider.provide(
                paymentFlowType = DropInPaymentFlowType.RegularPaymentMethod("unknown-id"),
                coroutineScope = CoroutineScope(Dispatchers.Unconfined),
                onAction = {},
            )
        }
        verifyNoInteractions(controllerFactory)
    }

    @Test
    fun `when a controller is provided for a stored payment method, then it is created by the injected factory`() {
        val controller = mock<CheckoutController>()
        val controllerFactory = sessionsControllerFactory(controller)
        val checkoutContext = createCheckoutContext(showSubmitButton = null, paymentMethods = STORED_CARD_RESPONSE)
        val paymentMethod = checkoutContext.paymentMethods.stored.single()

        val result = createProvider(checkoutContext, controllerFactory).provide(
            paymentFlowType = DropInPaymentFlowType.StoredPaymentMethod(STORED_ID),
            coroutineScope = CoroutineScope(Dispatchers.Unconfined),
            onAction = {},
        )

        assertSame(controller, result)
        verifySessionsControllerCreated(controllerFactory, paymentMethod)
    }

    @Test
    fun `when the context is advanced, then an error is thrown`() {
        val controllerFactory = sessionsControllerFactory(mock())
        val checkoutContext = TestCheckoutContext.advanced(
            paymentMethods = CARD_RESPONSE,
            checkoutConfiguration = CheckoutConfiguration(environment = Environment.TEST, clientKey = TEST_CLIENT_KEY),
        )
        val paymentMethod = checkoutContext.paymentMethods.regular.single()
        val provider = createProvider(checkoutContext, controllerFactory)

        assertThrows<IllegalStateException> {
            provider.provide(
                paymentFlowType = DropInPaymentFlowType.RegularPaymentMethod(paymentMethod.id),
                coroutineScope = CoroutineScope(Dispatchers.Unconfined),
                onAction = {},
            )
        }
        verifyNoInteractions(controllerFactory)
    }

    @Test
    fun `when a redirect starts, then the redirect configuration is checked before the action is passed on`() {
        listOf(ActionTypes.REDIRECT, ActionTypes.NATIVE_REDIRECT).forEach { type ->
            val checker = mock<RedirectConfigurationChecker>()
            val onAction = mock<(ActionData) -> Unit>()
            val actionData = ActionData(type)

            withRedirectConfigurationCheck(checker, onAction)(actionData)

            inOrder(checker, onAction) {
                verify(checker).check()
                verify(onAction).invoke(actionData)
            }
        }
    }

    @Test
    fun `when another action starts, then the redirect configuration is not checked and the action is passed on`() {
        val checker = mock<RedirectConfigurationChecker>()
        val onAction = mock<(ActionData) -> Unit>()
        val actionData = ActionData(ActionTypes.THREEDS2)

        withRedirectConfigurationCheck(checker, onAction)(actionData)

        verify(checker, never()).check()
        verify(onAction).invoke(actionData)
    }

    private fun sessionsControllerFactory(controller: CheckoutController) = mock<CheckoutControllerFactory> {
        on {
            create(
                paymentMethod = any(),
                context = any<CheckoutContext.Sessions>(),
                callbacks = any<SessionCheckoutCallbacks>(),
                coroutineScope = any(),
            )
        } doReturn controller
    }

    private fun verifySessionsControllerCreated(
        controllerFactory: CheckoutControllerFactory,
        paymentMethod: PaymentMethod,
    ) {
        verify(controllerFactory).create(
            paymentMethod = eq(paymentMethod),
            context = any<CheckoutContext.Sessions>(),
            callbacks = any<SessionCheckoutCallbacks>(),
            coroutineScope = any(),
        )
    }

    private fun createProvider(
        checkoutContext: CheckoutContext,
        controllerFactory: CheckoutControllerFactory,
    ) = DefaultDropInControllerProvider(
        checkoutContext = checkoutContext,
        resultEmitter = DropInResultEmitter(),
        controllerFactory = controllerFactory,
        redirectConfigurationChecker = mock(),
    )

    // Creates every value again on each call, so equality can't rely on shared instances.
    private fun createCheckoutContext(
        showSubmitButton: Boolean?,
        paymentMethods: PaymentMethodsResponse = PaymentMethodsResponse(),
    ) = TestCheckoutContext.sessions(
        checkoutSession = createCheckoutSession(paymentMethods),
        checkoutConfiguration = CheckoutConfiguration(
            environment = Environment.TEST,
            clientKey = TEST_CLIENT_KEY,
            showSubmitButton = showSubmitButton,
        ) {
            dropIn(hideStoredPaymentMethods = true)
        },
    )

    private fun createCheckoutSession(paymentMethods: PaymentMethodsResponse) = CheckoutSession(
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
        clientKey = TEST_CLIENT_KEY,
    )

    companion object {
        private const val TEST_CLIENT_KEY = "test_qwertyuiopasdfgh"
        private const val STORED_ID = "stored-id-1"

        private val CARD_RESPONSE = PaymentMethodsResponse(
            paymentMethods = listOf(
                GenericPaymentMethodResponse(id = "cards-id", type = PaymentMethodTypes.SCHEME, name = "Cards"),
            ),
        )

        private val STORED_CARD_RESPONSE = PaymentMethodsResponse(
            storedPaymentMethods = listOf(
                StoredUnsupportedPaymentMethodResponse(
                    type = PaymentMethodTypes.SCHEME,
                    name = "Stored card",
                    id = STORED_ID,
                    supportedShopperInteractions = emptyList(),
                ),
            ),
        )
    }
}
