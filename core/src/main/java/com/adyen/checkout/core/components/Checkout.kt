/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 8/4/2025.
 */

package com.adyen.checkout.core.components

import com.adyen.checkout.core.action.data.Action
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.internal.CheckoutParamsFactory
import com.adyen.checkout.core.common.internal.helper.AdyenLogDispatcher
import com.adyen.checkout.core.components.Checkout.setup
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.internal.CheckoutInitializer
import com.adyen.checkout.core.components.internal.PaymentMethodProvider
import com.adyen.checkout.core.components.internal.PaymentMethodResolver
import com.adyen.checkout.core.components.internal.validate
import com.adyen.checkout.core.components.paymentmethod.PaymentMethod
import com.adyen.checkout.core.components.paymentmethod.StoredPaymentMethod
import com.adyen.checkout.core.error.CheckoutError
import com.adyen.checkout.core.sessions.SessionResponse

/**
 * Entry point to set up a checkout and to configure SDK-wide settings such as logging.
 *
 * Use one of the [setup] methods to initialize the SDK for a specific integration flow and obtain a
 * [CheckoutContext] that can then be passed to a [CheckoutController].
 */
object Checkout {

    /**
     * Sets up a checkout using the sessions flow.
     *
     * You only need to integrate with the `/sessions` endpoint to create a session and the SDK will
     * automatically handle the rest of the payment flow.
     *
     * @param sessionResponse The response of the `/sessions` endpoint, deserialized into a [SessionResponse].
     * @param configuration The [CheckoutConfiguration] to use for this checkout.
     * @return A [Result.Success] with a [CheckoutContext.Sessions] on success, or a [Result.Error] on failure.
     */
    suspend fun setup(
        sessionResponse: SessionResponse,
        configuration: CheckoutConfiguration,
    ): Result<CheckoutContext.Sessions> {
        configuration.validate()?.let { error ->
            return Result.Error(error)
        }

        val initializationData = CheckoutInitializer.initialize(
            checkoutConfiguration = configuration,
            sessionResponse = sessionResponse,
        )

        return when {
            initializationData.checkoutSession == null -> Result.Error(
                CheckoutError(
                    code = CheckoutError.ErrorCode.SESSION_SETUP_FAILURE,
                    message = "Failed to initialize sessions.",
                ),
            )

            else -> Result.Success(
                checkoutContext = CheckoutContext.Sessions(
                    checkoutSession = initializationData.checkoutSession,
                    checkoutConfiguration = configuration,
                    checkoutAttemptId = initializationData.checkoutAttemptId,
                    publicKey = initializationData.publicKey,
                ),
            )
        }
    }

    /**
     * Sets up a checkout using the advanced flow.
     *
     * With the advanced flow you make the network calls to the Checkout API yourself, through the callbacks
     * provided to the [CheckoutController].
     *
     * @param paymentMethods The available payment methods, from the `/paymentMethods` endpoint.
     * @param configuration The [CheckoutConfiguration] to use for this checkout.
     * @return A [Result.Success] with a [CheckoutContext.Advanced] on success, or a [Result.Error] on failure.
     */
    suspend fun setup(
        paymentMethods: PaymentMethodsResponse,
        configuration: CheckoutConfiguration,
    ): Result<CheckoutContext.Advanced> {
        configuration.validate()?.let { error ->
            return Result.Error(error)
        }

        val initializationData = CheckoutInitializer.initialize(
            checkoutConfiguration = configuration,
            sessionResponse = null,
        )

        return Result.Success(
            CheckoutContext.Advanced(
                paymentMethodsResponse = paymentMethods,
                checkoutConfiguration = configuration,
                checkoutAttemptId = initializationData.checkoutAttemptId,
                publicKey = initializationData.publicKey,
            ),
        )
    }

