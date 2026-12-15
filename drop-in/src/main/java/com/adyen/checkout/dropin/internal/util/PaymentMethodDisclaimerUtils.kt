/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 10/12/2026.
 */

package com.adyen.checkout.dropin.internal.util

import com.adyen.checkout.components.core.Configuration
import com.adyen.checkout.core.AdyenLogLevel
import com.adyen.checkout.core.internal.util.adyenLog
import com.adyen.checkout.dropin.internal.ui.model.PaymentMethodDisclaimerModel
import java.net.URI
import java.net.URISyntaxException

private const val LINK_PLACEHOLDER = "%{linkText}"
private val WEB_SCHEMES = setOf("http", "https")

internal fun Configuration.mapToDisclaimerModel(): PaymentMethodDisclaimerModel? {
    val message = disclaimerMessage ?: return null
    val linkText = disclaimerLinkText?.takeIf { it.isNotBlank() }
    val placeholderStart = message.indexOf(LINK_PLACEHOLDER).takeIf { it != -1 }
    val text = if (placeholderStart == null) {
        message
    } else {
        message.replaceRange(placeholderStart, placeholderStart + LINK_PLACEHOLDER.length, linkText.orEmpty())
    }

    return if (text.isBlank()) {
        null
    } else {
        PaymentMethodDisclaimerModel(
            text = text,
            link = mapToLink(placeholderStart, linkText, disclaimerLink),
        )
    }
}

private fun mapToLink(start: Int?, linkText: String?, url: String?): PaymentMethodDisclaimerModel.Link? {
    if (start == null || linkText == null) return null
    return if (url != null && isWebUrl(url)) {
        PaymentMethodDisclaimerModel.Link(url = url, start = start, end = start + linkText.length)
    } else {
        adyenLog(AdyenLogLevel.WARN, "mapToDisclaimerModel") {
            "Disclaimer link is missing or not an http(s) URL, showing the link text as plain text: $url"
        }
        null
    }
}

private fun isWebUrl(url: String): Boolean {
    val uri = try {
        URI(url)
    } catch (_: URISyntaxException) {
        return false
    }
    return uri.scheme?.lowercase() in WEB_SCHEMES && !uri.host.isNullOrEmpty()
}
