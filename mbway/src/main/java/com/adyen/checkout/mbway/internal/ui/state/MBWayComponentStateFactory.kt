/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 9/12/2025.
 */

package com.adyen.checkout.mbway.internal.ui.state

import com.adyen.checkout.core.common.internal.helper.CountryUtils
import com.adyen.checkout.core.components.PrefillData
import com.adyen.checkout.core.components.internal.ui.model.CountryModel
import com.adyen.checkout.core.components.internal.ui.state.ComponentStateFactory
import com.adyen.checkout.core.components.internal.ui.state.model.TextInputComponentState
import java.util.Locale

internal class MBWayComponentStateFactory(
    private val shopperLocale: Locale,
    private val prefilledPhoneNumber: PrefillData.PhoneNumber?,
) : ComponentStateFactory<MBWayComponentState> {

    override fun createInitialState(): MBWayComponentState {
        val countries = getSupportedCountries(shopperLocale)
        val selectedCountry = getInitiallySelectedCountry(countries)
        return MBWayComponentState(
            countries = countries,
            selectedCountryCode = selectedCountry,
            phoneNumber = TextInputComponentState(text = getPrefilledNumber(selectedCountry)),
            isLoading = false,
        )
    }

    private fun getSupportedCountries(shopperLocale: Locale): List<CountryModel> =
        CountryUtils.getLocalizedCountries(shopperLocale, SUPPORTED_COUNTRIES)

    /** The country of the prefilled calling code, or Portugal when the calling code matches no supported country. */
    private fun getInitiallySelectedCountry(countries: List<CountryModel>): CountryModel =
        countries.firstOrNull { it.callingCode == prefilledPhoneNumber?.callingCode }
            ?: countries.first { it.isoCode == ISO_CODE_PORTUGAL }

    /** The prefilled number is only used when it is valid for the phone number field with the selected country. */
    private fun getPrefilledNumber(selectedCountry: CountryModel): String =
        prefilledPhoneNumber?.number
            ?.takeIf { MBWayValidationUtils.isPhoneNumberValid(selectedCountry.callingCode, it) }
            .orEmpty()

    companion object {
        private const val ISO_CODE_PORTUGAL = "PT"
        private const val ISO_CODE_SPAIN = "ES"
        private val SUPPORTED_COUNTRIES = listOf(ISO_CODE_PORTUGAL, ISO_CODE_SPAIN)
    }
}
