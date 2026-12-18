/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 27/6/2025.
 */

package com.adyen.checkout.core.components

import android.os.Parcelable
import com.adyen.checkout.core.common.internal.ApiExemption
import kotlinx.library.watchdog.ExemptionReason
import kotlinx.library.watchdog.IntentionallyExhaustive
import kotlinx.parcelize.Parcelize

/**
 * Class that allows configuring internal analytics.
 */
@Parcelize
public data class AnalyticsConfiguration(
    /**
     * The level of analytics that the library can perform.
     *
     * Default is [AnalyticsLevel.ALL].
     */
    val level: AnalyticsLevel? = null,
) : Parcelable

/**
 * The different configurable levels of analytics. Learn more about the
 * [data we are collecting](https://docs.adyen.com/online-payments/analytics-and-data-tracking/#data-we-are-collecting).
 */
@IntentionallyExhaustive(
    description = ApiExemption.INPUT_ONLY,
    reason = ExemptionReason.API_DESIGN,
)
public enum class AnalyticsLevel {
    /**
     * All analytics events, logs and errors are sent from the library.
     */
    ALL,

    /**
     * Only Drop-in/Components analytics are not sent from the library.
     */
    NONE,
}
