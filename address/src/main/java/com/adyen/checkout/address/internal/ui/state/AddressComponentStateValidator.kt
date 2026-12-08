/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 9/10/2026.
 */

package com.adyen.checkout.address.internal.ui.state

import com.adyen.checkout.address.internal.ui.properties.AddressCharacters
import com.adyen.checkout.address.internal.ui.properties.PostalCodeProperties
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.internal.ui.state.ComponentStateValidator
import com.adyen.checkout.core.components.internal.ui.state.model.PickerInputComponentState
import com.adyen.checkout.core.components.internal.ui.state.model.TextInputComponentState
import com.adyen.checkout.core.components.internal.ui.state.model.requiresValidation

internal class AddressComponentStateValidator : ComponentStateValidator<AddressComponentState> {

    override fun validate(state: AddressComponentState): AddressComponentState = state.copy(
        country = state.country.updateError(
            state.validateSelection(AddressFormElementId.COUNTRY, state.country),
        ),
        street = state.street.updateError(
            state.validateAddressLine(AddressFormElementId.STREET, state.street),
        ),
        houseNumberOrName = state.houseNumberOrName.updateError(
            state.validateAddressLine(AddressFormElementId.HOUSE_NUMBER_OR_NAME, state.houseNumberOrName),
        ),
        postalCode = state.postalCode.updateError(state.validatePostalCode()),
        city = state.city.updateError(
            state.validateAddressLine(AddressFormElementId.CITY, state.city),
        ),
        stateOrProvince = state.stateOrProvince.updateError(
            state.validateSelection(AddressFormElementId.STATE_OR_PROVINCE, state.stateOrProvince),
        ),
    )

    override fun isValid(state: AddressComponentState): Boolean = state.form.isFormValid

    /**
     * A blank postal code gets the empty error. Otherwise it must contain the selected country's pattern, matched
     * unanchored as on Web, or it gets the invalid error; a country without a pattern accepts any value.
     */
    private fun AddressComponentState.validatePostalCode(): CheckoutLocalizationKey? {
        val text = postalCode.text.trim()
        val pattern = PostalCodeProperties.getPattern(country.selected)
        return when {
            !postalCode.requiresValidation() -> null
            text.isEmpty() -> getEmptyError(AddressFormElementId.POSTAL_CODE)
            pattern == null || pattern.containsMatchIn(text) -> null
            else -> spec.postalCode.invalidError
        }
    }

    /** A picker the spec requires needs a selection; an optional or hidden one never has an error. */
    private fun AddressComponentState.validateSelection(
        id: AddressFormElementId,
        picker: PickerInputComponentState<*>,
    ): CheckoutLocalizationKey? = getEmptyError(id).takeIf { picker.selected == null }

    /**
     * The street, the house number and the city: required as their input state says, and free of emoji and control
     * characters. An empty value only gets the required error.
     */
    private fun AddressComponentState.validateAddressLine(
        id: AddressFormElementId,
        input: TextInputComponentState,
    ): CheckoutLocalizationKey? =
        validateRequiredText(id, input)
            ?: CheckoutLocalizationKey.ADDRESS_INVALID_CHARACTERS_ERROR.takeIf {
                AddressCharacters.containsInvalidCharacters(input.text)
            }

    /** An optional field is only validated when it has content, so a blank optional field is valid. */
    private fun AddressComponentState.validateRequiredText(
        id: AddressFormElementId,
        input: TextInputComponentState,
    ): CheckoutLocalizationKey? =
        getEmptyError(id).takeIf { input.requiresValidation() && input.text.isBlank() }

    /**
     * The error of a required field left empty, or a required picker with nothing selected. An optional or hidden
     * field is valid when empty, so it has no empty error.
     */
    private fun AddressComponentState.getEmptyError(id: AddressFormElementId): CheckoutLocalizationKey? =
        when (val requirement = spec.getFieldSpec(id).requirement) {
            is AddressFieldRequirement.Required -> requirement.emptyError
            AddressFieldRequirement.Optional,
            AddressFieldRequirement.Hidden -> null
        }
}
