/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 26/8/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import androidx.lifecycle.viewModelScope
import com.adyen.checkout.core.action.data.ActionData
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.data.model.Amount
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.internal.AnalyticsParams
import com.adyen.checkout.core.components.internal.AnalyticsParamsLevel
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodTypes
import com.adyen.checkout.dropin.internal.data.TestPaymentMethodRepository
import com.adyen.checkout.dropin.internal.helper.InMemoryBackStackPersister
import com.adyen.checkout.test.LoggingExtension
import com.adyen.checkout.test.TestDispatcherExtension
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertInstanceOf
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(LoggingExtension::class, TestDispatcherExtension::class)
internal class PaymentMethodViewModelTest {

    private val requestedPaymentFlowTypes = mutableListOf<DropInPaymentFlowType>()
    private val createdFlowScopes = mutableListOf<CoroutineScope>()
    private val createdControllers = mutableListOf<CheckoutController>()
    private val capturedOnActions = mutableListOf<(ActionData) -> Unit>()
    private val navigator = DropInNavigator(InMemoryBackStackPersister())

    private val checkoutParams = CheckoutParams(
        shopperLocale = Locale.US,
        environment = Environment.TEST,
        clientKey = CLIENT_KEY,
        analyticsParams = AnalyticsParams(AnalyticsParamsLevel.ALL),
        amount = Amount(currency = "USD", value = 999L),
        showSubmitButton = true,
        checkoutAttemptId = "test_checkout_attempt_id",
        publicKey = null,
        additionalConfigurations = emptyMap(),
        additionalSessionParams = null,
    )

    private var requiresUserInteraction: Boolean = true

    private val controllerProvider = DropInControllerProvider { paymentFlowType, coroutineScope, onAction ->
        requestedPaymentFlowTypes += paymentFlowType
        createdFlowScopes += coroutineScope
        capturedOnActions += onAction
        mockCheckoutController().also { createdControllers += it }
    }

    private val paymentMethodRepository = TestPaymentMethodRepository(
        storedMethods = listOf(
            StoredCardPaymentMethodResponse(
                type = PaymentMethodTypes.SCHEME,
                name = "Visa",
                id = STORED_ID,
                supportedShopperInteractions = listOf("Ecommerce"),
                brand = "visa",
                lastFour = "1234",
                expiryMonth = "01",
                expiryYear = "2030",
                holderName = null,
                fundingSource = null,
            ),
        ),
        paymentMethodResponses = listOf(
            CardPaymentMethodResponse(
                id = "cards-id",
                type = PaymentMethodTypes.SCHEME,
                name = "Cards",
                brands = listOf("visa"),
                fundingSource = null,
            ),
        ),
    )

    private val regularType =
        DropInPaymentFlowType.RegularPaymentMethod(paymentMethodRepository.paymentMethods.single().id)

    @Test
    fun `when payment methods share a type, then the one with the id of the flow is shown`() {
        requiresUserInteraction = true
        val repository = TestPaymentMethodRepository(
            paymentMethodResponses = listOf(
                GenericPaymentMethodResponse(id = "givex-id", type = GIFT_CARD_TYPE, name = "Givex"),
                GenericPaymentMethodResponse(id = "svs-id", type = GIFT_CARD_TYPE, name = "SVS"),
            ),
        )
        val paymentFlowType = DropInPaymentFlowType.RegularPaymentMethod(repository.paymentMethods[1].id)

        val viewModel = createViewModel(paymentFlowType, paymentMethodRepository = repository)

        val input = assertInstanceOf<PaymentMethodViewState.Regular>(viewModel.paymentMethodViewState)
        assertEquals("SVS", input.paymentMethodName)
    }

    @Test
    fun `when the component takes input, then the component renders it`() {
        requiresUserInteraction = true

        val viewModel = createViewModel(regularType)

        val input = assertInstanceOf<PaymentMethodViewState.Regular>(viewModel.paymentMethodViewState)
        assertEquals("Cards", input.paymentMethodName)
        assertEquals(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_CARD_DESCRIPTION, input.description)
        assertEquals("$9.99", input.formattedAmount)
    }

