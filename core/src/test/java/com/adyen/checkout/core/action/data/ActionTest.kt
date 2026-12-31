/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 31/12/2026.
 */

package com.adyen.checkout.core.action.data

import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.error.CheckoutException
import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

internal class ActionTest {

    @Test
    fun `when a redirect action is deserialized then its type is redirect`() {
        val json = JSONObject().put("type", "redirect").put("url", "https://adyen.com")

        val action = Action.SERIALIZER.deserialize(json)

        assertInstanceOf(RedirectAction::class.java, action)
        assertEquals(ActionType.REDIRECT, action.type)
    }

    @Test
    fun `when a threeds2 action is deserialized then its type is threeds2`() {
        val json = JSONObject().put("type", "threeDS2").put("subtype", "fingerprint")

        val action = Action.SERIALIZER.deserialize(json)

        assertInstanceOf(Threeds2Action::class.java, action)
        assertEquals(ActionType.THREEDS2, action.type)
    }

    @Test
    fun `when an action with a payment method type is deserialized then the payment method type is kept`() {
        val json = JSONObject().put("type", "redirect").put("paymentMethodType", "ideal")

        val action = Action.SERIALIZER.deserialize(json)

        assertEquals(PaymentMethodType.IDEAL, action.paymentMethodType)
    }

    @Test
    fun `when an action without a payment method type is deserialized then the payment method type is null`() {
        val json = JSONObject().put("type", "redirect")

        val action = Action.SERIALIZER.deserialize(json)

        assertNull(action.paymentMethodType)
    }

    @Test
    fun `when an await action is serialized and deserialized then it is unchanged`() {
        val action = AwaitAction(
            type = ActionType.AWAIT,
            paymentData = "paymentData",
            paymentMethodType = PaymentMethodType.MB_WAY,
            url = null,
        )

        val actual = Action.SERIALIZER.deserialize(Action.SERIALIZER.serialize(action))

        assertEquals(action, actual)
    }

    @Test
    fun `when an action with an unsupported type is deserialized then an exception is thrown`() {
        val json = JSONObject().put("type", "somethingNew")

        assertThrows<CheckoutException> { Action.SERIALIZER.deserialize(json) }
    }
}
