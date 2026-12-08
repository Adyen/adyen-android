/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 7/12/2026.
 */

package com.adyen.checkout.address.internal.ui.state

import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey

/**
 * Whether an address field is required, optional or hidden in the selected country. Only a required field can be left
 * empty by mistake, so only it has an empty error.
 */
internal sealed interface AddressFieldRequirement {

    /**
     * The field has to be filled, or a picker has to have a selection.
     *
     * @param emptyError The error of the field when it is left empty or nothing is selected.
     */
    data class Required(val emptyError: CheckoutLocalizationKey) : AddressFieldRequirement

    /** The field may be left empty. */
    data object Optional : AddressFieldRequirement

    /** The field is not shown. */
    data object Hidden : AddressFieldRequirement
}
