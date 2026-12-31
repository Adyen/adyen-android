/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 31/12/2026.
 */

package com.adyen.checkout.core.action.data

import android.os.Parcel
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Parcel needs the Android framework, so this runs on Robolectric like CheckoutContextParcelTest.
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
internal class ActionTypeTest {

    @Test
    fun `when a predefined type is created then its value is the type from the response`() {
        assertEquals("threeDS2", ActionType.THREEDS2.value)
    }

    @Test
    fun `when a type is created with a known value then it equals the predefined type`() {
        assertEquals(ActionType.REDIRECT, ActionType("redirect"))
    }

    @Test
    fun `when a predefined type is parcelized then it is restored`() {
        val type = ActionType.AWAIT

        val actual = type.parcelize()

        assertEquals(type, actual)
    }

    @Test
    fun `when an unknown type is parcelized then its value is kept`() {
        val type = ActionType("somethingNew")

        val actual = type.parcelize()

        assertEquals(type, actual)
    }

    @Suppress("DEPRECATION")
    private fun ActionType.parcelize(): ActionType {
        val parcel = Parcel.obtain()
        try {
            parcel.writeParcelable(this, 0)
            parcel.setDataPosition(0)
            return requireNotNull(parcel.readParcelable(ActionType::class.java.classLoader))
        } finally {
            parcel.recycle()
        }
    }
}
