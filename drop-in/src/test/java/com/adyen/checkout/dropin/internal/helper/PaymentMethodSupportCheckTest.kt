/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/3/2026.
 */

package com.adyen.checkout.dropin.internal.helper

import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.UnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.components.paymentmethod.internal.PaymentMethodTypeSupport
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

internal class PaymentMethodSupportCheckTest {

    private val paymentMethodSupportCheck = PaymentMethodSupportCheck()

    @Test
    fun `when payment method type is supported, then isSupported returns true`() {
        // GIVEN
        val paymentMethod = CardPaymentMethodResponse(
            id = "cards-id",
            type = PaymentMethodType.SCHEME.value,
            name = "Cards",
            brands = emptyList(),
            fundingSource = null,
        )

        // WHEN
        val isSupported = paymentMethodSupportCheck.isSupported(paymentMethod)

        // THEN
        assertTrue(isSupported)
    }

    @Test
    fun `when payment method type is unsupported, then isSupported returns false`() {
        // GIVEN
        val paymentMethod = UnsupportedPaymentMethodResponse(
            id = "unknown",
            type = PaymentMethodTypeSupport.UNSUPPORTED_PAYMENT_METHODS.first().value,
            name = "Unknown",
        )

        // WHEN
        val isSupported = paymentMethodSupportCheck.isSupported(paymentMethod)

        // THEN
        assertFalse(isSupported)
    }

    @Test
    fun `when stored payment method is valid, then isSupported returns true`() {
        // GIVEN
        val storedPaymentMethod = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            id = "123",
            name = "Cards",
            brand = "visa",
            lastFour = "1234",
            expiryMonth = "12",
            expiryYear = "2025",
            holderName = "Test",
            fundingSource = null,
            supportedShopperInteractions = listOf("Ecommerce"),
        )

        // WHEN
        val isSupported = paymentMethodSupportCheck.isSupported(storedPaymentMethod)

        // THEN
        assertTrue(isSupported)
    }

    @Test
    fun `when stored payment method id is empty, then isSupported returns false`() {
        // GIVEN
        val storedPaymentMethod = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            id = "",
            name = "Cards",
            brand = "visa",
            lastFour = "1234",
            expiryMonth = "12",
            expiryYear = "2025",
            holderName = "Test",
            fundingSource = null,
            supportedShopperInteractions = listOf("Ecommerce"),
        )

        // WHEN
        val isSupported = paymentMethodSupportCheck.isSupported(storedPaymentMethod)

        // THEN
        assertFalse(isSupported)
    }

    @Test
    fun `when stored payment method type is not supported, then isSupported returns false`() {
        // GIVEN
        val storedPaymentMethod = StoredUnsupportedPaymentMethodResponse(
            type = "unknown_type",
            name = "Unknown",
            id = "unknown",
            supportedShopperInteractions = listOf("Ecommerce"),
        )

        // WHEN
        val isSupported = paymentMethodSupportCheck.isSupported(storedPaymentMethod)

        // THEN
        assertFalse(isSupported)
    }

    @Test
    fun `when stored payment method does not support Ecommerce, then isSupported returns false`() {
        // GIVEN
        val storedPaymentMethod = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            id = "123",
            name = "Cards",
            brand = "visa",
            lastFour = "1234",
            expiryMonth = "12",
            expiryYear = "2025",
            holderName = "Test",
            fundingSource = null,
            supportedShopperInteractions = listOf("ContAuth"),
        )

        // WHEN
        val isSupported = paymentMethodSupportCheck.isSupported(storedPaymentMethod)

        // THEN
        assertFalse(isSupported)
    }
}
