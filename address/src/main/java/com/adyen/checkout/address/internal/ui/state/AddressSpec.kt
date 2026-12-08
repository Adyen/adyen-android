/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 6/10/2026.
 */

package com.adyen.checkout.address.internal.ui.state

import com.adyen.checkout.address.internal.ui.state.AddressFormElementId.CITY
import com.adyen.checkout.address.internal.ui.state.AddressFormElementId.COUNTRY
import com.adyen.checkout.address.internal.ui.state.AddressFormElementId.HOUSE_NUMBER_OR_NAME
import com.adyen.checkout.address.internal.ui.state.AddressFormElementId.POSTAL_CODE
import com.adyen.checkout.address.internal.ui.state.AddressFormElementId.STATE_OR_PROVINCE
import com.adyen.checkout.address.internal.ui.state.AddressFormElementId.STREET
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.internal.ui.state.model.RequirementPolicy

/**
 * The address form layout per country: the order of the fields, starting with the country, their labels with the
 * matching errors and which of them are optional. A country only lists the fields that differ from the default. The
 * postal code is the only field whose format is checked, so it is a [AddressFieldSpec.Formatted] field that always has
 * an error for an invalid value.
 *
 * [order] lists every field, because only the fields in it are shown and validated. Only the countries that have
 * states have a [stateOrProvince] field, as Web's `hasDataset` (`adyen-web`
 * `packages/lib/src/components/internal/Address/constants.ts`), and their states are requested; every other country has
 * none, so its [AddressFormElementId.STATE_OR_PROVINCE] entry in [order] is skipped.
 */
