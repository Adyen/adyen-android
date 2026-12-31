/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 18/7/2025.
 */

package com.adyen.checkout.core.components.internal

import com.adyen.checkout.core.analytics.internal.AnalyticsManager
import com.adyen.checkout.core.analytics.internal.TestAnalyticsManager
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.components.CheckoutAdditionalCallback
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredBLIKPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.UnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.internal.data.provider.DefaultSdkDataProvider
import com.adyen.checkout.core.components.internal.data.provider.SdkDataProvider
import com.adyen.checkout.core.components.internal.ui.GenericPaymentComponent
import com.adyen.checkout.core.components.internal.ui.PaymentComponent
import com.adyen.checkout.core.components.internal.ui.TestPaymentComponent
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertInstanceOf
import org.junit.jupiter.api.assertNull
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@ExtendWith(MockitoExtension::class)
internal class PaymentMethodProviderTest {

    private val component = TestPaymentComponent()
    private val factory = generateFactory(
        paymentComponent = component,
    )

    private val storedFactory = generateStoredFactory(
        paymentComponent = component,
    )

    @BeforeEach
    fun setUp() {
        PaymentMethodProvider.clear()
    }

    @Test
    fun `when register is called concurrently from multiple threads, then provider should not lose any data`() {
        val threadCount = 10
        val registrationsPerThread = 100
        val totalRegistrations = threadCount * registrationsPerThread
        val executor = Executors.newFixedThreadPool(threadCount)

        // Submit all registration tasks to the thread pool
        for (i in 0 until totalRegistrations) {
            executor.submit {
                PaymentMethodProvider.register(PaymentMethodType("test_method_$i"), factory)
            }
        }

        // Wait for all tasks to complete
        executor.shutdown()
        // Giving it a generous timeout to finish all tasks
        val completed = executor.awaitTermination(5, TimeUnit.SECONDS)
        assertTrue(completed, "Executor tasks did not complete in time.")
        assertEquals(totalRegistrations, PaymentMethodProvider.getFactoriesCount())
    }

    @Test
    fun `when register for stored is called concurrently from multiple threads, then provider should not lose any data`() {
        val threadCount = 10
        val registrationsPerThread = 100
        val totalRegistrations = threadCount * registrationsPerThread
        val executor = Executors.newFixedThreadPool(threadCount)

        // Submit all registration tasks to the thread pool
        for (i in 0 until totalRegistrations) {
            executor.submit {
                PaymentMethodProvider.register(PaymentMethodType("test_method_$i"), storedFactory)
            }
        }

        // Wait for all tasks to complete
        executor.shutdown()
        // Giving it a generous timeout to finish all tasks
        val completed = executor.awaitTermination(5, TimeUnit.SECONDS)
        assertTrue(completed, "Executor tasks did not complete in time.")
        assertEquals(totalRegistrations, PaymentMethodProvider.getStoredFactoriesCount())
    }

    @Test
    fun `when register is called with an existing txVariant, then the factory is overwritten`() =
        runTest {
            val secondaryComponent = TestPaymentComponent()
            val secondaryFactory = generateFactory(
                paymentComponent = secondaryComponent,
            )

            PaymentMethodProvider.register(PaymentMethodType("txVariant"), factory)
            PaymentMethodProvider.register(PaymentMethodType("txVariant"), secondaryFactory)

            val actualComponent = PaymentMethodProvider.getPaymentComponent(
                paymentMethod = GenericPaymentMethodResponse(id = "name-id", type = "txVariant", name = "name"),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                sdkDataProvider = generateSdkDataProvider(),
                params = generateCheckoutParams(),
                additionalCallbacks = emptySet(),
            )
            assertEquals(1, PaymentMethodProvider.getFactoriesCount())
            assertEquals(secondaryComponent, actualComponent)
            assertNotSame(component, actualComponent)
        }

