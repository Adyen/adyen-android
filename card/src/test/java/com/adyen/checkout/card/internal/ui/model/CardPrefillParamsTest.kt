/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 28/12/2026.
 */

package com.adyen.checkout.card.internal.ui.model

import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Test

internal class CardPrefillParamsTest {

    @Test
    fun `when prefill params are converted to a string, then it does not contain its values`() {
        val text = CardPrefillParams(holderName = "J. Smith").toString()

        assertFalse(text.contains("J. Smith"))
    }
}
