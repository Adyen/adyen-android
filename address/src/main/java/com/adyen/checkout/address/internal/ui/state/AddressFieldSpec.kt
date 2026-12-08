/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 6/10/2026.
 */

package com.adyen.checkout.address.internal.ui.state

import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.internal.ui.state.model.RequirementPolicy

/**
 * The errors name the field in the words of [label], so they always come with it: an error is never formatted with
 * the label, because that cannot be translated correctly.
 *
 * @param id The field this spec describes.
 * @param label The label the shopper sees for the field in the selected country, for example "Zip code" in the United
 * States.
 * @param emptyError The error of a required field that is left empty, or a required picker with nothing selected.
 * @param invalidError The error of a value that does not have the expected format. Null for a field whose value is
 * not checked beyond being filled. The validator treats a null error as valid, so a format check added to a field
 * needs its own invalid error for each of its label variants, or invalid values pass silently.
 * @param requirementPolicy Whether the field is required, optional or hidden in the selected country.
 */
internal data class AddressFieldSpec(
    val id: AddressFormElementId,
    val label: CheckoutLocalizationKey,
    // TODO - Only required fields should have an empty error: an optional or hidden field can never show it. Until
    //  then, the optional house number of AU, CA, JP and US uses ADDRESS_HOUSE_NUMBER_ERROR_EMPTY and the hidden
    //  state of DEFAULT and GB uses ADDRESS_STATE_OR_PROVINCE_ERROR_STATE as placeholders that are never shown.
    val emptyError: CheckoutLocalizationKey,
    // TODO - Remove the nullable invalidError in a follow-up: the validator should return a validation result that is
    //  mapped to its error, like CardValidationMapper, and only fields with a format check should have an invalid
    //  error.
    val invalidError: CheckoutLocalizationKey?,
    val requirementPolicy: RequirementPolicy,
)
