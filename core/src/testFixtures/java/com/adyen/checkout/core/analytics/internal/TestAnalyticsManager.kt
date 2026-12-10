/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 27/6/2025.
 */

package com.adyen.checkout.core.analytics.internal

import androidx.annotation.RestrictTo
import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.fail
import org.mockito.internal.matchers.apachecommons.ReflectionEquals

@Suppress("TooManyFunctions")
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@IntentionallyWithoutEqualsHashCodeOrToString(description = "Not necessary for testing purposes")
public class TestAnalyticsManager : AnalyticsManager {

    private var checkoutAttemptId: String = CHECKOUT_ATTEMPT_ID_NOT_FETCHED
    private val events: MutableList<AnalyticsEvent> = mutableListOf()

    override fun trackEvent(event: AnalyticsEvent) {
        events.add(event)
    }

    public fun assertHasEventEquals(expected: AnalyticsEvent) {
        assertTrue(events.any { event -> areEventsEqual(expected, event) })
    }

    public fun assertLastEventEquals(expected: AnalyticsEvent) {
        if (events.isEmpty()) fail("The events list is empty")
        assertTrue(areEventsEqual(expected, events.last()))
    }

    public fun assertLastEventNotEquals(expected: AnalyticsEvent) {
        if (events.isEmpty()) return
        assertFalse(areEventsEqual(expected, events.last()))
    }

    public fun assertEventCount(expectedCount: Int, event: AnalyticsEvent) {
        val actualCount = events.count { areEventsEqual(event, it) }
        assertEquals(expectedCount, actualCount)
    }

    private fun areEventsEqual(expected: AnalyticsEvent, actual: AnalyticsEvent): Boolean {
        val re = ReflectionEquals(
            expected,
            // Exclude these fields as they are generated at runtime
            "id",
            "timestamp",
            // Exclude message field as it is not required
            "message",
        )
        return re.matches(actual)
    }

    public fun setCheckoutAttemptId(checkoutAttemptId: String) {
        this.checkoutAttemptId = checkoutAttemptId
    }

    public companion object {
        public const val CHECKOUT_ATTEMPT_ID_NOT_FETCHED: String = "not-fetched"
    }
}
