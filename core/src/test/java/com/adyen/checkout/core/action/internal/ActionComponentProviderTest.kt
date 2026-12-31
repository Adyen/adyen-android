/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 18/7/2025.
 */

package com.adyen.checkout.core.action.internal

import androidx.lifecycle.SavedStateHandle
import com.adyen.checkout.core.action.data.Action
import com.adyen.checkout.core.action.data.ActionType
import com.adyen.checkout.core.action.data.TestAction
import com.adyen.checkout.core.analytics.internal.AnalyticsManager
import com.adyen.checkout.core.analytics.internal.TestAnalyticsManager
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.components.internal.AnalyticsParams
import com.adyen.checkout.core.components.internal.AnalyticsParamsLevel
import com.adyen.checkout.core.error.internal.GenericError
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.junit.jupiter.MockitoExtension
import java.util.Locale
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

@ExtendWith(MockitoExtension::class)
internal class ActionComponentProviderTest {

    private val component = TestActionComponent()

    private val factory = generateFactory(
        actionComponent = component,
    )

    @BeforeEach
    fun setUp() {
        ActionComponentProvider.clear()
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
                ActionComponentProvider.register(ActionType("actionType_$i"), factory)
            }
        }

        // Wait for all tasks to complete
        executor.shutdown()
        // Giving it a generous timeout to finish all tasks
        val completed = executor.awaitTermination(5, TimeUnit.SECONDS)
        assertTrue(completed, "Executor tasks did not complete in time.")
        assertEquals(totalRegistrations, ActionComponentProvider.getFactoriesCount())
    }

    @Test
    fun `when register is called with an existing actionType, then the factory is overwritten`() =
        runTest {
            val secondaryComponent = TestActionComponent()
            val secondaryFactory = generateFactory(
                actionComponent = secondaryComponent,
            )

            ActionComponentProvider.register(ActionType("actionType"), factory)
            ActionComponentProvider.register(ActionType("actionType"), secondaryFactory)

            val actualComponent = ActionComponentProvider.get(
                action = TestAction(type = ActionType("actionType")),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                params = generateCheckoutParams(),
                savedStateHandle = SavedStateHandle(),
            )
            assertEquals(1, ActionComponentProvider.getFactoriesCount())
            assertEquals(secondaryComponent, actualComponent)
            assertNotSame(component, actualComponent)
        }

    @Test
    fun `when register is called for different actionTypes, then all factories are stored`() {
        ActionComponentProvider.register(ActionType("actionType_one"), factory)
        ActionComponentProvider.register(ActionType("actionType_two"), factory)

        assertEquals(2, ActionComponentProvider.getFactoriesCount())
    }

    @Test
    fun `when get is called for a registered factory, then the correct component is returned`() =
        runTest {
            ActionComponentProvider.register(ActionType("actionType"), factory)

            val actualComponent = ActionComponentProvider.get(
                action = TestAction(type = ActionType("actionType")),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                params = generateCheckoutParams(),
                savedStateHandle = SavedStateHandle(),
            )
            assertEquals(1, ActionComponentProvider.getFactoriesCount())
            assertSame(component, actualComponent)
        }

    @Test
    fun `when get is called for an unregistered factory, then an error is thrown`() = runTest {
        assertThrows<GenericError> {
            ActionComponentProvider.get(
                action = TestAction(type = ActionType("unregistered_actionType")),
                coroutineScope = this,
                analyticsManager = TestAnalyticsManager(),
                params = generateCheckoutParams(),
                savedStateHandle = SavedStateHandle(),
            )
        }
    }

    @Test
    fun `when clear is called, then all factories are removed`() {
        ActionComponentProvider.register(ActionType("actionType_one"), factory)
        ActionComponentProvider.register(ActionType("actionType_two"), factory)
        assertEquals(2, ActionComponentProvider.getFactoriesCount())

        ActionComponentProvider.clear()

        assertEquals(0, ActionComponentProvider.getFactoriesCount())
    }

    private fun generateFactory(actionComponent: ActionComponent) =
        object : ActionFactory<Action, ActionComponent> {
            override fun create(
                action: Action,
                coroutineScope: CoroutineScope,
                analyticsManager: AnalyticsManager,
                params: CheckoutParams,
                savedStateHandle: SavedStateHandle,
            ) = actionComponent
        }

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
