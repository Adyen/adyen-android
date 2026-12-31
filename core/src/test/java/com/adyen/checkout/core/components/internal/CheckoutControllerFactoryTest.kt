/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 3/8/2026.
 */

package com.adyen.checkout.core.components.internal

import androidx.lifecycle.SavedStateHandle
import com.adyen.checkout.core.action.data.Action
import com.adyen.checkout.core.action.data.ActionType
import com.adyen.checkout.core.action.data.TestAction
import com.adyen.checkout.core.action.internal.ActionComponent
import com.adyen.checkout.core.action.internal.ActionComponentProvider
import com.adyen.checkout.core.action.internal.ActionFactory
import com.adyen.checkout.core.action.internal.TestActionComponent
import com.adyen.checkout.core.analytics.internal.AnalyticsManager
import com.adyen.checkout.core.analytics.internal.TestAnalyticsManager
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.components.ActionOnlyCheckoutCallbacks
import com.adyen.checkout.core.components.AdditionalDetailsResult
import com.adyen.checkout.core.components.AdvancedCheckoutCallbacks
import com.adyen.checkout.core.components.CheckoutAdditionalCallback
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.SessionCheckoutCallbacks
import com.adyen.checkout.core.components.SubmitResult
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.internal.data.provider.SdkDataProvider
import com.adyen.checkout.core.components.internal.ui.PaymentComponent
import com.adyen.checkout.core.components.internal.ui.TestPaymentComponent
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.error.CheckoutError
import com.adyen.checkout.core.error.CheckoutException
import com.adyen.checkout.core.error.internal.GenericError
import com.adyen.checkout.core.error.internal.InvalidConfigurationError
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.data.model.SessionSetupResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Assert.assertSame
import org.junit.Assert.assertThrows
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import java.util.Locale

@RunWith(RobolectricTestRunner::class)
internal class CheckoutControllerFactoryTest {

    private val coroutineScope = CoroutineScope(Dispatchers.Unconfined)

    @Before
    fun setUp() {
        ApplicationContextHolder.set(RuntimeEnvironment.getApplication())
        PaymentMethodProvider.clear()
        ActionComponentProvider.clear()
    }

    @After
    fun tearDown() {
        PaymentMethodProvider.clear()
        ActionComponentProvider.clear()
        ApplicationContextHolder.reset()
    }

    @Test
    fun `when an analytics manager is given, then the action components of every controller share it`() {
        val analyticsManager = TestAnalyticsManager()
        val receivedAnalyticsManagers = mutableListOf<AnalyticsManager>()
        ActionComponentProvider.register(
            TEST_ACTION_TYPE,
            object : ActionFactory<Action, ActionComponent> {
                override fun create(
                    action: Action,
                    coroutineScope: CoroutineScope,
                    analyticsManager: AnalyticsManager,
                    params: CheckoutParams,
                    savedStateHandle: SavedStateHandle,
                ): ActionComponent {
                    receivedAnalyticsManagers += analyticsManager
                    return TestActionComponent()
                }
            },
        )

        val factory = CheckoutControllerFactory(analyticsManager)

        createActionOnlyController(factory)
        createActionOnlyController(factory)

        assertEquals(2, receivedAnalyticsManagers.size)
        receivedAnalyticsManagers.forEach { assertSame(analyticsManager, it) }
    }

    @Test
    fun `when an analytics manager is given, then the payment components of every controller share it`() {
        val analyticsManager = TestAnalyticsManager()
        val receivedAnalyticsManagers = mutableListOf<AnalyticsManager>()
        PaymentMethodProvider.register(
            PaymentMethodType(TEST_PAYMENT_METHOD_TYPE),
            object : PaymentComponentFactory<PaymentComponent> {
                override fun create(
                    paymentMethod: RegularPaymentMethodResponse,
                    coroutineScope: CoroutineScope,
                    analyticsManager: AnalyticsManager,
                    sdkDataProvider: SdkDataProvider,
                    params: CheckoutParams,
                    additionalCallbacks: Set<CheckoutAdditionalCallback>,
                ): PaymentComponent {
                    receivedAnalyticsManagers += analyticsManager
                    return TestPaymentComponent()
                }
            },
        )
        val factory = CheckoutControllerFactory(analyticsManager)

        createAdvancedController(factory)
        createAdvancedController(factory)

        assertEquals(2, receivedAnalyticsManagers.size)
        receivedAnalyticsManagers.forEach { assertSame(analyticsManager, it) }
    }

