/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod.internal

import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class CheckoutPaymentMethodsMapperTest {

    @Test
    fun `when regular response is mapped then type and name are kept`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(GenericPaymentMethodResponse(type = "ideal", name = "iDEAL")),
        )

        val result = paymentMethods.toCheckoutPaymentMethods()

        val regular = result.regular.single()
        assertEquals("ideal", regular.type)
        assertEquals("iDEAL", regular.name)
    }

    @Test
    fun `when stored response is mapped then id, type and name are kept`() {
        val paymentMethods = PaymentMethodsResponse(
            storedPaymentMethods = listOf(
                StoredUnsupportedPaymentMethodResponse(
                    type = "scheme",
                    name = "Stored card",
                    id = "stored-card-id",
                    supportedShopperInteractions = emptyList(),
                ),
            ),
        )

        val result = paymentMethods.toCheckoutPaymentMethods()

        val stored = result.stored.single()
        assertEquals("stored-card-id", stored.id)
        assertEquals("scheme", stored.type)
        assertEquals("Stored card", stored.name)
    }

    @Test
    fun `when regular responses share a type then each gets a distinct id`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(
                GenericPaymentMethodResponse(type = "giftcard", name = "Givex"),
                GenericPaymentMethodResponse(type = "giftcard", name = "SVS"),
            ),
        )

        val result = paymentMethods.toCheckoutPaymentMethods()

        val ids = result.regular.map { it.id }
        assertEquals(ids.distinct(), ids)
    }

    @Test
    fun `when responses are mapped then their order is kept`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(
                GenericPaymentMethodResponse(type = "ideal", name = "iDEAL"),
                GenericPaymentMethodResponse(type = "scheme", name = "Cards"),
            ),
            storedPaymentMethods = listOf(
                storedResponse(id = "first"),
                storedResponse(id = "second"),
            ),
        )

        val result = paymentMethods.toCheckoutPaymentMethods()

        assertEquals(listOf("ideal", "scheme"), result.regular.map { it.type })
        assertEquals(listOf("first", "second"), result.stored.map { it.id })
    }

    @Test
    fun `when the same responses are mapped twice then the results are equal`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(GenericPaymentMethodResponse(type = "ideal", name = "iDEAL")),
            storedPaymentMethods = listOf(storedResponse(id = "stored-card-id")),
        )

        val first = paymentMethods.toCheckoutPaymentMethods()
        val second = paymentMethods.toCheckoutPaymentMethods()

        assertEquals(first.regular, second.regular)
        assertEquals(first.stored, second.stored)
    }

    @Test
    fun `when payment method lists are null then the result is empty`() {
        val result = PaymentMethodsResponse().toCheckoutPaymentMethods()

        assertTrue(result.regular.isEmpty())
        assertTrue(result.stored.isEmpty())
    }

    @Test
    fun `when payment methods are null then the result is empty`() {
        val paymentMethods: PaymentMethodsResponse? = null

        val result = paymentMethods.toCheckoutPaymentMethods()

        assertTrue(result.regular.isEmpty())
        assertTrue(result.stored.isEmpty())
    }

    private fun storedResponse(id: String) = StoredUnsupportedPaymentMethodResponse(
        type = "scheme",
        name = "Stored card",
        id = id,
        supportedShopperInteractions = emptyList(),
    )
}
