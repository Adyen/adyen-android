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
 * A field of the address form in the selected country. The errors name the field in the words of [label], so they
 * always come with it: an error is never formatted with the label, because that cannot be translated correctly.
 */
internal sealed interface AddressFieldSpec {

    /** The label the shopper sees in the selected country, for example "Zip code" in the United States. */
    val label: CheckoutLocalizationKey

    /** The error of a required field that is left empty, or a required picker with nothing selected. */
    // TODO - Only required fields should have an empty error: an optional or hidden field can never show it. Until
    //  then, the optional house number of AU, CA, JP and US uses ADDRESS_HOUSE_NUMBER_ERROR_EMPTY and the hidden
    //  state of DEFAULT and GB uses ADDRESS_STATE_OR_PROVINCE_ERROR_STATE as placeholders that are never shown.
    val emptyError: CheckoutLocalizationKey

    /** Whether the field is required, optional or hidden in the selected country. */
    val requirementPolicy: RequirementPolicy

    /** A field that is only checked for being filled. */
    data class Standard(
        override val label: CheckoutLocalizationKey,
        override val emptyError: CheckoutLocalizationKey,
        override val requirementPolicy: RequirementPolicy,
    ) : AddressFieldSpec

    /**
     * A field whose value also has to match a format.
     *
     * @param invalidError The error of a value that does not have the expected format.
     */
    data class Formatted(
        override val label: CheckoutLocalizationKey,
        override val emptyError: CheckoutLocalizationKey,
        val invalidError: CheckoutLocalizationKey,
        override val requirementPolicy: RequirementPolicy,
    ) : AddressFieldSpec
}
