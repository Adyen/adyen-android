/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 */

package com.adyen.checkout.example.ui.settings.viewmodel

import com.adyen.checkout.example.data.storage.KeyValueStorage
import com.adyen.checkout.example.ui.settings.model.EditSettingData
import com.adyen.checkout.example.ui.settings.model.SettingsIdentifier
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify

internal class SettingsEditorTest {

    private val keyValueStorage: KeyValueStorage = mock()

    private val settingsEditor = SettingsEditor(
        keyValueStorage = keyValueStorage,
        uiThemeRepository = mock(),
        context = mock(),
    )

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun `when show card scanner switch is edited then value is stored`(isCardScannerShown: Boolean) {
        val editSettingData = EditSettingData.Switch(SettingsIdentifier.SHOW_CARD_SCANNER, isCardScannerShown)

        settingsEditor.editSetting(editSettingData)

        verify(keyValueStorage).setCardScannerShown(isCardScannerShown)
    }

    @ParameterizedTest
    @ValueSource(booleans = [true, false])
    fun `when Netlify authentication switch is edited then value is stored`(isEnabled: Boolean) {
        val editSettingData = EditSettingData.Switch(SettingsIdentifier.NETLIFY_AUTHENTICATION_ENABLED, isEnabled)

        settingsEditor.editSetting(editSettingData)

        verify(keyValueStorage).setNetlifyAuthenticationEnabled(isEnabled)
    }

    @Test
    fun `when Netlify password is edited then value is stored`() {
        val editSettingData = EditSettingData.Text(SettingsIdentifier.NETLIFY_PASSWORD, "secret")

        settingsEditor.editSetting(editSettingData)

        verify(keyValueStorage).setNetlifyPassword("secret")
    }

    @ParameterizedTest
    @ValueSource(strings = ["", "  "])
    fun `when Netlify password is edited with a blank value then it is cleared`(value: String) {
        val editSettingData = EditSettingData.Text(SettingsIdentifier.NETLIFY_PASSWORD, value)

        settingsEditor.editSetting(editSettingData)

        verify(keyValueStorage).setNetlifyPassword(null)
    }
}