@Suppress("LongParameterList")
internal enum class AddressSpec(
    val country: AddressFieldSpec.Standard = country(),
    val order: List<AddressFormElementId>,
    val street: AddressFieldSpec.Standard = street(),
    val houseNumberOrName: AddressFieldSpec.Standard = houseNumberOrName(),
    val postalCode: AddressFieldSpec.Formatted = postalCode(),
    val city: AddressFieldSpec.Standard = city(),
    val stateOrProvince: AddressFieldSpec.Standard? = null,
) {
    DEFAULT(
        order = listOf(COUNTRY, STREET, HOUSE_NUMBER_OR_NAME, POSTAL_CODE, CITY, STATE_OR_PROVINCE),
    ),
    AU(
        order = listOf(COUNTRY, STREET, HOUSE_NUMBER_OR_NAME, CITY, STATE_OR_PROVINCE, POSTAL_CODE),
        street = street(
            label = CheckoutLocalizationKey.ADDRESS_STREET_LABEL_ADDRESS,
            emptyError = CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_ADDRESS,
        ),
        houseNumberOrName = houseNumberOrName(
            label = CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE,
            requirementPolicy = RequirementPolicy.Optional,
        ),
        stateOrProvince = stateOrProvince(
            label = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_STATE,
            emptyError = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_STATE,
        ),
    ),
    BR(
        order = listOf(COUNTRY, STREET, HOUSE_NUMBER_OR_NAME, POSTAL_CODE, CITY, STATE_OR_PROVINCE),
        stateOrProvince = stateOrProvince(
            label = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_STATE,
            emptyError = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_STATE,
        ),
    ),
    CA(
        order = listOf(COUNTRY, STREET, HOUSE_NUMBER_OR_NAME, CITY, POSTAL_CODE, STATE_OR_PROVINCE),
        street = street(
            label = CheckoutLocalizationKey.ADDRESS_STREET_LABEL_ADDRESS,
            emptyError = CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_ADDRESS,
        ),
        houseNumberOrName = houseNumberOrName(
            label = CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE,
            requirementPolicy = RequirementPolicy.Optional,
        ),
        stateOrProvince = stateOrProvince(
            label = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_PROVINCE_OR_TERRITORY,
            emptyError = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_PROVINCE_OR_TERRITORY,
        ),
    ),
    GB(
        order = listOf(COUNTRY, HOUSE_NUMBER_OR_NAME, STREET, CITY, POSTAL_CODE, STATE_OR_PROVINCE),
        city = city(
            label = CheckoutLocalizationKey.ADDRESS_CITY_LABEL_CITY_TOWN,
            emptyError = CheckoutLocalizationKey.ADDRESS_CITY_ERROR_EMPTY_CITY_TOWN,
        ),
    ),
    JP(
        order = listOf(COUNTRY, POSTAL_CODE, STATE_OR_PROVINCE, CITY, STREET, HOUSE_NUMBER_OR_NAME),
        stateOrProvince = stateOrProvince(
            label = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_PREFECTURE,
            emptyError = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_PREFECTURE,
        ),
        city = city(
            label = CheckoutLocalizationKey.ADDRESS_CITY_LABEL_CITY_TOWN,
            emptyError = CheckoutLocalizationKey.ADDRESS_CITY_ERROR_EMPTY_CITY_TOWN,
        ),
        street = street(
            label = CheckoutLocalizationKey.ADDRESS_STREET_LABEL_NAME_AND_BLOCK_NUMBER,
            emptyError = CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_NAME_AND_BLOCK_NUMBER,
        ),
        houseNumberOrName = houseNumberOrName(
            label = CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_BUILDING_NAME_ROOM_NUMBER,
            requirementPolicy = RequirementPolicy.Optional,
        ),
    ),
    US(
        order = listOf(COUNTRY, STREET, HOUSE_NUMBER_OR_NAME, CITY, STATE_OR_PROVINCE, POSTAL_CODE),
        street = street(
            label = CheckoutLocalizationKey.ADDRESS_STREET_LABEL_ADDRESS,
            emptyError = CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY_ADDRESS,
        ),
        houseNumberOrName = houseNumberOrName(
            label = CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL_APARTMENT_SUITE,
            requirementPolicy = RequirementPolicy.Optional,
        ),
        stateOrProvince = stateOrProvince(
            label = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_LABEL_STATE,
            emptyError = CheckoutLocalizationKey.ADDRESS_STATE_OR_PROVINCE_ERROR_STATE,
        ),
        postalCode = postalCode(
            label = CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_LABEL_ZIP_CODE,
            emptyError = CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_EMPTY_ZIP_CODE,
            invalidError = CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_ZIP_CODE,
        ),
    ),
    ;

    /** Whether the country has states, which are then requested and required. */
    val hasStates: Boolean = stateOrProvince != null

    /** The spec of the field, or null when the country does not have it. */
    fun getFieldSpec(id: AddressFormElementId): AddressFieldSpec? = when (id) {
        COUNTRY -> country
        STREET -> street
        HOUSE_NUMBER_OR_NAME -> houseNumberOrName
        POSTAL_CODE -> postalCode
        CITY -> city
        STATE_OR_PROVINCE -> stateOrProvince
    }

    /** The policy of the field's input state: a field the country does not have is hidden. */
    fun getRequirementPolicy(id: AddressFormElementId): RequirementPolicy =
        getFieldSpec(id)?.requirementPolicy ?: RequirementPolicy.Hidden

    companion object {
        fun fromCountryCode(countryCode: String?): AddressSpec = entries.find { it.name == countryCode } ?: DEFAULT
    }
}

private fun country() = AddressFieldSpec.Standard(
    label = CheckoutLocalizationKey.ADDRESS_COUNTRY_LABEL,
    emptyError = CheckoutLocalizationKey.ADDRESS_COUNTRY_ERROR,
    requirementPolicy = RequirementPolicy.Required,
)

private fun street(
    label: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_STREET_LABEL,
    emptyError: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_STREET_ERROR_EMPTY,
) = AddressFieldSpec.Standard(label, emptyError, RequirementPolicy.Required)

private fun houseNumberOrName(
    label: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_LABEL,
    emptyError: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_HOUSE_NUMBER_ERROR_EMPTY,
    requirementPolicy: RequirementPolicy = RequirementPolicy.Required,
) = AddressFieldSpec.Standard(label, emptyError, requirementPolicy)

private fun postalCode(
    label: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_LABEL,
    emptyError: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR_EMPTY,
    invalidError: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_POSTAL_CODE_ERROR,
) = AddressFieldSpec.Formatted(label, emptyError, invalidError, RequirementPolicy.Required)

private fun city(
    label: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_CITY_LABEL,
    emptyError: CheckoutLocalizationKey = CheckoutLocalizationKey.ADDRESS_CITY_ERROR_EMPTY,
) = AddressFieldSpec.Standard(label, emptyError, RequirementPolicy.Required)

private fun stateOrProvince(
    label: CheckoutLocalizationKey,
    emptyError: CheckoutLocalizationKey,
) = AddressFieldSpec.Standard(label, emptyError, RequirementPolicy.Required)
