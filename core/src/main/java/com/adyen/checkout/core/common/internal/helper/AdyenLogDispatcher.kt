/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 11/11/2026.
 */

package com.adyen.checkout.core.common.internal.helper

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.components.CheckoutLogLevel

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object AdyenLogDispatcher {

    @Volatile
    internal var logLevel: CheckoutLogLevel = CheckoutLogLevel.OFF

    @Volatile
    internal var writer: LogWriter = LogcatLogger()

    public fun isLoggable(level: CheckoutLogLevel): Boolean = level != CheckoutLogLevel.OFF && level >= logLevel

    public fun write(level: CheckoutLogLevel, tag: String, message: String, throwable: Throwable?): Unit =
        writer.write(level, tag, message, throwable)
}
