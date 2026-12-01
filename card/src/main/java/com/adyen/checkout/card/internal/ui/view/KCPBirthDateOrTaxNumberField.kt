/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 23/3/2026.
 */

package com.adyen.checkout.card.internal.ui.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import com.adyen.checkout.card.internal.ui.properties.KCPBirthDateOrTaxNumberProperties.KCP_BIRTH_DATE_OR_TAX_NUMBER_MAX_LENGTH
import com.adyen.checkout.card.internal.ui.properties.KCPBirthDateOrTaxNumberProperties.KCP_BIRTH_DATE_VALID_LENGTH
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
internal fun KCPBirthDateOrTaxNumberField(
    kcpBirthDateOrTaxNumberState: TextInputViewState,
    onValueChange: (String) -> Unit,
    onFocusChange: (Boolean) -> Unit,
    onFocusRequestConsumed: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textLength = kcpBirthDateOrTaxNumberState.text.length

    val label = if (textLength > KCP_BIRTH_DATE_VALID_LENGTH) {
        resolveString(CheckoutLocalizationKey.CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL_TAX_NUMBER)
    } else {
        resolveString(CheckoutLocalizationKey.CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL)
    }

    val supportingText = kcpBirthDateOrTaxNumberState.supportingText?.let { resolveString(it) }

    val inputTransformation = remember {
        DigitOnlyInputTransformation(
            maxLengthWithoutSeparators = KCP_BIRTH_DATE_OR_TAX_NUMBER_MAX_LENGTH,
        )
    }

    CheckoutTextField(
        modifier = modifier
            .fillMaxWidth()
            .onFocusChanged { focusState ->
                onFocusChange(focusState.isFocused)
            },
        label = label,
        state = rememberTextFieldStateWithCurrentValue(kcpBirthDateOrTaxNumberState.text),
        contentType = null,
        isError = kcpBirthDateOrTaxNumberState.isError,
        supportingText = supportingText,
        onValueChange = onValueChange,
        isFocusRequested = kcpBirthDateOrTaxNumberState.isFocusRequested,
        onFocusRequestConsumed = onFocusRequestConsumed,
        imeAction = kcpBirthDateOrTaxNumberState.keyboardAction.toImeAction(),
        inputTransformation = inputTransformation,
        trailingContent = {
            CheckoutTextFieldTrailingIcon(kcpBirthDateOrTaxNumberState.trailingIcon)
        },
    )
}

@Preview
@Composable
private fun KCPBirthDateOrTaxNumberFieldPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    CheckoutThemePreviewWrapper(theme) {
        KCPBirthDateOrTaxNumberField(
            kcpBirthDateOrTaxNumberState = TextInputViewState(
                text = "230704",
            ),
            onValueChange = {},
            onFocusChange = {},
            onFocusRequestConsumed = {},
        )

        KCPBirthDateOrTaxNumberField(
            kcpBirthDateOrTaxNumberState = TextInputViewState(
                text = "1234567890",
                isError = true,
            ),
            onValueChange = {},
            onFocusChange = {},
            onFocusRequestConsumed = {},
        )
    }
}
