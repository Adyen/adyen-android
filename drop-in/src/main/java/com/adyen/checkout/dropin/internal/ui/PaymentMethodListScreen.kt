/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 6/11/2025.
 */

@file:Suppress("TooManyFunctions")

package com.adyen.checkout.dropin.internal.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.adyen.checkout.core.common.internal.ui.CheckoutNetworkLogo
import com.adyen.checkout.core.common.internal.ui.NavigationCloseButton
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.common.localization.internal.helper.resolveString
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.CheckoutPaymentMethod
import com.adyen.checkout.dropin.R
import com.adyen.checkout.dropin.internal.helper.SavedStateBackStackPersister
import com.adyen.checkout.dropin.internal.ui.PaymentMethodListViewState.PaymentMethodItem
import com.adyen.checkout.dropin.internal.ui.PaymentMethodListViewState.PaymentMethodListSection
import com.adyen.checkout.ui.internal.element.ListItem
import com.adyen.checkout.ui.internal.helper.CheckoutThemePreviewWrapper
import com.adyen.checkout.ui.internal.helper.ThemePreviewParameterProvider
import com.adyen.checkout.ui.internal.text.Body
import com.adyen.checkout.ui.internal.text.SubHeadline
import com.adyen.checkout.ui.internal.text.SubHeadlineEmphasized
import com.adyen.checkout.ui.internal.theme.CheckoutThemeProvider
import com.adyen.checkout.ui.internal.theme.Dimensions
import com.adyen.checkout.ui.theme.CheckoutTheme

private const val AMOUNT_VISIBLE_BRANDS = 3
private const val DESCRIPTION_KEY = "description"
private const val INSTANT_PAYMENT_METHOD_KEY = "instant_payment_method"
private const val STORED_SECTION_KEY = "section_stored"
private const val PAYMENT_OPTIONS_SECTION_KEY = "section_payment_options"

@Composable
internal fun PaymentMethodListScreen(
    navigator: DropInNavigator,
    viewModel: PaymentMethodListViewModel,
) {
    val viewState by viewModel.viewState.collectAsStateWithLifecycle()
    val instantPaymentMethod by viewModel.instantPaymentMethod.collectAsStateWithLifecycle()
    PaymentMethodListContent(
        navigator = navigator,
        viewState = viewState,
        instantPaymentMethodController = instantPaymentMethod?.controller,
        onPaymentMethodClick = navigator::navigateTo,
    )
}

@Composable
private fun PaymentMethodListContent(
    navigator: DropInNavigator,
    viewState: PaymentMethodListViewState,
    instantPaymentMethodController: CheckoutController?,
    onPaymentMethodClick: (PaymentMethodNavKey) -> Unit,
) {
    DropInScaffold(
        navigationIcon = {
            NavigationCloseButton(onClick = { navigator.back() })
        },
        title = viewState.title.resolve(),
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            item(key = DESCRIPTION_KEY) {
                Body(
                    text = viewState.description.resolve(),
                    color = CheckoutThemeProvider.colors.textSecondary,
                    modifier = Modifier
                        .padding(
                            start = Dimensions.Spacing.Large,
                            top = Dimensions.Spacing.ExtraSmall,
                            end = Dimensions.Spacing.Large,
                            bottom = Dimensions.Spacing.Medium,
                        ),
                )
            }

            instantPaymentMethodController?.let { controller ->
                item(key = INSTANT_PAYMENT_METHOD_KEY) {
                    InstantPaymentMethod(
                        controller = controller,
                        modifier = Modifier.animateItem(),
                    )
                }
            }

            viewState.storedPaymentMethodSection?.let { storedSection ->
                section(
                    key = STORED_SECTION_KEY,
                    section = storedSection,
                    onActionClick = { navigator.navigateTo(StoredPaymentMethodsNavKey) },
                    onPaymentMethodClick = { pm ->
                        onPaymentMethodClick(PaymentMethodNavKey(DropInPaymentFlowType.StoredPaymentMethod(pm.id)))
                    },
                )
            }

            viewState.paymentOptionsSection?.let { paymentOptionsSection ->
                section(
                    key = PAYMENT_OPTIONS_SECTION_KEY,
                    section = paymentOptionsSection,
                    onPaymentMethodClick = { pm ->
                        onPaymentMethodClick(PaymentMethodNavKey(DropInPaymentFlowType.RegularPaymentMethod(pm.id)))
                    },
                )
            }
        }
    }
}

@Composable
private fun InstantPaymentMethod(
    controller: CheckoutController,
    modifier: Modifier = Modifier,
) {
    CheckoutPaymentMethod(
        controller = controller,
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = Dimensions.Spacing.Large)
            .padding(bottom = Dimensions.Spacing.Large),
    )
}

private fun LazyListScope.section(
    key: String,
    section: PaymentMethodListSection,
    onPaymentMethodClick: (PaymentMethodItem) -> Unit,
    onActionClick: (() -> Unit)? = null,
) {
    item(key = key) {
        SectionHeader(
            title = resolveString(section.title),
            actionText = section.action?.let { resolveString(it) },
            onActionClick = onActionClick,
            modifier = Modifier.animateItem(),
        )
    }

    items(section.options, key = { item -> "${key}_${item.id}" }) { item ->
        PaymentMethodListItem(
            item = item,
            onClick = onPaymentMethodClick,
            modifier = Modifier
                .padding(
                    start = Dimensions.Spacing.ExtraSmall,
                    end = Dimensions.Spacing.ExtraSmall,
                    bottom = Dimensions.Spacing.Small,
                )
                .animateItem(),
        )
    }
}

