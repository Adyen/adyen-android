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

            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL -> R.string.adyen_checkout_address_house_number_label
            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE ->
                R.string.adyen_checkout_address_house_number_label_apartment_suite

            CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_BUILDING_NAME_ROOM_NUMBER ->
                R.string.adyen_checkout_address_house_number_label_building_name_room_number

            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_LABEL -> R.string.adyen_checkout_address_postal_code_label
            CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_LABEL_ZIP_CODE ->
                R.string.adyen_checkout_address_postal_code_label_zip_code

            CheckoutLocalizationKey.ADDRESS_CITY_LABEL -> R.string.adyen_checkout_address_city_label
            CheckoutLocalizationKey.ADDRESS_CITY_LABEL_CITY_TOWN -> R.string.adyen_checkout_address_city_label_city_town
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

            CheckoutLocalizationKey.ADDRESS_INVALID_CHARACTERS_ERROR ->
                R.string.adyen_checkout_address_invalid_characters_error

            CheckoutLocalizationKey.ADDRESS_COUNTRY_PICKER_TITLE -> R.string.adyen_checkout_address_country_picker_title
            CheckoutLocalizationKey.ADDRESS_COUNTRY_PICKER_DESCRIPTION ->
                R.string.adyen_checkout_address_country_picker_description

            // Authentication
            CheckoutLocalizationKey.AUTHENTICATION_TITLE -> R.string.checkout_authentication_title
            CheckoutLocalizationKey.AUTHENTICATION_DESCRIPTION -> R.string.checkout_authentication_description
            CheckoutLocalizationKey.AUTHENTICATION_STATUS -> R.string.checkout_authentication_status

            // Await
            CheckoutLocalizationKey.AWAIT_TITLE -> R.string.checkout_await_title
            CheckoutLocalizationKey.AWAIT_DESCRIPTION -> R.string.checkout_await_description
            CheckoutLocalizationKey.AWAIT_STATUS -> R.string.checkout_await_status
            // Card
            CheckoutLocalizationKey.CARD_NUMBER -> R.string.checkout_card_number
            CheckoutLocalizationKey.CARD_NUMBER_INVALID -> R.string.checkout_card_number_invalid
            CheckoutLocalizationKey.CARD_NUMBER_INVALID_UNSUPPORTED_BRAND ->
                R.string.checkout_card_number_invalid_unsupported_brand

            CheckoutLocalizationKey.CARD_EXPIRY_DATE -> R.string.checkout_card_expiry_date
            CheckoutLocalizationKey.CARD_EXPIRY_DATE_INVALID -> R.string.checkout_card_expiry_date_invalid
            CheckoutLocalizationKey.CARD_EXPIRY_DATE_INVALID_TOO_OLD ->
                R.string.checkout_card_expiry_date_invalid_too_old

            CheckoutLocalizationKey.CARD_EXPIRY_DATE_INVALID_TOO_FAR_IN_THE_FUTURE ->
                R.string.checkout_card_expiry_date_invalid_too_far_in_the_future

            CheckoutLocalizationKey.CARD_EXPIRY_DATE_HINT -> R.string.adyen_checkout_card_expiry_date_hint
            CheckoutLocalizationKey.CARD_SECURITY_CODE -> R.string.adyen_checkout_card_security_code_label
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

            CheckoutLocalizationKey.CARD_HOLDER_NAME -> R.string.checkout_card_holder_name
            CheckoutLocalizationKey.CARD_HOLDER_NAME_INVALID -> R.string.checkout_card_holder_name_invalid
            CheckoutLocalizationKey.CARD_STORE_DETAILS_LABEL -> R.string.adyen_checkout_card_store_details_label
            CheckoutLocalizationKey.CARD_DUAL_BRAND_SELECTOR_TITLE ->
                R.string.checkout_card_dual_brand_selector_title

            CheckoutLocalizationKey.CARD_DUAL_BRAND_SELECTOR_DESCRIPTION ->
                R.string.checkout_card_dual_brand_selector_description

            CheckoutLocalizationKey.CARD_SOCIAL_SECURITY_NUMBER -> R.string.checkout_card_social_security_number
            CheckoutLocalizationKey.CARD_SOCIAL_SECURITY_NUMBER_INVALID ->
                R.string.checkout_card_social_security_number_invalid

            CheckoutLocalizationKey.CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER ->
                R.string.checkout_card_kcp_birth_date_or_tax_number

            CheckoutLocalizationKey.CARD_KCP_TAX_NUMBER -> R.string.checkout_card_kcp_tax_number
            CheckoutLocalizationKey.CARD_KCP_BIRTH_DATE_OR_TAX_NUMBER_INVALID ->
                R.string.checkout_card_kcp_birth_date_or_tax_number_invalid

            CheckoutLocalizationKey.CARD_KCP_CARD_PASSWORD -> R.string.checkout_card_kcp_password
            CheckoutLocalizationKey.CARD_KCP_CARD_PASSWORD_INVALID ->
                R.string.checkout_card_kcp_password_invalid

            CheckoutLocalizationKey.CARD_POSTAL_CODE -> R.string.checkout_card_postal_code
            CheckoutLocalizationKey.CARD_POSTAL_CODE_INVALID -> R.string.checkout_card_postal_code_invalid
            CheckoutLocalizationKey.CARD_BILLING_ADDRESS_TITLE -> R.string.adyen_checkout_card_billing_address_title
            CheckoutLocalizationKey.CARD_BILLING_ADDRESS_ERROR -> R.string.adyen_checkout_card_billing_address_error

            CheckoutLocalizationKey.CARD_INSTALLMENTS_TITLE -> R.string.checkout_card_installments_title
            CheckoutLocalizationKey.CARD_INSTALLMENTS_ONE_TIME ->
                R.string.checkout_card_installments_option_one_time

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REVOLVING ->
                R.string.checkout_card_installments_option_revolving

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REGULAR ->
                R.string.checkout_card_installments_option_regular

            CheckoutLocalizationKey.CARD_INSTALLMENTS_PICKER_TITLE ->
                R.string.checkout_card_installments_picker_title

            CheckoutLocalizationKey.CARD_INSTALLMENTS_PICKER_DESCRIPTION ->
                R.string.checkout_card_installments_picker_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_ONE_TIME_DESCRIPTION ->
                R.string.checkout_card_installments_option_one_time_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REVOLVING_DESCRIPTION ->
                R.string.checkout_card_installments_option_revolving_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REGULAR_DESCRIPTION ->
                R.string.checkout_card_installments_option_regular_description

            CheckoutLocalizationKey.CARD_INSTALLMENTS_REGULAR_DESCRIPTION_WITH_PRICE ->
                R.string.checkout_card_installments_option_regular_description_with_price

            // Drop-in
            CheckoutLocalizationKey.DROPIN_GENERIC_PAYMENT_METHOD_DESCRIPTION ->
                R.string.checkout_dropin_generic_payment_method_description

            CheckoutLocalizationKey.DROPIN_GENERIC_PAYMENT_METHOD_PROGRESS_TITLE ->
                R.string.checkout_dropin_generic_payment_method_progress_title

            CheckoutLocalizationKey.DROP_IN_STORED_PAYMENT_METHOD_MANAGEMENT_TITLE ->
                R.string.checkout_drop_in_stored_payment_method_management_title

            CheckoutLocalizationKey.DROP_IN_STORED_PAYMENT_METHOD_MANAGEMENT_DESCRIPTION ->
                R.string.checkout_drop_in_stored_payment_method_management_description

            CheckoutLocalizationKey.DROP_IN_STORED_PAYMENT_METHOD_MANAGEMENT_CARDS_SECTION_TITLE ->
                R.string.checkout_drop_in_stored_payment_method_management_cards_section_title

            CheckoutLocalizationKey.DROP_IN_STORED_PAYMENT_METHOD_MANAGEMENT_OTHERS_SECTION_TITLE ->
                R.string.checkout_drop_in_stored_payment_method_management_others_section_title

            CheckoutLocalizationKey.DROP_IN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE ->
                R.string.checkout_drop_in_stored_payment_method_management_remove

            CheckoutLocalizationKey.DROP_IN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVE_CONFIRMATION ->
                R.string.checkout_drop_in_stored_payment_method_management_remove_confirmation

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_REMOVAL_ERROR ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_removal_error

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_TITLE ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_empty_title

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_EMPTY_DESCRIPTION ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_empty_description

            CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_MANAGEMENT_PAYMENT_OPTIONS_LABEL ->
                R.string.adyen_checkout_dropin_stored_payment_method_management_payment_options_label

            CheckoutLocalizationKey.DROP_IN_OTHER_PAYMENT_METHODS -> R.string.checkout_drop_in_other_payment_methods
            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_PAYMENT_OPTIONS ->
                R.string.adyen_checkout_dropin_payment_method_list_title_payment_options

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_TITLE_SAVE_DETAILS ->
                R.string.adyen_checkout_dropin_payment_method_list_title_save_details

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_COMPLETE_PAYMENT ->
                R.string.adyen_checkout_dropin_payment_method_list_description_complete_payment

            CheckoutLocalizationKey.DROPIN_PAYMENT_METHOD_LIST_DESCRIPTION_SAVE_DETAILS ->
                R.string.adyen_checkout_dropin_payment_method_list_description_save_details

            CheckoutLocalizationKey.DROP_IN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_ACTION ->
                R.string.checkout_drop_in_payment_method_list_favorites_section_action

            CheckoutLocalizationKey.DROP_IN_PAYMENT_METHOD_LIST_FAVORITES_SECTION_TITLE ->
                R.string.checkout_drop_in_payment_method_list_favorites_section_title

            CheckoutLocalizationKey.DROP_IN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE ->
                R.string.checkout_drop_in_payment_method_list_payment_options_title

            CheckoutLocalizationKey.DROP_IN_PAYMENT_METHOD_LIST_PAYMENT_OPTIONS_SECTION_TITLE_WITH_FAVORITES ->
                R.string.checkout_drop_in_payment_method_list_payment_options_title_with_favorites

            CheckoutLocalizationKey.DROP_IN_PAYMENT_METHOD_CARD_DESCRIPTION ->
                R.string.checkout_drop_in_payment_method_screen_card_description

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
            CheckoutLocalizationKey.GENERAL_BACK -> R.string.checkout_general_back
            CheckoutLocalizationKey.GENERAL_CANCEL -> R.string.checkout_general_cancel
            CheckoutLocalizationKey.GENERAL_CLOSE -> R.string.checkout_general_close
            CheckoutLocalizationKey.GENERAL_FIELD_ERROR_INVALID -> R.string.adyen_checkout_general_field_error_invalid
            CheckoutLocalizationKey.GENERAL_OPTIONAL -> R.string.checkout_general_optional
            CheckoutLocalizationKey.GENERAL_SEARCH_HINT -> R.string.checkout_general_search_hint

            // MBWay
            CheckoutLocalizationKey.MBWAY_PHONE_NUMBER -> R.string.checkout_mbway_phone_number
            CheckoutLocalizationKey.MBWAY_INVALID_PHONE_NUMBER -> R.string.checkout_mbway_invalid_phone_number
            CheckoutLocalizationKey.MBWAY_COUNTRY_CODE -> R.string.checkout_mbway_country_code
            CheckoutLocalizationKey.MBWAY_COUNTRY_CODE_PICKER_TITLE -> R.string.checkout_mbway_country_code_picker_title
            CheckoutLocalizationKey.MBWAY_COUNTRY_CODE_PICKER_DESCRIPTION ->
                R.string.checkout_mbway_country_code_picker_description

            // Blik
            CheckoutLocalizationKey.BLIK_CODE -> R.string.checkout_blik_code
            CheckoutLocalizationKey.BLIK_CODE_HINT -> R.string.checkout_blik_code_hint
            CheckoutLocalizationKey.BLIK_CODE_INVALID -> R.string.checkout_blik_code_not_valid
            CheckoutLocalizationKey.BLIK_HELPER_TEXT -> R.string.checkout_blik_helper_text

            // Pay button
            CheckoutLocalizationKey.PAY_BUTTON_NO_AMOUNT -> R.string.checkout_pay_button_no_amount
            CheckoutLocalizationKey.PAY_BUTTON_ZERO_AMOUNT -> R.string.checkout_pay_button_zero_amount
            CheckoutLocalizationKey.PAY_BUTTON_WITH_AMOUNT -> R.string.checkout_pay_button_with_amount

            // Redirect
            CheckoutLocalizationKey.REDIRECT_TITLE -> R.string.checkout_redirect_title
            CheckoutLocalizationKey.REDIRECT_DESCRIPTION -> R.string.checkout_redirect_description
            CheckoutLocalizationKey.REDIRECT_STATUS -> R.string.checkout_redirect_status

            // Store details
            CheckoutLocalizationKey.STORE_DETAILS_LABEL -> R.string.adyen_checkout_store_details_label
        }

        return context.getString(resId)
    }
}
