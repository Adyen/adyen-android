/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/11/2025.
 */

package com.adyen.checkout.dropin

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.ActivityResultCaller
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.dropin.internal.DropInResultContract
import com.adyen.checkout.ui.theme.CheckoutTheme

// TODO - Discuss the current Drop-in approach. Do we need DropIn object and can we make improvement?
/**
 * Entry point to start Drop-in, which shows the available payment methods and handles the whole payment in its own
 * activity.
 *
 * Get a [DropInLauncher] with [registerForResult], or with [rememberLauncherForDropInResult] in Compose. Then pass it
 * to [start] together with the [CheckoutContext.Sessions] created by `Checkout.setup(...)`.
 */
object DropIn {

    /**
     * Registers a callback for the result of Drop-in, and returns the [DropInLauncher] to pass to [start].
     *
     * Follow the rules of [ActivityResultCaller.registerForActivityResult]: call this before the activity or fragment
     * is started, for example when it is created. In Compose, use [rememberLauncherForDropInResult] instead.
     *
     * @param caller The activity or fragment that starts Drop-in.
     * @param callback The callback that receives the [DropInResult] when Drop-in closes.
     * @return A [DropInLauncher] to pass to [start].
     */
    fun registerForResult(
        caller: ActivityResultCaller,
        callback: DropInResultCallback,
    ): DropInLauncher {
        val activityResultLauncher = caller.registerForActivityResult(DropInResultContract(), callback::onDropInResult)
        return DropInLauncher(activityResultLauncher)
    }

    /**
     * Starts Drop-in for the sessions flow.
     *
     * Drop-in makes the network calls to the Checkout API itself and reports the outcome to the [DropInResultCallback]
     * registered with [launcher].
     *
     * @param launcher The [DropInLauncher] obtained from [registerForResult] or [rememberLauncherForDropInResult].
     * @param dropInContext The [CheckoutContext.Sessions] obtained from `Checkout.setup(...)`.
     * @param theme The [CheckoutTheme] applied to every Drop-in screen. It is fixed when Drop-in starts.
     */
    @JvmOverloads
    fun start(
        launcher: DropInLauncher,
        dropInContext: CheckoutContext.Sessions,
        theme: CheckoutTheme = CheckoutTheme(),
    ) {
        launcher.launch(dropInContext, DropInService::class.java, theme)
    }

    /**
     * Turns the handling of redirect returns by [DropInRedirectHandlingActivity] on or off, together with every
     * intent filter declared on it.
     *
     * The system keeps this setting across app restarts and updates, and it takes precedence over `android:enabled`
     * in your manifest. While it is off, a redirect started by Drop-in can't return to it.
     *
     * @param context Any context of your app.
     * @param enabled Whether redirect returns are handled.
     */
    fun setRedirectHandlingEnabled(context: Context, enabled: Boolean) {
        val state = if (enabled) {
            PackageManager.COMPONENT_ENABLED_STATE_ENABLED
        } else {
            PackageManager.COMPONENT_ENABLED_STATE_DISABLED
        }
        try {
            context.packageManager.setComponentEnabledSetting(
                ComponentName(context, DropInRedirectHandlingActivity::class.java),
                state,
                PackageManager.DONT_KILL_APP,
            )
        } catch (e: IllegalArgumentException) {
            // Thrown when the merged manifest doesn't contain the activity, for example after tools:node="remove"
            adyenLog(CheckoutLogLevel.ERROR, e) {
                "Can't turn redirect handling ${if (enabled) "on" else "off"}, " +
                    "${DropInRedirectHandlingActivity::class.java.name} is not in the manifest"
            }
        }
    }
}

/**
 * Registers a callback for the result of Drop-in from Compose, and returns the [DropInLauncher] to pass to
 * [DropIn.start].
 *
 * @param callback The callback that receives the [DropInResult] when Drop-in closes.
 * @return A [DropInLauncher] that is remembered across recompositions.
 */
@Composable
fun rememberLauncherForDropInResult(
    callback: DropInResultCallback
): DropInLauncher {
    val activityResultLauncher = rememberLauncherForActivityResult(DropInResultContract(), callback::onDropInResult)
    val dropInLauncher = remember { DropInLauncher(activityResultLauncher) }
    return dropInLauncher
}
