/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 7/9/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import androidx.lifecycle.viewModelScope
import app.cash.turbine.test
import com.adyen.checkout.card.card
import com.adyen.checkout.core.action.data.ActionData
import com.adyen.checkout.core.action.data.ActionType
import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.internal.CheckoutParamsFactory
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.data.model.Amount
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.GooglePayPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PayByBankUSPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.internal.AnalyticsParams
import com.adyen.checkout.core.components.internal.AnalyticsParamsLevel
import com.adyen.checkout.core.components.internal.Configuration
import com.adyen.checkout.core.components.internal.PaymentMethodAvailabilityCheck
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.dropin.internal.data.TestPaymentMethodRepository
import com.adyen.checkout.dropin.internal.helper.InMemoryBackStackPersister
import com.adyen.checkout.dropin.internal.helper.StoredPaymentMethodExpiryCheck
import com.adyen.checkout.test.LoggingExtension
import com.adyen.checkout.test.TestDispatcherExtension
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import java.util.Calendar
import java.util.GregorianCalendar
import java.util.Locale

@OptIn(ExperimentalCoroutinesApi::class)
@ExtendWith(LoggingExtension::class, TestDispatcherExtension::class)
internal class PaymentMethodListViewModelTest {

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
        prefillData = null,
    )

    private val controllerProvider = DropInControllerProvider { paymentFlowType, coroutineScope, onAction ->
        requestedPaymentFlowTypes += paymentFlowType
        createdFlowScopes += coroutineScope
        capturedOnActions += onAction
        mockCheckoutController().also { createdControllers += it }
    }

    private lateinit var paymentMethodRepository: TestPaymentMethodRepository

    private val checkedParams = mutableListOf<CheckoutParams>()
    private var isAvailable: suspend (RegularPaymentMethodResponse) -> Boolean = { true }

    private val availabilityCheck = object : PaymentMethodAvailabilityCheck {
        override suspend fun isAvailable(paymentMethod: RegularPaymentMethodResponse, params: CheckoutParams): Boolean {
            checkedParams += params
            return isAvailable(paymentMethod)
        }
    }

    @Test
    fun `when an instant payment method is offered, then it is not a list item too`() {
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY))

        assertEquals(listOf(idOf(PaymentMethodType.SCHEME)), viewModel.listedPaymentMethodIds())
    }

    @Test
    fun `when both Google Pay types are offered, then neither is a list item`() {
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY, GOOGLE_PAY_LEGACY))

        // Only one of the two drives the button, so filtering by that one type alone would leave the other listed.
        assertEquals(listOf(idOf(PaymentMethodType.SCHEME)), viewModel.listedPaymentMethodIds())
    }

    @Test
    fun `when both Google Pay types are offered, then one controller is created for the first of them`() {
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY, GOOGLE_PAY_LEGACY))

        assertEquals(listOf(flowFor(PaymentMethodType.GOOGLE_PAY)), requestedPaymentFlowTypes)
        assertSame(createdControllers.single(), viewModel.instantPaymentMethod.value?.controller)
    }

    @Test
    fun `when only the legacy Google Pay type is offered, then that type drives the instant payment method`() {
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY_LEGACY))

        assertEquals(
            flowFor(PaymentMethodType.GOOGLE_PAY_LEGACY),
            viewModel.instantPaymentMethod.value?.paymentFlowType,
        )
    }

    @Test
    fun `when an instant payment method is offered, then it is not submitted`() {
        createViewModel(listOf(CARD, GOOGLE_PAY))

        // Only the component's own button may submit. Its content is disposed while the list scrolls it out of view,
        // and the view event carrying a submit is buffered, so submitting from here would open the Google Pay sheet
        // whenever the button is next composed.
        verify(createdControllers.single(), never()).submit()
    }

    @Test
    fun `when an instant payment method is offered, then its controller is scoped to the view model`() {
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY))

        // The scope the controller runs on is the one cancelled when nav3 clears the store of the list.
        assertSame(viewModel.viewModelScope, createdFlowScopes.single())
    }

    @Test
    fun `when no instant payment method is offered, then no controller is created`() {
        val viewModel = createViewModel(listOf(CARD))

        assertNull(viewModel.instantPaymentMethod.value)
        assertEquals(emptyList<DropInPaymentFlowType>(), requestedPaymentFlowTypes)
    }

    @Test
    fun `when no instant payment method is offered, then the list is not filtered`() {
        val viewModel = createViewModel(listOf(CARD))

        assertEquals(listOf(idOf(PaymentMethodType.SCHEME)), viewModel.listedPaymentMethodIds())
    }

    @Test
    fun `when the instant payment method is unavailable, then no controller is created`() {
        isAvailable = { it.type != PaymentMethodType.GOOGLE_PAY.value }
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY))

        assertNull(viewModel.instantPaymentMethod.value)
        assertEquals(emptyList<DropInPaymentFlowType>(), requestedPaymentFlowTypes)
    }

    @Test
    fun `when a listed payment method is unavailable, then it is filtered out`() = runTest {
        isAvailable = { it.type != PaymentMethodType.SCHEME.value }
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY))

        viewModel.viewState.test {
            assertEquals(emptyList<String>(), expectMostRecentItem().listedPaymentMethodIds())
        }
    }

    @Test
    fun `when payment methods share a type, then each is listed with its own id`() {
        val viewModel = createViewModel(listOf(GIVEX, SVS))

        assertEquals(paymentMethodRepository.paymentMethods.map { it.id }, viewModel.listedPaymentMethodIds())
    }

    @Test
    fun `when one of two payment methods with the same type is unavailable, then only that one is filtered out`() =
        runTest {
            isAvailable = { it.name != SVS.name }
            val viewModel = createViewModel(listOf(GIVEX, SVS))

            viewModel.viewState.test {
                val givexId = paymentMethodRepository.paymentMethods.first { it.name == GIVEX.name }.id
                assertEquals(listOf(givexId), expectMostRecentItem().listedPaymentMethodIds())
            }
        }

    @Test
    fun `when payment methods are checked, then the checkout params are passed along`() {
        createViewModel(listOf(CARD, GOOGLE_PAY))

        assertEquals(listOf(checkoutParams, checkoutParams), checkedParams)
    }

    @Test
    fun `when the availability check completes later, then the instant payment method is emitted`() = runTest {
        val availability = CompletableDeferred<Boolean>()
        isAvailable = { it.type != PaymentMethodType.GOOGLE_PAY.value || availability.await() }
        val viewModel = createViewModel(listOf(CARD, GOOGLE_PAY))

        // A recreated action screen observes the method before the availability check has completed.
        viewModel.instantPaymentMethod.test {
            assertNull(awaitItem())

            availability.complete(true)

            assertSame(createdControllers.single(), awaitItem()?.controller)
        }
    }

    @Test
    fun `when the instant controller reports an action, then the action replaces the back stack`() {
        createViewModel(listOf(CARD, GOOGLE_PAY))

        capturedOnActions.single().invoke(ActionData(ACTION_TYPE))

        // The owner is what points the action screen back at this view model's controller.
        assertEquals(
            listOf(
                EmptyNavKey,
                ActionNavKey(flowFor(PaymentMethodType.GOOGLE_PAY), ActionFlowOwner.PAYMENT_METHOD_LIST),
            ),
            navigator.backStack,
        )
    }

    @Test
    fun `when the instant controller reports no action, then the back stack is untouched`() {
        createViewModel(listOf(CARD, GOOGLE_PAY))

        assertEquals(listOf(EmptyNavKey), navigator.backStack)
    }

    @Test
    fun `when stored payment methods are not hidden, then they have a section of their own`() = runTest {
        val viewModel = createViewModel(listOf(CARD), storedPaymentMethods = listOf(STORED_CARD))

        viewModel.viewState.test {
            val section = expectMostRecentItem().storedPaymentMethodSection
            assertEquals(listOf(STORED_ID), section?.options.orEmpty().map { it.id })
        }
    }

    @Test
    fun `when stored payment methods exist, then the initial view state already contains their section`() {
        val viewModel = createViewModel(listOf(CARD), storedPaymentMethods = listOf(STORED_CARD))

        val section = viewModel.viewState.value.storedPaymentMethodSection
        assertEquals(listOf(STORED_ID), section?.options.orEmpty().map { it.id })
    }

    @Test
    fun `when stored payment methods are hidden, then the list has no section for them`() = runTest {
        val viewModel = createViewModel(
            listOf(CARD),
            storedPaymentMethods = listOf(STORED_CARD),
            dropInParams = createDropInParams(hideStoredPaymentMethods = true),
        )

        viewModel.viewState.test {
            assertNull(expectMostRecentItem().storedPaymentMethodSection)
        }
    }

    @Test
    fun `when stored payment methods are hidden, then the payment options are titled as if there are none`() = runTest {
        val viewModel = createViewModel(
            listOf(CARD),
            storedPaymentMethods = listOf(STORED_CARD),
            dropInParams = createDropInParams(hideStoredPaymentMethods = true),
        )

        viewModel.viewState.test {
            assertEquals(
                CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE,
                expectMostRecentItem().paymentOptionsSection?.title,
            )
        }
    }

    @Test
    fun `when removing stored payment methods is enabled, then they can be managed`() = runTest {
        val viewModel = createViewModel(
            listOf(CARD),
            storedPaymentMethods = listOf(STORED_CARD),
            dropInParams = createDropInParams(isRemovingStoredPaymentMethodsEnabled = true),
        )

        viewModel.viewState.test {
            assertEquals(
                CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION_LABEL,
                expectMostRecentItem().storedPaymentMethodSection?.action,
            )
        }
    }

    @Test
    fun `when removing stored payment methods is disabled, then they can't be managed`() = runTest {
        val viewModel = createViewModel(
            listOf(CARD),
            storedPaymentMethods = listOf(STORED_CARD),
            dropInParams = createDropInParams(isRemovingStoredPaymentMethodsEnabled = false),
        )

        viewModel.viewState.test {
            val section = expectMostRecentItem().storedPaymentMethodSection
            assertEquals(listOf(STORED_ID), section?.options.orEmpty().map { it.id })
            assertNull(section?.action)
        }
    }

    @Test
    fun `when a stored card is expired, then it is shown as expired`() = runTest {
        val expiredCard = STORED_CARD.copy(id = "expired-id", expiryYear = "2025")
        val viewModel = createViewModel(listOf(CARD), storedPaymentMethods = listOf(expiredCard, STORED_CARD))

        viewModel.viewState.test {
            val options = expectMostRecentItem().storedPaymentMethodSection?.options.orEmpty()
            assertEquals(listOf("expired-id"), options.filter { it.isExpired }.map { it.id })
        }
    }

    @Test
    fun `when a card has US debit brands, then their logos are not listed`() {
        val card = CARD.copy(brands = listOf("accel", "visa", "pulse", "mc", "star", "nyce"))
        val viewModel = createViewModel(listOf(card))

        val brands = viewModel.viewState.value.paymentOptionsSection?.options?.single()?.brands
        assertEquals(listOf("visa", "mc"), brands)
    }

    @ParameterizedTest
    @CsvSource(
        // brandCount, expectedVisibleCount, expectedRemainingCount
        "1, 1, 0",
        "2, 2, 0",
        "3, 3, 0",
        "4, 4, 0",
        "5, 3, 2",
        "7, 3, 4",
    )
    fun `when a card has brands, then at most four logos are listed and the rest are counted`(
        brandCount: Int,
        expectedVisibleCount: Int,
        expectedRemainingCount: Int,
    ) {
        val card = CARD.copy(brands = CARD_BRANDS.take(brandCount))
        val viewModel = createViewModel(listOf(card))

        val item = viewModel.viewState.value.paymentOptionsSection?.options?.single()
        assertEquals(CARD_BRANDS.take(expectedVisibleCount), item?.brands)
        assertEquals(expectedRemainingCount, item?.remainingBrandCount)
    }

    @Test
    fun `when a card has US debit brands, then they are not counted as remaining brands`() {
        val card = CARD.copy(brands = listOf("accel", "visa", "pulse", "mc", "star", "nyce", "amex", "maestro", "jcb"))
        val viewModel = createViewModel(listOf(card))

        val item = viewModel.viewState.value.paymentOptionsSection?.options?.single()
        assertEquals(listOf("visa", "mc", "amex"), item?.brands)
        assertEquals(2, item?.remainingBrandCount)
    }

    @Test
    fun `when Pay by Bank US is listed, then all of its logos are listed`() {
        val payByBankUS = PayByBankUSPaymentMethodResponse(
            id = "pay-by-bank-us-id",
            type = PaymentMethodType.PAY_BY_BANK_US.value,
            name = "Pay by Bank",
        )
        val viewModel = createViewModel(listOf(payByBankUS))

        val item = viewModel.viewState.value.paymentOptionsSection?.options?.single()
        assertEquals(listOf("US-1", "US-2", "US-3", "US-4"), item?.brands)
        assertEquals(0, item?.remainingBrandCount)
    }

    @Test
    fun `when card brands are configured, then the configured brands are listed instead of the response brands`() {
        // GIVEN
        val card = CARD.copy(brands = listOf("visa", "mc", "amex", "maestro"))
        val configurations = createCardConfigurations(listOf(CardBrand.VISA, CardBrand.MASTERCARD))

        // WHEN
        val viewModel = createViewModel(listOf(card), additionalConfigurations = configurations)

        // THEN
        val brands = viewModel.viewState.value.paymentOptionsSection?.options?.single()?.brands
        assertEquals(listOf("visa", "mc"), brands)
    }

    @Test
    fun `when an empty card brand list is configured, then no brands are listed`() {
        // GIVEN
        val card = CARD.copy(brands = listOf("visa", "mc"))
        val configurations = createCardConfigurations(emptyList())

        // WHEN
        val viewModel = createViewModel(listOf(card), additionalConfigurations = configurations)

        // THEN
        val brands = viewModel.viewState.value.paymentOptionsSection?.options?.single()?.brands
        assertEquals(emptyList<String>(), brands)
    }

    @Test
    fun `when no card brands are configured or returned, then no brands are listed`() {
        // GIVEN
        val card = CARD.copy(brands = emptyList())

        // WHEN
        val viewModel = createViewModel(listOf(card))

        // THEN
        val brands = viewModel.viewState.value.paymentOptionsSection?.options?.single()?.brands
        assertEquals(emptyList<String>(), brands)
    }

    @Test
    fun `when configured card brands include US debit brands, then their logos are not listed`() {
        // GIVEN
        val card = CARD.copy(brands = listOf("visa", "mc"))
        val configurations = createCardConfigurations(listOf(CardBrand.VISA, CardBrand("accel")))

        // WHEN
        val viewModel = createViewModel(listOf(card), additionalConfigurations = configurations)

        // THEN
        val brands = viewModel.viewState.value.paymentOptionsSection?.options?.single()?.brands
        assertEquals(listOf("visa"), brands)
    }

    @Test
    fun `when there is no amount, then the list is titled as payment options`() {
        val viewModel = createViewModel(listOf(CARD), amount = null)

        val viewState = viewModel.viewState.value
        assertEquals(
            UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS),
            viewState.title,
        )
        assertEquals(
            UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT),
            viewState.description,
        )
    }

    @Test
    fun `when the amount is zero, then the list asks to save details`() {
        val viewModel = createViewModel(listOf(CARD), amount = Amount(currency = "USD", value = 0L))

        val viewState = viewModel.viewState.value
        assertEquals(
            UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS),
            viewState.title,
        )
        assertEquals(
            UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS),
            viewState.description,
        )
    }

    @Test
    fun `when there is an amount, then the list is titled with the formatted amount`() {
        val viewModel = createViewModel(listOf(CARD))

        val viewState = viewModel.viewState.value
        assertEquals(UiText.Raw("$9.99"), viewState.title)
        assertEquals(
            UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT),
            viewState.description,
        )
    }

    private fun PaymentMethodListViewModel.listedPaymentMethodIds(): List<String> =
        viewState.value.listedPaymentMethodIds()

    private fun PaymentMethodListViewState.listedPaymentMethodIds(): List<String> =
        paymentOptionsSection?.options.orEmpty().map { it.id }

    private fun idOf(type: PaymentMethodType): String =
        paymentMethodRepository.paymentMethods.first { it.type == type }.id

    private fun flowFor(type: PaymentMethodType) = DropInPaymentFlowType.RegularPaymentMethod(idOf(type))

    private fun createViewModel(
        paymentMethods: List<RegularPaymentMethodResponse>,
        storedPaymentMethods: List<StoredPaymentMethodResponse> = emptyList(),
        dropInParams: DropInParams = createDropInParams(),
        amount: Amount? = checkoutParams.amount,
        additionalConfigurations: Map<String, Configuration> = emptyMap(),
    ) = PaymentMethodListViewModel(
        checkoutParams = checkoutParams.copy(amount = amount, additionalConfigurations = additionalConfigurations),
        dropInParams = dropInParams,
        paymentMethodRepository = TestPaymentMethodRepository(
            storedMethods = storedPaymentMethods,
            paymentMethodResponses = paymentMethods,
        ).also { paymentMethodRepository = it },
        expiryCheck = StoredPaymentMethodExpiryCheck { GregorianCalendar(2026, Calendar.OCTOBER, 22) },
        availabilityCheck = availabilityCheck,
        navigator = navigator,
        controllerProvider = controllerProvider,
    )

    private fun createDropInParams(
        hideStoredPaymentMethods: Boolean = false,
        isRemovingStoredPaymentMethodsEnabled: Boolean = true,
    ) = DropInParams(
        hideStoredPaymentMethods = hideStoredPaymentMethods,
        startWithLastStoredPaymentMethod = true,
        isRemovingStoredPaymentMethodsEnabled = isRemovingStoredPaymentMethodsEnabled,
    )

    private fun createCardConfigurations(supportedCardBrands: List<CardBrand>?): Map<String, Configuration> {
        val configuration = CheckoutConfiguration(Environment.TEST, CLIENT_KEY, shopperLocale = Locale.US) {
            card(supportedCardBrands = supportedCardBrands)
        }
        return CheckoutParamsFactory().create(
            configuration = configuration,
            session = null,
            publicKey = null,
            checkoutAttemptId = "test_checkout_attempt_id",
        ).additionalConfigurations
    }

    /** [CheckoutController] is final with an internal constructor, so it can only be mocked rather than faked. */
    private fun mockCheckoutController(): CheckoutController = mock()

    private companion object {
        private val ACTION_TYPE = ActionType.REDIRECT
        private const val CLIENT_KEY = "test_client_key"
        private const val STORED_ID = "stored-id-1"

        private val CARD_BRANDS = listOf("visa", "mc", "amex", "maestro", "diners", "discover", "jcb")

        private val STORED_CARD = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            name = "Visa",
            id = STORED_ID,
            supportedShopperInteractions = listOf("Ecommerce"),
            brand = "visa",
            lastFour = "1234",
            expiryMonth = "01",
            expiryYear = "2030",
            holderName = null,
            fundingSource = null,
        )

        private val CARD = CardPaymentMethodResponse(
            id = "cards-id",
            type = PaymentMethodType.SCHEME.value,
            name = "Cards",
            brands = listOf("visa"),
            fundingSource = null,
        )

        private val GOOGLE_PAY = GooglePayPaymentMethodResponse(
            id = "google-pay-id",
            type = PaymentMethodType.GOOGLE_PAY.value,
            name = "Google Pay",
            brands = emptyList(),
            configuration = null,
        )

        private val GOOGLE_PAY_LEGACY = GooglePayPaymentMethodResponse(
            id = "pay-with-google-id",
            type = PaymentMethodType.GOOGLE_PAY_LEGACY.value,
            name = "Pay with Google",
            brands = emptyList(),
            configuration = null,
        )

        private val GIVEX = GenericPaymentMethodResponse(
            id = "givex-id",
            type = PaymentMethodType.GIFTCARD.value,
            name = "Givex",
        )
        private val SVS = GenericPaymentMethodResponse(
            id = "svs-id",
            type = PaymentMethodType.GIFTCARD.value,
            name = "SVS",
        )
    }
}
