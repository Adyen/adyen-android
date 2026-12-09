/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 30/4/2025.
 */

package com.adyen.checkout.core.common.internal.api

import androidx.annotation.RestrictTo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.MainCoroutineDispatcher

@Suppress("NotDispatcherProvider")
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object DispatcherProvider {

    private var mainFactory = { Dispatchers.Main }
    public val Main: MainCoroutineDispatcher get() = mainFactory()

    private var defaultFactory = { Dispatchers.Default }
    public val Default: CoroutineDispatcher get() = defaultFactory()

    private var ioFactory = { Dispatchers.IO }
    public val IO: CoroutineDispatcher get() = ioFactory()

    internal fun overrideMain(dispatcher: MainCoroutineDispatcher) {
        mainFactory = { dispatcher }
    }

    internal fun overrideIO(dispatcher: CoroutineDispatcher) {
        ioFactory = { dispatcher }
    }

    internal fun overrideDefault(dispatcher: CoroutineDispatcher) {
        defaultFactory = { dispatcher }
    }

    internal fun resetMain() {
        mainFactory = { Dispatchers.Main }
    }

    internal fun resetIO() {
        ioFactory = { Dispatchers.IO }
    }

    internal fun resetDefault() {
        defaultFactory = { Dispatchers.Default }
    }

    internal fun resetAll() {
        resetMain()
        resetIO()
        resetDefault()
    }
}