    @Test
    fun `when register is called with an existing stored txVariant, then the factory is overwritten`() =
        runTest {
            val secondaryComponent = TestPaymentComponent()
            val secondaryFactory = generateStoredFactory(
                paymentComponent = secondaryComponent,
            )

            PaymentMethodProvider.register(PaymentMethodType("txVariant"), storedFactory)
            PaymentMethodProvider.register(PaymentMethodType("txVariant"), secondaryFactory)

            val actualComponent = PaymentMethodProvider.getStoredPaymentComponent(
                storedPaymentMethod = StoredBLIKPaymentMethodResponse(
                    type = "txVariant",
                    name = "name",
                    id = "test_id",
                    supportedShopperInteractions = emptyList(),
                ),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                sdkDataProvider = generateSdkDataProvider(),
                params = generateCheckoutParams(),
            )
            assertEquals(1, PaymentMethodProvider.getStoredFactoriesCount())
            assertEquals(secondaryComponent, actualComponent)
            assertNotSame(component, actualComponent)
        }

    @Test
    fun `when register is called for different txVariants, then all factories are stored`() {
        PaymentMethodProvider.register(PaymentMethodType("txVariant_one"), factory)
        PaymentMethodProvider.register(PaymentMethodType("txVariant_two"), factory)

        assertEquals(2, PaymentMethodProvider.getFactoriesCount())
    }

    @Test
    fun `when register for stored is called for different txVariants, then all factories are stored`() {
        PaymentMethodProvider.register(PaymentMethodType("txVariant_one"), storedFactory)
        PaymentMethodProvider.register(PaymentMethodType("txVariant_two"), storedFactory)

        assertEquals(2, PaymentMethodProvider.getStoredFactoriesCount())
    }

    @Test
    fun `when get is called for a registered factory, then the correct component is returned`() =
        runTest {
            PaymentMethodProvider.register(PaymentMethodType("txVariant"), factory)

            val actualComponent = PaymentMethodProvider.getPaymentComponent(
                paymentMethod = GenericPaymentMethodResponse(id = "name-id", type = "txVariant", name = "name"),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                sdkDataProvider = generateSdkDataProvider(),
                params = generateCheckoutParams(),
                additionalCallbacks = emptySet(),
            )
            assertEquals(1, PaymentMethodProvider.getFactoriesCount())
            assertSame(component, actualComponent)
        }

    @Test
    fun `when get is called for a registered stored factory, then the correct component is returned`() =
        runTest {
            PaymentMethodProvider.register(PaymentMethodType("txVariant"), storedFactory)

            val actualComponent = PaymentMethodProvider.getStoredPaymentComponent(
                storedPaymentMethod = StoredBLIKPaymentMethodResponse(
                    type = "txVariant",
                    name = "name",
                    id = "test_id",
                    supportedShopperInteractions = emptyList(),
                ),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                sdkDataProvider = generateSdkDataProvider(),
                params = generateCheckoutParams(),
            )
            assertEquals(1, PaymentMethodProvider.getStoredFactoriesCount())
            assertSame(component, actualComponent)
        }

    @Test
    fun `when get is called for an unregistered and unknown payment method, then GenericPaymentComponent is returned`() =
        runTest {
            val actualComponent = PaymentMethodProvider.getPaymentComponent(
                paymentMethod = GenericPaymentMethodResponse(
                    id = "name-id",
                    type = "unregistered_txVariant",
                    name = "name",
                ),
                // The component keeps its view state alive in this scope, so it has to be one that the test cancels
                coroutineScope = backgroundScope,
                analyticsManager = TestAnalyticsManager(),
                sdkDataProvider = generateSdkDataProvider(),
                params = generateCheckoutParams(),
                additionalCallbacks = emptySet(),
            )
            assertInstanceOf<GenericPaymentComponent>(actualComponent)
        }

