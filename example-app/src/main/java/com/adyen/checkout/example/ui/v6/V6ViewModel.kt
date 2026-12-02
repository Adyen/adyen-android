/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 17/6/2025.
 */

package com.adyen.checkout.example.ui.v6

import android.content.Intent
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.adyen.checkout.card.BinLookupData
import com.adyen.checkout.card.card
import com.adyen.checkout.core.action.data.Action
import com.adyen.checkout.core.action.data.ActionComponentData
import com.adyen.checkout.core.action.data.ActionData
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.components.AdditionalDetailsResult
import com.adyen.checkout.core.components.AdvancedCheckoutCallbacks
import com.adyen.checkout.core.components.AdvancedCheckoutResult
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.CheckoutTarget
import com.adyen.checkout.core.components.SubmitResult
import com.adyen.checkout.core.components.data.PaymentComponentData
import com.adyen.checkout.core.components.paymentmethod.PaymentMethod
import com.adyen.checkout.core.components.paymentmethod.StoredPaymentMethod
import com.adyen.checkout.core.error.CheckoutError
import com.adyen.checkout.example.data.storage.KeyValueStorage
import com.adyen.checkout.example.extensions.getLogTag
import com.adyen.checkout.example.repositories.PaymentsRepository
import com.adyen.checkout.example.service.createPaymentRequest
import com.adyen.checkout.example.service.getPaymentMethodRequest
import com.adyen.checkout.example.ui.compose.ResultState
import com.adyen.checkout.example.ui.compose.UIText
import com.adyen.checkout.example.ui.configuration.CheckoutConfigurationProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import org.json.JSONObject
import javax.inject.Inject

