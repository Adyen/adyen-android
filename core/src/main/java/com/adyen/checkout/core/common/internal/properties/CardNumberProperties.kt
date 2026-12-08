/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 13/3/2026.
 */

package com.adyen.checkout.core.common.internal.properties

import androidx.annotation.RestrictTo
import com.adyen.checkout.ui.internal.element.input.TextFieldSeparator

/**
 * This field has two valid formats:
 * - Regular, formatted as such 1234 1234 1234 1234
 * - Amex, formatted as such 1234 123456 12345 1234
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object CardNumberProperties {

    internal const val CARD_NUMBER_MINIMUM_LENGTH: Int = 12
    public const val CARD_NUMBER_MAXIMUM_LENGTH: Int = 19

    public const val CARD_NUMBER_SEPARATOR: Char = ' '

    // e.g 1234 1234 1234 1234 123
    public val CARD_NUMBER_DEFAULT_SEPARATORS: List<TextFieldSeparator> = listOf(
        TextFieldSeparator(CARD_NUMBER_SEPARATOR, 4),
        TextFieldSeparator(CARD_NUMBER_SEPARATOR, 8),
        TextFieldSeparator(CARD_NUMBER_SEPARATOR, 12),
        TextFieldSeparator(CARD_NUMBER_SEPARATOR, 16),
    )

    // e.g 1234 123456 12345 1234
    public val CARD_NUMBER_AMEX_SEPARATORS: List<TextFieldSeparator> = listOf(
        TextFieldSeparator(CARD_NUMBER_SEPARATOR, 4),
        TextFieldSeparator(CARD_NUMBER_SEPARATOR, 10),
        TextFieldSeparator(CARD_NUMBER_SEPARATOR, 15),
    )
}
