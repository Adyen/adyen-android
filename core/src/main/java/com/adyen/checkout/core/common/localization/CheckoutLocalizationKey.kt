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

/**
 * Identifies a piece of user-facing text displayed by the checkout UI.
 *
 * Each key maps to a localized string that can be overridden through a
 * [CheckoutLocalizationProvider], allowing you to customize the copy shown to the shopper.
 *
 * The keys are provided as constants in the [companion object][CheckoutLocalizationKey.Companion]. New keys can be
 * added in future versions, so include an `else` branch when you match on a key in a `when` expression.
 */
class CheckoutLocalizationKey private constructor(
    private val name: String,
    @StringRes internal val defaultResId: Int,
) {

    override fun toString(): String = name

    companion object {
        val ADDRESS_TITLE = CheckoutLocalizationKey("ADDRESS_TITLE", R.string.adyen_checkout_address_title)

        val ADDRESS_DESCRIPTION = CheckoutLocalizationKey(
            "ADDRESS_DESCRIPTION",
            R.string.adyen_checkout_address_description,
        )

        val ADDRESS_SAVE_LABEL = CheckoutLocalizationKey(
            "ADDRESS_SAVE_LABEL",
            R.string.adyen_checkout_address_save_label,
        )

        val ADDRESS_LABEL = CheckoutLocalizationKey("ADDRESS_LABEL", R.string.adyen_checkout_address_label)

        val ADDRESS_COUNTRY_LABEL = CheckoutLocalizationKey(
            "ADDRESS_COUNTRY_LABEL",
            R.string.adyen_checkout_address_country_label,
        )

        val ADDRESS_COUNTRY_ERROR = CheckoutLocalizationKey(
            "ADDRESS_COUNTRY_ERROR",
            R.string.adyen_checkout_address_country_error,
        )

        val ADDRESS_STREET_LABEL = CheckoutLocalizationKey(
            "ADDRESS_STREET_LABEL",
            R.string.adyen_checkout_address_street_label,
        )

        val ADDRESS_STREET_LABEL_ADDRESS = CheckoutLocalizationKey(
            "ADDRESS_STREET_LABEL_ADDRESS",
            R.string.adyen_checkout_address_street_label_address,
        )

        val ADDRESS_STREET_LABEL_NAME_AND_BLOCK_NUMBER = CheckoutLocalizationKey(
            "ADDRESS_STREET_LABEL_NAME_AND_BLOCK_NUMBER",
            R.string.adyen_checkout_address_street_label_name_and_block_number,
        )

        val ADDRESS_STREET_ERROR_EMPTY = CheckoutLocalizationKey(
            "ADDRESS_STREET_ERROR_EMPTY",
            R.string.adyen_checkout_address_street_error_empty,
        )

        val ADDRESS_STREET_ERROR_EMPTY_ADDRESS = CheckoutLocalizationKey(
            "ADDRESS_STREET_ERROR_EMPTY_ADDRESS",
            R.string.adyen_checkout_address_street_error_empty_address,
        )

        val ADDRESS_STREET_ERROR_EMPTY_NAME_AND_BLOCK_NUMBER = CheckoutLocalizationKey(
            "ADDRESS_STREET_ERROR_EMPTY_NAME_AND_BLOCK_NUMBER",
            R.string.adyen_checkout_address_street_error_empty_name_and_block_number,
        )

        val ADDRESS_HOUSE_NUMBER_LABEL = CheckoutLocalizationKey(
            "ADDRESS_HOUSE_NUMBER_LABEL",
            R.string.adyen_checkout_address_house_number_label,
        )

        val ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE = CheckoutLocalizationKey(
            "ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE",
            R.string.adyen_checkout_address_house_number_label_apartment_suite,
        )

        val ADDRESS_HOUSE_NUMBER_LABEL_BUILDING_NAME_ROOM_NUMBER = CheckoutLocalizationKey(
            "ADDRESS_HOUSE_NUMBER_LABEL_BUILDING_NAME_ROOM_NUMBER",
            R.string.adyen_checkout_address_house_number_label_building_name_room_number,
        )

        val ADDRESS_HOUSE_NUMBER_ERROR_EMPTY = CheckoutLocalizationKey(
            "ADDRESS_HOUSE_NUMBER_ERROR_EMPTY",
            R.string.adyen_checkout_address_house_number_error_empty,
        )

        val ADDRESS_POSTAL_CODE_LABEL = CheckoutLocalizationKey(
            "ADDRESS_POSTAL_CODE_LABEL",
            R.string.adyen_checkout_address_postal_code_label,
        )

        val ADDRESS_POSTAL_CODE_LABEL_ZIP_CODE = CheckoutLocalizationKey(
            "ADDRESS_POSTAL_CODE_LABEL_ZIP_CODE",
            R.string.adyen_checkout_address_postal_code_label_zip_code,
        )

        val ADDRESS_POSTAL_CODE_ERROR = CheckoutLocalizationKey(
            "ADDRESS_POSTAL_CODE_ERROR",
            R.string.adyen_checkout_address_postal_code_error,
        )

        val ADDRESS_POSTAL_CODE_ERROR_EMPTY = CheckoutLocalizationKey(
            "ADDRESS_POSTAL_CODE_ERROR_EMPTY",
            R.string.adyen_checkout_address_postal_code_error_empty,
        )

        val ADDRESS_POSTAL_CODE_ERROR_EMPTY_ZIP_CODE = CheckoutLocalizationKey(
            "ADDRESS_POSTAL_CODE_ERROR_EMPTY_ZIP_CODE",
            R.string.adyen_checkout_address_postal_code_error_empty_zip_code,
        )

        val ADDRESS_POSTAL_CODE_ERROR_ZIP_CODE = CheckoutLocalizationKey(
            "ADDRESS_POSTAL_CODE_ERROR_ZIP_CODE",
            R.string.adyen_checkout_address_postal_code_error_zip_code,
        )

        val ADDRESS_CITY_LABEL = CheckoutLocalizationKey(
            "ADDRESS_CITY_LABEL",
            R.string.adyen_checkout_address_city_label,
        )

        val ADDRESS_CITY_LABEL_CITY_TOWN = CheckoutLocalizationKey(
            "ADDRESS_CITY_LABEL_CITY_TOWN",
            R.string.adyen_checkout_address_city_label_city_town,
        )

        val ADDRESS_CITY_ERROR_EMPTY = CheckoutLocalizationKey(
            "ADDRESS_CITY_ERROR_EMPTY",
            R.string.adyen_checkout_address_city_error_empty,
        )

        val ADDRESS_CITY_ERROR_EMPTY_CITY_TOWN = CheckoutLocalizationKey(
            "ADDRESS_CITY_ERROR_EMPTY_CITY_TOWN",
            R.string.adyen_checkout_address_city_error_empty_city_town,
        )

        val ADDRESS_STATE_OR_PROVINCE_LABEL = CheckoutLocalizationKey(
            "ADDRESS_STATE_OR_PROVINCE_LABEL",
            R.string.adyen_checkout_address_state_or_province_label,
        )

        val ADDRESS_STATE_OR_PROVINCE_LABEL_STATE = CheckoutLocalizationKey(
            "ADDRESS_STATE_OR_PROVINCE_LABEL_STATE",
            R.string.adyen_checkout_address_state_or_province_label_state,
        )

        val ADDRESS_STATE_OR_PROVINCE_LABEL_PROVINCE_OR_TERRITORY = CheckoutLocalizationKey(
            "ADDRESS_STATE_OR_PROVINCE_LABEL_PROVINCE_OR_TERRITORY",
            R.string.adyen_checkout_address_state_or_province_label_province_or_territory,
        )

        val ADDRESS_STATE_OR_PROVINCE_LABEL_PREFECTURE = CheckoutLocalizationKey(
            "ADDRESS_STATE_OR_PROVINCE_LABEL_PREFECTURE",
            R.string.adyen_checkout_address_state_or_province_label_prefecture,
        )

        val ADDRESS_STATE_OR_PROVINCE_ERROR_STATE = CheckoutLocalizationKey(
            "ADDRESS_STATE_OR_PROVINCE_ERROR_STATE",
            R.string.adyen_checkout_address_state_or_province_error_state,
        )

        val ADDRESS_STATE_OR_PROVINCE_ERROR_PROVINCE_OR_TERRITORY = CheckoutLocalizationKey(
            "ADDRESS_STATE_OR_PROVINCE_ERROR_PROVINCE_OR_TERRITORY",
            R.string.adyen_checkout_address_state_or_province_error_province_or_territory,
        )

        val ADDRESS_STATE_OR_PROVINCE_ERROR_PREFECTURE = CheckoutLocalizationKey(
            "ADDRESS_STATE_OR_PROVINCE_ERROR_PREFECTURE",
            R.string.adyen_checkout_address_state_or_province_error_prefecture,
        )

        val ADDRESS_INVALID_CHARACTERS_ERROR = CheckoutLocalizationKey(
            "ADDRESS_INVALID_CHARACTERS_ERROR",
            R.string.adyen_checkout_address_invalid_characters_error,
        )

        val AUTHENTICATION_TITLE = CheckoutLocalizationKey(
            "AUTHENTICATION_TITLE",
            R.string.adyen_checkout_authentication_title,
        )

        val AUTHENTICATION_DESCRIPTION = CheckoutLocalizationKey(
            "AUTHENTICATION_DESCRIPTION",
            R.string.adyen_checkout_authentication_description,
        )

        val AUTHENTICATION_STATUS = CheckoutLocalizationKey(
            "AUTHENTICATION_STATUS",
            R.string.adyen_checkout_authentication_status,
        )

        val AWAIT_TITLE = CheckoutLocalizationKey("AWAIT_TITLE", R.string.adyen_checkout_await_title)
        val AWAIT_DESCRIPTION = CheckoutLocalizationKey("AWAIT_DESCRIPTION", R.string.adyen_checkout_await_description)
        val AWAIT_STATUS = CheckoutLocalizationKey("AWAIT_STATUS", R.string.adyen_checkout_await_status)
        val CARD_NUMBER_LABEL = CheckoutLocalizationKey("CARD_NUMBER_LABEL", R.string.adyen_checkout_card_number_label)
        val CARD_NUMBER_ERROR = CheckoutLocalizationKey("CARD_NUMBER_ERROR", R.string.adyen_checkout_card_number_error)

        val CARD_EXPIRY_DATE_LABEL = CheckoutLocalizationKey(
            "CARD_EXPIRY_DATE_LABEL",
            R.string.adyen_checkout_card_expiry_date_label,
        )

        val CARD_EXPIRY_DATE_HINT = CheckoutLocalizationKey(
            "CARD_EXPIRY_DATE_HINT",
            R.string.adyen_checkout_card_expiry_date_hint,
        )

        val CARD_EXPIRY_DATE_ERROR = CheckoutLocalizationKey(
            "CARD_EXPIRY_DATE_ERROR",
            R.string.adyen_checkout_card_expiry_date_error,
        )

        val CARD_EXPIRY_DATE_ERROR_TOO_OLD = CheckoutLocalizationKey(
            "CARD_EXPIRY_DATE_ERROR_TOO_OLD",
            R.string.adyen_checkout_card_expiry_date_error_too_old,
        )

        val CARD_EXPIRY_DATE_ERROR_TOO_FAR_IN_FUTURE = CheckoutLocalizationKey(
            "CARD_EXPIRY_DATE_ERROR_TOO_FAR_IN_FUTURE",
            R.string.adyen_checkout_card_expiry_date_error_too_far_in_future,
        )

        val CARD_SECURITY_CODE_LABEL = CheckoutLocalizationKey(
            "CARD_SECURITY_CODE_LABEL",
            R.string.adyen_checkout_card_security_code_label,
        )

        val CARD_SECURITY_CODE_HINT_THREE_DIGITS = CheckoutLocalizationKey(
            "CARD_SECURITY_CODE_HINT_THREE_DIGITS",
            R.string.adyen_checkout_card_security_code_hint_three_digits,
        )

        val CARD_SECURITY_CODE_HINT_FOUR_DIGITS = CheckoutLocalizationKey(
            "CARD_SECURITY_CODE_HINT_FOUR_DIGITS",
            R.string.adyen_checkout_card_security_code_hint_four_digits,
        )

        val CARD_SECURITY_CODE_ERROR_EMPTY_THREE_DIGITS = CheckoutLocalizationKey(
            "CARD_SECURITY_CODE_ERROR_EMPTY_THREE_DIGITS",
            R.string.adyen_checkout_card_security_code_error_empty_three_digits,
        )

        val CARD_SECURITY_CODE_ERROR_EMPTY_FOUR_DIGITS = CheckoutLocalizationKey(
            "CARD_SECURITY_CODE_ERROR_EMPTY_FOUR_DIGITS",
            R.string.adyen_checkout_card_security_code_error_empty_four_digits,
        )

        val CARD_SECURITY_CODE_ERROR_INCOMPLETE_THREE_DIGITS = CheckoutLocalizationKey(
            "CARD_SECURITY_CODE_ERROR_INCOMPLETE_THREE_DIGITS",
            R.string.adyen_checkout_card_security_code_error_incomplete_three_digits,
        )

        val CARD_SECURITY_CODE_ERROR_INCOMPLETE_FOUR_DIGITS = CheckoutLocalizationKey(
            "CARD_SECURITY_CODE_ERROR_INCOMPLETE_FOUR_DIGITS",
            R.string.adyen_checkout_card_security_code_error_incomplete_four_digits,
        )

        val CARD_HOLDER_NAME_LABEL = CheckoutLocalizationKey(
            "CARD_HOLDER_NAME_LABEL",
            R.string.adyen_checkout_card_holder_name_label,
        )

        val CARD_HOLDER_NAME_ERROR = CheckoutLocalizationKey(
            "CARD_HOLDER_NAME_ERROR",
            R.string.adyen_checkout_card_holder_name_error,
        )

        val CARD_STORE_DETAILS_LABEL = CheckoutLocalizationKey(
            "CARD_STORE_DETAILS_LABEL",
            R.string.adyen_checkout_card_store_details_label,
        )

        val CARD_NUMBER_ERROR_UNSUPPORTED_BRAND = CheckoutLocalizationKey(
            "CARD_NUMBER_ERROR_UNSUPPORTED_BRAND",
            R.string.adyen_checkout_card_number_error_unsupported_brand,
        )

        val CARD_DUAL_BRAND_SELECTOR_DESCRIPTION = CheckoutLocalizationKey(
            "CARD_DUAL_BRAND_SELECTOR_DESCRIPTION",
            R.string.adyen_checkout_card_dual_brand_selector_description,
        )

        val CARD_SOCIAL_SECURITY_NUMBER_LABEL = CheckoutLocalizationKey(
            "CARD_SOCIAL_SECURITY_NUMBER_LABEL",
            R.string.adyen_checkout_card_social_security_number_label,
        )

        val CARD_SOCIAL_SECURITY_NUMBER_ERROR = CheckoutLocalizationKey(
            "CARD_SOCIAL_SECURITY_NUMBER_ERROR",
            R.string.adyen_checkout_card_social_security_number_error,
        )

        val CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL = CheckoutLocalizationKey(
            "CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL",
            R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_label,
        )

        val CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL_TAX_NUMBER = CheckoutLocalizationKey(
            "CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL_TAX_NUMBER",
            R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_label_tax_number,
        )

        val CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_ERROR = CheckoutLocalizationKey(
            "CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_ERROR",
            R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_error,
        )

        val CARD_KCP_PASSWORD_LABEL = CheckoutLocalizationKey(
            "CARD_KCP_PASSWORD_LABEL",
            R.string.adyen_checkout_card_kcp_password_label,
        )

        val CARD_KCP_PASSWORD_ERROR = CheckoutLocalizationKey(
            "CARD_KCP_PASSWORD_ERROR",
            R.string.adyen_checkout_card_kcp_password_error,
        )

        val CARD_POSTAL_CODE_LABEL = CheckoutLocalizationKey(
            "CARD_POSTAL_CODE_LABEL",
            R.string.adyen_checkout_card_postal_code_label,
        )

        val CARD_POSTAL_CODE_ERROR = CheckoutLocalizationKey(
            "CARD_POSTAL_CODE_ERROR",
            R.string.adyen_checkout_card_postal_code_error,
        )

        val CARD_BILLING_ADDRESS_TITLE = CheckoutLocalizationKey(
            "CARD_BILLING_ADDRESS_TITLE",
            R.string.adyen_checkout_card_billing_address_title,
        )

        val CARD_BILLING_ADDRESS_ERROR = CheckoutLocalizationKey(
            "CARD_BILLING_ADDRESS_ERROR",
            R.string.adyen_checkout_card_billing_address_error,
        )

        val CARD_INSTALLMENTS_TITLE = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_TITLE",
            R.string.adyen_checkout_card_installments_title,
        )

        val CARD_INSTALLMENTS_ONE_TIME_LABEL = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_ONE_TIME_LABEL",
            R.string.adyen_checkout_card_installments_one_time_label,
        )

        val CARD_INSTALLMENTS_REVOLVING_LABEL = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_REVOLVING_LABEL",
            R.string.adyen_checkout_card_installments_revolving_label,
        )

        val CARD_INSTALLMENTS_REGULAR_LABEL = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_REGULAR_LABEL",
            R.string.adyen_checkout_card_installments_regular_label,
        )

        val CARD_INSTALLMENTS_PICKER_TITLE = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_PICKER_TITLE",
            R.string.adyen_checkout_card_installments_picker_title,
        )

        val CARD_INSTALLMENTS_PICKER_DESCRIPTION = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_PICKER_DESCRIPTION",
            R.string.adyen_checkout_card_installments_picker_description,
        )

        val CARD_INSTALLMENTS_ONE_TIME_DESCRIPTION = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_ONE_TIME_DESCRIPTION",
            R.string.adyen_checkout_card_installments_one_time_description,
        )

        val CARD_INSTALLMENTS_REVOLVING_DESCRIPTION = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_REVOLVING_DESCRIPTION",
            R.string.adyen_checkout_card_installments_revolving_description,
        )

        val CARD_INSTALLMENTS_REGULAR_DESCRIPTION = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_REGULAR_DESCRIPTION",
            R.string.adyen_checkout_card_installments_regular_description,
        )

        val CARD_INSTALLMENTS_REGULAR_DESCRIPTION_WITH_PRICE = CheckoutLocalizationKey(
            "CARD_INSTALLMENTS_REGULAR_DESCRIPTION_WITH_PRICE",
            R.string.adyen_checkout_card_installments_regular_description_with_price,
        )

        val COUNTRY_PICKER_TITLE = CheckoutLocalizationKey(
            "COUNTRY_PICKER_TITLE",
            R.string.adyen_checkout_country_picker_title,
        )

        val COUNTRY_PICKER_DESCRIPTION = CheckoutLocalizationKey(
            "COUNTRY_PICKER_DESCRIPTION",
            R.string.adyen_checkout_country_picker_description,
        )

        val DROPIN_GENERIC_PAYMENT_METHOD_DESCRIPTION = CheckoutLocalizationKey(
            "DROPIN_GENERIC_PAYMENT_METHOD_DESCRIPTION",
            R.string.adyen_checkout_dropin_generic_payment_method_description,
        )

        val DROPIN_GENERIC_PAYMENT_METHOD_PROGRESS_STATUS = CheckoutLocalizationKey(
            "DROPIN_GENERIC_PAYMENT_METHOD_PROGRESS_STATUS",
            R.string.adyen_checkout_dropin_generic_payment_method_progress_status,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_TITLE = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_TITLE",
            R.string.adyen_checkout_dropin_stored_payment_method_management_title,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_DESCRIPTION = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_DESCRIPTION",
            R.string.adyen_checkout_dropin_stored_payment_method_management_description,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_CARDS_SECTION_TITLE = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_CARDS_SECTION_TITLE",
            R.string.adyen_checkout_dropin_stored_payment_method_management_cards_section_title,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_OTHERS_SECTION_TITLE = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_OTHERS_SECTION_TITLE",
            R.string.adyen_checkout_dropin_stored_payment_method_management_others_section_title,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_LABEL = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_LABEL",
            R.string.adyen_checkout_dropin_stored_payment_method_management_remove_label,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_CONFIRMATION_LABEL = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_CONFIRMATION_LABEL",
            R.string.adyen_checkout_dropin_stored_payment_method_management_remove_confirmation_label,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVAL_ERROR = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVAL_ERROR",
            R.string.adyen_checkout_dropin_stored_payment_method_management_removal_error,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_TITLE = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_TITLE",
            R.string.adyen_checkout_dropin_stored_payment_method_management_empty_title,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_DESCRIPTION = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_DESCRIPTION",
            R.string.adyen_checkout_dropin_stored_payment_method_management_empty_description,
        )

        val DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_PAYMENT_OPTIONS_LABEL = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_PAYMENT_OPTIONS_LABEL",
            R.string.adyen_checkout_dropin_stored_payment_method_management_payment_options_label,
        )

        val DROPIN_PRESELECTED_PAYMENT_METHOD_OTHER_PAYMENT_METHODS_BUTTON_LABEL = CheckoutLocalizationKey(
            "DROPIN_PRESELECTED_PAYMENT_METHOD_OTHER_PAYMENT_METHODS_BUTTON_LABEL",
            R.string.adyen_checkout_dropin_preselected_payment_method_other_payment_methods_button_label,
        )

        val DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS",
            R.string.adyen_checkout_dropin_payment_method_list_title_payment_options,
        )

        val DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS",
            R.string.adyen_checkout_dropin_payment_method_list_title_save_details,
        )

        val DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT",
            R.string.adyen_checkout_dropin_payment_method_list_description_complete_payment,
        )

        val DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS",
            R.string.adyen_checkout_dropin_payment_method_list_description_save_details,
        )

        val DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_TITLE = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_TITLE",
            R.string.adyen_checkout_dropin_payment_method_list_favorites_section_title,
        )

        val DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION_LABEL = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION_LABEL",
            R.string.adyen_checkout_dropin_payment_method_list_favorites_section_action_label,
        )

        val DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE",
            R.string.adyen_checkout_dropin_payment_method_list_payment_options_section_title,
        )

        val DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE_WITH_FAVORITES = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE_WITH_FAVORITES",
            R.string.adyen_checkout_dropin_payment_method_list_payment_options_section_title_with_favorites,
        )

        val DROPIN_PAYMENT_METHOD_CARD_DESCRIPTION = CheckoutLocalizationKey(
            "DROPIN_PAYMENT_METHOD_CARD_DESCRIPTION",
            R.string.adyen_checkout_dropin_payment_method_card_description,
        )

        val DROPIN_PRESELECTED_PAYMENT_METHOD_BUTTON_LABEL = CheckoutLocalizationKey(
            "DROPIN_PRESELECTED_PAYMENT_METHOD_BUTTON_LABEL",
            R.string.adyen_checkout_dropin_preselected_payment_method_button_label,
        )

        val DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION",
            R.string.adyen_checkout_dropin_stored_payment_method_description,
        )

        val DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_SAVE_DETAILS = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_SAVE_DETAILS",
            R.string.adyen_checkout_dropin_stored_payment_method_description_save_details,
        )

        val DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT",
            R.string.adyen_checkout_dropin_stored_payment_method_description_with_amount,
        )

        val DROPIN_STORED_PAYMENT_METHOD_STATUS_EXPIRED = CheckoutLocalizationKey(
            "DROPIN_STORED_PAYMENT_METHOD_STATUS_EXPIRED",
            R.string.adyen_checkout_dropin_stored_payment_method_status_expired,
        )

        val GENERAL_BACK_ACCESSIBILITY = CheckoutLocalizationKey(
            "GENERAL_BACK_ACCESSIBILITY",
            R.string.adyen_checkout_general_back_accessibility,
        )

        val GENERAL_CANCEL_LABEL = CheckoutLocalizationKey(
            "GENERAL_CANCEL_LABEL",
            R.string.adyen_checkout_general_cancel_label,
        )

        val GENERAL_CLOSE_ACCESSIBILITY = CheckoutLocalizationKey(
            "GENERAL_CLOSE_ACCESSIBILITY",
            R.string.adyen_checkout_general_close_accessibility,
        )

        val GENERAL_OPTIONAL_LABEL = CheckoutLocalizationKey(
            "GENERAL_OPTIONAL_LABEL",
            R.string.adyen_checkout_general_optional_label,
        )

        val GENERAL_SEARCH_PLACEHOLDER = CheckoutLocalizationKey(
            "GENERAL_SEARCH_PLACEHOLDER",
            R.string.adyen_checkout_general_search_placeholder,
        )

        val MBWAY_COUNTRY_CODE_LABEL = CheckoutLocalizationKey(
            "MBWAY_COUNTRY_CODE_LABEL",
            R.string.adyen_checkout_mbway_country_code_label,
        )

        val MBWAY_COUNTRY_CODE_PICKER_TITLE = CheckoutLocalizationKey(
            "MBWAY_COUNTRY_CODE_PICKER_TITLE",
            R.string.adyen_checkout_mbway_country_code_picker_title,
        )

        val MBWAY_COUNTRY_CODE_PICKER_DESCRIPTION = CheckoutLocalizationKey(
            "MBWAY_COUNTRY_CODE_PICKER_DESCRIPTION",
            R.string.adyen_checkout_mbway_country_code_picker_description,
        )

        val MBWAY_PHONE_NUMBER_ERROR = CheckoutLocalizationKey(
            "MBWAY_PHONE_NUMBER_ERROR",
            R.string.adyen_checkout_mbway_phone_number_error,
        )

        val MBWAY_PHONE_NUMBER_LABEL = CheckoutLocalizationKey(
            "MBWAY_PHONE_NUMBER_LABEL",
            R.string.adyen_checkout_mbway_phone_number_label,
        )

        val BLIK_CODE_LABEL = CheckoutLocalizationKey("BLIK_CODE_LABEL", R.string.adyen_checkout_blik_code_label)
        val BLIK_CODE_HINT = CheckoutLocalizationKey("BLIK_CODE_HINT", R.string.adyen_checkout_blik_code_hint)
        val BLIK_CODE_ERROR = CheckoutLocalizationKey("BLIK_CODE_ERROR", R.string.adyen_checkout_blik_code_error)
        val BLIK_DESCRIPTION = CheckoutLocalizationKey("BLIK_DESCRIPTION", R.string.adyen_checkout_blik_description)
        val PAY_BUTTON_LABEL = CheckoutLocalizationKey("PAY_BUTTON_LABEL", R.string.adyen_checkout_pay_button_label)

        val PAY_BUTTON_LABEL_ZERO_AMOUNT = CheckoutLocalizationKey(
            "PAY_BUTTON_LABEL_ZERO_AMOUNT",
            R.string.adyen_checkout_pay_button_label_zero_amount,
        )

        val PAY_BUTTON_LABEL_WITH_AMOUNT = CheckoutLocalizationKey(
            "PAY_BUTTON_LABEL_WITH_AMOUNT",
            R.string.adyen_checkout_pay_button_label_with_amount,
        )

        val REDIRECT_TITLE = CheckoutLocalizationKey("REDIRECT_TITLE", R.string.adyen_checkout_redirect_title)

        val REDIRECT_DESCRIPTION = CheckoutLocalizationKey(
            "REDIRECT_DESCRIPTION",
            R.string.adyen_checkout_redirect_description,
        )

        val REDIRECT_STATUS = CheckoutLocalizationKey("REDIRECT_STATUS", R.string.adyen_checkout_redirect_status)

        val STORE_DETAILS_LABEL = CheckoutLocalizationKey(
            "STORE_DETAILS_LABEL",
            R.string.adyen_checkout_store_details_label,
        )
    }
}
