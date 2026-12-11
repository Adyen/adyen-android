/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 7/8/2025.
 */

package com.adyen.checkout.core.redirect.internal.ui

import androidx.annotation.RestrictTo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalContext
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.error.internal.InternalCheckoutError
import com.adyen.checkout.core.redirect.internal.RedirectHandler
import kotlinx.coroutines.flow.Flow

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@Composable
public fun RedirectEventEffect(
    redirectHandler: RedirectHandler,
    viewEventFlow: Flow<RedirectViewEvent>,
    onError: (InternalCheckoutError) -> Unit,
) {
    val context = LocalContext.current
    val onError by rememberUpdatedState(onError)
    LaunchedEffect(viewEventFlow) {
        viewEventFlow.collect { event ->
            when (event) {
                is RedirectViewEvent.Redirect -> {
                    try {
                        adyenLog(CheckoutLogLevel.DEBUG) { "Attempting to launch redirect." }
                        redirectHandler.launchUriRedirect(context, event.url)
                    } catch (e: InternalCheckoutError) {
                        adyenLog(CheckoutLogLevel.ERROR, e) { "Redirect failed." }
                        onError(e)
                    }
                }
            }
        }
    }
}
