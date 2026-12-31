/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 27/11/2026.
 */

package com.adyen.checkout.core.components.paymentmethod.internal

import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.CardFundingSource
import com.adyen.checkout.core.components.data.model.paymentmethod.BCMCPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredBCMCPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.CardPaymentMethod
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.components.paymentmethod.StoredCardPaymentMethod
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class PaymentMethodsMapperTest {

    @Test
    fun `when regular response is mapped then type and name are kept`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(GenericPaymentMethodResponse(id = "ideal-id", type = "ideal", name = "iDEAL")),
        )

        val result = paymentMethods.toPaymentMethods()

        val regular = result.regular.single()
        assertEquals(PaymentMethodType.IDEAL, regular.type)
        assertEquals("iDEAL", regular.name)
    }

    @Test
    fun `when a regular response has an unknown type then the type is kept`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(GenericPaymentMethodResponse(id = "new-id", type = "somethingNew", name = "New")),
        )

        val result = paymentMethods.toPaymentMethods()

        assertEquals(PaymentMethodType("somethingNew"), result.regular.single().type)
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

        val result = paymentMethods.toPaymentMethods()

        val stored = result.stored.single()
        assertEquals("stored-card-id", stored.id)
        assertEquals(PaymentMethodType.SCHEME, stored.type)
        assertEquals("Stored card", stored.name)
    }

    @Test
    fun `when regular responses share a type then each keeps the id of its response`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(
                GenericPaymentMethodResponse(id = "givex-id", type = "giftcard", name = "Givex"),
                GenericPaymentMethodResponse(id = "svs-id", type = "giftcard", name = "SVS"),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        assertEquals(listOf("givex-id", "svs-id"), result.regular.map { it.id })
    }

    @Test
    fun `when responses are mapped then their order is kept`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(
                GenericPaymentMethodResponse(id = "ideal-id", type = "ideal", name = "iDEAL"),
                GenericPaymentMethodResponse(id = "cards-id", type = "scheme", name = "Cards"),
            ),
            storedPaymentMethods = listOf(
                storedResponse(id = "first"),
                storedResponse(id = "second"),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        assertEquals(listOf(PaymentMethodType.IDEAL, PaymentMethodType.SCHEME), result.regular.map { it.type })
        assertEquals(listOf("first", "second"), result.stored.map { it.id })
    }

    @Test
    fun `when the same responses are mapped twice then the results are equal`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(GenericPaymentMethodResponse(id = "ideal-id", type = "ideal", name = "iDEAL")),
            storedPaymentMethods = listOf(storedResponse(id = "stored-card-id")),
        )

        val first = paymentMethods.toPaymentMethods()
        val second = paymentMethods.toPaymentMethods()

        assertEquals(first, second)
        assertEquals(first.hashCode(), second.hashCode())
    }

    @Test
    fun `when payment method lists are null then the result is empty`() {
        val result = PaymentMethodsResponse().toPaymentMethods()

        assertTrue(result.regular.isEmpty())
        assertTrue(result.stored.isEmpty())
    }

    @Test
    fun `when payment methods are null then the result is empty`() {
        val paymentMethods: PaymentMethodsResponse? = null

        val result = paymentMethods.toPaymentMethods()

        assertTrue(result.regular.isEmpty())
        assertTrue(result.stored.isEmpty())
    }

    @Test
    fun `when a card response is mapped then it becomes a card payment method with its brands and funding source`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(
                CardPaymentMethodResponse(
                    id = "cards-id",
                    type = "scheme",
                    name = "Cards",
                    brands = listOf("visa", "mc"),
                    fundingSource = "debit",
                ),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        val expected = CardPaymentMethod(
            id = "cards-id",
            type = PaymentMethodType.SCHEME,
            name = "Cards",
            brands = listOf(CardBrand.VISA, CardBrand.MASTERCARD),
            fundingSource = CardFundingSource.DEBIT,
        )
        assertEquals(expected, result.regular.single())
    }

    @Test
    fun `when a bancontact response is mapped then it becomes a card payment method with type bcmc`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(
                BCMCPaymentMethodResponse(
                    id = "bcmc-id",
                    type = "bcmc",
                    name = "Bancontact card",
                    brands = listOf("bcmc"),
                    fundingSource = null,
                ),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        val expected = CardPaymentMethod(
            id = "bcmc-id",
            type = PaymentMethodType.BCMC,
            name = "Bancontact card",
            brands = listOf(CardBrand.BCMC),
            fundingSource = null,
        )
        assertEquals(expected, result.regular.single())
    }

    @Test
    fun `when card responses share a type then each becomes its own card payment method`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(
                cardResponse(id = "credit-id", name = "Credit Card", fundingSource = "credit"),
                cardResponse(id = "debit-id", name = "Debit Card", fundingSource = "debit"),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        val cards = result.regular.map { it as CardPaymentMethod }
        assertEquals(listOf("credit-id", "debit-id"), cards.map { it.id })
        assertEquals(listOf(CardFundingSource.CREDIT, CardFundingSource.DEBIT), cards.map { it.fundingSource })
    }

    @Test
    fun `when a card response has an unknown funding source then it is kept`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(cardResponse(id = "prepaid-id", name = "Prepaid Card", fundingSource = "prepaid")),
        )

        val result = paymentMethods.toPaymentMethods()

        assertEquals(CardFundingSource("prepaid"), (result.regular.single() as CardPaymentMethod).fundingSource)
    }

    @Test
    fun `when a stored card response is mapped then it becomes a stored card payment method with its card details`() {
        val paymentMethods = PaymentMethodsResponse(
            storedPaymentMethods = listOf(
                StoredCardPaymentMethodResponse(
                    type = "scheme",
                    name = "Visa",
                    id = "stored-card-id",
                    supportedShopperInteractions = listOf("Ecommerce"),
                    brand = "visa",
                    lastFour = "1234",
                    expiryMonth = "03",
                    expiryYear = "2030",
                    holderName = "Checkout Shopper",
                    fundingSource = "credit",
                ),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        val expected = StoredCardPaymentMethod(
            id = "stored-card-id",
            type = PaymentMethodType.SCHEME,
            name = "Visa",
            brand = CardBrand.VISA,
            lastFour = "1234",
            expiryMonth = "03",
            expiryYear = "2030",
        )
        assertEquals(expected, result.stored.single())
    }

    @Test
    fun `when a stored bancontact response is mapped then it becomes a stored card payment method`() {
        val paymentMethods = PaymentMethodsResponse(
            storedPaymentMethods = listOf(
                StoredBCMCPaymentMethodResponse(
                    type = "bcmc",
                    name = "Bancontact card",
                    id = "stored-bcmc-id",
                    supportedShopperInteractions = listOf("Ecommerce"),
                    brand = "bcmc",
                    lastFour = "5678",
                    expiryMonth = "10",
                    expiryYear = "2031",
                    holderName = null,
                ),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        val expected = StoredCardPaymentMethod(
            id = "stored-bcmc-id",
            type = PaymentMethodType.BCMC,
            name = "Bancontact card",
            brand = CardBrand.BCMC,
            lastFour = "5678",
            expiryMonth = "10",
            expiryYear = "2031",
        )
        assertEquals(expected, result.stored.single())
    }

    @Test
    fun `when another response is mapped then it stays a default payment method`() {
        val paymentMethods = PaymentMethodsResponse(
            paymentMethods = listOf(GenericPaymentMethodResponse(id = "ideal-id", type = "ideal", name = "iDEAL")),
            storedPaymentMethods = listOf(storedResponse(id = "stored-id")),
        )

        val result = paymentMethods.toPaymentMethods()

        assertEquals(
            DefaultRegularPaymentMethod(id = "ideal-id", type = PaymentMethodType.IDEAL, name = "iDEAL"),
            result.regular.single(),
        )
        assertEquals(
            DefaultStoredPaymentMethod(id = "stored-id", type = PaymentMethodType.SCHEME, name = "Stored card"),
            result.stored.single(),
        )
    }

    @Test
    fun `when stored responses share an id then only the first is kept`() {
        val paymentMethods = PaymentMethodsResponse(
            storedPaymentMethods = listOf(
                storedResponse(id = "same-id", name = "First"),
                storedResponse(id = "other-id"),
                storedResponse(id = "same-id", name = "Second"),
            ),
        )

        val result = paymentMethods.toPaymentMethods()

        assertEquals(listOf("same-id", "other-id"), result.stored.map { it.id })
        assertEquals("First", result.stored.first().name)
    }

    private fun cardResponse(id: String, name: String, fundingSource: String) = CardPaymentMethodResponse(
        id = id,
        type = "scheme",
        name = name,
        brands = listOf("visa"),
        fundingSource = fundingSource,
    )

    private fun storedResponse(id: String, name: String = "Stored card") = StoredUnsupportedPaymentMethodResponse(
        type = "scheme",
        name = name,
        id = id,
        supportedShopperInteractions = emptyList(),
    )
}
