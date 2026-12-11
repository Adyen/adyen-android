/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 11/12/2026.
 */

package com.adyen.checkout.ui.internal.element.input

import androidx.annotation.RestrictTo
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldState

/**
 * Returns [text] as a field with this transformation stores it when the shopper pastes it into the empty field. A
 * text the transformation rejects becomes empty.
 *
 * Use it for text that is set on a field from code, such as a prefilled value. That text skips the
 * [InputTransformation] of the field, while the edits of the shopper do not, so a text the transformation would
 * reject can leave the field in a state where every edit is rejected too.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public fun InputTransformation.transformPrefillText(text: String): String {
    if (text.isEmpty()) return text
    val state = TextFieldState()
    state.edit {
        append(text)
        with(this@transformPrefillText) { transformInput() }
    }
    return state.text.toString()
}
