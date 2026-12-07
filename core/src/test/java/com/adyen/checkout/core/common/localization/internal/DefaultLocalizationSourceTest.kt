/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 21/9/2026.
 */

package com.adyen.checkout.core.common.localization.internal

import android.content.Context
import com.adyen.checkout.core.R
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments.arguments
import org.junit.jupiter.params.provider.MethodSource
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.any
import org.mockito.kotlin.doAnswer
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.whenever

// The Context is mocked instead of using Robolectric because string resources are not packaged into unit
// tests in this project, so the resources can only be told apart by their id here.
@ExtendWith(MockitoExtension::class)
internal class DefaultLocalizationSourceTest(
    @param:Mock private val context: Context,
) {

    // The compiler already guarantees every key is mapped, but not that it is mapped to a resource of its own.
    // Reusing one resource for two keys silently ties their copy together and makes one of them impossible to
    // override on its own, which is the mistake a new key is most likely to introduce.
    @Test
    fun `when every key is resolved, then no two keys share a string resource`() {
        whenever(context.getString(any())) doAnswer { invocation ->
            invocation.getArgument<Int>(0).toString()
        }
        val source = DefaultLocalizationSource()

        val keysByResource = CheckoutLocalizationKey.entries.groupBy { source.getString(context, it) }

        assertEquals(emptyList<List<CheckoutLocalizationKey>>(), keysByResource.values.filter { it.size > 1 })
    }

    // The security code keys share their canonical names with iOS; pin each one to its exact resource so a
    // copy-paste mistake in the mapping cannot swap e.g. the empty and incomplete variants.
    @ParameterizedTest
    @MethodSource("securityCodeKeySource")
    fun `when a card security code key is resolved then its canonical resource is returned`(
        key: CheckoutLocalizationKey,
        expectedResId: Int,
    ) {
        // GIVEN
        whenever(context.getString(expectedResId)) doReturn "expected:$expectedResId"
        val source = DefaultLocalizationSource()

        // WHEN
        val resolved = source.getString(context, key)

        // THEN
        assertEquals("expected:$expectedResId", resolved)
    }

    // Pins keys whose resources were split or renamed to their own resource; see ownResourceKeySource for why each
    // one is here.
    @ParameterizedTest
    @MethodSource("ownResourceKeySource")
    fun `when a key is resolved then its own resource is returned`(
        key: CheckoutLocalizationKey,
        expectedResId: Int,
    ) {
        // GIVEN
        whenever(context.getString(expectedResId)) doReturn "expected:$expectedResId"
        val source = DefaultLocalizationSource()

        // WHEN
        val resolved = source.getString(context, key)

        // THEN
        assertEquals("expected:$expectedResId", resolved)
    }

    companion object {

        @JvmStatic
        fun ownResourceKeySource() = listOf(
            // key, expectedResId
            // The store details copy is split into a card-specific and a generic key, mirroring iOS, so the card copy
            // cannot leak into other payment methods or the other way around.
            arguments(
                CheckoutLocalizationKey.CARD_STORE_DETAILS_LABEL,
                R.string.adyen_checkout_card_store_details_label,
            ),
            arguments(
                CheckoutLocalizationKey.STORE_DETAILS_LABEL,
                R.string.adyen_checkout_store_details_label,
            ),
            // Pins the hint to its aligned resource name; the old checkout_card_expiry_date_hint was overridden by the
            // v5 card module.
            arguments(
                CheckoutLocalizationKey.CARD_EXPIRY_DATE_HINT,
                R.string.adyen_checkout_card_expiry_date_hint,
            ),
            // Each address field has an error per label variant instead of one error formatted with the label. The
            // variants only differ in their last tokens, so pin each one to its resource to catch a swapped mapping.
            arguments(
                CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY,
                R.string.adyen_checkout_address_street_error_empty,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_ADDRESS,
                R.string.adyen_checkout_address_street_error_empty_address,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_NAME_AND_BLOCK_NUMBER,
                R.string.adyen_checkout_address_street_error_empty_name_and_block_number,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_ERROR_EMPTY,
                R.string.adyen_checkout_address_house_number_error_empty,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_ERROR_EMPTY_APARTMENT_SUITE,
                R.string.adyen_checkout_address_house_number_error_empty_apartment_suite,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_ERROR_EMPTY_BUILDING_NAME_ROOM_NUMBER,
                R.string.adyen_checkout_address_house_number_error_empty_building_name_room_number,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR,
                R.string.adyen_checkout_address_postal_code_error,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_EMPTY,
                R.string.adyen_checkout_address_postal_code_error_empty,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_EMPTY_ZIP_CODE,
                R.string.adyen_checkout_address_postal_code_error_empty_zip_code,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_ZIP_CODE,
                R.string.adyen_checkout_address_postal_code_error_zip_code,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_CITY_ERROR_EMPTY,
                R.string.adyen_checkout_address_city_error_empty,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_CITY_ERROR_EMPTY_CITY_TOWN,
                R.string.adyen_checkout_address_city_error_empty_city_town,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_STATE,
                R.string.adyen_checkout_address_state_or_province_error_state,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_PROVINCE_OR_TERRITORY,
                R.string.adyen_checkout_address_state_or_province_error_province_or_territory,
            ),
            arguments(
                CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_PREFECTURE,
                R.string.adyen_checkout_address_state_or_province_error_prefecture,
            ),
        )

        @JvmStatic
        fun securityCodeKeySource() = listOf(
            // key, expectedResId
            arguments(
                CheckoutLocalizationKey.CARD_SECURITY_CODE_LABEL,
                R.string.adyen_checkout_card_security_code_label,
            ),
            arguments(
                CheckoutLocalizationKey.CARD_SECURITY_CODE_HINT_THREE_DIGITS,
                R.string.adyen_checkout_card_security_code_hint_three_digits,
            ),
            arguments(
                CheckoutLocalizationKey.CARD_SECURITY_CODE_HINT_FOUR_DIGITS,
                R.string.adyen_checkout_card_security_code_hint_four_digits,
            ),
            arguments(
                CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_EMPTY_THREE_DIGITS,
                R.string.adyen_checkout_card_security_code_error_empty_three_digits,
            ),
            arguments(
                CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_EMPTY_FOUR_DIGITS,
                R.string.adyen_checkout_card_security_code_error_empty_four_digits,
            ),
            arguments(
                CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_INCOMPLETE_THREE_DIGITS,
                R.string.adyen_checkout_card_security_code_error_incomplete_three_digits,
            ),
            arguments(
                CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_INCOMPLETE_FOUR_DIGITS,
                R.string.adyen_checkout_card_security_code_error_incomplete_four_digits,
            ),
        )
    }
}
