/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 26/1/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.CreationExtras
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.data.model.format
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.RegularPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodTypes
import com.adyen.checkout.dropin.internal.data.PaymentMethodRepository
import com.adyen.checkout.dropin.internal.helper.PaymentMethodFormatter
import com.adyen.checkout.dropin.internal.helper.StoredPaymentMethodFormatter

/**
 * Owns the [CheckoutController] that drives the payment flow of a single payment method, on top of the state its
 * screen renders.
 *
 * The controller is created in [viewModelScope], so it lives exactly as long as the [PaymentMethodNavKey] entry this
 * view model belongs to and is torn down when nav3 clears that entry's store.
 *
 * The [ActionNavKey] that follows an action declares that same entry as its parent, so it reads this instance back out
 * of its store rather than being handed the controller. That is what lets the flow survive the navigation from this
 * screen to the action screen, even though the action replaces this screen on the back stack.
 */
internal class PaymentMethodViewModel(
    private val paymentFlowType: DropInPaymentFlowType,
    private val checkoutParams: CheckoutParams,
    private val paymentMethodRepository: PaymentMethodRepository,
    private val navigator: DropInNavigator,
    controllerProvider: DropInControllerProvider,
) : ViewModel() {

    val controller: CheckoutController = controllerProvider.provide(
        paymentFlowType = paymentFlowType,
        coroutineScope = viewModelScope,
        onAction = { navigateToAction() },
    )

    private val paymentMethod = resolvePaymentMethod()

    val paymentMethodViewState: PaymentMethodViewState = createPaymentMethodViewState()

    init {
        startPaymentIfNothingToConfirm()
    }

    // TODO - This submits the payment a second time when the view model is recreated after process death. The guard
    //  against that lives in FullCheckoutFlow, but it is in memory only. To be solved as part of process death
    //  handling.
    private fun startPaymentIfNothingToConfirm() {
        if (paymentMethodViewState !is PaymentMethodViewState.Progress) return
        controller.submit()
    }

    private fun navigateToAction() {
        navigator.clearAndNavigateTo(ActionNavKey(paymentFlowType, ActionFlowOwner.PAYMENT_METHOD))
    }

    private fun resolvePaymentMethod(): PaymentMethodResponse {
        val paymentMethod = when (paymentFlowType) {
            is DropInPaymentFlowType.RegularPaymentMethod -> {
                paymentMethodRepository.paymentMethods
                    .firstOrNull { it.type == paymentFlowType.txVariant }
                    ?.let(paymentMethodRepository::findPaymentMethodResponse)
            }

            is DropInPaymentFlowType.StoredPaymentMethod -> {
                paymentMethodRepository.storedPaymentMethods.value.firstOrNull { it.id == paymentFlowType.id }
            }
        }

        // A flow is only ever started for a payment method that is in the repository, so a miss here is a programming
        // error rather than a state to recover from.
        return checkNotNull(paymentMethod) { "No payment method found for $paymentFlowType" }
    }

    private fun createPaymentMethodViewState(): PaymentMethodViewState {
        val isStored = paymentFlowType is DropInPaymentFlowType.StoredPaymentMethod
        val formattedAmount = checkoutParams.amount?.format(checkoutParams.shopperLocale).orEmpty()

        return when {
            isStored -> PaymentMethodViewState.Stored(
                logoTxVariant = paymentMethod.getLogoTxVariant(),
                title = paymentMethod.getStoredTitle(),
                description = paymentMethod.getStoredDescription(),
            )

            controller.requiresUserInteraction() -> PaymentMethodViewState.Regular(
                paymentMethodName = paymentMethod.name,
                description = paymentMethod.getDescription(),
                formattedAmount = formattedAmount,
            )

            else -> PaymentMethodViewState.Progress(
                logoTxVariant = paymentMethod.getLogoTxVariant(),
                paymentMethodName = paymentMethod.name,
            )
        }
    }

    private fun PaymentMethodResponse.getStoredTitle(): String = when (this) {
        is StoredPaymentMethodResponse -> StoredPaymentMethodFormatter.getTitle(this)
        else -> name
    }

    private fun PaymentMethodResponse.getStoredDescription(): UiText = when (this) {
        is StoredPaymentMethodResponse -> StoredPaymentMethodFormatter.getDescription(
            storedPaymentMethod = this,
            amount = checkoutParams.amount,
            locale = checkoutParams.shopperLocale,
        )

        else -> UiText.Raw(name)
    }

    private fun PaymentMethodResponse.getLogoTxVariant() = when (this) {
        is StoredPaymentMethodResponse -> StoredPaymentMethodFormatter.getIcon(this)
        is RegularPaymentMethodResponse -> PaymentMethodFormatter.getIcon(this)
        else -> type
    }

    // TODO - Update this method once payment method refactor is done.
    //  Verify the localization for stored payment methods.
    private fun PaymentMethodResponse.getDescription(): CheckoutLocalizationKey? {
        return when (type) {
            PaymentMethodTypes.SCHEME -> CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_CARD_DESCRIPTION
            else -> null
        }
    }

    class Factory(
        private val paymentFlowType: DropInPaymentFlowType,
        private val checkoutParams: CheckoutParams,
        private val paymentMethodRepository: PaymentMethodRepository,
        private val navigator: DropInNavigator,
        private val controllerProvider: DropInControllerProvider,
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
            return PaymentMethodViewModel(
                paymentFlowType = paymentFlowType,
                checkoutParams = checkoutParams,
                paymentMethodRepository = paymentMethodRepository,
                navigator = navigator,
                controllerProvider = controllerProvider,
            ) as T
        }
    }
}
