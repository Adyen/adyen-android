/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 16/3/2026.
 */

package com.adyen.checkout.mbway.internal.ui.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.adyen.checkout.core.common.internal.ui.CheckoutTextFieldTrailingIcon
import com.adyen.checkout.core.common.internal.ui.toImeAction
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.common.localization.internal.helper.resolveString
import com.adyen.checkout.core.components.internal.ui.state.model.TextInputViewState
import com.adyen.checkout.mbway.internal.ui.properties.MBWayPhoneNumberProperties
import com.adyen.checkout.ui.internal.element.input.CheckoutTextField
import com.adyen.checkout.ui.internal.element.input.rememberTextFieldStateWithCurrentValue
import com.adyen.checkout.ui.internal.helper.CheckoutThemePreviewWrapper
import com.adyen.checkout.ui.internal.helper.ThemePreviewParameterProvider
import com.adyen.checkout.ui.internal.text.Body
import com.adyen.checkout.ui.internal.theme.CheckoutThemeProvider
import com.adyen.checkout.ui.theme.CheckoutTheme

@Composable
internal fun MBWayPhoneNumberField(
    mbWayPhoneNumberFieldState: TextInputViewState,
    countryCode: String,
    onValueChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onFocusRequestConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val supportingTextPhoneNumber = mbWayPhoneNumberFieldState.supportingText?.let { resolveString(it) }
    val inputTransformation = remember { MBWayPhoneNumberProperties.inputTransformation() }
    CheckoutTextField(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                onFocusChange(focusState.isFocused)
            },
        label = resolveString(CheckoutLocalizationKey.MBWAY_PHONE_NUMBER_LABEL),
        state = rememberTextFieldStateWithCurrentValue(mbWayPhoneNumberFieldState.text),
        contentType = ContentType.PhoneNumberNational,
        isError = mbWayPhoneNumberFieldState.isError,
        supportingText = supportingTextPhoneNumber,
        leadingContent = {
            Body(countryCode, color = CheckoutThemeProvider.colors.textSecondary)
        },
        onValueChange = onValueChange,
        inputTransformation = inputTransformation,
        isFocusRequested = mbWayPhoneNumberFieldState.isFocusRequested,
        onFocusRequestConsumed = onFocusRequestConsumed,
        imeAction = mbWayPhoneNumberFieldState.keyboardAction.toImeAction(),
        trailingContent = {
            CheckoutTextFieldTrailingIcon(mbWayPhoneNumberFieldState.trailingIcon)
        },
    )
}

@Preview
@Composable
private fun MBWayPhoneNumberFieldPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    CheckoutThemePreviewWrapper(theme) {
        MBWayPhoneNumberField(
            mbWayPhoneNumberFieldState = TextInputViewState(
                text = "12345612",
            ),
            countryCode = "+31",
            onValueChange = {},
            onFocusChange = {},
            onFocusRequestConsumed = {},
        )
    }
}