    @Test
    fun `when no analytics manager is given, then every controller creates its own`() {
        val receivedAnalyticsManagers = mutableListOf<AnalyticsManager>()
        PaymentMethodProvider.register(
            PaymentMethodType(TEST_PAYMENT_METHOD_TYPE),
            object : PaymentComponentFactory<PaymentComponent> {
                override fun create(
                    paymentMethod: RegularPaymentMethodResponse,
                    coroutineScope: CoroutineScope,
                    analyticsManager: AnalyticsManager,
                    sdkDataProvider: SdkDataProvider,
                    params: CheckoutParams,
                    additionalCallbacks: Set<CheckoutAdditionalCallback>,
                ): PaymentComponent {
                    receivedAnalyticsManagers += analyticsManager
                    return TestPaymentComponent()
                }
            },
        )
        val factory = CheckoutControllerFactory()

        createAdvancedController(factory)
        createAdvancedController(factory)

        val (firstAnalyticsManager, secondAnalyticsManager) = receivedAnalyticsManagers
        assertNotSame(firstAnalyticsManager, secondAnalyticsManager)
    }

    @Test
    fun `when creation throws InvalidConfigurationError, then CheckoutException with INVALID_CONFIGURATION is thrown`() {
        registerThrowingFactory(InvalidConfigurationError("missing merchant account"))

        val exception = assertThrows(CheckoutException::class.java) {
            createAdvancedController()
        }

        assertEquals(CheckoutError.ErrorCode.INVALID_CONFIGURATION, exception.error.code)
        assertEquals("missing merchant account", exception.error.message)
    }

    @Test
    fun `when creation throws GenericError, then CheckoutException with GENERIC is thrown`() {
        registerThrowingFactory(GenericError("something went wrong"))

        val exception = assertThrows(CheckoutException::class.java) {
            createAdvancedController()
        }

        assertEquals(CheckoutError.ErrorCode.GENERIC, exception.error.code)
        assertEquals("something went wrong", exception.error.message)
    }

    @Test
    fun `when creation throws a non internal error, then it is not converted`() {
        registerThrowingFactory(IllegalArgumentException("Incorrect paymentMethod"))

        assertThrows(IllegalArgumentException::class.java) {
            createAdvancedController()
        }
    }

    @Test
    fun `when created with a regular payment method from the advanced context, then its response creates the component`() {
        val receivedPaymentMethods = registerCapturingFactory()
        val failures = mutableListOf<CheckoutError>()
        val context = advancedContext()

        CheckoutControllerFactory().create(
            paymentMethod = context.paymentMethods.regular.single(),
            context = context,
            callbacks = advancedCallbacks(onFailure = { failures += it }),
            coroutineScope = coroutineScope,
        )

        assertEquals(listOf(TEST_PAYMENT_METHOD_RESPONSE), receivedPaymentMethods)
        assertEquals(emptyList<CheckoutError>(), failures)
    }

    @Test
    fun `when created with a regular payment method from the sessions context, then its response creates the component`() {
        val receivedPaymentMethods = registerCapturingFactory()
        val context = sessionsContext()

        CheckoutControllerFactory().create(
            paymentMethod = context.paymentMethods.regular.single(),
            context = context,
            callbacks = SessionCheckoutCallbacks(onAction = {}, onComplete = {}, onFailure = {}),
            coroutineScope = coroutineScope,
        )

        assertEquals(listOf(TEST_PAYMENT_METHOD_RESPONSE), receivedPaymentMethods)
    }

