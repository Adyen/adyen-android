/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 18/12/2026.
 */

package com.adyen.checkout.core.common.internal

import androidx.annotation.RestrictTo

/**
 * The kinds of Library API Watchdog exemptions used in the SDK. Use one of these as the `description` of an
 * `@Intentionally*` annotation, so every exemption of a kind can be found later. Add a new kind only when none of
 * these apply.
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public object ApiExemption {

    public const val INPUT_ONLY: String =
        "Input only: merchants create these values for the SDK and do not match on them."

    public const val CLOSED_SET: String = "The set of subtypes is complete and is not expected to grow."

    public const val HOLDS_CALLBACKS: String = "Holds callbacks, which only compare by identity."

    public const val IDENTITY_EQUALITY: String =
        "Instances represent a unique object or a running process, so they compare by identity."

    public const val RESTRICTED_SUBCLASSING: String = "Subclassing is limited to the SDK by a @RestrictTo constructor."

    public const val MERCHANT_IMPLEMENTED: String = "Merchants are meant to implement this."

    public const val NULL_MEANS_NOT_SET: String = "null means the value is not set, so the default behavior applies."

    public const val TEST_FIXTURE: String = "Test fixture, not shipped to merchants."
}
