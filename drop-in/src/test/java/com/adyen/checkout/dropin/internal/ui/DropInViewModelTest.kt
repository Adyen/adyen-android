/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 26/8/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.adyen.checkout.core.analytics.internal.TestAnalyticsManager
import com.adyen.checkout.core.common.CheckoutResultCode
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.TestCheckoutContext
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.internal.CheckoutParamsFactory
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutConfigurationScope
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodTypes
import com.adyen.checkout.core.error.CheckoutError
import com.adyen.checkout.dropin.DropInResult
import com.adyen.checkout.dropin.DropInService
import com.adyen.checkout.dropin.dropIn
import com.adyen.checkout.dropin.internal.DropInResultContract
import com.adyen.checkout.dropin.internal.helper.BackStackPersister
import com.adyen.checkout.dropin.internal.helper.InMemoryBackStackPersister
import com.adyen.checkout.dropin.internal.helper.PaymentMethodSupportCheck
import com.adyen.checkout.dropin.internal.service.DropInServiceManager
import com.adyen.checkout.test.LoggingExtension
import com.adyen.checkout.test.TestDispatcherExtension
import com.adyen.checkout.test.extensions.test
import com.adyen.checkout.ui.theme.CheckoutTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(LoggingExtension::class, TestDispatcherExtension::class)
internal class DropInViewModelTest {

    private val controllerProvider = DropInControllerProvider { _, _, _ -> mock<CheckoutController>() }

    @Test
    fun `when there are no stored payment methods, then the payment method list is the starting point`() {
        val viewModel = createViewModel(storedPaymentMethods = emptyList())

        assertEquals(listOf(EmptyNavKey, PaymentMethodListNavKey), viewModel.navigator.backStack)
    }

    @Test
    fun `when there are stored payment methods, then the first one is preselected`() {
        val viewModel = createViewModel(storedPaymentMethods = listOf(storedPaymentMethod(STORED_ID)))

        assertEquals(
            listOf(EmptyNavKey, PreselectedPaymentMethodNavKey(STORED_ID)),
            viewModel.navigator.backStack,
        )
    }

    @Test
    fun `when the first stored payment method is not supported, then the first supported one is preselected`() {
        val viewModel = createViewModel(
            storedPaymentMethods = listOf(
                storedPaymentMethod("contauth-id", supportedShopperInteractions = listOf("ContAuth")),
                storedPaymentMethod(STORED_ID),
            ),
        )

        assertEquals(
            listOf(EmptyNavKey, PreselectedPaymentMethodNavKey(STORED_ID)),
            viewModel.navigator.backStack,
        )
    }

    @Test
    fun `when no stored payment method is supported, then the payment method list is the starting point`() {
        val viewModel = createViewModel(
            storedPaymentMethods = listOf(
                storedPaymentMethod(STORED_ID, supportedShopperInteractions = listOf("ContAuth")),
            ),
        )

        assertEquals(listOf(EmptyNavKey, PaymentMethodListNavKey), viewModel.navigator.backStack)
    }

    @Test
    fun `when startWithLastStoredPaymentMethod is false, then the payment method list is the starting point`() {
        val viewModel = createViewModel(
            storedPaymentMethods = listOf(storedPaymentMethod(STORED_ID)),
            configureCheckoutConfiguration = { dropIn(startWithLastStoredPaymentMethod = false) },
        )

        assertEquals(listOf(EmptyNavKey, PaymentMethodListNavKey), viewModel.navigator.backStack)
    }

    @Test
    fun `when stored payment methods are hidden, then the first one is still preselected`() {
        val viewModel = createViewModel(
            storedPaymentMethods = listOf(storedPaymentMethod(STORED_ID)),
            configureCheckoutConfiguration = { dropIn(hideStoredPaymentMethods = true) },
        )

        // Hiding stored payment methods only takes them off the list. What Drop-in opens on is the other flag's
        // business, so the two do not interfere.
        assertEquals(
            listOf(EmptyNavKey, PreselectedPaymentMethodNavKey(STORED_ID)),
            viewModel.navigator.backStack,
        )
    }

    @Test
    fun `when the back stack was restored, then no starting point is added`() {
        // A persister that already holds a back stack stands in for a recreated Drop-in.
        val persister = InMemoryBackStackPersister()
        persister.store(mutableStateListOf(EmptyNavKey, StoredPaymentMethodsNavKey))

        val viewModel = createViewModel(storedPaymentMethods = emptyList(), persister = persister)

        assertEquals(listOf(EmptyNavKey, StoredPaymentMethodsNavKey), viewModel.navigator.backStack)
    }