    @Test
    fun `when created with a stored payment method from the context, then its response creates the component`() {
        val receivedStoredPaymentMethods = mutableListOf<StoredPaymentMethodResponse>()
        PaymentMethodProvider.register(
            PaymentMethodType(TEST_PAYMENT_METHOD_TYPE),
            object : StoredPaymentComponentFactory<PaymentComponent> {
                override fun create(
                    storedPaymentMethod: StoredPaymentMethodResponse,
                    coroutineScope: CoroutineScope,
                    analyticsManager: AnalyticsManager,
                    sdkDataProvider: SdkDataProvider,
                    params: CheckoutParams,
                ): PaymentComponent {
                    receivedStoredPaymentMethods += storedPaymentMethod
                    return TestPaymentComponent()
                }
            },
        )
        val context = advancedContext()

        CheckoutControllerFactory().create(
            paymentMethod = context.paymentMethods.stored.single(),
            context = context,
            callbacks = advancedCallbacks(),
            coroutineScope = coroutineScope,
        )

        assertEquals(listOf(TEST_STORED_PAYMENT_METHOD_RESPONSE), receivedStoredPaymentMethods)
    }

    @Test
    fun `when created with a payment method that is not in the context, then onFailure is called`() {
        val receivedPaymentMethods = registerCapturingFactory()
        val failures = mutableListOf<CheckoutError>()
        val paymentMethod = advancedContext().paymentMethods.regular.single()

        CheckoutControllerFactory().create(
            paymentMethod = paymentMethod,
            context = advancedContext(PaymentMethodsResponse()),
            callbacks = advancedCallbacks(onFailure = { failures += it }),
            coroutineScope = coroutineScope,
        )

        assertEquals(emptyList<RegularPaymentMethodResponse>(), receivedPaymentMethods)
        assertEquals(CheckoutError.ErrorCode.PAYMENT_METHOD_FAILURE, failures.single().code)
    }

    private fun registerCapturingFactory(): List<RegularPaymentMethodResponse> {
        val receivedPaymentMethods = mutableListOf<RegularPaymentMethodResponse>()
        PaymentMethodProvider.register(
            PaymentMethodType(TEST_PAYMENT_METHOD_TYPE),
            object : PaymentComponentFactory<PaymentComponent> {
                override fun create(
                    paymentMethod: RegularPaymentMethodResponse,
                    coroutineScope: CoroutineScope,
                    analyticsManager: AnalyticsManager,
                    sdkDataProvider: SdkDataProvider,
                    params: CheckoutParams,
                    additionalCallbacks: Set<CheckoutAdditionalCallback>,
                ): PaymentComponent {
                    receivedPaymentMethods += paymentMethod
                    return TestPaymentComponent()
                }
            },
        )
        return receivedPaymentMethods
    }

    private fun advancedContext(
        paymentMethods: PaymentMethodsResponse = PaymentMethodsResponse(
            paymentMethods = listOf(TEST_PAYMENT_METHOD_RESPONSE),
            storedPaymentMethods = listOf(TEST_STORED_PAYMENT_METHOD_RESPONSE),
        ),
    ) = CheckoutContext.Advanced(
        paymentMethodsResponse = paymentMethods,
        checkoutConfiguration = createConfiguration(),
        checkoutAttemptId = "",
        publicKey = null,
    )

    private fun sessionsContext() = CheckoutContext.Sessions(
        checkoutSession = CheckoutSession(
            sessionSetupResponse = SessionSetupResponse(
                id = "test_session_id",
                sessionData = "test_session_data",
                amount = null,
                expiresAt = "2026-12-31T23:59:59Z",
                paymentMethods = PaymentMethodsResponse(paymentMethods = listOf(TEST_PAYMENT_METHOD_RESPONSE)),
                returnUrl = null,
                configuration = null,
                shopperLocale = null,
            ),
            order = null,
            environment = Environment.TEST,
            clientKey = TEST_CLIENT_KEY,
        ),
        checkoutConfiguration = createConfiguration(),
        checkoutAttemptId = "",
        publicKey = null,
    )