@HiltViewModel
@Suppress("TooManyFunctions")
internal class V6ViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val paymentsRepository: PaymentsRepository,
    private val keyValueStorage: KeyValueStorage,
    checkoutConfigurationProvider: CheckoutConfigurationProvider,
) : ViewModel() {

    private val checkoutConfiguration = checkoutConfigurationProvider.checkoutConfig

    private lateinit var checkoutContext: CheckoutContext.Advanced

    private var checkoutController: CheckoutController? = null

    var uiState by mutableStateOf<V6UiState>(V6UiState.Loading)

    init {
        viewModelScope.launch {
            fetchPaymentMethods()
        }
    }

    private suspend fun fetchPaymentMethods() {
        val paymentMethods = paymentsRepository.getPaymentMethods(
            getPaymentMethodRequest(
                merchantAccount = keyValueStorage.getMerchantAccount(),
                shopperReference = keyValueStorage.getShopperReference(),
                amount = keyValueStorage.getOldAmount(),
                countryCode = keyValueStorage.getCountry(),
                shopperLocale = keyValueStorage.getShopperLocale(),
                splitCardFundingSources = keyValueStorage.isSplitCardFundingSources(),
            ),
        )

        if (paymentMethods == null) {
            val message = "Payment methods are null."
            Log.d(TAG, message)
            uiState = V6UiState.Error(UIText.String(message))
            return
        }

        val result = Checkout.setup(
            paymentMethods = paymentMethods,
            configuration = checkoutConfiguration,
        )

        uiState = when (result) {
            is Checkout.Result.Error -> V6UiState.Error(UIText.String(result.error.message.orEmpty()))
            is Checkout.Result.Success -> {
                checkoutContext = result.checkoutContext
                val paymentMethods = checkoutContext.paymentMethods.regular
                    .filterAvailablePaymentMethods(checkoutContext)
                val selectedPaymentMethod = paymentMethods.firstOrNull()
                if (selectedPaymentMethod == null) {
                    V6UiState.Error(UIText.String(NO_PAYMENT_METHODS_MESSAGE))
                } else {
                    V6UiState.Component(
                        paymentMethods = paymentMethods,
                        storedPaymentMethods = checkoutContext.paymentMethods.stored,
                        selectedPaymentMethod = selectedPaymentMethod,
                        checkoutController = createAndSetCheckoutController(
                            paymentMethod = selectedPaymentMethod,
                            checkoutContext = result.checkoutContext,
                        ),
                        showCustomButton = showCustomButton(),
                    )
                }
            }
        }
    }

    private fun onBinChange(binValue: String) {
        Log.d(TAG, "Bin value received: $binValue")
    }

    private fun onBinLookup(binLookupData: BinLookupData) {
        Log.d(TAG, "Bin Lookup Data received: $binLookupData")
    }

    private suspend fun onSubmit(data: PaymentComponentData<*>): SubmitResult {
        val paymentComponentData = PaymentComponentData.SERIALIZER.serialize(data)
        val paymentRequest = createPaymentRequest(
            paymentComponentData = paymentComponentData,
            shopperReference = keyValueStorage.getShopperReference(),
            amount = keyValueStorage.getOldAmount(),
            countryCode = keyValueStorage.getCountry(),
            merchantAccount = keyValueStorage.getMerchantAccount(),
            redirectUrl = savedStateHandle.get<String>(V6Activity.RETURN_URL_EXTRA)
                ?: error("Return url should be set"),
            threeDSMode = keyValueStorage.getThreeDSMode(),
            shopperEmail = keyValueStorage.getShopperEmail(),
        )
        val response = paymentsRepository.makePaymentsRequest(paymentRequest)
        return handleSubmitResponse(response)
    }

    private fun onAction(actionData: ActionData) {
        Log.d(TAG, "onAction - Action type: ${actionData.type}")
        val componentState = uiState as? V6UiState.Component ?: return
        uiState = componentState.copy(isHandlingAction = true)
    }

    private suspend fun onAdditionalDetails(data: ActionComponentData): AdditionalDetailsResult {
        val request = ActionComponentData.SERIALIZER.serialize(data)
        val response = paymentsRepository.makeDetailsRequest(request)
        return handleAdditionalDetailsResponse(response)
    }

    private fun handleSubmitResponse(json: JSONObject?): SubmitResult {
        return when {
            json == null -> {
                Log.e(TAG, "Empty payments response — terminating with Completion(\"Error\").")
                uiState = V6UiState.Final(ResultState.get(RESULT_CODE_ERROR))
                SubmitResult.Completion(RESULT_CODE_ERROR)
            }

            json.has("action") -> {
                val action = Action.SERIALIZER.deserialize(json.getJSONObject("action"))
                SubmitResult.Action(action)
            }

            else -> {
                val resultCode = json.optString("resultCode")
                SubmitResult.Completion(resultCode)
            }
        }
    }

    private fun handleAdditionalDetailsResponse(json: JSONObject?): AdditionalDetailsResult {
        if (json == null) {
            Log.e(TAG, "Empty payments/details response — terminating with Completion(\"Error\").")
            uiState = V6UiState.Final(ResultState.get(RESULT_CODE_ERROR))
            return AdditionalDetailsResult.Completion(RESULT_CODE_ERROR)
        }
        val resultCode = json.optString("resultCode")
        return AdditionalDetailsResult.Completion(resultCode)
    }

    private fun onFailure(error: CheckoutError) {
        uiState = V6UiState.Error(UIText.String(error.message.orEmpty()))
    }

    private fun onComplete(result: AdvancedCheckoutResult) {
        uiState = V6UiState.Final(ResultState.get(result.resultCode.value))
    }

    fun onPaymentMethodSelected(paymentMethod: PaymentMethod) {
        val checkoutController = createAndSetCheckoutController(
            paymentMethod = paymentMethod,
            checkoutContext = checkoutContext,
        )
        val newState = (uiState as? V6UiState.Component)?.copy(
            selectedPaymentMethod = paymentMethod,
            checkoutController = checkoutController,
            showCustomButton = showCustomButton(),
            isHandlingAction = false,
        )

        if (newState != null) {
            uiState = newState
        }
    }

    private fun createAndSetCheckoutController(
        paymentMethod: PaymentMethod,
        checkoutContext: CheckoutContext.Advanced,
    ): CheckoutController {
        val target = if (paymentMethod is StoredPaymentMethod) {
            CheckoutTarget.StoredPaymentMethod(paymentMethod.id)
        } else {
            CheckoutTarget.PaymentMethod(paymentMethod.type)
        }

        return CheckoutController(
            target = target,
            context = checkoutContext,
            callbacks = AdvancedCheckoutCallbacks(
                onSubmit = ::onSubmit,
                onAction = ::onAction,
                onAdditionalDetails = ::onAdditionalDetails,
                onFailure = ::onFailure,
                onComplete = ::onComplete,
            ) {
                card(
                    onBinChange = ::onBinChange,
                    onBinLookup = ::onBinLookup,
                )
            },
            coroutineScope = viewModelScope,
        ).also {
            checkoutController = it
        }
    }

    private fun showCustomButton(): Boolean {
        return checkoutConfiguration.showSubmitButton == false
    }

    fun onNewIntent(intent: Intent) {
        val returnUrl = savedStateHandle.get<String>(V6Activity.RETURN_URL_EXTRA) ?: return
        if (intent.data?.toString()?.startsWith(returnUrl) == true) {
            checkoutController?.handleReturn(intent)
        }
    }

    override fun onCleared() {
        checkoutController = null
    }

    companion object {
        private val TAG = getLogTag()
        private const val RESULT_CODE_ERROR = "Error"
        private const val NO_PAYMENT_METHODS_MESSAGE = "No available payment methods."
    }
}
