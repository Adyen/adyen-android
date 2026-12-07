/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 5/12/2025.
 */

package com.adyen.checkout.ui.internal.element

import androidx.annotation.RestrictTo
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@Composable
public fun ComponentScaffold(
    footer: (@Composable () -> Unit)?,
    disableInteraction: Boolean,
    modifier: Modifier = Modifier,
    content: (@Composable () -> Unit)?,
) {
    val focusManager = LocalFocusManager.current
    LaunchedEffect(disableInteraction) {
        if (disableInteraction) {
            focusManager.clearFocus()
        }
    }

    Box(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            content?.invoke()

            if (content != null && footer != null) {
                Spacer(Modifier.size(16.dp))
            }

            footer?.invoke()
        }

        if (disableInteraction) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(
                        interactionSource = null,
                        indication = null,
                        onClick = {},
                    ),
            )
        }
    }
}
