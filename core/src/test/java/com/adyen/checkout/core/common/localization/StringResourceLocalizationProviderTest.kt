/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/12/2026.
 */

package com.adyen.checkout.core.common.localization

import android.content.Context
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.whenever
import java.util.Locale

@ExtendWith(MockitoExtension::class)
internal class StringResourceLocalizationProviderTest(
    @param:Mock private val context: Context,
) {

    @Test
    fun `when the key is mapped, then the string resource is returned`() {
        // GIVEN
        whenever(context.getString(TITLE_RES_ID)) doReturn "Custom title"
        val provider = StringResourceLocalizationProvider(mapOf(CheckoutLocalizationKey.ADDRESS_TITLE to TITLE_RES_ID))

        // WHEN
        val result = provider.getLocalizedString(context, Locale.US, CheckoutLocalizationKey.ADDRESS_TITLE)

        // THEN
        assertEquals("Custom title", result)
    }

    @Test
    fun `when the key is not mapped, then null is returned`() {
        // GIVEN
        val provider = StringResourceLocalizationProvider(mapOf(CheckoutLocalizationKey.ADDRESS_TITLE to TITLE_RES_ID))

        // WHEN
        val result = provider.getLocalizedString(context, Locale.US, CheckoutLocalizationKey.ADDRESS_DESCRIPTION)

        // THEN
        assertNull(result)
    }

    @Test
    fun `when two providers have equal maps, then they are equal and have the same hash code`() {
        // GIVEN
        val first = StringResourceLocalizationProvider(mapOf(CheckoutLocalizationKey.ADDRESS_TITLE to TITLE_RES_ID))
        val second = StringResourceLocalizationProvider(mapOf(CheckoutLocalizationKey.ADDRESS_TITLE to TITLE_RES_ID))

        // THEN
        assertEquals(first, second)
        assertEquals(first.hashCode(), second.hashCode())
    }

    @Test
    fun `when two providers have different maps, then they are not equal`() {
        // GIVEN
        val first = StringResourceLocalizationProvider(mapOf(CheckoutLocalizationKey.ADDRESS_TITLE to TITLE_RES_ID))
        val second = StringResourceLocalizationProvider(
            mapOf(CheckoutLocalizationKey.ADDRESS_DESCRIPTION to DESCRIPTION_RES_ID),
        )

        // THEN
        assertNotEquals(first, second)
    }

    @Test
    fun `when the original map changes after creation, then the provider is not affected`() {
        // GIVEN
        val localizations = mutableMapOf(CheckoutLocalizationKey.ADDRESS_TITLE to TITLE_RES_ID)
        val provider = StringResourceLocalizationProvider(localizations)
        val expected = StringResourceLocalizationProvider(mapOf(CheckoutLocalizationKey.ADDRESS_TITLE to TITLE_RES_ID))

        // WHEN
        localizations[CheckoutLocalizationKey.ADDRESS_DESCRIPTION] = DESCRIPTION_RES_ID

        // THEN
        assertEquals(expected, provider)
        assertNull(provider.getLocalizedString(context, Locale.US, CheckoutLocalizationKey.ADDRESS_DESCRIPTION))
    }

    companion object {
        private const val TITLE_RES_ID = 1
        private const val DESCRIPTION_RES_ID = 2
    }
}
