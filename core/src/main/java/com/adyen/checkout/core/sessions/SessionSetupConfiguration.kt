/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 12/5/2025.
 */

package com.adyen.checkout.core.sessions

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.common.internal.model.ModelUtils.deserializeOptMap
import com.adyen.checkout.core.common.internal.model.ModelUtils.serializeOptMap
import com.adyen.checkout.core.common.internal.model.getBooleanOrNull
import kotlinx.parcelize.Parcelize
import org.json.JSONObject

@Parcelize
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public data class SessionSetupConfiguration(
    val enableStoreDetails: Boolean? = null,
    val showInstallmentAmount: Boolean = false,
    val installmentOptions: Map<String, SessionSetupInstallmentOptions?>? = null,
    val showRemovePaymentMethodButton: Boolean? = null,
) : ModelObject() {

    internal companion object {
        private const val ENABLE_STORE_DETAILS = "enableStoreDetails"
        private const val SHOW_INSTALLMENT_AMOUNT = "showInstallmentAmount"
        private const val INSTALLMENT_OPTIONS = "installmentOptions"
        private const val SHOW_REMOVE_PAYMENT_METHOD_BUTTON = "showRemovePaymentMethodButton"

        @JvmField
        internal val SERIALIZER: Serializer<SessionSetupConfiguration> =
            object : Serializer<SessionSetupConfiguration>() {
                override fun serialize(modelObject: SessionSetupConfiguration): JSONObject {
                    return JSONObject().apply {
                        putOpt(ENABLE_STORE_DETAILS, modelObject.enableStoreDetails)
                        putOpt(SHOW_INSTALLMENT_AMOUNT, modelObject.showInstallmentAmount)
                        putOpt(
                            INSTALLMENT_OPTIONS,
                            serializeOptMap(
                                modelObject.installmentOptions,
                                SessionSetupInstallmentOptions.SERIALIZER,
                            ),
                        )
                        putOpt(SHOW_REMOVE_PAYMENT_METHOD_BUTTON, modelObject.showRemovePaymentMethodButton)
                    }
                }

                override fun deserialize(jsonObject: JSONObject): SessionSetupConfiguration {
                    return SessionSetupConfiguration(
                        enableStoreDetails = jsonObject.getBooleanOrNull(ENABLE_STORE_DETAILS),
                        showInstallmentAmount = jsonObject.getBooleanOrNull(SHOW_INSTALLMENT_AMOUNT) ?: false,
                        installmentOptions = deserializeOptMap(
                            jsonObject.optJSONObject(INSTALLMENT_OPTIONS),
                            SessionSetupInstallmentOptions.SERIALIZER,
                        ),
                        showRemovePaymentMethodButton = jsonObject.getBooleanOrNull(
                            SHOW_REMOVE_PAYMENT_METHOD_BUTTON,
                        ),
                    )
                }
            }
    }
}