    @Test
    fun `when get is called for an unregistered and unsupported payment method, then null is returned`() =
        runTest {
            val actualComponent = PaymentMethodProvider.getPaymentComponent(
                paymentMethod = UnsupportedPaymentMethodResponse(
                    id = "name-id",
                    type = "unregistered_txVariant",
                    name = "name",
                ),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                sdkDataProvider = generateSdkDataProvider(),
                params = generateCheckoutParams(),
                additionalCallbacks = emptySet(),
            )
            assertNull(actualComponent)
        }

    @Test
    fun `when get is called for an unregistered stored factory, then null is returned`() = runTest {
        val actualComponent = PaymentMethodProvider.getStoredPaymentComponent(
            storedPaymentMethod = StoredBLIKPaymentMethodResponse(
                type = "unregistered_txVariant",
                name = "name",
                id = "test_id",
                supportedShopperInteractions = emptyList(),
            ),
            coroutineScope = this,
            analyticsManager = TestAnalyticsManager(),
            sdkDataProvider = generateSdkDataProvider(),
            params = generateCheckoutParams(),
        )
        assertNull(actualComponent)
    }

    @Test
    fun `when isAvailable is called for a check returning true, then true is returned`() = runTest {
        PaymentMethodProvider.register(
            PaymentMethodType("txVariant"),
            generateFactoryWithAvailabilityCheck(isAvailable = true),
        )

        val result = PaymentMethodProvider.isAvailable(
            paymentMethod = GenericPaymentMethodResponse(id = "name-id", type = "txVariant", name = "name"),
            params = generateCheckoutParams(),
        )

        assertTrue(result)
    }

    @Test
    fun `when isAvailable is called for a check returning false, then false is returned`() = runTest {
        PaymentMethodProvider.register(
            PaymentMethodType("txVariant"),
            generateFactoryWithAvailabilityCheck(isAvailable = false),
        )

        val result = PaymentMethodProvider.isAvailable(
            paymentMethod = GenericPaymentMethodResponse(id = "name-id", type = "txVariant", name = "name"),
            params = generateCheckoutParams(),
        )

        assertFalse(result)
    }

    @Test
    fun `when isAvailable is called for a check throwing an exception, then false is returned`() = runTest {
        PaymentMethodProvider.register(
            PaymentMethodType("txVariant"),
            generateFactoryWithAvailabilityCheck(error = RuntimeException("check failed")),
        )

        val result = PaymentMethodProvider.isAvailable(
            paymentMethod = GenericPaymentMethodResponse(id = "name-id", type = "txVariant", name = "name"),
            params = generateCheckoutParams(),
        )

        assertFalse(result)
    }

    @Test
    fun `when isAvailable is called for a factory without a check, then true is returned`() = runTest {
        PaymentMethodProvider.register(PaymentMethodType("txVariant"), factory)

        val result = PaymentMethodProvider.isAvailable(
            paymentMethod = GenericPaymentMethodResponse(id = "name-id", type = "txVariant", name = "name"),
            params = generateCheckoutParams(),
        )

        assertTrue(result)
    }

    @Test
    fun `when isAvailable is called for an unregistered generic payment method, then true is returned`() = runTest {
        val result = PaymentMethodProvider.isAvailable(
            paymentMethod = GenericPaymentMethodResponse(
                id = "name-id",
                type = "unregistered_txVariant",
                name = "name",
            ),
            params = generateCheckoutParams(),
        )

        assertTrue(result)
    }

    @Test
    fun `when isAvailable is called for an unregistered unsupported payment method, then false is returned`() =
        runTest {
            val result = PaymentMethodProvider.isAvailable(
                paymentMethod = UnsupportedPaymentMethodResponse(
                    id = "name-id",
                    type = "unregistered_txVariant",
                    name = "name",
                ),
                params = generateCheckoutParams(),
            )

            assertFalse(result)
        }

    @Test
    fun `when isAvailable is called for a stored payment method with a registered stored factory, then true is returned`() {
        PaymentMethodProvider.register(PaymentMethodType("txVariant"), storedFactory)

        val result = PaymentMethodProvider.isAvailable(storedPaymentMethod = storedResponse(type = "txVariant"))

        assertTrue(result)
    }

