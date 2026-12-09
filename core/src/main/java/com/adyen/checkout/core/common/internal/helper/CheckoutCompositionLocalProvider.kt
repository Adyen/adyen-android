/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 10/11/2025.
 */

@file:Suppress("ktlint:compose:compositionlocal-allowlist")

package com.adyen.checkout.core.common.internal.helper

import android.content.Context
import androidx.annotation.RestrictTo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.localization.CheckoutLocalizationProvider
import com.adyen.checkout.core.common.localization.internal.LocalizationResolver
import com.adyen.checkout.ui.internal.theme.InternalCheckoutTheme
import com.adyen.checkout.ui.theme.CheckoutTheme
import java.util.Locale

/**
 * Initializer wrapper for all Checkout components.
 *
 * Every public Compose component in the SDK should be wrapped in this function.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@Composable
public fun CheckoutCompositionLocalProvider(
    theme: CheckoutTheme?,
    locale: Locale,
    localizationProvider: CheckoutLocalizationProvider?,
    environment: Environment,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val localizedContext = remember(context, locale) {
        context.createLocalizedContext(locale)
    }
    val localizationResolver = remember(localizationProvider) {
        localizationProvider?.let { LocalizationResolver(it) }
    } ?: LocalLocalizationResolver.current

    CompositionLocalProvider(
        LocalLocalizationResolver provides localizationResolver,
        LocalLocalizedContext provides localizedContext,
        LocalLocale provides locale,
        LocalEnvironment provides environment,
    ) {
        if (theme == null) {
            content()
        } else {
            InternalCheckoutTheme(theme, content)
        }
    }
}

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public val LocalLocale: ProvidableCompositionLocal<Locale> = staticCompositionLocalOf<Locale> { Locale.getDefault() }

internal val LocalEnvironment = staticCompositionLocalOf { Environment.TEST }

internal val LocalLocalizationResolver = staticCompositionLocalOf { LocalizationResolver(null) }

internal val LocalLocalizedContext = staticCompositionLocalOf<Context?> { null }

// Workaround to make sure a context is available for previews
internal val currentLocalizedContext: Context
    @Composable
    get() = LocalLocalizedContext.current ?: LocalContext.current
