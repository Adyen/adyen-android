/*
 * Copyright (c) 2024 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 3/9/2024.
 */

package com.adyen.checkout.example.ui.settings.viewmodel

import android.content.ComponentName
import android.content.Context
import android.content.pm.PackageManager
import com.adyen.checkout.dropin.DropInRedirectHandlingActivity
import com.adyen.checkout.example.R
import com.adyen.checkout.example.data.storage.IntegrationFlow
import com.adyen.checkout.example.data.storage.IntegrationRegion
import com.adyen.checkout.example.data.storage.KeyValueStorage
import com.adyen.checkout.example.data.storage.SettingsDefaults
import com.adyen.checkout.example.provider.LocaleProvider
import com.adyen.checkout.example.ui.compose.UIText
import com.adyen.checkout.example.ui.settings.model.EditSettingDialogData
import com.adyen.checkout.example.ui.settings.model.IntegrationRegionUIMapper
import com.adyen.checkout.example.ui.settings.model.SettingsCategory
import com.adyen.checkout.example.ui.settings.model.SettingsIdentifier
import com.adyen.checkout.example.ui.settings.model.SettingsItem
import com.adyen.checkout.example.ui.settings.model.SettingsLists
import com.adyen.checkout.example.ui.theme.UIThemeRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

@Suppress("TooManyFunctions")
internal class SettingsUIMapper @Inject constructor(
    private val keyValueStorage: KeyValueStorage,
    private val uiThemeRepository: UIThemeRepository,
    private val localeProvider: LocaleProvider,
    private val integrationRegionUIMapper: IntegrationRegionUIMapper,
    @ApplicationContext private val context: Context,
) {

    @Suppress("LongMethod")
    fun getSettingsCategories(): List<SettingsCategory> {
        return listOf(
            SettingsCategory(
                R.string.settings_category_integration_parameters,
                listOf(
                    getAmount(),
                    getIntegrationRegion(),
                    getIntegrationFlow(),
                    getOnBeforeSubmitMode(),
                    getMerchantAccount(),
                ),
            ),
            SettingsCategory(
                R.string.settings_category_shopper_information,
                listOf(
                    getShopperLocale(),
                    getShopperReference(),
                    getShopperEmail(),
                ),
            ),
            SettingsCategory(
                R.string.settings_category_card,
                listOf(
                    getThreeDSMode(),
                    getAddressMode(),
                    getInstallmentOptionsMode(),
                    getInstallmentAmountShown(),
                    getCardScannerShown(),
                ),
            ),
            SettingsCategory(
                R.string.settings_category_drop_in,
                listOf(
                    getRemoveStoredPaymentMethodEnabled(),
                    getSplitCardFundingSources(),
                    getDropInRedirectHandlingEnabled(),
                ),
            ),
            SettingsCategory(
                R.string.settings_category_analytics,
                listOf(
                    getAnalyticsMode(),
                ),
            ),
            SettingsCategory(
                R.string.settings_category_app,
                listOf(
                    getInstantPaymentMethodType(),
                    getUITheme(),
                ),
            ),
            SettingsCategory(
                R.string.settings_category_netlify_authentication,
                listOf(
                    getNetlifyAuthenticationEnabled(),
                    getNetlifyPassword(),
                ),
            ),
        )
    }

    private fun getMerchantAccount(): SettingsItem {
        return SettingsItem.Text(
            identifier = SettingsIdentifier.MERCHANT_ACCOUNT,
            titleResId = R.string.settings_title_merchant_account,
            subtitle = UIText.String(keyValueStorage.getMerchantAccount()),
        )
    }

    private fun getAmount(): SettingsItem {
        return SettingsItem.Text(
            identifier = SettingsIdentifier.AMOUNT,
            titleResId = R.string.settings_title_amount,
            subtitle = UIText.String(keyValueStorage.getOldAmount().value.toString()),
        )
    }

    private fun getThreeDSMode(): SettingsItem {
        val threeDSMode = keyValueStorage.getThreeDSMode()
        val displayValue = requireNotNull(SettingsLists.threeDSModes[threeDSMode])

        return SettingsItem.Text(
            identifier = SettingsIdentifier.THREE_DS_MODE,
            titleResId = R.string.settings_title_threeds_mode,
            subtitle = UIText.Resource(displayValue),
        )
    }

    private fun getShopperReference(): SettingsItem {
        return SettingsItem.Text(
            identifier = SettingsIdentifier.SHOPPER_REFERENCE,
            titleResId = R.string.settings_title_shopper_reference,
            subtitle = UIText.String(keyValueStorage.getShopperReference()),
        )
    }

    private fun getIntegrationRegion(): SettingsItem {
        val country = keyValueStorage.getCountry()
        val integrationRegion = IntegrationRegion.valueOf(country)
        val displayValue = integrationRegionUIMapper.getIntegrationRegionDisplayData(integrationRegion).uiText
        return SettingsItem.Text(
            identifier = SettingsIdentifier.INTEGRATION_REGION,
            titleResId = R.string.settings_title_integration_region,
            subtitle = displayValue,
        )
    }

    private fun getIntegrationFlow(): SettingsItem {
        val integrationFlow = keyValueStorage.getIntegrationFlow()
        val displayValue = requireNotNull(SettingsLists.integrationFlows[integrationFlow])

        return SettingsItem.Text(
            identifier = SettingsIdentifier.INTEGRATION_FLOW,
            titleResId = R.string.settings_title_integration_flow,
            subtitle = UIText.Resource(displayValue),
        )
    }

    private fun getShopperLocale(): SettingsItem {
        val shopperLocale = keyValueStorage.getShopperLocale()
        val subtitle = if (shopperLocale != null) {
            UIText.String(shopperLocale)
        } else {
            when (keyValueStorage.getIntegrationFlow()) {
                IntegrationFlow.SESSIONS -> {
                    UIText.Resource(R.string.settings_shopper_locale_sessions_flow_placeholder)
                }

                IntegrationFlow.ADVANCED -> {
                    UIText.Resource(
                        R.string.settings_shopper_locale_advanced_flow_placeholder,
                        localeProvider.locale.toLanguageTag(),
                    )
                }
            }
        }

        return SettingsItem.Text(
            identifier = SettingsIdentifier.SHOPPER_LOCALE,
            titleResId = R.string.settings_title_shopper_locale,
            subtitle = subtitle,
        )
    }

    private fun getShopperEmail(): SettingsItem {
        val subtitle = keyValueStorage.getShopperEmail()?.let {
            UIText.String(it)
        } ?: UIText.Resource(R.string.settings_null_value_placeholder)

        return SettingsItem.Text(
            identifier = SettingsIdentifier.SHOPPER_EMAIL,
            titleResId = R.string.settings_title_shopper_email,
            subtitle = subtitle,
        )
    }

    private fun getAddressMode(): SettingsItem {
        val cardAddressMode = keyValueStorage.getCardAddressMode()
        val displayValue = requireNotNull(SettingsLists.cardAddressModes[cardAddressMode])

        return SettingsItem.Text(
            identifier = SettingsIdentifier.ADDRESS_MODE,
            titleResId = R.string.settings_title_address_mode,
            subtitle = UIText.Resource(displayValue),
        )
    }

    private fun getInstallmentOptionsMode(): SettingsItem {
        val installmentOptionsMode = keyValueStorage.getInstallmentOptionsMode()
        val displayValue = requireNotNull(SettingsLists.cardInstallmentOptionsModes[installmentOptionsMode])

        return SettingsItem.Text(
            identifier = SettingsIdentifier.INSTALLMENTS_MODE,
            titleResId = R.string.settings_title_card_installment_options_mode,
            subtitle = UIText.Resource(displayValue),
        )
    }

    private fun getInstallmentAmountShown(): SettingsItem {
        return SettingsItem.Switch(
            identifier = SettingsIdentifier.SHOW_INSTALLMENT_AMOUNT,
            titleResId = R.string.settings_title_card_installment_show_amount,
            checked = keyValueStorage.isInstallmentAmountShown(),
        )
    }

    private fun getCardScannerShown(): SettingsItem {
        return SettingsItem.Switch(
            identifier = SettingsIdentifier.SHOW_CARD_SCANNER,
            titleResId = R.string.settings_title_card_show_scanner,
            checked = keyValueStorage.isCardScannerShown(),
        )
    }

    private fun getSplitCardFundingSources(): SettingsItem {
        return SettingsItem.Switch(
            identifier = SettingsIdentifier.SPLIT_CARD_FUNDING_SOURCES,
            titleResId = R.string.settings_title_split_card_funding_sources,
            checked = keyValueStorage.isSplitCardFundingSources(),
        )
    }

    private fun getRemoveStoredPaymentMethodEnabled(): SettingsItem {
        return SettingsItem.Switch(
            identifier = SettingsIdentifier.REMOVE_STORED_PAYMENT_METHOD,
            titleResId = R.string.settings_title_remove_stored_payment_method,
            checked = keyValueStorage.isRemoveStoredPaymentMethodEnabled(),
        )
    }

    // Read from the system, which keeps the state set by DropIn.setRedirectHandlingEnabled
    private fun getDropInRedirectHandlingEnabled(): SettingsItem {
        val component = ComponentName(context, DropInRedirectHandlingActivity::class.java)
        val state = context.packageManager.getComponentEnabledSetting(component)
        return SettingsItem.Switch(
            identifier = SettingsIdentifier.DROP_IN_REDIRECT_HANDLING,
            titleResId = R.string.settings_title_drop_in_redirect_handling,
            checked = state != PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
        )
    }

    private fun getInstantPaymentMethodType(): SettingsItem {
        return SettingsItem.Text(
            identifier = SettingsIdentifier.INSTANT_PAYMENT_METHOD_TYPE,
            titleResId = R.string.settings_title_instant_payment_method_type,
            subtitle = UIText.String(keyValueStorage.getInstantPaymentMethodType()),
        )
    }

    private fun getAnalyticsMode(): SettingsItem {
        val analyticsMode = keyValueStorage.getAnalyticsMode()
        val displayValue = requireNotNull(SettingsLists.analyticsModes[analyticsMode])

        return SettingsItem.Text(
            identifier = SettingsIdentifier.ANALYTICS_MODE,
            titleResId = R.string.settings_title_analytics_mode,
            subtitle = UIText.Resource(displayValue),
        )
    }

    private fun getUITheme(): SettingsItem {
        val theme = uiThemeRepository.theme
        val displayValue = requireNotNull(SettingsLists.uiThemes[theme])
        return SettingsItem.Text(
            identifier = SettingsIdentifier.UI_THEME,
            titleResId = R.string.settings_title_ui_theme,
            subtitle = UIText.Resource(displayValue),
        )
    }

    private fun getOnBeforeSubmitMode(): SettingsItem {
        val onBeforeSubmitMode = keyValueStorage.getOnBeforeSubmitMode()
        val displayValue = requireNotNull(SettingsLists.onBeforeSubmitModes[onBeforeSubmitMode])
        return SettingsItem.Text(
            identifier = SettingsIdentifier.ON_BEFORE_SUBMIT_MODE,
            titleResId = R.string.settings_title_on_before_submit_mode,
            subtitle = UIText.Resource(displayValue),
        )
    }

    private fun getNetlifyAuthenticationEnabled(): SettingsItem {
        return SettingsItem.Switch(
            identifier = SettingsIdentifier.NETLIFY_AUTHENTICATION_ENABLED,
            titleResId = R.string.settings_title_netlify_authentication_enabled,
            checked = keyValueStorage.isNetlifyAuthenticationEnabled(),
        )
    }

    private fun getNetlifyPassword(): SettingsItem {
        val subtitle = if (keyValueStorage.getNetlifyPassword() != null) {
            UIText.Resource(R.string.settings_masked_value_placeholder)
        } else {
            UIText.Resource(R.string.settings_null_value_placeholder)
        }

        return SettingsItem.Text(
            identifier = SettingsIdentifier.NETLIFY_PASSWORD,
            titleResId = R.string.settings_title_netlify_password,
            subtitle = subtitle,
        )
    }

    @Suppress("LongMethod", "CyclomaticComplexMethod")
    fun getEditSettingDialogData(settingsItem: SettingsItem): EditSettingDialogData {
        return when (settingsItem.identifier) {
            SettingsIdentifier.MERCHANT_ACCOUNT -> {
                EditSettingDialogData.Text(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_merchant_account,
                    text = keyValueStorage.getMerchantAccount(),
                    placeholder = defaultValueText(SettingsDefaults.MERCHANT_ACCOUNT),
                )
            }

            SettingsIdentifier.AMOUNT -> {
                EditSettingDialogData.Text(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_amount,
                    text = keyValueStorage.getOldAmount().value.toString(),
                    inputType = EditSettingDialogData.Text.InputType.INTEGER,
                    placeholder = defaultValueText(SettingsDefaults.AMOUNT.toString()),
                )
            }

            SettingsIdentifier.THREE_DS_MODE -> {
                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_threeds_mode,
                    items = SettingsLists.threeDSModes.entries.map {
                        EditSettingDialogData.SingleSelectList.Item(
                            text = UIText.Resource(it.value),
                            value = it.key,
                        )
                    },
                )
            }

            SettingsIdentifier.SHOPPER_REFERENCE -> {
                EditSettingDialogData.Text(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_shopper_reference,
                    text = keyValueStorage.getShopperReference(),
                    placeholder = defaultValueText(SettingsDefaults.SHOPPER_REFERENCE),
                )
            }

            SettingsIdentifier.INTEGRATION_REGION -> {
                val items = IntegrationRegion.entries.map { integrationRegion ->
                    integrationRegionUIMapper.getIntegrationRegionDisplayData(integrationRegion)
                }
                    .sortedBy { it.localizedCountryName }
                    .map { integrationRegion ->
                        EditSettingDialogData.SingleSelectList.Item(
                            text = integrationRegion.uiText,
                            value = integrationRegion.integrationRegion,
                        )
                    }

                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_integration_region,
                    items = items,
                )
            }

            SettingsIdentifier.SHOPPER_LOCALE -> {
                EditSettingDialogData.Text(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_shopper_locale,
                    text = keyValueStorage.getShopperLocale().orEmpty(),
                    placeholder = UIText.Resource(R.string.settings_format_helper_locale),
                )
            }

            SettingsIdentifier.SHOPPER_EMAIL -> {
                EditSettingDialogData.Text(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_shopper_email,
                    text = keyValueStorage.getShopperEmail().orEmpty(),
                )
            }

            SettingsIdentifier.ADDRESS_MODE -> {
                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_address_mode,
                    items = SettingsLists.cardAddressModes.entries.map {
                        EditSettingDialogData.SingleSelectList.Item(
                            text = UIText.Resource(it.value),
                            value = it.key,
                        )
                    },
                )
            }

            SettingsIdentifier.INSTALLMENTS_MODE -> {
                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_card_installment_options_mode,
                    items = SettingsLists.cardInstallmentOptionsModes.entries.map {
                        EditSettingDialogData.SingleSelectList.Item(
                            text = UIText.Resource(it.value),
                            value = it.key,
                        )
                    },
                )
            }

            SettingsIdentifier.INSTANT_PAYMENT_METHOD_TYPE -> {
                EditSettingDialogData.Text(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_instant_payment_method_type,
                    text = keyValueStorage.getInstantPaymentMethodType(),
                    placeholder = defaultValueText(SettingsDefaults.INSTANT_PAYMENT_METHOD_TYPE),
                )
            }

            SettingsIdentifier.ANALYTICS_MODE -> {
                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_analytics_mode,
                    items = SettingsLists.analyticsModes.entries.map {
                        EditSettingDialogData.SingleSelectList.Item(
                            text = UIText.Resource(it.value),
                            value = it.key,
                        )
                    },
                )
            }

            SettingsIdentifier.UI_THEME -> {
                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_ui_theme,
                    items = SettingsLists.uiThemes.entries.map {
                        EditSettingDialogData.SingleSelectList.Item(
                            text = UIText.Resource(it.value),
                            value = it.key,
                        )
                    },
                )
            }

            SettingsIdentifier.INTEGRATION_FLOW -> {
                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_integration_flow,
                    items = SettingsLists.integrationFlows.entries.map {
                        EditSettingDialogData.SingleSelectList.Item(
                            text = UIText.Resource(it.value),
                            value = it.key,
                        )
                    },
                )
            }

            SettingsIdentifier.ON_BEFORE_SUBMIT_MODE -> {
                EditSettingDialogData.SingleSelectList(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_on_before_submit_mode,
                    items = SettingsLists.onBeforeSubmitModes.entries.map {
                        EditSettingDialogData.SingleSelectList.Item(
                            text = UIText.Resource(it.value),
                            value = it.key,
                        )
                    },
                )
            }

            SettingsIdentifier.NETLIFY_PASSWORD -> {
                EditSettingDialogData.Text(
                    identifier = settingsItem.identifier,
                    titleResId = R.string.settings_title_netlify_password,
                    text = keyValueStorage.getNetlifyPassword().orEmpty(),
                    inputType = EditSettingDialogData.Text.InputType.PASSWORD,
                )
            }

            SettingsIdentifier.SHOW_INSTALLMENT_AMOUNT,
            SettingsIdentifier.SHOW_CARD_SCANNER,
            SettingsIdentifier.SPLIT_CARD_FUNDING_SOURCES,
            SettingsIdentifier.REMOVE_STORED_PAYMENT_METHOD,
            SettingsIdentifier.DROP_IN_REDIRECT_HANDLING,
            SettingsIdentifier.NETLIFY_AUTHENTICATION_ENABLED -> {
                error("Edit mode is not applicable with boolean settings")
            }
        }
    }

    private fun defaultValueText(defaultValue: String): UIText.Resource {
        return UIText.Resource(R.string.settings_default_value, defaultValue)
    }
}
