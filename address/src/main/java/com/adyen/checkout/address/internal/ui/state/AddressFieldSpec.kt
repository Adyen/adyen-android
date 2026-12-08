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

    /** Whether the field is required, optional or hidden. Only a required field has an empty error. */
    val requirement: AddressFieldRequirement

    /** The policy of the field's input state, derived from [requirement]. */
    val requirementPolicy: RequirementPolicy
        get() = when (requirement) {
            is AddressFieldRequirement.Required -> RequirementPolicy.Required
            AddressFieldRequirement.Optional -> RequirementPolicy.Optional
            AddressFieldRequirement.Hidden -> RequirementPolicy.Hidden
        }

    /** A field that is only checked for being filled. */
    data class Standard(
        override val label: CheckoutLocalizationKey,
        override val requirement: AddressFieldRequirement,
    ) : AddressFieldSpec

    /**
     * A field whose value also has to match a format.
     *
     * @param invalidError The error of a value that does not have the expected format.
     */
    data class Formatted(
        override val label: CheckoutLocalizationKey,
        override val requirement: AddressFieldRequirement,
        val invalidError: CheckoutLocalizationKey,
    ) : AddressFieldSpec
}