    private fun createConfiguration() = CheckoutConfiguration(
        environment = Environment.TEST,
        clientKey = TEST_CLIENT_KEY,
        shopperLocale = Locale.US,
    )

    private fun advancedCallbacks(onFailure: (CheckoutError) -> Unit = {}) = AdvancedCheckoutCallbacks(
        onSubmit = { SubmitResult.Completion("Authorised") },
        onAction = {},
        onAdditionalDetails = { AdditionalDetailsResult.Completion("Authorised") },
        onFailure = onFailure,
    )

    private fun createAdvancedController(
        factory: CheckoutControllerFactory = CheckoutControllerFactory(),
    ): CheckoutController {
        val context = CheckoutContext.Advanced(
            paymentMethodsResponse = PaymentMethodsResponse(
                paymentMethods = listOf(
                    GenericPaymentMethodResponse(id = "test-id", type = TEST_PAYMENT_METHOD_TYPE, name = "Test"),
                ),
            ),
            checkoutConfiguration = CheckoutConfiguration(
                environment = Environment.TEST,
                clientKey = TEST_CLIENT_KEY,
                shopperLocale = Locale.US,
            ),
            checkoutAttemptId = "",
            publicKey = null,
        )
        return factory.create(
            paymentMethod = context.paymentMethods.regular.single(),
            context = context,
            callbacks = AdvancedCheckoutCallbacks(
                onSubmit = { SubmitResult.Completion("Authorised") },
                onAction = {},
                onAdditionalDetails = { AdditionalDetailsResult.Completion("Authorised") },
                onFailure = {},
            ),
            coroutineScope = coroutineScope,
        )
    }

    private fun createActionOnlyController(
        factory: CheckoutControllerFactory = CheckoutControllerFactory(),
    ) = factory.create(
        context = CheckoutContext.ActionOnly(
            action = TestAction(type = TEST_ACTION_TYPE),
            checkoutConfiguration = CheckoutConfiguration(
                environment = Environment.TEST,
                clientKey = TEST_CLIENT_KEY,
                shopperLocale = Locale.US,
            ),
            checkoutAttemptId = "",
            publicKey = null,
        ),
        callbacks = ActionOnlyCheckoutCallbacks(
            onAdditionalDetails = { AdditionalDetailsResult.Completion("Authorised") },
            onFailure = {},
        ),
        coroutineScope = coroutineScope,
    )

    private fun registerThrowingFactory(throwable: Throwable) {
        PaymentMethodProvider.register(
            PaymentMethodType(TEST_PAYMENT_METHOD_TYPE),
            object : PaymentComponentFactory<PaymentComponent> {
                override fun create(
                    paymentMethod: RegularPaymentMethodResponse,
                    coroutineScope: CoroutineScope,
                    analyticsManager: AnalyticsManager,
                    sdkDataProvider: SdkDataProvider,
                    params: CheckoutParams,
                    additionalCallbacks: Set<CheckoutAdditionalCallback>,
                ): PaymentComponent = throw throwable
            },
        )
    }

    companion object {
        private const val TEST_PAYMENT_METHOD_TYPE = "test_payment_method"
        private val TEST_ACTION_TYPE = ActionType("test_action")
        private const val TEST_CLIENT_KEY = "test_qwertyuiopasdfghjklzxcvbnmqwerty"
        private val TEST_PAYMENT_METHOD_RESPONSE = GenericPaymentMethodResponse(
            id = "test-id",
            type = TEST_PAYMENT_METHOD_TYPE,
            name = "Test",
        )
        private val TEST_STORED_PAYMENT_METHOD_RESPONSE = StoredUnsupportedPaymentMethodResponse(
            type = TEST_PAYMENT_METHOD_TYPE,
            name = "Test",
            id = "test_stored_id",
            supportedShopperInteractions = emptyList(),
        )
    }
}
