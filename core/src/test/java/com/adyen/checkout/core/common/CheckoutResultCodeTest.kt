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
internal class CheckoutResultCodeTest {

    @Test
    fun `when a result code is created with a known value then it equals the predefined result code`() {
        assertEquals(CheckoutResultCode.AUTHORISED, CheckoutResultCode("Authorised"))
    }

    @Test
    fun `when a predefined result code is parcelized then it is restored`() {
        val resultCode = CheckoutResultCode.REFUSED

        val actual = resultCode.parcelize()

        assertEquals(resultCode, actual)
    }

    @Test
    fun `when an unknown result code is parcelized then its value is kept`() {
        val resultCode = CheckoutResultCode("SomethingNew")

        val actual = resultCode.parcelize()

        assertEquals(resultCode, actual)
    }

    @Suppress("DEPRECATION")
    private fun CheckoutResultCode.parcelize(): CheckoutResultCode {
        val parcel = Parcel.obtain()
        try {
            parcel.writeParcelable(this, 0)
            parcel.setDataPosition(0)
            return requireNotNull(parcel.readParcelable(CheckoutResultCode::class.java.classLoader))
        } finally {
            parcel.recycle()
        }
    }
}
