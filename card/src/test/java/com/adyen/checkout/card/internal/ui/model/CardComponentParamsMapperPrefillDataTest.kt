/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 11/12/2026.
 */

package com.adyen.checkout.card.internal.ui.model

import com.adyen.checkout.card.CardConfiguration
import com.adyen.checkout.card.card
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.internal.CheckoutParams
import com.adyen.checkout.core.common.internal.CheckoutParamsFactory
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.PrefillData
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

internal class CardComponentParamsMapperPrefillDataTest {

    private val mapper = CardComponentParamsMapper()

    @Test
    fun `when a holder name is prefilled in the card configuration, then it is passed through`() {
        val checkoutParams = createCheckoutParams(
            cardPrefillData = CardConfiguration.PrefillData(holderName = "J. Smith"),
        )

        val params = mapper.mapToParams(params = checkoutParams, paymentMethod = null)

        assertEquals(CardPrefillParams(holderName = "J. Smith"), params.prefillParams)
    }

    @Test
    fun `when the card prefill data has no holder name, then the holder name is not prefilled`() {
        val checkoutParams = createCheckoutParams(cardPrefillData = CardConfiguration.PrefillData())

        val params = mapper.mapToParams(params = checkoutParams, paymentMethod = null)

        assertEquals(CardPrefillParams(holderName = null), params.prefillParams)
    }

    @Test
    fun `when only a shopper name is prefilled, then there are no prefill params`() {
        val checkoutParams = createCheckoutParams(
            prefillData = PrefillData(
                shopperName = PrefillData.ShopperName(firstName = "Jane", lastName = "Doe"),
            ),
        )

        val params = mapper.mapToParams(params = checkoutParams, paymentMethod = null)

        assertNull(params.prefillParams)
    }

    @Test
    fun `when nothing is prefilled, then there are no prefill params`() {
        val params = mapper.mapToParams(params = createCheckoutParams(), paymentMethod = null)

        assertNull(params.prefillParams)
    }

    private fun createCheckoutParams(
        prefillData: PrefillData? = null,
        cardPrefillData: CardConfiguration.PrefillData? = null,
    ): CheckoutParams {
        val configuration = CheckoutConfiguration(
            environment = Environment.TEST,
            clientKey = TEST_CLIENT_KEY,
            prefillData = prefillData,
        ) {
            card(showCardholderName = true, prefillData = cardPrefillData)
        }
        return CheckoutParamsFactory().create(
            configuration = configuration,
            session = null,
            publicKey = null,
            checkoutAttemptId = "test_checkout_attempt_id",
        )
    }

    companion object {
        private const val TEST_CLIENT_KEY = "test_qwertyuiopasdfghjklzxcvbnmqwerty"
    }
}
