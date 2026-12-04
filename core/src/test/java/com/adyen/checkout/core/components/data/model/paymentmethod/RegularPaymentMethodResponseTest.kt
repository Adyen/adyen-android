/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 15/12/2026.
 */

package com.adyen.checkout.core.components.data.model.paymentmethod

import com.adyen.checkout.core.components.paymentmethod.PaymentMethodTypes
import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.MethodSource

internal class RegularPaymentMethodResponseTest {

    @ParameterizedTest
    @MethodSource("typesOfEverySerializer")
    fun `when the json has no id then one is assigned`(type: String) {
        val result = RegularPaymentMethodResponse.SERIALIZER.deserialize(createJson(type, id = null))

        assertFalse(result.id.isBlank())
    }

    @ParameterizedTest
    @MethodSource("typesOfEverySerializer")
    fun `when the json has an id then a new one is assigned instead`(type: String) {
        val result = RegularPaymentMethodResponse.SERIALIZER.deserialize(createJson(type, id = TEST_ID))

        assertFalse(result.id.isBlank())
        assertNotEquals(TEST_ID, result.id)
    }

    @Test
    fun `when the same json is deserialized twice then the ids differ`() {
        val json = createJson(PaymentMethodTypes.GIFTCARD, id = null)

        val first = RegularPaymentMethodResponse.SERIALIZER.deserialize(json)
        val second = RegularPaymentMethodResponse.SERIALIZER.deserialize(json)

        assertNotEquals(first.id, second.id)
    }

    // Every regular response type assigns the id in its own serializer, so the fields that some of them require are
    // always present: the brand of a gift card and the configuration of Cash App Pay.
    private fun createJson(type: String, id: String?) = JSONObject().apply {
        put("type", type)
        put("name", "Test")
        putOpt("id", id)
        put("brand", "givex")
        put(
            "configuration",
            JSONObject().apply {
                put("clientId", "test_client_id")
                put("scopeId", "test_scope_id")
            },
        )
    }

    companion object {
        private const val TEST_ID = "test_id"

        @JvmStatic
        fun typesOfEverySerializer() = listOf(
            PaymentMethodTypes.SCHEME,
            PaymentMethodTypes.BCMC,
            PaymentMethodTypes.EPS,
            PaymentMethodTypes.ONLINE_BANKING_CZ,
            PaymentMethodTypes.SEPA,
            PaymentMethodTypes.BACS,
            PaymentMethodTypes.ACH,
            PaymentMethodTypes.GOOGLE_PAY,
            PaymentMethodTypes.WECHAT_PAY_SDK,
            PaymentMethodTypes.MB_WAY,
            PaymentMethodTypes.BLIK,
            PaymentMethodTypes.GIFTCARD,
            PaymentMethodTypes.MEAL_VOUCHER_FR,
            PaymentMethodTypes.ECONTEXT_ATM,
            PaymentMethodTypes.BOLETOBANCARIO,
            PaymentMethodTypes.CASH_APP_PAY,
            PaymentMethodTypes.TWINT,
            PaymentMethodTypes.PAY_BY_BANK,
            PaymentMethodTypes.PAY_BY_BANK_US,
            PaymentMethodTypes.PAY_TO,
            PaymentMethodTypes.UPI,
            PaymentMethodTypes.AFTER_PAY,
            "test_unknown_type",
        )
    }
}