    @Test
    fun `when a stored payment method takes input, then the screen introduces it above the form`() {
        requiresUserInteraction = true

        val viewModel = createViewModel(STORED_TYPE)

        val stored = assertInstanceOf<PaymentMethodViewState.Stored>(viewModel.paymentMethodViewState)
        assertEquals("\u2022\u2022\u2022\u2022 1234", stored.title)
        assertEquals("visa", stored.logoTxVariant)
        assertEquals(
            UiText.Localized(
                CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT,
                listOf("Visa", "$9.99"),
            ),
            stored.description,
        )
    }

    @Test
    fun `when a stored payment method takes no input, then it is confirmed before being charged`() {
        requiresUserInteraction = false

        val viewModel = createViewModel(STORED_TYPE)

        // Core reports that a stored payment method needs no interaction. Routing it to progress would charge the
        // shopper on arrival, so this must stay a screen with a button.
        val stored = assertInstanceOf<PaymentMethodViewState.Stored>(viewModel.paymentMethodViewState)
        assertEquals("\u2022\u2022\u2022\u2022 1234", stored.title)
        assertEquals("visa", stored.logoTxVariant)
        assertEquals(
            UiText.Localized(
                CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT,
                listOf("Visa", "$9.99"),
            ),
            stored.description,
        )
    }

    @Test
    fun `when a stored payment method takes no input, then it is not submitted`() {
        requiresUserInteraction = false

        val viewModel = createViewModel(STORED_TYPE)

        verify(viewModel.controller, never()).submit()
    }

    @Test
    fun `when a payment method takes no input, then progress is reported`() {
        requiresUserInteraction = false

        val viewModel = createViewModel(regularType)

        val progress = assertInstanceOf<PaymentMethodViewState.Progress>(viewModel.paymentMethodViewState)
        assertEquals("card", progress.logoTxVariant)
        assertEquals("Cards", progress.paymentMethodName)
    }

    @Test
    fun `when a payment method takes no input, then it is submitted once`() {
        requiresUserInteraction = false

        val viewModel = createViewModel(regularType)

        verify(viewModel.controller, times(1)).submit()
    }

    @Test
    fun `when the component takes input, then nothing is submitted`() {
        requiresUserInteraction = true

        val viewModel = createViewModel(regularType)

        verify(viewModel.controller, never()).submit()
    }

    @Test
    fun `when created, then a single controller is created for the payment flow type`() {
        val viewModel = createViewModel(regularType)

        assertEquals(listOf(regularType), requestedPaymentFlowTypes)
        assertSame(createdControllers.single(), viewModel.controller)
    }

    @Test
    fun `when created for a stored payment method, then a controller is created for that flow type`() {
        val viewModel = createViewModel(STORED_TYPE)

        assertEquals(listOf(STORED_TYPE), requestedPaymentFlowTypes)
        assertSame(createdControllers.single(), viewModel.controller)
    }

    @Test
    fun `when created, then the controller is scoped to the view model`() {
        val viewModel = createViewModel(regularType)

        // The scope the controller runs on is the one cancelled when nav3 clears the store of the flow.
        assertSame(viewModel.viewModelScope, createdFlowScopes.single())
    }

    @Test
    fun `when the controller reports an action, then the action replaces the back stack`() {
        createViewModel(regularType)

        capturedOnActions.single().invoke(ActionData(ACTION_TYPE))

        // Replacing the back stack is what makes going back from the action cancel Drop-in.
        assertEquals(
            listOf(EmptyNavKey, ActionNavKey(regularType, ActionFlowOwner.PAYMENT_METHOD)),
            navigator.backStack,
        )
    }

