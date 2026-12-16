/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 19/1/2026.
 */

package com.adyen.checkout.dropin

import android.content.Intent
import androidx.lifecycle.LifecycleService
import com.adyen.checkout.core.action.data.ActionComponentData
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.AdditionalDetailsResult
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.components.SubmitResult
import com.adyen.checkout.core.components.data.PaymentComponentData
import com.adyen.checkout.dropin.internal.service.DropInServiceRegistry

internal abstract class DropInService : LifecycleService() {

    override fun onCreate() {
        super.onCreate()
        adyenLog(CheckoutLogLevel.DEBUG) { "onCreate" }
        DropInServiceRegistry.register(this)
    }

    override fun onDestroy() {
        DropInServiceRegistry.unregister()
        adyenLog(CheckoutLogLevel.DEBUG) { "onDestroy" }
        super.onDestroy()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        return START_STICKY
    }

    abstract suspend fun onSubmit(data: PaymentComponentData<*>): SubmitResult

    abstract suspend fun onAdditionalDetails(data: ActionComponentData): AdditionalDetailsResult
}
