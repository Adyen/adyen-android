/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 18/12/2026.
 */

package com.adyen.checkout.mbway.internal.ui.properties

import androidx.compose.foundation.text.input.InputTransformation
import com.adyen.checkout.ui.internal.element.input.DigitOnlyInputTransformation

internal object MBWayPhoneNumberProperties {

    /** The input rule of the phone number field. It is also applied to a prefilled phone number. */
    fun inputTransformation(): InputTransformation = DigitOnlyInputTransformation()
}
