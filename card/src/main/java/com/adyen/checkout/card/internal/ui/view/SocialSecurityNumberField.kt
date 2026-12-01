/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 13/3/2026.
 */

package com.adyen.checkout.card.internal.ui.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.adyen.checkout.card.internal.ui.properties.SocialSecurityNumberProperties.SOCIAL_SECURITY_MAX_LENGTH
import com.adyen.checkout.card.internal.ui.properties.SocialSecurityNumberProperties.SOCIAL_SECURITY_SEPARATORS
import com.adyen.checkout.core.common.internal.ui.CheckoutTextFieldTrailingIcon
import com.adyen.checkout.core.common.internal.ui.toImeAction
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.common.localization.internal.helper.resolveString
import com.adyen.checkout.core.components.internal.ui.state.model.TextInputViewState
import com.adyen.checkout.ui.internal.element.input.CheckoutTextField
import com.adyen.checkout.ui.internal.element.input.DigitOnlyInputTransformation
import com.adyen.checkout.ui.internal.element.input.rememberTextFieldStateWithCurrentValue
import com.adyen.checkout.ui.internal.helper.CheckoutThemePreviewWrapper
import com.adyen.checkout.ui.internal.helper.ThemePreviewParameterProvider
import com.adyen.checkout.ui.theme.CheckoutTheme

@Composable
internal fun SocialSecurityNumberField(
    socialSecurityNumberState: TextInputViewState,
    onValueChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onFocusRequestConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val supportingTextSocialSecurityNumber = socialSecurityNumberState.supportingText?.let { resolveString(it) }

    val inputTransformation = remember {
        DigitOnlyInputTransformation(
            allowedSeparators = SOCIAL_SECURITY_SEPARATORS,
            maxLengthWithoutSeparators = SOCIAL_SECURITY_MAX_LENGTH,
        )
    }
    val outputTransformation = remember { SocialSecurityNumberOutputTransformation() }

    CheckoutTextField(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                onFocusChange(focusState.isFocused)
            },
        label = resolveString(CheckoutLocalizationKey.CARD_SOCIAL_SECURITY_NUMBER_LABEL),
        state = rememberTextFieldStateWithCurrentValue(socialSecurityNumberState.text),
        contentType = null,
        isError = socialSecurityNumberState.isError,
        supportingText = supportingTextSocialSecurityNumber,
        onValueChange = onValueChange,
        isFocusRequested = socialSecurityNumberState.isFocusRequested,
        onFocusRequestConsumed = onFocusRequestConsumed,
        imeAction = socialSecurityNumberState.keyboardAction.toImeAction(),
        inputTransformation = inputTransformation,
        outputTransformation = outputTransformation,
        trailingContent = {
            CheckoutTextFieldTrailingIcon(socialSecurityNumberState.trailingIcon)
        },
    )
}

@Preview
@Composable
private fun SocialSecurityNumberFieldPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    CheckoutThemePreviewWrapper(theme) {
        SocialSecurityNumberField(
            socialSecurityNumberState = TextInputViewState(
                text = "12312312312",
            ),
            onValueChange = {},
            onFocusChange = {},
            onFocusRequestConsumed = {},
        )

        SocialSecurityNumberField(
            socialSecurityNumberState = TextInputViewState(
                text = "12123123123412",
            ),
            onValueChange = {},
            onFocusChange = {},
            onFocusRequestConsumed = {},
        )
    }
}