    @Test
    fun `when isAvailable is called for a stored payment method without a registered stored factory, then false is returned`() {
        val result = PaymentMethodProvider.isAvailable(storedPaymentMethod = storedResponse(type = "txVariant"))

        assertFalse(result)
    }

    @Test
    fun `when isAvailable is called for a stored payment method with only a regular factory, then false is returned`() {
        PaymentMethodProvider.register(PaymentMethodType("txVariant"), factory)

        val result = PaymentMethodProvider.isAvailable(storedPaymentMethod = storedResponse(type = "txVariant"))

        assertFalse(result)
    }

    @Test
    fun `when clear is called, then all factories are removed`() {
        PaymentMethodProvider.register(PaymentMethodType("txVariant_one"), factory)
        PaymentMethodProvider.register(PaymentMethodType("txVariant_two"), factory)
        PaymentMethodProvider.register(PaymentMethodType("txVariant_three"), storedFactory)
        assertEquals(2, PaymentMethodProvider.getFactoriesCount())
        assertEquals(1, PaymentMethodProvider.getStoredFactoriesCount())

        PaymentMethodProvider.clear()

        assertEquals(0, PaymentMethodProvider.getFactoriesCount())
        assertEquals(0, PaymentMethodProvider.getStoredFactoriesCount())
    }

    private fun generateFactory(paymentComponent: PaymentComponent) =
        object :
            PaymentComponentFactory<PaymentComponent> {
            override fun create(
                paymentMethod: RegularPaymentMethodResponse,
                coroutineScope: CoroutineScope,
                analyticsManager: AnalyticsManager,
                sdkDataProvider: SdkDataProvider,
                params: CheckoutParams,
                additionalCallbacks: Set<CheckoutAdditionalCallback>,
            ) = paymentComponent
        }

    private fun generateFactoryWithAvailabilityCheck(
        isAvailable: Boolean = true,
        error: Throwable? = null,
    ) = object :
        PaymentComponentFactory<PaymentComponent>,
        PaymentMethodAvailabilityCheck {
        override fun create(
            paymentMethod: RegularPaymentMethodResponse,
            coroutineScope: CoroutineScope,
            analyticsManager: AnalyticsManager,
            sdkDataProvider: SdkDataProvider,
            params: CheckoutParams,
            additionalCallbacks: Set<CheckoutAdditionalCallback>,
        ) = component

        override suspend fun isAvailable(paymentMethod: RegularPaymentMethodResponse, params: CheckoutParams): Boolean {
            error?.let { throw it }
            return isAvailable
        }
    }

    private fun generateStoredFactory(paymentComponent: PaymentComponent) =
        object :
            StoredPaymentComponentFactory<PaymentComponent> {
            override fun create(
                storedPaymentMethod: StoredPaymentMethodResponse,
                coroutineScope: CoroutineScope,
                analyticsManager: AnalyticsManager,
                sdkDataProvider: SdkDataProvider,
                params: CheckoutParams,
            ) = paymentComponent
        }

    private fun storedResponse(type: String) = StoredBLIKPaymentMethodResponse(
        type = type,
        name = "name",
        id = "test_id",
        supportedShopperInteractions = emptyList(),
    )

    private fun generateSdkDataProvider() = DefaultSdkDataProvider("test-checkout-attempt-id")

    private fun generateCheckoutParams() = CheckoutParams(
        shopperLocale = Locale.US,
        environment = Environment.TEST,
        clientKey = "test_qwertyuiopasdfgh",
        analyticsParams = AnalyticsParams(AnalyticsParamsLevel.ALL),
        amount = null,
        showSubmitButton = true,
        checkoutAttemptId = "test_checkout_attempt_id",
        publicKey = "test_publicKey",
        additionalConfigurations = emptyMap(),
        additionalSessionParams = null,
        prefillData = null,
    )
}
