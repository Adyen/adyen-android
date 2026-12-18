/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 2/9/2025.
 */

package com.adyen.checkout.core.common.localization

import androidx.annotation.StringRes
import com.adyen.checkout.core.R
import com.adyen.checkout.core.common.internal.ApiExemption
import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString

/**
 * Identifies a piece of user-facing text displayed by the checkout UI.
 *
 * Each key maps to a localized string that can be overridden through a
 * [CheckoutLocalizationProvider], allowing you to customize the copy shown to the shopper.
 *
 * The keys are provided as constants in the [companion object][CheckoutLocalizationKey.Companion]. New keys can be
 * added in future versions, so include an `else` branch when you match on a key in a `when` expression.
 */
@IntentionallyWithoutEqualsHashCodeOrToString(
    description = ApiExemption.IDENTITY_EQUALITY,
    reason = ExemptionReason.API_DESIGN,
)
public class CheckoutLocalizationKey private constructor(
    @StringRes internal val defaultResId: Int,
) {

    public companion object {
        public val ADDRESS_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_title)
        public val ADDRESS_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_description)
        public val ADDRESS_SAVE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_save_label)
        public val ADDRESS_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_label)
        public val ADDRESS_COUNTRY_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_country_label)
        public val ADDRESS_COUNTRY_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_country_error)
        public val ADDRESS_STREET_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_street_label)
        public val ADDRESS_STREET_LABEL_ADDRESS: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_street_label_address)

        public val ADDRESS_STREET_LABEL_NAME_AND_BLOCK_NUMBER: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_street_label_name_and_block_number,
        )

        public val ADDRESS_STREET_ERROR_EMPTY: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_street_error_empty)

        public val ADDRESS_STREET_ERROR_EMPTY_ADDRESS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_street_error_empty_address,
        )

        public val ADDRESS_STREET_ERROR_EMPTY_NAME_AND_BLOCK_NUMBER: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_street_error_empty_name_and_block_number,
        )

        public val ADDRESS_HOUSE_NUMBER_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_house_number_label)

        public val ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_house_number_label_apartment_suite,
        )

        public val ADDRESS_HOUSE_NUMBER_LABEL_BUILDING_NAME_ROOM_NUMBER: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_address_house_number_label_building_name_room_number,
            )

        public val ADDRESS_HOUSE_NUMBER_ERROR_EMPTY: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_house_number_error_empty,
        )

        public val ADDRESS_POSTAL_CODE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_postal_code_label)

        public val ADDRESS_POSTAL_CODE_LABEL_ZIP_CODE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_postal_code_label_zip_code,
        )

        public val ADDRESS_POSTAL_CODE_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_postal_code_error)

        public val ADDRESS_POSTAL_CODE_ERROR_EMPTY: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_postal_code_error_empty,
        )

        public val ADDRESS_POSTAL_CODE_ERROR_EMPTY_ZIP_CODE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_postal_code_error_empty_zip_code,
        )

        public val ADDRESS_POSTAL_CODE_ERROR_ZIP_CODE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_postal_code_error_zip_code,
        )

        public val ADDRESS_CITY_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_city_label)
        public val ADDRESS_CITY_LABEL_CITY_TOWN: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_city_label_city_town)
        public val ADDRESS_CITY_ERROR_EMPTY: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_address_city_error_empty)

        public val ADDRESS_CITY_ERROR_EMPTY_CITY_TOWN: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_city_error_empty_city_town,
        )

        public val ADDRESS_STATE_OR_PROVINCE_LABEL: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_state_or_province_label,
        )

        public val ADDRESS_STATE_OR_PROVINCE_LABEL_STATE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_state_or_province_label_state,
        )

        public val ADDRESS_STATE_OR_PROVINCE_LABEL_PROVINCE_OR_TERRITORY: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_address_state_or_province_label_province_or_territory,
            )

        public val ADDRESS_STATE_OR_PROVINCE_LABEL_PREFECTURE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_state_or_province_label_prefecture,
        )

        public val ADDRESS_STATE_OR_PROVINCE_ERROR_STATE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_state_or_province_error_state,
        )

        public val ADDRESS_STATE_OR_PROVINCE_ERROR_PROVINCE_OR_TERRITORY: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_address_state_or_province_error_province_or_territory,
            )

        public val ADDRESS_STATE_OR_PROVINCE_ERROR_PREFECTURE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_state_or_province_error_prefecture,
        )

        public val ADDRESS_INVALID_CHARACTERS_ERROR: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_address_invalid_characters_error,
        )

        public val AUTHENTICATION_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_authentication_title)
        public val AUTHENTICATION_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_authentication_description)
        public val AUTHENTICATION_STATUS: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_authentication_status)
        public val AWAIT_TITLE: CheckoutLocalizationKey = CheckoutLocalizationKey(R.string.adyen_checkout_await_title)
        public val AWAIT_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_await_description)
        public val AWAIT_STATUS: CheckoutLocalizationKey = CheckoutLocalizationKey(R.string.adyen_checkout_await_status)
        public val CARD_NUMBER_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_number_label)
        public val CARD_NUMBER_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_number_error)
        public val CARD_EXPIRY_DATE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_expiry_date_label)
        public val CARD_EXPIRY_DATE_HINT: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_expiry_date_hint)
        public val CARD_EXPIRY_DATE_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_expiry_date_error)

        public val CARD_EXPIRY_DATE_ERROR_TOO_OLD: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_expiry_date_error_too_old,
        )

        public val CARD_EXPIRY_DATE_ERROR_TOO_FAR_IN_FUTURE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_expiry_date_error_too_far_in_future,
        )

        public val CARD_SECURITY_CODE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_security_code_label)

        public val CARD_SECURITY_CODE_HINT_THREE_DIGITS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_security_code_hint_three_digits,
        )

        public val CARD_SECURITY_CODE_HINT_FOUR_DIGITS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_security_code_hint_four_digits,
        )

        public val CARD_SECURITY_CODE_ERROR_EMPTY_THREE_DIGITS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_security_code_error_empty_three_digits,
        )

        public val CARD_SECURITY_CODE_ERROR_EMPTY_FOUR_DIGITS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_security_code_error_empty_four_digits,
        )

        public val CARD_SECURITY_CODE_ERROR_INCOMPLETE_THREE_DIGITS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_security_code_error_incomplete_three_digits,
        )

        public val CARD_SECURITY_CODE_ERROR_INCOMPLETE_FOUR_DIGITS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_security_code_error_incomplete_four_digits,
        )

        public val CARD_HOLDER_NAME_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_holder_name_label)
        public val CARD_HOLDER_NAME_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_holder_name_error)
        public val CARD_STORE_DETAILS_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_store_details_label)

        public val CARD_NUMBER_ERROR_UNSUPPORTED_BRAND: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_number_error_unsupported_brand,
        )

        public val CARD_DUAL_BRAND_SELECTOR_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_dual_brand_selector_description,
        )

        public val CARD_SOCIAL_SECURITY_NUMBER_LABEL: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_social_security_number_label,
        )

        public val CARD_SOCIAL_SECURITY_NUMBER_ERROR: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_social_security_number_error,
        )

        public val CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_label,
        )

        public val CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL_TAX_NUMBER: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_label_tax_number,
            )

        public val CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_ERROR: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_error,
        )

        public val CARD_KCP_PASSWORD_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_kcp_password_label)
        public val CARD_KCP_PASSWORD_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_kcp_password_error)
        public val CARD_POSTAL_CODE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_postal_code_label)
        public val CARD_POSTAL_CODE_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_postal_code_error)
        public val CARD_BILLING_ADDRESS_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_billing_address_title)
        public val CARD_BILLING_ADDRESS_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_billing_address_error)
        public val CARD_INSTALLMENTS_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_card_installments_title)

        public val CARD_INSTALLMENTS_ONE_TIME_LABEL: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_one_time_label,
        )

        public val CARD_INSTALLMENTS_REVOLVING_LABEL: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_revolving_label,
        )

        public val CARD_INSTALLMENTS_REGULAR_LABEL: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_regular_label,
        )

        public val CARD_INSTALLMENTS_PICKER_TITLE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_picker_title,
        )

        public val CARD_INSTALLMENTS_PICKER_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_picker_description,
        )

        public val CARD_INSTALLMENTS_ONE_TIME_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_one_time_description,
        )

        public val CARD_INSTALLMENTS_REVOLVING_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_revolving_description,
        )

        public val CARD_INSTALLMENTS_REGULAR_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_regular_description,
        )

        public val CARD_INSTALLMENTS_REGULAR_DESCRIPTION_WITH_PRICE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_card_installments_regular_description_with_price,
        )

        public val COUNTRY_PICKER_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_country_picker_title)
        public val COUNTRY_PICKER_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_country_picker_description)

        public val DROPIN_GENERIC_PAYMENT_METHOD_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_generic_payment_method_description,
        )

        public val DROPIN_GENERIC_PAYMENT_METHOD_PROGRESS_STATUS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_generic_payment_method_progress_status,
        )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_TITLE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_stored_payment_method_management_title,
        )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_description,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_CARDS_SECTION_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_cards_section_title,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_OTHERS_SECTION_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_others_section_title,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_remove_label,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_CONFIRMATION_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_remove_confirmation_label,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVAL_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_removal_error,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_empty_title,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_empty_description,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_PAYMENT_OPTIONS_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_management_payment_options_label,
            )

        public val DROPIN_PRESELECTED_PAYMENT_METHOD_OTHER_PAYMENT_METHODS_BUTTON_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_preselected_payment_method_other_payment_methods_button_label,
            )

        public val DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_payment_method_list_title_payment_options,
        )

        public val DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_payment_method_list_title_save_details,
        )

        public val DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_payment_method_list_description_complete_payment,
            )

        public val DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_payment_method_list_description_save_details,
            )

        public val DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_payment_method_list_favorites_section_title,
            )

        public val DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_payment_method_list_favorites_section_action_label,
            )

        public val DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_payment_method_list_payment_options_section_title,
            )

        public val DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE_WITH_FAVORITES: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_payment_method_list_payment_options_section_title_with_favorites,
            )

        public val DROPIN_PRESELECTED_PAYMENT_METHOD_BUTTON_LABEL: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_preselected_payment_method_button_label,
        )

        public val DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_stored_payment_method_description,
        )

        public val DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_SAVE_DETAILS: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_description_save_details,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT: CheckoutLocalizationKey =
            CheckoutLocalizationKey(
                R.string.adyen_checkout_dropin_stored_payment_method_description_with_amount,
            )

        public val DROPIN_STORED_PAYMENT_METHOD_STATUS_EXPIRED: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_dropin_stored_payment_method_status_expired,
        )

        public val GENERAL_BACK_ACCESSIBILITY: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_general_back_accessibility)
        public val GENERAL_CANCEL_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_general_cancel_label)
        public val GENERAL_CLOSE_ACCESSIBILITY: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_general_close_accessibility)
        public val GENERAL_OPTIONAL_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_general_optional_label)
        public val GENERAL_SEARCH_PLACEHOLDER: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_general_search_placeholder)
        public val MBWAY_COUNTRY_CODE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_mbway_country_code_label)

        public val MBWAY_COUNTRY_CODE_PICKER_TITLE: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_mbway_country_code_picker_title,
        )

        public val MBWAY_COUNTRY_CODE_PICKER_DESCRIPTION: CheckoutLocalizationKey = CheckoutLocalizationKey(
            R.string.adyen_checkout_mbway_country_code_picker_description,
        )

        public val MBWAY_PHONE_NUMBER_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_mbway_phone_number_error)
        public val MBWAY_PHONE_NUMBER_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_mbway_phone_number_label)
        public val BLIK_CODE_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_blik_code_label)
        public val BLIK_CODE_HINT: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_blik_code_hint)
        public val BLIK_CODE_ERROR: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_blik_code_error)
        public val BLIK_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_blik_description)
        public val PAY_BUTTON_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_pay_button_label)
        public val PAY_BUTTON_LABEL_ZERO_AMOUNT: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_pay_button_label_zero_amount)
        public val PAY_BUTTON_LABEL_WITH_AMOUNT: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_pay_button_label_with_amount)
        public val REDIRECT_TITLE: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_redirect_title)
        public val REDIRECT_DESCRIPTION: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_redirect_description)
        public val REDIRECT_STATUS: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_redirect_status)
        public val STORE_DETAILS_LABEL: CheckoutLocalizationKey =
            CheckoutLocalizationKey(R.string.adyen_checkout_store_details_label)
    }
}