    /**
     * Sets up a checkout that only handles an action, without collecting payment details first.
     *
     * @param action The [Action] to be handled.
     * @param configuration The [CheckoutConfiguration] to use for this checkout.
     * @return A [Result.Success] with a [CheckoutContext.ActionOnly] on success, or a [Result.Error] on failure.
     */
    suspend fun setup(
        action: Action,
        configuration: CheckoutConfiguration,
    ): Result<CheckoutContext.ActionOnly> {
        configuration.validate()?.let { error ->
            return Result.Error(error)
        }

        val initializationData = CheckoutInitializer.initialize(
            checkoutConfiguration = configuration,
            sessionResponse = null,
        )

        return Result.Success(
            CheckoutContext.ActionOnly(
                action = action,
                checkoutConfiguration = configuration,
                checkoutAttemptId = initializationData.checkoutAttemptId,
                publicKey = initializationData.publicKey,
            ),
        )
    }

    /**
     * Checks whether a payment method can be used in the current environment.
     *
     * The payment method is resolved from the [context] by its [type], as returned by the
     * `/paymentMethods` or `/sessions` endpoint. Some payment methods depend on device
     * capabilities, installed apps or SDK configuration to work (for example Google Pay requires a
     * passing `isReadyToPay` check). Payment methods that have no environment requirements are
     * always available.
     *
     * This method never throws. It returns `false` when the payment method is not part of the
     * [context], when its module is not included in the integration, or when its availability
     * check fails.
     *
     * @param type The type of the payment method, e.g. `"googlepay"`.
     * @param context The [CheckoutContext] created by one of the [setup] methods.
     * @return `true` when the payment method can be used, `false` otherwise.
     */
    suspend fun isPaymentMethodAvailable(
        type: String,
        context: CheckoutContext,
    ): Boolean {
        val paymentMethod = PaymentMethodResolver.resolve(CheckoutTarget.PaymentMethod(type), context) ?: return false
        val params = CheckoutParamsFactory().create(context)
        return PaymentMethodProvider.isAvailable(paymentMethod, params)
    }

    /**
     * Checks whether a payment method can be used in the current environment.
     *
     * Some payment methods depend on device capabilities, installed apps or SDK configuration to work (for example
     * Google Pay requires a passing `isReadyToPay` check). Payment methods that have no environment requirements are
     * always available. A [StoredPaymentMethod] is available when the module that supports its type is included in
     * the integration.
     *
     * This method never throws. It returns `false` when [paymentMethod] is not part of the [context], when its
     * module is not included in the integration, or when its availability check fails.
     *
     * @param paymentMethod The [PaymentMethod] to check, taken from the [CheckoutContext.paymentMethods] of
     * [context].
     * @param context The [CheckoutContext] created by one of the [setup] methods.
     * @return `true` when the payment method can be used, `false` otherwise.
     */
    suspend fun isPaymentMethodAvailable(
        paymentMethod: PaymentMethod,
        context: CheckoutContext,
    ): Boolean {
        return when (val response = PaymentMethodResolver.resolve(paymentMethod, context)) {
            is RegularPaymentMethodResponse -> {
                PaymentMethodProvider.isAvailable(response, CheckoutParamsFactory().create(context))
            }

            is StoredPaymentMethodResponse -> PaymentMethodProvider.isAvailable(response)
            else -> false
        }
    }

    /**
     * Sets the minimum [CheckoutLogLevel] to be logged. Messages below this level are ignored.
     *
     * The default is [CheckoutLogLevel.OFF], so nothing is logged unless a level is set.
     *
     * [CheckoutLogLevel.DEBUG] and [CheckoutLogLevel.VERBOSE] can include sensitive data: [CheckoutLogLevel.DEBUG] logs
     * redirect URLs and redirect results, and [CheckoutLogLevel.VERBOSE] also logs request and response bodies and
     * response headers. Only use these levels during development.
     *
     * @param level The minimum level to be logged.
     */
    @JvmStatic
    fun setLogLevel(level: CheckoutLogLevel) {
        AdyenLogDispatcher.logLevel = level
    }

    /**
     * The result of a [setup] call.
     */
    sealed interface Result<T : CheckoutContext> {
        /**
         * The setup succeeded.
         *
         * @param checkoutContext The resulting [CheckoutContext] to pass to a [CheckoutController].
         */
        data class Success<T : CheckoutContext>(val checkoutContext: T) : Result<T>

        /**
         * The setup failed.
         *
         * @param error The [CheckoutError] describing what went wrong.
         */
        data class Error<T : CheckoutContext>(val error: CheckoutError) : Result<T>
    }
}
