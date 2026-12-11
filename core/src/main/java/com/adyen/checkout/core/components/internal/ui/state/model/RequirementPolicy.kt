/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 11/12/2025.
 */

package com.adyen.checkout.core.components.internal.ui.state.model

import androidx.annotation.RestrictTo

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public sealed class RequirementPolicy {
    public data object Required : RequirementPolicy()
    public data object Optional : RequirementPolicy()
    public data object Hidden : RequirementPolicy()
}
