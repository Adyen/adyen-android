package com.adyen.checkout.mbway.internal.ui.state

import com.adyen.checkout.core.components.PrefillData
import com.adyen.checkout.core.components.internal.ui.model.CountryModel
import com.adyen.checkout.core.components.internal.ui.state.model.TextInputComponentState
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource
import java.util.Locale

internal class MBWayComponentStateFactoryTest {

    @Test
    fun `when creating initial state, then conform with expected state`() {
        val actual = createFactory(prefilledPhoneNumber = null).createInitialState()

        val expected = MBWayComponentState(
            countries = listOf(COUNTRY_PT, COUNTRY_ES),
            selectedCountryCode = COUNTRY_PT,
            phoneNumber = TextInputComponentState(
                text = "",
                description = null,
                error = null,
            ),
            isLoading = false,
        )
        assertEquals(expected, actual)
    }

    @Nested
    inner class PrefillTest {

        @Test
        fun `when the calling code is of Spain, then Spain is selected and the number is prefilled`() {
            val phoneNumber = PrefillData.PhoneNumber(callingCode = "+34", number = "612345678")

            val actual = createFactory(phoneNumber).createInitialState()

            assertEquals(COUNTRY_ES, actual.selectedCountryCode)
            assertEquals("612345678", actual.phoneNumber.text)
        }

        @Test
        fun `when the calling code is of Portugal, then Portugal is selected and the number is prefilled`() {
            val phoneNumber = PrefillData.PhoneNumber(callingCode = "+351", number = "912345678")

            val actual = createFactory(phoneNumber).createInitialState()

            assertEquals(COUNTRY_PT, actual.selectedCountryCode)
            assertEquals("912345678", actual.phoneNumber.text)
        }

        @ParameterizedTest
        @ValueSource(strings = ["+31", "1", "351", "00351", ""])
        fun `when the calling code matches no country, then Portugal is selected and the number is prefilled`(
            callingCode: String,
        ) {
            val phoneNumber = PrefillData.PhoneNumber(callingCode = callingCode, number = "912345678")

            val actual = createFactory(phoneNumber).createInitialState()

            assertEquals(COUNTRY_PT, actual.selectedCountryCode)
            assertEquals("912345678", actual.phoneNumber.text)
        }

        @ParameterizedTest
        @ValueSource(strings = ["612 345 678", "+34612345678", "abc", "", "612", "6123456789012"])
        fun `when the calling code is valid and the number is not, then only the country is prefilled`(
            number: String,
        ) {
            val phoneNumber = PrefillData.PhoneNumber(callingCode = "+34", number = number)

            val actual = createFactory(phoneNumber).createInitialState()

            assertEquals(COUNTRY_ES, actual.selectedCountryCode)
            assertEquals("", actual.phoneNumber.text)
        }
    }

    private fun createFactory(prefilledPhoneNumber: PrefillData.PhoneNumber?) = MBWayComponentStateFactory(
        shopperLocale = Locale.US,
        prefilledPhoneNumber = prefilledPhoneNumber,
    )

    companion object {
        private val COUNTRY_PT = CountryModel(isoCode = "PT", countryName = "Portugal", callingCode = "+351")
        private val COUNTRY_ES = CountryModel(isoCode = "ES", countryName = "Spain", callingCode = "+34")
    }
}
