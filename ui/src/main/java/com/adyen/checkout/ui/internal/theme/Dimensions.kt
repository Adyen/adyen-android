/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 7/7/2025.
 */

package com.adyen.checkout.ui.internal.theme

import androidx.annotation.RestrictTo
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object Dimensions {

    public val MinTouchTarget: Dp = 48.dp

    public val CornerRadius: Dp = 4.dp

    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    public object Spacing {
        public val ExtraSmall: Dp = 4.dp

        public val Small: Dp = 8.dp

        public val Medium: Dp = 12.dp

        public val Large: Dp = 16.dp

        public val ExtraLarge: Dp = 24.dp

        public val DoubleExtraLarge: Dp = 32.dp

        public val TripleExtraLarge: Dp = 48.dp
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    public object IconSize {
        public val small: Dp = 16.dp
    }

    @RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
    public object LogoSize {
        public val small: DpSize = DpSize(width = 24.dp, height = 16.dp)

        public val medium: DpSize = DpSize(width = 40.dp, height = 26.dp)

        public val large: DpSize = DpSize(width = 80.dp, height = 52.dp)
    }
}
