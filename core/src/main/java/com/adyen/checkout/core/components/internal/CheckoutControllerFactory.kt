/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/4/2026.
 */

package com.adyen.checkout.core.components.internal

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.action.data.ActionData
import com.adyen.checkout.core.analytics.internal.AnalyticsManager
import com.adyen.checkout.core.analytics.internal.AnalyticsManagerFactory
import com.adyen.checkout.core.analytics.internal.AnalyticsSource
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.internal.CheckoutParamsFactory
import com.adyen.checkout.core.common.internal.api.HttpClientFactory
import com.adyen.checkout.core.components.ActionOnlyCheckoutCallbacks
import com.adyen.checkout.core.components.AdvancedCheckoutCallbacks
import com.adyen.checkout.core.components.CheckoutCallbacks
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.CheckoutTarget
import com.adyen.checkout.core.components.SessionCheckoutCallbacks
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodResponse
import com.adyen.checkout.core.components.internal.data.provider.DefaultSdkDataProvider
import com.adyen.checkout.core.components.paymentmethod.PaymentMethod
import com.adyen.checkout.core.error.CheckoutException
import com.adyen.checkout.core.error.internal.InternalCheckoutError
import com.adyen.checkout.core.error.toCheckoutError
import com.adyen.checkout.core.sessions.internal.DefaultSessionStateStore
import com.adyen.checkout.core.sessions.internal.data.api.SessionRepository
import com.adyen.checkout.core.sessions.internal.data.api.SessionService
import kotlinx.coroutines.CoroutineScope

