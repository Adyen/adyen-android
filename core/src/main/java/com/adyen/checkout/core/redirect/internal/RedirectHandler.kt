/*
 * Copyright (c) 2022 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by josephj on 18/8/2022.
 */
package com.adyen.checkout.core.redirect.internal

import android.content.Context
import android.net.Uri
import androidx.annotation.RestrictTo
import com.adyen.checkout.core.error.internal.InternalCheckoutError
import org.json.JSONObject

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public interface RedirectHandler {
    /**
     * A redirect may return to the application using the ReturnUrl when properly setup in an Intent Filter. Is usually
     * contains result information as parameters on that returnUrl. This method parses those results and returns a
     * [JSONObject] to be used in the details call.
     *
     * @param data The returned Uri
     * @return The parsed value to be passed on the payments/details call, on the details parameter.
     */
    @Throws(InternalCheckoutError::class)
    public fun parseRedirectResult(data: Uri?): JSONObject

    @Throws(InternalCheckoutError::class)
    public fun launchUriRedirect(context: Context, url: String)

    public fun setOnRedirectListener(listener: () -> Unit)

    public fun removeOnRedirectListener()
}
