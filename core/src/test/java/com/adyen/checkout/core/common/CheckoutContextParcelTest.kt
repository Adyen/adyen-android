/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 15/12/2026.
 */

package com.adyen.checkout.core.common

import android.os.Parcel
import com.adyen.checkout.core.common.internal.findPaymentMethodResponse
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

// Parcel needs the Android framework, so this runs on Robolectric like CheckoutConfigurationTest.
@RunWith(RobolectricTestRunner::class)
@Config(manifest = Config.NONE)
internal class CheckoutContextParcelTest {

    @Test
    fun `when a context is parcelized, then its payment method ids are kept`() {
        val context = createContext()

        val actual = context.parcelize()

        assertEquals(context.paymentMethods, actual.paymentMethods)
    }

    @Test
    fun `when a context is parcelized, then its payment methods still resolve`() {
        val context = createContext()

        val actual = context.parcelize()

        assertNotNull(actual.findPaymentMethodResponse(context.paymentMethods.regular.single()))
    }

    // Deserialized like a response from the backend, so the regular payment method gets an id assigned by the SDK.
    private fun createContext() = TestCheckoutContext.advanced(
        paymentMethods = PaymentMethodsResponse.SERIALIZER.deserialize(
            JSONObject().put(
                "paymentMethods",
                JSONArray().put(JSONObject().put("type", "scheme").put("name", "Cards")),
            ),
        ),
        checkoutConfiguration = CheckoutConfiguration(environment = Environment.TEST, clientKey = TEST_CLIENT_KEY),
    )

    // Goes through writeParcelable and readParcelable, like the system does when it restores state.
    @Suppress("DEPRECATION")
    private fun CheckoutContext.parcelize(): CheckoutContext {
        val parcel = Parcel.obtain()
        try {
            parcel.writeParcelable(this, 0)
            parcel.setDataPosition(0)
            return requireNotNull(parcel.readParcelable(CheckoutContext::class.java.classLoader))
        } finally {
            parcel.recycle()
        }
    }

    private companion object {
        private const val TEST_CLIENT_KEY = "test_qwertyuiopasdfgh"
    }
}