/**
 * @param analyticsManager Shared by every controller this factory creates, so that a host like Drop-in makes a single
 * analytics setup call. When it is null, every controller creates its own [AnalyticsManager].
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@Suppress("TooManyFunctions")
class CheckoutControllerFactory(
    private val analyticsManager: AnalyticsManager? = null,
) {

    fun create(
        paymentMethod: PaymentMethod,
        context: CheckoutContext.Advanced,
        callbacks: AdvancedCheckoutCallbacks,
        coroutineScope: CoroutineScope,
    ): CheckoutController = createAdvanced(
        paymentMethod = PaymentMethodResolver.resolve(paymentMethod, context),
        missingPaymentMethodMessage = paymentMethod.missingPaymentMethodMessage(),
        context = context,
        callbacks = callbacks,
        coroutineScope = coroutineScope,
    )

    fun create(
        target: CheckoutTarget,
        context: CheckoutContext.Advanced,
        callbacks: AdvancedCheckoutCallbacks,
        coroutineScope: CoroutineScope,
    ): CheckoutController = createAdvanced(
        paymentMethod = PaymentMethodResolver.resolve(target, context),
        missingPaymentMethodMessage = target.missingPaymentMethodMessage(),
        context = context,
        callbacks = callbacks,
        coroutineScope = coroutineScope,
    )

    fun create(
        paymentMethod: PaymentMethod,
        context: CheckoutContext.Sessions,
        callbacks: SessionCheckoutCallbacks,
        coroutineScope: CoroutineScope,
    ): CheckoutController = createSessions(
        paymentMethod = PaymentMethodResolver.resolve(paymentMethod, context),
        missingPaymentMethodMessage = paymentMethod.missingPaymentMethodMessage(),
        context = context,
        callbacks = callbacks,
        coroutineScope = coroutineScope,
    )

    fun create(
        target: CheckoutTarget,
        context: CheckoutContext.Sessions,
        callbacks: SessionCheckoutCallbacks,
        coroutineScope: CoroutineScope,
    ): CheckoutController = createSessions(
        paymentMethod = PaymentMethodResolver.resolve(target, context),
        missingPaymentMethodMessage = target.missingPaymentMethodMessage(),
        context = context,
        callbacks = callbacks,
        coroutineScope = coroutineScope,
    )

    private fun createAdvanced(
        paymentMethod: PaymentMethodResponse?,
        missingPaymentMethodMessage: String,
        context: CheckoutContext.Advanced,
        callbacks: AdvancedCheckoutCallbacks,
        coroutineScope: CoroutineScope,
    ): CheckoutController = runCatchingCreation {
        val componentRequestDispatcher = AdvancedComponentRequestDispatcher(callbacks)
        createFullCheckoutController(
            paymentMethod = paymentMethod,
            missingPaymentMethodMessage = missingPaymentMethodMessage,
            checkoutParams = CheckoutParamsFactory().create(context),
            callbacks = callbacks,
            componentRequestDispatcher = componentRequestDispatcher,
            coroutineScope = coroutineScope,
        )
    }

    private fun createSessions(
        paymentMethod: PaymentMethodResponse?,
        missingPaymentMethodMessage: String,
        context: CheckoutContext.Sessions,
        callbacks: SessionCheckoutCallbacks,
        coroutineScope: CoroutineScope,
    ): CheckoutController = runCatchingCreation {
        val checkoutParams = CheckoutParamsFactory().create(context)
        val componentRequestDispatcher = createSessionComponentRequestDispatcher(
            context = context,
            checkoutParams = checkoutParams,
            callbacks = callbacks,
        )
        createFullCheckoutController(
            paymentMethod = paymentMethod,
            missingPaymentMethodMessage = missingPaymentMethodMessage,
            checkoutParams = checkoutParams,
            callbacks = callbacks,
            componentRequestDispatcher = componentRequestDispatcher,
            coroutineScope = coroutineScope,
        )
    }

    fun create(
        context: CheckoutContext.ActionOnly,
        callbacks: ActionOnlyCheckoutCallbacks,
        coroutineScope: CoroutineScope,
    ): CheckoutController = runCatchingCreation {
        val checkoutParams = CheckoutParamsFactory().create(context)
        // TODO - what should be the payment method type for action only?
        val analyticsManager = createAnalyticsManager(
            checkoutParams = checkoutParams,
            paymentMethodType = "NONE",
            coroutineScope = coroutineScope,
        )
        val componentRequestDispatcher = ActionOnlyComponentRequestDispatcher(callbacks)
        val actionHandler = createActionHandler(
            componentRequestDispatcher = componentRequestDispatcher,
            coroutineScope = coroutineScope,
            analyticsManager = analyticsManager,
            params = checkoutParams,
            onAction = {},
        )
        val flow = ActionOnlyCheckoutFlow(
            action = context.action,
            actionHandler = actionHandler,
        )
        CheckoutController(
            flow = flow,
            environment = checkoutParams.environment,
            shopperLocale = checkoutParams.shopperLocale,
        )
    }

    /**
     * Runs the controller creation, converting any [InternalCheckoutError] that escapes into the
     * public [CheckoutException].
     *
     * Only [InternalCheckoutError] is caught on purpose. Programming errors and broken invariants
     * are expected to fail fast so that they surface as bugs instead of being reported as checkout
     * errors.
     */
    // The caught error is not swallowed, toCheckoutError() keeps it as the cause of the thrown exception.
    @Suppress("SwallowedException")
    private inline fun <T> runCatchingCreation(block: () -> T): T = try {
        block()
    } catch (e: InternalCheckoutError) {
        throw CheckoutException(e.toCheckoutError())
    }

    @Suppress("LongParameterList")
    private fun createFullCheckoutController(
        paymentMethod: PaymentMethodResponse?,
        missingPaymentMethodMessage: String,
        checkoutParams: CheckoutParams,
        callbacks: CheckoutCallbacks,
        componentRequestDispatcher: SubmittableComponentRequestDispatcher,
        coroutineScope: CoroutineScope,
    ): CheckoutController {
        if (paymentMethod == null) {
            return createFailedCheckoutController(
                errorMessage = missingPaymentMethodMessage,
                componentRequestDispatcher = componentRequestDispatcher,
                checkoutParams = checkoutParams,
            )
        }

        val analyticsManager = createAnalyticsManager(
            checkoutParams = checkoutParams,
            paymentMethodType = paymentMethod.type,
            coroutineScope = coroutineScope,
        )
        val actionHandler = createActionHandler(
            componentRequestDispatcher = componentRequestDispatcher,
            coroutineScope = coroutineScope,
            analyticsManager = analyticsManager,
            params = checkoutParams,
            onAction = componentRequestDispatcher::action,
        )
        val sdkDataProvider = DefaultSdkDataProvider(checkoutParams.checkoutAttemptId)
        val paymentComponentResult = PaymentComponentResolver.resolve(
            paymentMethod = paymentMethod,
            callbacks = callbacks,
            coroutineScope = coroutineScope,
            analyticsManager = analyticsManager,
            sdkDataProvider = sdkDataProvider,
            checkoutParams = checkoutParams,
        )

        return when (paymentComponentResult) {
            is PaymentComponentResult.Success -> {
                val flow = FullCheckoutFlow(
                    componentRequestDispatcher = componentRequestDispatcher,
                    coroutineScope = coroutineScope,
                    paymentComponent = paymentComponentResult.component,
                    actionHandler = actionHandler,
                )

                CheckoutController(
                    flow = flow,
                    environment = checkoutParams.environment,
                    shopperLocale = checkoutParams.shopperLocale,
                )
            }

            is PaymentComponentResult.Failure -> {
                createFailedCheckoutController(
                    errorMessage = paymentComponentResult.message,
                    componentRequestDispatcher = componentRequestDispatcher,
                    checkoutParams = checkoutParams,
                )
            }
        }
    }

    private fun createAnalyticsManager(
        checkoutParams: CheckoutParams,
        paymentMethodType: String,
        coroutineScope: CoroutineScope,
    ): AnalyticsManager {
        return analyticsManager ?: AnalyticsManagerFactory().provide(
            params = checkoutParams,
            source = AnalyticsSource.PaymentComponent(paymentMethodType),
            coroutineScope = coroutineScope,
        )
    }

    private fun createSessionComponentRequestDispatcher(
        context: CheckoutContext.Sessions,
        checkoutParams: CheckoutParams,
        callbacks: SessionCheckoutCallbacks,
    ): SessionComponentRequestDispatcher {
        val httpClient = HttpClientFactory.getHttpClient(checkoutParams.environment)
        val sessionService = SessionService(httpClient)
        val sessionRepository = SessionRepository(sessionService, checkoutParams.clientKey)
        return SessionComponentRequestDispatcher(
            checkoutSession = context.checkoutSession,
            callbacks = callbacks,
            sessionRepository = sessionRepository,
            sessionStateStore = DefaultSessionStateStore,
        )
    }

    private fun createActionHandler(
        componentRequestDispatcher: ComponentRequestDispatcher,
        coroutineScope: CoroutineScope,
        analyticsManager: AnalyticsManager,
        params: CheckoutParams,
        onAction: (ActionData) -> Unit,
    ) = ActionHandler(
        componentRequestDispatcher = componentRequestDispatcher,
        coroutineScope = coroutineScope,
        analyticsManager = analyticsManager,
        params = params,
        onAction = onAction,
    )

    private fun createFailedCheckoutController(
        errorMessage: String,
        componentRequestDispatcher: ComponentRequestDispatcher,
        checkoutParams: CheckoutParams,
    ): CheckoutController {
        val flow = FailureCheckoutFlow(
            errorMessage = errorMessage,
            componentRequestDispatcher = componentRequestDispatcher,
        )
        return CheckoutController(
            flow = flow,
            environment = checkoutParams.environment,
            shopperLocale = checkoutParams.shopperLocale,
        )
    }

    private fun PaymentMethod.missingPaymentMethodMessage() =
        "Payment method '$type' with id '$id' was not found in the checkout context. " +
            "Pass a payment method from the same CheckoutContext."

    private fun CheckoutTarget.missingPaymentMethodMessage() =
        "Payment method for target '$this' was not found in the payment methods response."
}
