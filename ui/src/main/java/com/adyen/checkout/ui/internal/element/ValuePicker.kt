/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 5/12/2025.
 */

package com.adyen.checkout.ui.internal.element

import androidx.annotation.RestrictTo
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.adyen.checkout.ui.internal.helper.CheckoutThemePreviewWrapper
import com.adyen.checkout.ui.internal.helper.ThemePreviewParameterProvider
import com.adyen.checkout.ui.internal.theme.Dimensions
import com.adyen.checkout.ui.theme.CheckoutTheme

@Composable
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public fun ValuePicker(
    items: List<ValuePickerItem>,
    onItemClick: (ValuePickerItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    // TODO - ValuePicker: Scroll the selected item into view when the picker opens. A long list, such as the address
    //  countries, opens at the top, far from the selected item.
    LazyColumn(
        verticalArrangement = Arrangement.spacedBy(Dimensions.Spacing.ExtraSmall),
        modifier = modifier
            .heightIn(max = LocalWindowInfo.current.containerDpSize.height)
            .selectableGroup(),
    ) {
        items(
            items = items,
            key = { it.id },
        ) { item ->
            ListItem(
                title = item.title,
                subtitle = item.subtitle,
                selected = item.isSelected,
                onClick = { onItemClick(item) },
                modifier = Modifier.animateItem(),
            )
        }
    }
}

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public data class ValuePickerItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val isSelected: Boolean,
)

@Suppress("MagicNumber")
@Preview(showBackground = true)
@Composable
private fun ValuePickerPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    CheckoutThemePreviewWrapper(theme) {
        val items = List(5) {
            ValuePickerItem(id = "$it", title = "Title", subtitle = "Subtitle", isSelected = it == 0)
        }

        ValuePicker(
            items = items,
            onItemClick = {},
        )
    }
}
