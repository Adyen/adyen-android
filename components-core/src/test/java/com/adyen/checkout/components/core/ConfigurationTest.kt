/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 14/12/2026.
 */

package com.adyen.checkout.components.core

import org.json.JSONObject
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class ConfigurationTest {

    @Test
    fun `when serializing, then all fields should be serialized correctly`() {
        val configuration = Configuration(
            merchantId = "merchantId",
            gatewayMerchantId = "gatewayMerchantId",
            intent = "intent",
            koreanAuthenticationRequired = "true",
            clientId = "clientId",
            scopeId = "scopeId",
            disclaimerMessage = DISCLAIMER_MESSAGE,
            disclaimerLinkText = DISCLAIMER_LINK_TEXT,
            disclaimerLink = DISCLAIMER_LINK,
        )

        val actual = Configuration.SERIALIZER.serialize(configuration)

        val expected = JSONObject()
            .put("merchantId", "merchantId")
            .put("gatewayMerchantId", "gatewayMerchantId")
            .put("intent", "intent")
            .put("koreanAuthenticationRequired", "true")
            .put("clientId", "clientId")
            .put("scopeId", "scopeId")
            .put("disclaimerMessage", DISCLAIMER_MESSAGE)
            .put("disclaimerLinkText", DISCLAIMER_LINK_TEXT)
            .put("disclaimerLink", DISCLAIMER_LINK)

        assertEquals(expected.toString(), actual.toString())
    }

    @Test
    fun `when deserializing, then all fields should be deserialized correctly`() {
        val json = JSONObject()
            .put("merchantId", "merchantId")
            .put("gatewayMerchantId", "gatewayMerchantId")
            .put("intent", "intent")
            .put("koreanAuthenticationRequired", "true")
            .put("clientId", "clientId")
            .put("scopeId", "scopeId")
            .put("disclaimerMessage", DISCLAIMER_MESSAGE)
            .put("disclaimerLinkText", DISCLAIMER_LINK_TEXT)
            .put("disclaimerLink", DISCLAIMER_LINK)

        val actual = Configuration.SERIALIZER.deserialize(json)

        val expected = Configuration(
            merchantId = "merchantId",
            gatewayMerchantId = "gatewayMerchantId",
            intent = "intent",
            koreanAuthenticationRequired = "true",
            clientId = "clientId",
            scopeId = "scopeId",
            disclaimerMessage = DISCLAIMER_MESSAGE,
            disclaimerLinkText = DISCLAIMER_LINK_TEXT,
            disclaimerLink = DISCLAIMER_LINK,
        )

        assertEquals(expected, actual)
    }

    @Test
    fun `when serializing without disclaimer, then no disclaimer keys should be added`() {
        val configuration = Configuration(clientId = "clientId", scopeId = "scopeId")

        val actual = Configuration.SERIALIZER.serialize(configuration)

        val expected = JSONObject()
            .put("clientId", "clientId")
            .put("scopeId", "scopeId")

        assertEquals(expected.toString(), actual.toString())
    }

    @Test
    fun `when deserializing without disclaimer, then the disclaimer fields should be null`() {
        val json = JSONObject()
            .put("clientId", "clientId")
            .put("scopeId", "scopeId")

        val actual = Configuration.SERIALIZER.deserialize(json)

        assertEquals(Configuration(clientId = "clientId", scopeId = "scopeId"), actual)
    }

    companion object {
        private const val DISCLAIMER_MESSAGE = "Achtung! Kreditaufnahme kostet Geld. Es gelten die %{linkText}."
        private const val DISCLAIMER_LINK_TEXT = "AGB"
        private const val DISCLAIMER_LINK = "https://www.klarna.com/de/agb/"
    }
}