    @Test
    fun `when the controller of a stored payment method reports an action, then the action replaces the back stack`() {
        createViewModel(STORED_TYPE)

        capturedOnActions.single().invoke(ActionData(ACTION_TYPE))

        assertEquals(
            listOf(EmptyNavKey, ActionNavKey(STORED_TYPE, ActionFlowOwner.PAYMENT_METHOD)),
            navigator.backStack,
        )
    }

    @Test
    fun `when the controller reports no action, then the back stack is untouched`() {
        createViewModel(regularType)

        assertEquals(listOf(EmptyNavKey), navigator.backStack)
    }

    @Test
    fun `when a payment method takes no input, then the back stack is kept`() {
        requiresUserInteraction = false
        navigateToPaymentMethod(regularType)

        createViewModel(regularType)

        assertEquals(
            listOf(EmptyNavKey, StoredPaymentMethodsNavKey, PaymentMethodNavKey(regularType)),
            navigator.backStack,
        )
    }

    @Test
    fun `when a stored payment method takes no input, then the back stack is kept`() {
        requiresUserInteraction = false
        navigateToPaymentMethod(STORED_TYPE)

        createViewModel(STORED_TYPE)

        assertEquals(
            listOf(EmptyNavKey, StoredPaymentMethodsNavKey, PaymentMethodNavKey(STORED_TYPE)),
            navigator.backStack,
        )
    }

    @Test
    fun `when the component takes input, then the back stack is kept`() {
        requiresUserInteraction = true
        navigateToPaymentMethod(regularType)

        createViewModel(regularType)

        assertEquals(
            listOf(EmptyNavKey, StoredPaymentMethodsNavKey, PaymentMethodNavKey(regularType)),
            navigator.backStack,
        )
    }

    @Test
    fun `when a stored payment method is used for a zero amount, then the screen asks to save details`() {
        val viewModel = createViewModel(STORED_TYPE, amount = Amount(currency = "USD", value = 0L))

        val stored = assertInstanceOf<PaymentMethodViewState.Stored>(viewModel.paymentMethodViewState)
        assertEquals(
            UiText.Localized(
                CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_SAVE_DETAILS,
                listOf("Visa"),
            ),
            stored.description,
        )
    }

    @Test
    fun `when a stored payment method is used without an amount, then the screen asks to pay`() {
        val viewModel = createViewModel(STORED_TYPE, amount = null)

        val stored = assertInstanceOf<PaymentMethodViewState.Stored>(viewModel.paymentMethodViewState)
        assertEquals(
            UiText.Localized(CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION, listOf("Visa")),
            stored.description,
        )
    }

    /** Puts the screen under test on the back stack the way the payment method list does, with the list below it. */
    private fun navigateToPaymentMethod(paymentFlowType: DropInPaymentFlowType) {
        navigator.navigateTo(StoredPaymentMethodsNavKey)
        navigator.navigateTo(PaymentMethodNavKey(paymentFlowType))
    }

    private fun createViewModel(
        paymentFlowType: DropInPaymentFlowType,
        amount: Amount? = checkoutParams.amount,
        paymentMethodRepository: TestPaymentMethodRepository = this.paymentMethodRepository,
    ) = PaymentMethodViewModel(
        paymentFlowType = paymentFlowType,
        checkoutParams = checkoutParams.copy(amount = amount),
        paymentMethodRepository = paymentMethodRepository,
        navigator = navigator,
        controllerProvider = controllerProvider,
    )

    /** [CheckoutController] is final with an internal constructor, so it can only be mocked rather than faked. */
    private fun mockCheckoutController(): CheckoutController = mock {
        on { requiresUserInteraction() } doReturn requiresUserInteraction
    }

    private companion object {
        private const val STORED_ID = "stored-id-1"
        private const val CLIENT_KEY = "test_client_key"
        private const val ACTION_TYPE = "redirect"
        private const val GIFT_CARD_TYPE = "giftcard"
        private val STORED_TYPE = DropInPaymentFlowType.StoredPaymentMethod(STORED_ID)
    }
}
