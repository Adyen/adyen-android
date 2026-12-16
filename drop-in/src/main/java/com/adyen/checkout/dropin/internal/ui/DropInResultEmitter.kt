/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 16/12/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import com.adyen.checkout.core.common.CheckoutResultCode
import com.adyen.checkout.core.error.CheckoutError
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Passes the outcome of a payment from the controllers Drop-in creates to [DropInViewModel], which turns it into a
 * [com.adyen.checkout.dropin.DropInResult].
 */
internal class DropInResultEmitter {

    private val _paymentResultFlow = MutableSharedFlow<CheckoutResultCode>()
    val paymentResultFlow: SharedFlow<CheckoutResultCode> = _paymentResultFlow.asSharedFlow()

    private val _errorFlow = MutableSharedFlow<CheckoutError>()
    val errorFlow: SharedFlow<CheckoutError> = _errorFlow.asSharedFlow()

    suspend fun onPaymentCompleted(resultCode: CheckoutResultCode) {
        _paymentResultFlow.emit(resultCode)
    }

    suspend fun onFailure(error: CheckoutError) {
        _errorFlow.emit(error)
    }
}
