/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 28/12/2026.
 */

package com.adyen.checkout.core.components.internal.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adyen.checkout.ui.internal.helper.CheckoutThemePreviewWrapper
import com.adyen.checkout.ui.theme.CheckoutTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SecondaryScreenStackTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    // The keyboard opening is simulated by shrinking the available height, as the dialog's safe drawing padding does.
    @Test
    fun whenTheHeightShrinksDuringTheTransition_thenTheScreenDoesNotMove() {
        var backStack by mutableStateOf(listOf(FIRST_SCREEN))
        var height by mutableStateOf(FULL_HEIGHT)
        composeTestRule.setContent {
            CheckoutThemePreviewWrapper(CheckoutTheme()) {
                Box(Modifier.fillMaxWidth().height(height)) {
                    SecondaryScreenStack(backStack = backStack, onNavigationClick = {}) { identifier ->
                        Box(Modifier.fillMaxWidth().height(SCREEN_CONTENT_HEIGHT).testTag(identifier))
                    }
                }
            }
        }
        val expectedTop = composeTestRule.onNodeWithTag(FIRST_SCREEN).getUnclippedBoundsInRoot().top
        composeTestRule.mainClock.autoAdvance = false

        backStack = listOf(FIRST_SCREEN, SECOND_SCREEN)
        composeTestRule.mainClock.advanceTimeBy(PART_OF_TRANSITION_MS)
        height = SHRUNK_HEIGHT
        composeTestRule.mainClock.advanceTimeByFrame()

        assertEquals(expectedTop, composeTestRule.onNodeWithTag(SECOND_SCREEN).getUnclippedBoundsInRoot().top)
    }

    private companion object {
        const val FIRST_SCREEN = "first"
        const val SECOND_SCREEN = "second"
        const val PART_OF_TRANSITION_MS = 150L
        val FULL_HEIGHT = 600.dp
        val SHRUNK_HEIGHT = 300.dp
        val SCREEN_CONTENT_HEIGHT = 100.dp
    }
}
