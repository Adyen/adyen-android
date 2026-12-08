/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 5/12/2025.
 */

package com.adyen.checkout.ui.internal.element.input

import androidx.annotation.RestrictTo
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.error
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.adyen.checkout.test.R
import com.adyen.checkout.ui.internal.helper.CheckoutThemePreviewWrapper
import com.adyen.checkout.ui.internal.helper.ThemePreviewParameterProvider
import com.adyen.checkout.ui.internal.text.Body
import com.adyen.checkout.ui.internal.theme.CheckoutThemeProvider
import com.adyen.checkout.ui.internal.theme.Dimensions
import com.adyen.checkout.ui.theme.CheckoutTheme

/**
 * A composable that displays a value and a label, designed to trigger an action on click.
 * This field is not directly editable by the user and is visually consistent with [CheckoutTextField].
 * It's typically used for scenarios where selecting a value requires opening a separate picker or dialog.
 *
 * @param value The current value to be displayed in the field.
 * @param label The descriptive label for the field.
 * @param onClick Lambda to be executed when the field is clicked.
 * @param modifier Optional [Modifier] to be applied to this composable.
 * @param supportingText Optional text displayed below the field for additional context or guidance.
 * @param isError Boolean indicating whether the field should be displayed in an error state.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@Composable
public fun ValuePickerField(
    value: String,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    supportingText: String? = null,
    isError: Boolean = false,
) {
    val style = CheckoutThemeProvider.elements.textField
    val interactionSource: MutableInteractionSource = remember { MutableInteractionSource() }
    val semanticsModifier = if (isError && supportingText != null) {
        modifier.semantics { error(supportingText) }
    } else {
        modifier
    }

    CheckoutTextFieldDecorationBox(
        label = label,
        innerTextField = {
            Body(value, maxLines = 1)
        },
        supportingText = supportingText,
        isError = isError,
        interactionSource = interactionSource,
        innerIndication = ripple(color = style.textColor),
        style = style,
        trailingContent = {
            Icon(
                imageVector = ImageVector.vectorResource(R.drawable.ic_chevron_right),
                contentDescription = null,
                tint = style.textColor,
                modifier = Modifier.size(Dimensions.IconSize.small),
            )
        },
        modifier = semanticsModifier.clickable(
            interactionSource = interactionSource,
            // Remove the default indication to not show a ripple over the whole composable
            indication = null,
            onClick = onClick,
        ),
    )
}

@Preview
@Composable
private fun ValuePickerFieldPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    CheckoutThemePreviewWrapper(theme) {
        ValuePickerField(
            value = "Value",
            label = "Label",
            onClick = { },
            supportingText = "Description",
        )

        ValuePickerField(
            value = "Value",
            label = "Label",
            onClick = { },
            supportingText = "Description",
            isError = true,
        )
    }
}
