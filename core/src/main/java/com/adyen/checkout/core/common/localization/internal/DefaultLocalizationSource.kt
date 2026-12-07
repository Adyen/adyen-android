/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 2/9/2025.
 */

package com.adyen.checkout.core.common.localization.internal

import android.content.Context
import com.adyen.checkout.core.R
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey

internal class DefaultLocalizationSource {

    @Suppress("CyclomaticComplexMethod", "LongMethod")
    fun getString(context: Context, key: CheckoutLocalizationKey): String {
        val resId = when (key) {
            // Address
            CheckoutLocalizationKey.ADDRESS_TITLE -> R.string.adyen_checkout_address_title
            CheckoutLocalizationKey.ADDRESS_DESCRIPTION -> R.string.adyen_checkout_address_description
            CheckoutLocalizationKey.ADDRESS_SAVE_LABEL -> R.string.adyen_checkout_address_save_label
            CheckoutLocalizationKey.ADDRESS_LABEL -> R.string.adyen_checkout_address_label
            CheckoutLocalizationKey.ADDRESS_COUNTRY_LABEL -> R.string.adyen_checkout_address_country_label
            CheckoutLocalizationKey.ADDRESS_COUNTRY_ERROR -> R.string.adyen_checkout_address_country_error
            CheckoutLocalizationKey.ADDRESS_STREET_LABEL -> R.string.adyen_checkout_address_street_label
            CheckoutLocalizationKey.ADDRESS_STREET_LABEL_ADDRESS -> R.string.adyen_checkout_address_street_label_address
            CheckoutLocalizationKey.ADDRESS_STREET_LABEL_NAME_AND_BLOCK_NUMBER ->
                R.string.adyen_checkout_address_street_label_name_and_block_number

            CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY -> R.string.adyen_checkout_address_street_error_empty
            CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_ADDRESS ->
                R.string.adyen_checkout_address_street_error_empty_address

            CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_NAME_AND_BLOCK_NUMBER ->
                R.string.adyen_checkout_address_street_error_empty_name_and_block_number

            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL -> R.string.adyen_checkout_address_house_number_label
            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE ->
                R.string.adyen_checkout_address_house_number_label_apartment_suite

            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_BUILDING_NAME_ROOM_NUMBER ->
                R.string.adyen_checkout_address_house_number_label_building_name_room_number

            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_ERROR_EMPTY ->
                R.string.adyen_checkout_address_house_number_error_empty

            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_ERROR_EMPTY_APARTMENT_SUITE ->
                R.string.adyen_checkout_address_house_number_error_empty_apartment_suite

            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_ERROR_EMPTY_BUILDING_NAME_ROOM_NUMBER ->
                R.string.adyen_checkout_address_house_number_error_empty_building_name_room_number

            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_LABEL -> R.string.adyen_checkout_address_postal_code_label
            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_LABEL_ZIP_CODE ->
                R.string.adyen_checkout_address_postal_code_label_zip_code

            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR -> R.string.adyen_checkout_address_postal_code_error
            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_EMPTY ->
                R.string.adyen_checkout_address_postal_code_error_empty

            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_EMPTY_ZIP_CODE ->
                R.string.adyen_checkout_address_postal_code_error_empty_zip_code

            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_ZIP_CODE ->
                R.string.adyen_checkout_address_postal_code_error_zip_code

            CheckoutLocalizationKey.ADDRESS_CITY_LABEL -> R.string.adyen_checkout_address_city_label
            CheckoutLocalizationKey.ADDRESS_CITY_LABEL_CITY_TOWN -> R.string.adyen_checkout_address_city_label_city_town
            CheckoutLocalizationKey.ADDRESS_CITY_ERROR_EMPTY -> R.string.adyen_checkout_address_city_error_empty
            CheckoutLocalizationKey.ADDRESS_CITY_ERROR_EMPTY_CITY_TOWN ->
                R.string.adyen_checkout_address_city_error_empty_city_town

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL ->
                R.string.adyen_checkout_address_state_or_province_label

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_STATE ->
                R.string.adyen_checkout_address_state_or_province_label_state

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_PROVINCE_OR_TERRITORY ->
                R.string.adyen_checkout_address_state_or_province_label_province_or_territory

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_PREFECTURE ->
                R.string.adyen_checkout_address_state_or_province_label_prefecture

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR ->
                R.string.adyen_checkout_address_state_or_province_error

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_STATE ->
                R.string.adyen_checkout_address_state_or_province_error_state

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_PROVINCE_OR_TERRITORY ->
                R.string.adyen_checkout_address_state_or_province_error_province_or_territory

            CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_PREFECTURE ->
                R.string.adyen_checkout_address_state_or_province_error_prefecture

            CheckoutLocalizationKey.ADDRESS_INVALID_CHARACTERS_ERROR ->
                R.string.adyen_checkout_address_invalid_characters_error

            // Authentication
            CheckoutLocalizationKey.AUTHENTICATION_TITLE -> R.string.adyen_checkout_authentication_title
            CheckoutLocalizationKey.AUTHENTICATION_DESCRIPTION -> R.string.adyen_checkout_authentication_description
            CheckoutLocalizationKey.AUTHENTICATION_STATUS -> R.string.adyen_checkout_authentication_status

            // Await
            CheckoutLocalizationKey.AWAIT_TITLE -> R.string.adyen_checkout_await_title
            CheckoutLocalizationKey.AWAIT_DESCRIPTION -> R.string.adyen_checkout_await_description
            CheckoutLocalizationKey.AWAIT_STATUS -> R.string.adyen_checkout_await_status
            // Card
            CheckoutLocalizationKey.CARD_NUMBER_LABEL -> R.string.adyen_checkout_card_number_label
            CheckoutLocalizationKey.CARD_NUMBER_ERROR -> R.string.adyen_checkout_card_number_error
            CheckoutLocalizationKey.CARD_NUMBER_ERROR_UNSUPPORTED_BRAND ->
                R.string.adyen_checkout_card_number_error_unsupported_brand

            CheckoutLocalizationKey.CARD_EXPIRY_DATE_LABEL -> R.string.adyen_checkout_card_expiry_date_label
            CheckoutLocalizationKey.CARD_EXPIRY_DATE_ERROR -> R.string.adyen_checkout_card_expiry_date_error
            CheckoutLocalizationKey.CARD_EXPIRY_DATE_ERROR_TOO_OLD ->
                R.string.adyen_checkout_card_expiry_date_error_too_old

            CheckoutLocalizationKey.CARD_EXPIRY_DATE_ERROR_TOO_FAR_IN_FUTURE ->
                R.string.adyen_checkout_card_expiry_date_error_too_far_in_future

            CheckoutLocalizationKey.CARD_EXPIRY_DATE_HINT -> R.string.adyen_checkout_card_expiry_date_hint
            CheckoutLocalizationKey.CARD_SECURITY_CODE_LABEL -> R.string.adyen_checkout_card_security_code_label
            CheckoutLocalizationKey.CARD_SECURITY_CODE_HINT_THREE_DIGITS ->
                R.string.adyen_checkout_card_security_code_hint_three_digits

            CheckoutLocalizationKey.CARD_SECURITY_CODE_HINT_FOUR_DIGITS ->
                R.string.adyen_checkout_card_security_code_hint_four_digits

            CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_EMPTY_THREE_DIGITS ->
                R.string.adyen_checkout_card_security_code_error_empty_three_digits

            CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_EMPTY_FOUR_DIGITS ->
                R.string.adyen_checkout_card_security_code_error_empty_four_digits

            CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_INCOMPLETE_THREE_DIGITS ->
                R.string.adyen_checkout_card_security_code_error_incomplete_three_digits

            CheckoutLocalizationKey.CARD_SECURITY_CODE_ERROR_INCOMPLETE_FOUR_DIGITS ->
                R.string.adyen_checkout_card_security_code_error_incomplete_four_digits

            CheckoutLocalizationKey.CARD_HOLDER_NAME_LABEL -> R.string.adyen_checkout_card_holder_name_label
            CheckoutLocalizationKey.CARD_HOLDER_NAME_ERROR -> R.string.adyen_checkout_card_holder_name_error
            CheckoutLocalizationKey.CARD_STORE_DETAILS_LABEL -> R.string.adyen_checkout_card_store_details_label
            CheckoutLocalizationKey.CARD_DUAL_BRAND_SELECTOR_TITLE ->
                R.string.adyen_checkout_card_dual_brand_selector_title

            CheckoutLocalizationKey.CARD_DUAL_BRAND_SELECTOR_DESCRIPTION ->
                R.string.adyen_checkout_card_dual_brand_selector_description

            CheckoutLocalizationKey.CARD_SOCIAL_SECURITY_NUMBER_LABEL ->
                R.string.adyen_checkout_card_social_security_number_label

            CheckoutLocalizationKey.CARD_SOCIAL_SECURITY_NUMBER_ERROR ->
                R.string.adyen_checkout_card_social_security_number_error

            CheckoutLocalizationKey.CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL ->
                R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_label

            CheckoutLocalizationKey.CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_LABEL_TAX_NUMBER ->
                R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_label_tax_number

            CheckoutLocalizationKey.CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_ERROR ->
                R.string.adyen_checkout_card_kcp_birth_date_or_tax_number_error

            CheckoutLocalizationKey.CARD_KCP_PASSWORD_LABEL -> R.string.adyen_checkout_card_kcp_password_label
            CheckoutLocalizationKey.CARD_KCP_PASSWORD_ERROR ->
                R.string.adyen_checkout_card_kcp_password_error

            CheckoutLocalizationKey.CARD_POSTAL_CODE_LABEL -> R.string.adyen_checkout_card_postal_code_label
            CheckoutLocalizationKey.CARD_POSTAL_CODE_ERROR -> R.string.adyen_checkout_card_postal_code_error
            CheckoutLocalizationKey.CARD_BILLING_ADDRESS_TITLE -> R.string.adyen_checkout_card_billing_address_title
            CheckoutLocalizationKey.CARD_BILLING_ADDRESS_ERROR -> R.string.adyen_checkout_card_billing_address_error

            CheckoutLocalizationKey.CARD_INSTALLMENTS_TITLE -> R.string.adyen_checkout_card_installments_title
            CheckoutLocalizationKey.CARD_INSTALLMENTS_ONE_TIME_LABEL ->
                R.string.adyen_checkout_card_installments_one_time_label

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REVOLVING_LABEL ->
                R.string.adyen_checkout_card_installments_revolving_label

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REGULAR_LABEL ->
                R.string.adyen_checkout_card_installments_regular_label

            CheckoutLocalizationKey.CARD_INSTALLMENTS_PICKER_TITLE ->
                R.string.adyen_checkout_card_installments_picker_title

            CheckoutLocalizationKey.CARD_INSTALLMENTS_PICKER_DESCRIPTION ->
                R.string.adyen_checkout_card_installments_picker_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_ONE_TIME_DESCRIPTION ->
                R.string.adyen_checkout_card_installments_one_time_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REVOLVING_DESCRIPTION ->
                R.string.adyen_checkout_card_installments_revolving_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REGULAR_DESCRIPTION ->
                R.string.adyen_checkout_card_installments_regular_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REGULAR_DESCRIPTION_WITH_PRICE ->
                R.string.adyen_checkout_card_installments_regular_description_with_price

            // Country picker
            CheckoutLocalizationKey.COUNTRY_PICKER_TITLE -> R.string.adyen_checkout_country_picker_title
            CheckoutLocalizationKey.COUNTRY_PICKER_DESCRIPTION -> R.string.adyen_checkout_country_picker_description

            // Drop-in
            CheckoutLocalizationKey.DROPIN_GENERIC_PAYMENT_METHOD_DESCRIPTION ->
                R.string.adyen_checkout_dropin_generic_payment_method_description

            CheckoutLocalizationKey.DROPIN_GENERIC_PAYMENT_METHOD_PROGRESS_STATUS ->
                R.string.adyen_checkout_dropin_generic_payment_method_progress_status

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_TITLE ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_title

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_DESCRIPTION ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_description

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_CARDS_SECTION_TITLE ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_cards_section_title

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_OTHERS_SECTION_TITLE ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_others_section_title

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_LABEL ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_remove_label

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_CONFIRMATION_LABEL ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_remove_confirmation_label

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVAL_ERROR ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_removal_error

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_TITLE ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_empty_title

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_DESCRIPTION ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_empty_description

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_PAYMENT_OPTIONS_LABEL ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_payment_options_label

            CheckoutLocalizationKey.DROPIN_PRESELECTED_PAYMENT_METHOD_OTHER_PAYMENT_METHODS_BUTTON_LABEL ->
                R.string.adyen_checkout_dropin_preselected_payment_method_other_payment_methods_button_label

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS ->
                R.string.adyen_checkout_dropin_payment_method_list_title_payment_options

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS ->
                R.string.adyen_checkout_dropin_payment_method_list_title_save_details

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT ->
                R.string.adyen_checkout_dropin_payment_method_list_description_complete_payment

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS ->
                R.string.adyen_checkout_dropin_payment_method_list_description_save_details

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION_LABEL ->
                R.string.adyen_checkout_dropin_payment_method_list_favorites_section_action_label

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_TITLE ->
                R.string.adyen_checkout_dropin_payment_method_list_favorites_section_title

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE ->
                R.string.adyen_checkout_dropin_payment_method_list_payment_options_section_title

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE_WITH_FAVORITES ->
                R.string.adyen_checkout_dropin_payment_method_list_payment_options_section_title_with_favorites

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_CARD_DESCRIPTION ->
                R.string.adyen_checkout_dropin_payment_method_card_description

            CheckoutLocalizationKey.DROPIN_PRESELECTED_PAYMENT_METHOD_BUTTON_LABEL ->
                R.string.adyen_checkout_dropin_preselected_payment_method_button_label

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION ->
                R.string.adyen_checkout_dropin_stored_payment_method_description

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_SAVE_DETAILS ->
                R.string.adyen_checkout_dropin_stored_payment_method_description_save_details

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT ->
                R.string.adyen_checkout_dropin_stored_payment_method_description_with_amount

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_STATUS_EXPIRED ->
                R.string.adyen_checkout_dropin_stored_payment_method_status_expired

            // General
            CheckoutLocalizationKey.GENERAL_BACK_ACCESSIBILITY -> R.string.adyen_checkout_general_back_accessibility
            CheckoutLocalizationKey.GENERAL_CANCEL_LABEL -> R.string.adyen_checkout_general_cancel_label
            CheckoutLocalizationKey.GENERAL_CLOSE_ACCESSIBILITY -> R.string.adyen_checkout_general_close_accessibility
            CheckoutLocalizationKey.GENERAL_FIELD_ERROR -> R.string.adyen_checkout_general_field_error
            CheckoutLocalizationKey.GENERAL_OPTIONAL_LABEL -> R.string.adyen_checkout_general_optional_label
            CheckoutLocalizationKey.GENERAL_SEARCH_PLACEHOLDER -> R.string.adyen_checkout_general_search_placeholder

            // MBWay
            CheckoutLocalizationKey.MBWAY_PHONE_NUMBER_LABEL -> R.string.adyen_checkout_mbway_phone_number_label
            CheckoutLocalizationKey.MBWAY_PHONE_NUMBER_ERROR -> R.string.adyen_checkout_mbway_phone_number_error
            CheckoutLocalizationKey.MBWAY_COUNTRY_CODE_LABEL -> R.string.adyen_checkout_mbway_country_code_label
            CheckoutLocalizationKey.MBWAY_COUNTRY_CODE_PICKER_TITLE ->
                R.string.adyen_checkout_mbway_country_code_picker_title

            CheckoutLocalizationKey.MBWAY_COUNTRY_CODE_PICKER_DESCRIPTION ->
                R.string.adyen_checkout_mbway_country_code_picker_description

            // Blik
            CheckoutLocalizationKey.BLIK_CODE_LABEL -> R.string.adyen_checkout_blik_code_label
            CheckoutLocalizationKey.BLIK_CODE_HINT -> R.string.adyen_checkout_blik_code_hint
            CheckoutLocalizationKey.BLIK_CODE_ERROR -> R.string.adyen_checkout_blik_code_error
            CheckoutLocalizationKey.BLIK_DESCRIPTION -> R.string.adyen_checkout_blik_description

            // Pay button
            CheckoutLocalizationKey.PAY_BUTTON_LABEL -> R.string.adyen_checkout_pay_button_label
            CheckoutLocalizationKey.PAY_BUTTON_LABEL_ZERO_AMOUNT -> R.string.adyen_checkout_pay_button_label_zero_amount
            CheckoutLocalizationKey.PAY_BUTTON_LABEL_WITH_AMOUNT -> R.string.adyen_checkout_pay_button_label_with_amount

            // Redirect
            CheckoutLocalizationKey.REDIRECT_TITLE -> R.string.adyen_checkout_redirect_title
            CheckoutLocalizationKey.REDIRECT_DESCRIPTION -> R.string.adyen_checkout_redirect_description
            CheckoutLocalizationKey.REDIRECT_STATUS -> R.string.adyen_checkout_redirect_status

            // Store details
            CheckoutLocalizationKey.STORE_DETAILS_LABEL -> R.string.adyen_checkout_store_details_label
        }

        return context.getString(resId)
    }
}