    @Test
    fun `when created, then the injected controller provider is exposed`() {
        val viewModel = createViewModel()

        // The payment method entries resolve their controllers through this instance.
        assertSame(controllerProvider, viewModel.controllerProvider)
    }

    @Test
    fun `when the factory creates Drop-in, then the checkout params are mapped from the checkout configuration`() {
        val factory = DropInViewModel.Factory(
            context = mock(),
            inputProvider = { createInput() },
            analyticsManagerFactory = { _, _, _ -> TestAnalyticsManager() },
        )

        val viewModel = factory.create(createInput(), SavedStateHandle(), mock())

        assertEquals(Locale.US, viewModel.checkoutParams.shopperLocale)
        assertEquals(Environment.TEST, viewModel.checkoutParams.environment)
    }

    @Test
    fun `when created without a drop-in configuration, then the drop in params have default values`() {
        val viewModel = createViewModel()

        assertEquals(
            DropInParams(
                hideStoredPaymentMethods = false,
                startWithLastStoredPaymentMethod = true,
                isRemovingStoredPaymentMethodsEnabled = false,
            ),
            viewModel.dropInParams,
        )
    }

    @Test
    fun `when created with a drop-in configuration, then the drop in params are mapped from it`() {
        val viewModel = createViewModel(
            configureCheckoutConfiguration = {
                dropIn(hideStoredPaymentMethods = true, startWithLastStoredPaymentMethod = false)
            },
        )

        assertEquals(
            DropInParams(
                hideStoredPaymentMethods = true,
                startWithLastStoredPaymentMethod = false,
                isRemovingStoredPaymentMethodsEnabled = false,
            ),
            viewModel.dropInParams,
        )
    }

    @Test
    fun `when the factory creates Drop-in, then one analytics manager is created on the scope of the view model`() {
        val analyticsManager = TestAnalyticsManager()
        val receivedParams = mutableListOf<CheckoutParams>()
        val createdScopes = mutableListOf<CoroutineScope>()
        val factory = DropInViewModel.Factory(
            context = mock(),
            inputProvider = { createInput() },
            analyticsManagerFactory = { _, checkoutParams, coroutineScope ->
                receivedParams += checkoutParams
                createdScopes += coroutineScope
                analyticsManager
            },
        )

        val viewModel = factory.create(createInput(), SavedStateHandle(), mock())

        assertEquals(1, createdScopes.size)
        assertSame(analyticsManager, viewModel.analyticsManager)
        assertSame(viewModel.checkoutParams, receivedParams.single())
        assertSame(createdScopes.single().coroutineContext[Job], viewModel.viewModelScope.coroutineContext[Job])
    }

    @Test
    fun `when a payment is completed before the result is collected, then the result is still sent`() = runTest {
        val dropInServiceManager = DropInServiceManager(DropInService::class.java)
        val viewModel = createViewModel(dropInServiceManager = dropInServiceManager)

        dropInServiceManager.onPaymentCompleted(CheckoutResultCode.AUTHORISED)

        val resultFlow = viewModel.resultFlow.test(testScheduler)
        assertEquals(listOf(DropInResult.Completed(CheckoutResultCode.AUTHORISED)), resultFlow.values)
    }

    @Test
    fun `when an error occurs before the result is collected, then the failed result is still sent`() = runTest {
        val dropInServiceManager = DropInServiceManager(DropInService::class.java)
        val viewModel = createViewModel(dropInServiceManager = dropInServiceManager)

        dropInServiceManager.onFailure(CheckoutError(code = "test", message = "Test error"))

        val resultFlow = viewModel.resultFlow.test(testScheduler)
        assertEquals(listOf(DropInResult.Failed("Test error")), resultFlow.values)
    }

    @Test
    fun `when Drop-in is closed before the result is collected, then the cancelled result is still sent`() = runTest {
        val viewModel = createViewModel()

        viewModel.navigator.back()

        val resultFlow = viewModel.resultFlow.test(testScheduler)
        assertInstanceOf(DropInResult.Cancelled::class.java, resultFlow.values.single())
    }

    @Test
    fun `when a redirect returns while an action is shown, then the return is passed on`() = runTest {
        val viewModel = createViewModel()
        viewModel.navigator.clearAndNavigateTo(ACTION_NAV_KEY)
        val intent = redirectIntent()

        viewModel.handleReturn(intent)

        val returnFlow = viewModel.returnFlow.test(testScheduler)
        assertEquals(listOf(intent), returnFlow.values)
    }

