/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 9/12/2025.
 */

package com.adyen.checkout.mbway.internal.ui.state

import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.internal.ui.state.ComponentStateValidator

internal class MBWayComponentStateValidator : ComponentStateValidator<MBWayComponentState> {

    override fun validate(state: MBWayComponentState): MBWayComponentState {
        // TODO - Should we strip the leading zeros? Depends on validation
        val isPhoneNumberValid = MBWayValidationUtils.isPhoneNumberValid(
            callingCode = state.selectedCountryCode.callingCode,
            number = state.phoneNumber.text,
        )
        val phoneNumberError = if (isPhoneNumberValid) null else CheckoutLocalizationKey.MBWAY_PHONE_NUMBER_ERROR
        return state.copy(
            phoneNumber = state.phoneNumber.updateError(phoneNumberError),
        )
    }

    override fun isValid(state: MBWayComponentState): Boolean = state.form.isFormValid
}
