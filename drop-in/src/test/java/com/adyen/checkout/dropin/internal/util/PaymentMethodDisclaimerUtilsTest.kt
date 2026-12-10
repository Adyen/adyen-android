/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 10/12/2026.
 */

package com.adyen.checkout.dropin.internal.util

import com.adyen.checkout.components.core.Configuration
import com.adyen.checkout.dropin.internal.ui.model.PaymentMethodDisclaimerModel
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.ValueSource

internal class PaymentMethodDisclaimerUtilsTest {

    @Test
    fun `when message has a placeholder, link text and web link, then the link text is a link`() {
        val actual = configuration(MESSAGE, LINK_TEXT, LINK).mapToDisclaimerModel()

        val expected = PaymentMethodDisclaimerModel(
            text = EXPECTED_TEXT,
            link = PaymentMethodDisclaimerModel.Link(url = LINK, start = 51, end = 54),
        )
        assertEquals(expected, actual)
        assertEquals(LINK_TEXT, actual?.text?.substring(51, 54))
    }

    @Test
    fun `when message is null, then there is no disclaimer`() {
        assertNull(configuration(null, LINK_TEXT, LINK).mapToDisclaimerModel())
    }

    @ParameterizedTest
    @ValueSource(strings = ["", " ", "  \n ", "%{linkText}", " %{linkText} "])
    fun `when message is blank after replacement, then there is no disclaimer`(message: String) {
        assertNull(configuration(message, null, LINK).mapToDisclaimerModel())
    }

    @Test
    fun `when message is only the placeholder and link text is set, then the link text is the disclaimer`() {
        val actual = configuration("%{linkText}", LINK_TEXT, LINK).mapToDisclaimerModel()

        val expected = PaymentMethodDisclaimerModel(
            text = LINK_TEXT,
            link = PaymentMethodDisclaimerModel.Link(url = LINK, start = 0, end = 3),
        )
        assertEquals(expected, actual)
    }

    @Test
    fun `when message has no placeholder, then it is plain text`() {
        val actual = configuration("Plain message.", null, null).mapToDisclaimerModel()

        assertEquals(PaymentMethodDisclaimerModel(text = "Plain message.", link = null), actual)
    }

    @Test
    fun `when link fields are set without placeholder, then the message is plain text`() {
        val actual = configuration("Plain message.", LINK_TEXT, LINK).mapToDisclaimerModel()

        assertEquals(PaymentMethodDisclaimerModel(text = "Plain message.", link = null), actual)
    }

    @Test
    fun `when link text is missing or blank, then the placeholder is removed`() {
        val withoutLinkText = configuration(MESSAGE, null, LINK).mapToDisclaimerModel()
        val withBlankLinkText = configuration(MESSAGE, " ", LINK).mapToDisclaimerModel()

        val expected = PaymentMethodDisclaimerModel(
            text = "Achtung! Kreditaufnahme kostet Geld. Es gelten die .",
            link = null,
        )
        assertEquals(expected, withoutLinkText)
        assertEquals(expected, withBlankLinkText)
    }

    @Test
    fun `when link is missing, then the link text is plain text`() {
        val actual = configuration(MESSAGE, LINK_TEXT, null).mapToDisclaimerModel()

        assertEquals(PaymentMethodDisclaimerModel(text = EXPECTED_TEXT, link = null), actual)
    }

    @ParameterizedTest
    @ValueSource(
        strings = [
            "tel:+31201234567",
            "myapp://terms",
            "javascript:alert(1)",
            "file:///etc/hosts",
            "https://",
            "https:///path",
            "www.adyen.com",
            "not a url",
            "",
        ],
    )
    fun `when link is not a web link, then the link text is plain text`(link: String) {
        val actual = configuration(MESSAGE, LINK_TEXT, link).mapToDisclaimerModel()

        assertEquals(PaymentMethodDisclaimerModel(text = EXPECTED_TEXT, link = null), actual)
    }

    @ParameterizedTest
    @ValueSource(
        strings = ["https://www.adyen.com/terms", "http://adyen.com", "HTTP://adyen.com", "https://adyen.com/a?b=c"],
    )
    fun `when link is a web link, then the link text is a link`(link: String) {
        val actual = configuration(MESSAGE, LINK_TEXT, link).mapToDisclaimerModel()

        assertEquals(link, actual?.link?.url)
    }

    @Test
    fun `when message has several placeholders, then only the first one is replaced`() {
        val actual = configuration("%{linkText} and %{linkText}", LINK_TEXT, LINK).mapToDisclaimerModel()

        val expected = PaymentMethodDisclaimerModel(
            text = "AGB and %{linkText}",
            link = PaymentMethodDisclaimerModel.Link(url = LINK, start = 0, end = 3),
        )
        assertEquals(expected, actual)
    }

    @Test
    fun `when there is non-ASCII text before the link, then the link offsets are UTF-16 offsets`() {
        val actual = configuration("👍🏽 Für %{linkText} hier", "Bedingungen 📄", LINK).mapToDisclaimerModel()

        val link = requireNotNull(actual?.link)
        assertEquals("👍🏽 Für Bedingungen 📄 hier", actual.text)
        assertEquals("Bedingungen 📄", actual.text.substring(link.start, link.end))
    }

    private fun configuration(message: String?, linkText: String?, link: String?) = Configuration(
        disclaimerMessage = message,
        disclaimerLinkText = linkText,
        disclaimerLink = link,
    )

    companion object {
        private const val MESSAGE = "Achtung! Kreditaufnahme kostet Geld. Es gelten die %{linkText}."
        private const val LINK_TEXT = "AGB"
        private const val LINK = "https://www.klarna.com/de/agb/"
        private const val EXPECTED_TEXT = "Achtung! Kreditaufnahme kostet Geld. Es gelten die AGB."
    }
}
