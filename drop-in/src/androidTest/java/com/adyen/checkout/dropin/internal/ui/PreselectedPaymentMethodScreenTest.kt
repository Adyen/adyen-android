/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 30/12/2026.
 */

package com.adyen.checkout.dropin.internal.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.adyen.checkout.core.common.internal.ui.NavigationCloseButton
import com.adyen.checkout.ui.internal.helper.CheckoutThemePreviewWrapper
import com.adyen.checkout.ui.theme.CheckoutTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PreselectedPaymentMethodScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun whenCloseButtonIsClicked_thenSheetIsDismissed() {
        assertSheetIsDismissedWhen {
            composeTestRule.onNodeWithTag(CLOSE_BUTTON_TAG).performClick()
        }
    }

    @Test
    fun whenBackIsPressed_thenSheetIsDismissed() {
        assertSheetIsDismissedWhen {
            Espresso.pressBack()
        }
    }

    private fun assertSheetIsDismissedWhen(action: () -> Unit) {
        var isDismissed = false
        setSheetContent(onDismissed = { isDismissed = true })

        action()
        composeTestRule.waitForIdle()

        assertTrue(isDismissed)
    }

    private fun setSheetContent(onDismissed: () -> Unit) {
        composeTestRule.setContent {
            CheckoutThemePreviewWrapper(CheckoutTheme()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(CONTAINER_HEIGHT)
                        .testTag(CONTAINER_TAG),
                ) {
                    PreselectedPaymentMethodBottomSheet(onDismissed = onDismissed) { dismiss ->
                        NavigationCloseButton(
                            onClick = dismiss,
                            modifier = Modifier.testTag(CLOSE_BUTTON_TAG),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(SHEET_CONTENT_HEIGHT)
                                .testTag(SHEET_CONTENT_TAG),
                        )
                    }
                }
            }
        }
    }

    private companion object {
        const val CONTAINER_TAG = "container"
        const val SHEET_CONTENT_TAG = "sheet_content"
        const val CLOSE_BUTTON_TAG = "close_button"
        val CONTAINER_HEIGHT = 600.dp
        val SHEET_CONTENT_HEIGHT = 100.dp
    }
}
