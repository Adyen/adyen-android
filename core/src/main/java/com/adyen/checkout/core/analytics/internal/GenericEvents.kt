/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 27/6/2025.
 */

package com.adyen.checkout.core.analytics.internal

import androidx.annotation.RestrictTo

@Suppress("TooManyFunctions")
@OptIn(DirectAnalyticsEventCreation::class)
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object GenericEvents {

    // Info events
    public fun rendered(
        component: String,
        isStoredPaymentMethod: Boolean? = null,
        brand: String? = null,
        configData: Map<String, String>? = null,
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.RENDERED,
        isStoredPaymentMethod = isStoredPaymentMethod,
        brand = brand,
        configData = configData,
    )

    public fun displayed(
        component: String,
        target: String,
        brand: String? = null,
        configData: Map<String, String>? = null
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.DISPLAYED,
        target = target,
        configData = configData,
        brand = brand,
    )

    public fun clicked(
        component: String,
        target: String,
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.CLICKED,
        target = target,
    )

    public fun selected(
        component: String,
        target: String,
        issuer: String? = null,
        brand: String? = null
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.SELECTED,
        target = target,
        issuer = issuer,
        brand = brand,
    )

    public fun input(
        component: String,
        target: String,
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.INPUT,
        target = target,
    )

    // This might move to the Input fields itself and not be bound to any component. But we should find a way to
    // define targets. We could create an enum for target per module
    @Suppress("Unused")
    public fun focus(
        component: String,
        target: String,
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.FOCUS,
        target = target,
    )

    // This might move to the Input fields itself and not be bound to any component. But we should find a way to
    // define targets. We could create an enum for target per module
    @Suppress("Unused")
    internal fun unfocus(
        component: String,
        target: String,
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.UNFOCUS,
        target = target,
    )

    public fun download(
        component: String,
        target: String,
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.DOWNLOAD,
        target = target,
    )

    @Suppress("Unused")
    public fun invalidField(
        component: String,
        target: String,
        validationErrorCode: String?,
        validationErrorMessage: String?,
    ): AnalyticsEvent.Info = AnalyticsEvent.Info(
        component = component,
        type = AnalyticsEvent.Info.Type.VALIDATION_ERROR,
        target = target,
        validationErrorCode = validationErrorCode,
        validationErrorMessage = validationErrorMessage,
    )

    // Log events
    public fun submit(
        component: String,
    ): AnalyticsEvent.Log = AnalyticsEvent.Log(
        component = component,
        type = AnalyticsEvent.Log.Type.SUBMIT,
    )

    public fun action(
        component: String,
        subType: String,
        message: String? = null
    ): AnalyticsEvent.Log = AnalyticsEvent.Log(
        component = component,
        type = AnalyticsEvent.Log.Type.ACTION,
        subType = subType,
        message = message,
    )

    // Error events
    public fun error(
        component: String,
        event: ErrorEvent,
        target: String? = null,
        message: String? = null,
    ): AnalyticsEvent.Error = AnalyticsEvent.Error(
        component = component,
        errorType = event.errorType,
        code = event.errorCode,
        target = target,
        message = message,
    )
}
