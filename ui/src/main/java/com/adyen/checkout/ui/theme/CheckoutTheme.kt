/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/4/2025.
 */

package com.adyen.checkout.ui.theme

import android.os.Parcelable
import androidx.compose.runtime.Immutable
import kotlinx.parcelize.Parcelize

/**
 * The theme configuration for the Checkout UI.
 *
 * Use this class to customize the visual appearance of the checkout components.
 *
 * @param colors The color palette to apply to the UI components. Defaults to [CheckoutColors.light].
 */
@Immutable
@Parcelize
public data class CheckoutTheme(
    val colors: CheckoutColors = CheckoutColors.light(),
) : Parcelable
