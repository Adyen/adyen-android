/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by erenb on 22/12/2026.
 */

package com.adyen.checkout.card.internal.helper

import com.adyen.checkout.card.CardConfiguration
import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.components.data.model.paymentmethod.CardPaymentMethodResponse
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class SupportedCardBrandsTest {

    @Test
    fun `when brands are configured then they take priority over payment method brands`() {
        // GIVEN
        val configuration = createCardConfiguration(supportedCardBrands = listOf(CardBrand.MAESTRO))
        val paymentMethod = createCardPaymentMethod(brands = listOf("visa", "mc"))

        // WHEN
        val result = getSupportedCardBrands(configuration, paymentMethod)

        // THEN
        assertEquals(listOf(CardBrand.MAESTRO), result)
    }

    @Test
    fun `when an empty brand list is configured then no brands are supported`() {
        // GIVEN
        val configuration = createCardConfiguration(supportedCardBrands = emptyList())
        val paymentMethod = createCardPaymentMethod(brands = listOf("visa", "mc"))

        // WHEN
        val result = getSupportedCardBrands(configuration, paymentMethod)

        // THEN
        assertEquals(emptyList<CardBrand>(), result)
    }

    @Test
    fun `when no brands are configured then payment method brands are used`() {
        // GIVEN
        val configuration = createCardConfiguration(supportedCardBrands = null)
        val paymentMethod = createCardPaymentMethod(brands = listOf("visa", "mc"))

        // WHEN
        val result = getSupportedCardBrands(configuration, paymentMethod)

        // THEN
        assertEquals(listOf(CardBrand.VISA, CardBrand.MASTERCARD), result)
    }

    @Test
    fun `when there is no configuration and no payment method brands then no brands are supported`() {
        // GIVEN
        val paymentMethod = createCardPaymentMethod(brands = emptyList())

        // WHEN
        val result = getSupportedCardBrands(null, paymentMethod)

        // THEN
        assertEquals(emptyList<CardBrand>(), result)
    }

    @Test
    fun `when there is no configuration and no payment method then no brands are supported`() {
        // WHEN
        val result = getSupportedCardBrands(null, null)

        // THEN
        assertEquals(emptyList<CardBrand>(), result)
    }

    private fun createCardConfiguration(supportedCardBrands: List<CardBrand>?) = CardConfiguration(
        billingAddressMode = null,
        koreanAuthenticationVisibility = null,
        showCardholderName = null,
        showSecurityCode = null,
        showSecurityCodeForStoredCard = null,
        showStorePaymentMethod = null,
        showSupportedCardBrandLogos = null,
        socialSecurityNumberVisibility = null,
        supportedCardBrands = supportedCardBrands,
        showCardScanner = null,
        installmentConfiguration = null,
        prefillData = null,
    )

    private fun createCardPaymentMethod(brands: List<String>) = CardPaymentMethodResponse(
        id = "card-id",
        type = "scheme",
        name = "Card",
        brands = brands,
        fundingSource = null,
    )
}
