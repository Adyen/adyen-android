/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 16/9/2026.
 */

package com.adyen.checkout.core.components.internal.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds

@Composable
internal fun <T> SecondaryScreenHost(
    component: T,
    modifier: Modifier,
) where T : PaymentComponent, T : SecondaryScreenComponent {
    var backStack by rememberSaveable(component) { mutableStateOf(emptyList<String>()) }

    component.Content(modifier)

    if (backStack.isNotEmpty()) {
        CheckoutFullScreenDialog(
            onDismissRequest = { backStack = backStack.dropLast(1) },
        ) {
            SecondaryScreenStack(
                backStack = backStack,
                onNavigationClick = { backStack = backStack.dropLast(1) },
            ) { identifier ->
                component.SecondaryContent(identifier, Modifier)
            }
        }
    }

    LaunchedEffect(component) {
        component.navigation.collect { event ->
            backStack = event.applyTo(backStack)
        }
    }
}

/** Shows the screen on top of [backStack], sliding between screens when it changes. */
@Composable
internal fun SecondaryScreenStack(
    backStack: List<String>,
    onNavigationClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (identifier: String) -> Unit,
) {
    // No size animation: every screen fills the dialog, and animating the size lags behind the keyboard opening during
    // the slide, which makes the screen jump. Clipping, which came with the size animation, is kept on AnimatedContent.
    AnimatedContent(
        targetState = backStack,
        modifier = modifier.clipToBounds(),
        contentKey = { it.last() },
        transitionSpec = { slideHorizontally() },
    ) { stack ->
        SecondaryScreen(
            isNested = stack.size > 1,
            onNavigationClick = onNavigationClick,
        ) {
            content(stack.last())
        }
    }
}

/**
 * Applies this event to [backStack]. Opening the screen on top, or closing one that is not on top, changes nothing: a
 * double tap sends the same event twice before the screen changes, which would otherwise open or close two screens.
 */
internal fun SecondaryNavigationEvent.applyTo(backStack: List<String>): List<String> = when (this) {
    is SecondaryNavigationEvent.Open -> if (backStack.lastOrNull() == key) backStack else backStack + key
    is SecondaryNavigationEvent.Close -> if (backStack.lastOrNull() == key) backStack.dropLast(1) else backStack
}

private fun AnimatedContentTransitionScope<List<String>>.slideHorizontally(): ContentTransform {
    return if (targetState.size >= initialState.size) {
        slideInHorizontally { it } togetherWith slideOutHorizontally { -it } using null
    } else {
        slideInHorizontally { -it } togetherWith slideOutHorizontally { it } using null
    }
}