@Composable
private fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
        modifier = modifier.fillMaxWidth(),
    ) {
        SubHeadlineEmphasized(
            text = title,
            modifier = Modifier.padding(horizontal = Dimensions.Spacing.Large, vertical = Dimensions.Spacing.Medium),
        )

        actionText?.let {
            TextButton(
                text = actionText,
                onClick = { onActionClick?.invoke() },
            )
        }
    }
}

@Composable
private fun TextButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Body(
        text = text,
        color = CheckoutThemeProvider.colors.highlight,
        modifier = modifier
            .clip(CircleShape)
            .clickable(
                interactionSource = null,
                indication = ripple(),
                role = Role.Button,
                onClick = onClick,
            )
            .padding(horizontal = Dimensions.Spacing.Large, vertical = Dimensions.Spacing.Medium),
    )
}

@Composable
private fun PaymentMethodListItem(
    item: PaymentMethodItem,
    onClick: (PaymentMethodItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    val subtitle = storedPaymentMethodSubtitle(item.subtitle, item.isExpired)
    ListItem(
        leadingIcon = {
            CheckoutNetworkLogo(
                txVariant = item.icon,
                modifier = Modifier.size(Dimensions.LogoSize.medium),
            )
        },
        title = item.title,
        subtitle = subtitle.text,
        subtitleColor = subtitle.color,
        trailingContent = {
            PaymentMethodItemTrailingContent(item)
        },
        onClick = { onClick(item) },
        modifier = modifier,
    )
}

@Composable
private fun PaymentMethodItemTrailingContent(item: PaymentMethodItem) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(Dimensions.Spacing.ExtraSmall),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (!item.brands.isNullOrEmpty()) {
            item.brands.take(AMOUNT_VISIBLE_BRANDS).forEach { brand ->
                CheckoutNetworkLogo(
                    txVariant = brand,
                    modifier = Modifier.size(Dimensions.LogoSize.small),
                )
            }

            if (item.brands.size > AMOUNT_VISIBLE_BRANDS) {
                SubHeadline(text = "+", color = CheckoutThemeProvider.colors.textOnDisabled)
            }

            Spacer(Modifier.size(Dimensions.Spacing.ExtraSmall))
        }

        Icon(
            imageVector = ImageVector.vectorResource(R.drawable.ic_chevron_right),
            contentDescription = null,
            tint = CheckoutThemeProvider.colors.textOnDisabled,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PaymentMethodListContentPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    PaymentMethodListContentPreview(
        theme = theme,
        navigator = DropInNavigator(SavedStateBackStackPersister(SavedStateHandle())),
        title = UiText.Raw("$140.38"),
        description = UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT),
    )
}

@Preview(showBackground = true)
@Composable
private fun PaymentMethodListContentZeroAmountPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    PaymentMethodListContentPreview(
        theme = theme,
        navigator = DropInNavigator(SavedStateBackStackPersister(SavedStateHandle())),
        title = UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS),
        description = UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS),
    )
}

@Preview(showBackground = true)
@Composable
private fun PaymentMethodListContentNoAmountPreview(
    @PreviewParameter(ThemePreviewParameterProvider::class) theme: CheckoutTheme,
) {
    PaymentMethodListContentPreview(
        theme = theme,
        navigator = DropInNavigator(SavedStateBackStackPersister(SavedStateHandle())),
        title = UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS),
        description = UiText.Localized(CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT),
    )
}

@Suppress("LongMethod")
@Composable
private fun PaymentMethodListContentPreview(
    theme: CheckoutTheme,
    navigator: DropInNavigator,
    title: UiText,
    description: UiText,
) {
    CheckoutThemePreviewWrapper(theme) {
        val storedPaymentMethods = listOf(
            PaymentMethodItem(
                id = "advantage",
                icon = "mc",
                title = "•••• 0023",
                subtitle = "AAdvantage card",
            ),
            PaymentMethodItem(
                id = "wechat",
                icon = "wechat",
                title = "@someName",
                subtitle = "WeChat Pay",
            ),
        )

        val paymentMethods = listOf(
            PaymentMethodItem(
                id = "scheme",
                icon = "card",
                title = "Cards",
                brands = listOf("mc", "visa", "maestro", "diner", "amex"),
            ),
            PaymentMethodItem(
                id = "klarna",
                icon = "klarna",
                title = "Klarna pay in 30 days",
            ),
            PaymentMethodItem(
                id = "ideal",
                icon = "ideal",
                title = "iDEAL",
            ),
        )

        val paymentOptionsTitle =
            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE_WITH_FAVORITES
        PaymentMethodListContent(
            navigator = navigator,
            // A CheckoutController cannot be built in a preview.
            instantPaymentMethodController = null,
            viewState = PaymentMethodListViewState(
                title = title,
                description = description,
                storedPaymentMethodSection = PaymentMethodListViewState.PaymentMethodListSection(
                    title = CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_TITLE,
                    action = CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION_LABEL,
                    options = storedPaymentMethods,
                ),
                paymentOptionsSection = PaymentMethodListViewState.PaymentMethodListSection(
                    title = paymentOptionsTitle,
                    action = null,
                    options = paymentMethods,
                ),
            ),
            onPaymentMethodClick = {},
        )
    }
}
