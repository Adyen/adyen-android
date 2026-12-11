/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 11/12/2026.
 */

package com.adyen.checkout.ui.internal.element.input

import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.maxLength
import androidx.compose.foundation.text.input.then
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

internal class PrefillTextTransformationTest {

    @Test
    fun `when text is empty, then it stays empty`() {
        val actual = DigitOnlyInputTransformation().transformPrefillText("")

        assertEquals("", actual)
    }

    @Test
    fun `when text only has digits, then a digit only transformation keeps it`() {
        val actual = DigitOnlyInputTransformation().transformPrefillText("912345678")

        assertEquals("912345678", actual)
    }

    @Test
    fun `when text has other characters, then a digit only transformation clears it`() {
        val actual = DigitOnlyInputTransformation().transformPrefillText("912 345 678")

        assertEquals("", actual)
    }

    @Test
    fun `when text has allowed separators, then they are removed`() {
        val transformation = DigitOnlyInputTransformation(allowedSeparators = listOf('.', '-'))

        val actual = transformation.transformPrefillText("123.456.789-09")

        assertEquals("12345678909", actual)
    }

    @Test
    fun `when text has more digits than the maximum, then it is cleared`() {
        val transformation = DigitOnlyInputTransformation(maxLengthWithoutSeparators = 4)

        val actual = transformation.transformPrefillText("12345")

        assertEquals("", actual)
    }

    @Test
    fun `when text is as long as the maximum length, then it is kept`() {
        val actual = InputTransformation.maxLength(MAX_LENGTH).transformPrefillText("1011 DJ")

        assertEquals("1011 DJ", actual)
    }

    @Test
    fun `when text is longer than the maximum length, then it is cleared`() {
        val actual = InputTransformation.maxLength(MAX_LENGTH).transformPrefillText("1011 DJ Amsterdam")

        assertEquals("", actual)
    }

    @Test
    fun `when transformations are chained, then all of them are applied`() {
        val transformation = DigitOnlyInputTransformation(allowedSeparators = listOf(' '))
            .then(InputTransformation.maxLength(MAX_LENGTH))

        assertEquals("1234567", transformation.transformPrefillText("123 4567"))
        assertEquals("", transformation.transformPrefillText("123 45678"))
    }

    companion object {
        private const val MAX_LENGTH = 7
    }
}
