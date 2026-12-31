/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 24/11/2025.
 */

package com.adyen.checkout.dropin.internal.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.adyen.checkout.card.CardConfiguration
import com.adyen.checkout.card.internal.helper.getSupportedCardBrands
import com.adyen.checkout.card.internal.helper.isHiddenCardType
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.data.model.format
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PayByBankUSPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.internal.PaymentMethodAvailabilityCheck
import com.adyen.checkout.core.components.internal.PaymentMethodProvider
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.components.paymentmethod.RegularPaymentMethod
import com.adyen.checkout.dropin.internal.data.PaymentMethodRepository
import com.adyen.checkout.dropin.internal.helper.PaymentMethodFormatter
import com.adyen.checkout.dropin.internal.helper.StoredPaymentMethodExpiryCheck
import com.adyen.checkout.dropin.internal.helper.StoredPaymentMethodFormatter
import com.adyen.checkout.dropin.internal.ui.PaymentMethodListViewState.PaymentMethodItem
import com.adyen.checkout.dropin.internal.ui.PaymentMethodListViewState.PaymentMethodListSection
import com.adyen.checkout.paybybankus.internal.ui.model.PayByBankUSBrandLogo
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@Suppress("LongParameterList")
internal class PaymentMethodListViewModel(
    private val checkoutParams: CheckoutParams,
    private val dropInParams: DropInParams,
    private val paymentMethodRepository: PaymentMethodRepository,
    private val expiryCheck: StoredPaymentMethodExpiryCheck,
    private val availabilityCheck: PaymentMethodAvailabilityCheck,
    private val navigator: DropInNavigator,
    controllerProvider: DropInControllerProvider,
) : ViewModel() {

    private val unavailableIds = MutableStateFlow<Set<String>>(emptySet())

    private val _instantPaymentMethod = MutableStateFlow<InstantPaymentMethod?>(null)
    val instantPaymentMethod: StateFlow<InstantPaymentMethod?> = _instantPaymentMethod.asStateFlow()

    val viewState: StateFlow<PaymentMethodListViewState> = combine(
        paymentMethodRepository.storedPaymentMethods,
        unavailableIds,
    ) { storedPaymentMethods, unavailable -> createInitialViewState(storedPaymentMethods, unavailable) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            createInitialViewState(paymentMethodRepository.storedPaymentMethods.value, emptySet()),
        )

    init {
        checkAvailability(controllerProvider)
    }

    /**
     * Runs the registered availability check for every candidate in parallel. The instant payment method's
     * controller is only created when its check passes: creating it reports an unavailable method as an error,
     * which Drop-in turns into a failure as soon as the list opens. Unavailable listed methods are removed once
     * the checks resolve.
     */
    private fun checkAvailability(controllerProvider: DropInControllerProvider) {
        val instantPaymentMethod = paymentMethodRepository.paymentMethods
            .firstOrNull { PaymentMethodType(it.type) in INSTANT_PAYMENT_METHOD_TYPES }
        val candidates = paymentMethodRepository.paymentMethods
            .filterNot { PaymentMethodType(it.type) in INSTANT_PAYMENT_METHOD_TYPES }

        viewModelScope.launch {
            if (instantPaymentMethod != null) {
                launch {
                    if (availabilityCheck.isAvailable(instantPaymentMethod.response(), checkoutParams)) {
                        _instantPaymentMethod.value = createInstantPaymentMethod(
                            controllerProvider,
                            instantPaymentMethod,
                        )
                    }
                }
            }

            unavailableIds.value = candidates
                .map { async { it.id to availabilityCheck.isAvailable(it.response(), checkoutParams) } }
                .awaitAll()
                .filterNot { it.second }
                .mapTo(mutableSetOf()) { it.first }
        }
    }

    private fun RegularPaymentMethod.response(): RegularPaymentMethodResponse =
        checkNotNull(paymentMethodRepository.findPaymentMethodResponse(this)) { "No response found for $this" }

    private fun createInstantPaymentMethod(
        controllerProvider: DropInControllerProvider,
        paymentMethod: RegularPaymentMethod,
    ): InstantPaymentMethod {
        val paymentFlowType = DropInPaymentFlowType.RegularPaymentMethod(paymentMethod.id)

        return InstantPaymentMethod(
            paymentFlowType = paymentFlowType,
            controller = controllerProvider.provide(
                paymentFlowType = paymentFlowType,
                coroutineScope = viewModelScope,
                onAction = { navigateToAction(paymentFlowType) },
            ),
        )
    }

    private fun navigateToAction(paymentFlowType: DropInPaymentFlowType) {
        navigator.clearAndNavigateTo(ActionNavKey(paymentFlowType, ActionFlowOwner.PAYMENT_METHOD_LIST))
    }

    private fun createInitialViewState(
        storedPaymentMethods: List<StoredPaymentMethodResponse>,
        unavailableIds: Set<String>,
    ): PaymentMethodListViewState {
        val visibleStoredPaymentMethods = if (dropInParams.hideStoredPaymentMethods) {
            emptyList()
        } else {
            storedPaymentMethods
        }

        val storedPaymentMethodSection = visibleStoredPaymentMethods
            .takeIf { it.isNotEmpty() }
            ?.map { it.toPaymentMethodItem() }
            ?.let { paymentMethods ->
                PaymentMethodListSection(
                    title = CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_TITLE,
                    action = CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION_LABEL
                        .takeIf { dropInParams.isRemovingStoredPaymentMethodsEnabled },
                    options = paymentMethods,
                )
            }

        val paymentOptionsSection = paymentMethodRepository.paymentMethods
            // Every instant type is filtered, otherwise both Google Pay types would render one as a button and the
            // other as a list item. After personalize integration, we will get a different flag to use for filtering.
            .filterNot { PaymentMethodType(it.type) in INSTANT_PAYMENT_METHOD_TYPES }
            .filterNot { it.id in unavailableIds }
            .takeIf { it.isNotEmpty() }
            ?.map { it.toPaymentMethodItem() }
            ?.let { paymentMethods ->
                PaymentMethodListSection(
                    title = if (storedPaymentMethodSection == null) {
                        CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE
                    } else {
                        CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE_WITH_FAVORITES
                    },
                    action = null,
                    options = paymentMethods,
                )
            }

        return PaymentMethodListViewState(
            title = createTitle(),
            description = createDescription(),
            storedPaymentMethodSection = storedPaymentMethodSection,
            paymentOptionsSection = paymentOptionsSection,
        )
    }

    private fun createTitle(): UiText {
        val amount = checkoutParams.amount
        return when {
            amount == null -> UiText.Localized(
                CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS,
            )

            amount.value == 0L -> UiText.Localized(
                CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS,
            )

            else -> UiText.Raw(amount.format(checkoutParams.shopperLocale))
        }
    }

    private fun createDescription(): UiText {
        val key = if (checkoutParams.amount?.value == 0L) {
            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS
        } else {
            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT
        }
        return UiText.Localized(key)
    }

    private fun StoredPaymentMethodResponse.toPaymentMethodItem(): PaymentMethodItem {
        val icon = StoredPaymentMethodFormatter.getIcon(this)
        val title = StoredPaymentMethodFormatter.getTitle(this)
        val subtitle = StoredPaymentMethodFormatter.getSubtitle(this)

        return PaymentMethodItem(
            id = id,
            icon = icon,
            title = title,
            subtitle = subtitle,
            isExpired = expiryCheck.isExpired(this),
        )
    }

    private fun RegularPaymentMethod.toPaymentMethodItem(): PaymentMethodItem {
        val response = response()

        val brands = when (response) {
            is CardPaymentMethodResponse -> {
                val cardConfiguration = checkoutParams.getConfiguration<CardConfiguration>()
                getSupportedCardBrands(cardConfiguration, response)
                    .map { it.value }
                    .filterNot { isHiddenCardType(it) }
            }

            is PayByBankUSPaymentMethodResponse -> PayByBankUSBrandLogo.entries.map { it.path }
            else -> null
        }.orEmpty()
        // TODO - Once we implement Pay by bank US we should show all 4 icons + "+ other"
        val visibleBrandCount = if (brands.size > MAX_VISIBLE_BRANDS) MAX_VISIBLE_BRANDS - 1 else brands.size

        return PaymentMethodItem(
            id = id,
            icon = PaymentMethodFormatter.getIcon(response),
            title = name,
            brands = brands.take(visibleBrandCount),
            remainingBrandCount = brands.size - visibleBrandCount,
        )
    }

    private companion object {
        private val INSTANT_PAYMENT_METHOD_TYPES =
            listOf(PaymentMethodType.GOOGLE_PAY, PaymentMethodType.GOOGLE_PAY_LEGACY)

        private const val MAX_VISIBLE_BRANDS = 4
    }

    class Factory(
        private val checkoutParams: CheckoutParams,
        private val dropInParams: DropInParams,
        private val paymentMethodRepository: PaymentMethodRepository,
        private val navigator: DropInNavigator,
        private val controllerProvider: DropInControllerProvider,
    ) : ViewModelProvider.Factory {

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            return PaymentMethodListViewModel(
                checkoutParams = checkoutParams,
                dropInParams = dropInParams,
                paymentMethodRepository = paymentMethodRepository,
                expiryCheck = StoredPaymentMethodExpiryCheck(),
                availabilityCheck = PaymentMethodProvider,
                navigator = navigator,
                controllerProvider = controllerProvider,
            ) as T
        }
    }
}
