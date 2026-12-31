/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 31/12/2026.
 */

package com.adyen.checkout.core.common

import android.os.Parcel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Parcel needs the Android framework, so this runs on Robolectric like CheckoutContextParcelTest.
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
internal class CardBrandTest {

    @Test
    fun `when a predefined brand is created then its value is the tx variant`() {
        assertEquals("visa", CardBrand.VISA.value)
    }

    @Test
    fun `when a brand is created with a known value then it equals the predefined brand`() {
        assertEquals(CardBrand.MASTERCARD, CardBrand("mc"))
    }

    @Test
    fun `when a predefined brand is parcelized then it is restored`() {
        val brand = CardBrand.VISA

        val actual = brand.parcelize()

        assertEquals(brand, actual)
    }

    @Test
    fun `when an unknown brand is parcelized then its value is kept`() {
        val brand = CardBrand("unknown_brand")

        val actual = brand.parcelize()

        assertEquals(brand, actual)
    }

    @Suppress("DEPRECATION")
    private fun CardBrand.parcelize(): CardBrand {
        val parcel = Parcel.obtain()
        try {
            parcel.writeParcelable(this, 0)
            parcel.setDataPosition(0)
            return requireNotNull(parcel.readParcelable(CardBrand::class.java.classLoader))
        } finally {
            parcel.recycle()
        }
    }
}