    @Test
    fun `when a redirect returns while no action is shown, then it is dropped`() = runTest {
        val viewModel = createViewModel()

        viewModel.handleReturn(redirectIntent())
        // A later action must not pick up the earlier return
        viewModel.navigator.clearAndNavigateTo(ACTION_NAV_KEY)

        val returnFlow = viewModel.returnFlow.test(testScheduler)
        assertEquals(emptyList<Intent>(), returnFlow.values)
    }

    @Test
    fun `when an intent that is not a redirect arrives, then it is dropped`() = runTest {
        val viewModel = createViewModel()
        viewModel.navigator.clearAndNavigateTo(ACTION_NAV_KEY)

        viewModel.handleReturn(redirectIntent(action = null))

        val returnFlow = viewModel.returnFlow.test(testScheduler)
        assertEquals(emptyList<Intent>(), returnFlow.values)
    }

    @Test
    fun `when a redirect without data arrives, then it is dropped`() = runTest {
        val viewModel = createViewModel()
        viewModel.navigator.clearAndNavigateTo(ACTION_NAV_KEY)

        viewModel.handleReturn(redirectIntent(data = null))

        val returnFlow = viewModel.returnFlow.test(testScheduler)
        assertEquals(emptyList<Intent>(), returnFlow.values)
    }

    private fun redirectIntent(
        action: String? = Intent.ACTION_VIEW,
        data: Uri? = mock(),
    ) = mock<Intent> {
        on { this.action } doReturn action
        on { this.data } doReturn data
    }

    private fun createInput() = DropInResultContract.Input(
        checkoutContext = TestCheckoutContext.advanced(
            paymentMethods = PaymentMethodsResponse(
                paymentMethods = listOf(
                    GenericPaymentMethodResponse(id = "cards-id", type = PaymentMethodTypes.SCHEME, name = "Cards"),
                ),
            ),
            checkoutConfiguration = CheckoutConfiguration(
                environment = Environment.TEST,
                clientKey = CLIENT_KEY,
                shopperLocale = Locale.US,
            ),
        ),
        serviceClass = DropInService::class.java,
        theme = CheckoutTheme(),
    )

    private fun createViewModel(
        storedPaymentMethods: List<StoredPaymentMethodResponse> = emptyList(),
        paymentMethods: List<RegularPaymentMethodResponse> = listOf(
            GenericPaymentMethodResponse(id = "cards-id", type = PaymentMethodTypes.SCHEME, name = "Cards"),
        ),
        persister: BackStackPersister = InMemoryBackStackPersister(),
        dropInServiceManager: DropInServiceManager = DropInServiceManager(DropInService::class.java),
        configureCheckoutConfiguration: CheckoutConfigurationScope.() -> Unit = {},
    ): DropInViewModel {
        val checkoutContext = TestCheckoutContext.advanced(
            paymentMethods = PaymentMethodsResponse(
                storedPaymentMethods = storedPaymentMethods,
                paymentMethods = paymentMethods,
            ),
            checkoutConfiguration = CheckoutConfiguration(
                environment = Environment.TEST,
                clientKey = CLIENT_KEY,
                shopperLocale = Locale.US,
                configurationBlock = configureCheckoutConfiguration,
            ),
        )

        return DropInViewModel(
            input = DropInResultContract.Input(
                checkoutContext = checkoutContext,
                serviceClass = DropInService::class.java,
                theme = CheckoutTheme(),
            ),
            checkoutParams = CheckoutParamsFactory().create(checkoutContext),
            navigator = DropInNavigator(persister),
            controllerProvider = controllerProvider,
            dropInServiceManager = dropInServiceManager,
            storedPaymentMethodRemover = { Result.success(Unit) },
            analyticsManager = TestAnalyticsManager(),
            paymentMethodSupportCheck = PaymentMethodSupportCheck(),
            coroutineScope = CoroutineScope(Dispatchers.Main),
        )
    }

    private fun storedPaymentMethod(
        id: String,
        supportedShopperInteractions: List<String> = listOf("Ecommerce"),
    ) = StoredCardPaymentMethodResponse(
        type = PaymentMethodTypes.SCHEME,
        name = "Visa",
        id = id,
        supportedShopperInteractions = supportedShopperInteractions,
        brand = "visa",
        lastFour = "1234",
        expiryMonth = "01",
        expiryYear = "2030",
        holderName = null,
        fundingSource = null,
    )

    private companion object {
        private const val STORED_ID = "stored-id-1"
        private val ACTION_NAV_KEY = ActionNavKey(
            paymentFlowType = DropInPaymentFlowType.RegularPaymentMethod(id = "regular-payment-method-id"),
            owner = ActionFlowOwner.PAYMENT_METHOD,
        )
        private const val CLIENT_KEY = "test_client_key"
    }
}
