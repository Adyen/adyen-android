/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 18/12/2025.
 */

package com.adyen.checkout.core.components.internal.data.provider

import androidx.annotation.RestrictTo
import com.adyen.checkout.core.components.internal.data.model.sdkData.PaymentMethodBehavior
import kotlinx.library.watchdog.IntentionallyWithoutEqualsHashCodeOrToString
import org.junit.jupiter.api.Assertions

/**
 * Test implementation of [SdkDataProvider] that allows controlling the returned SDK data
 * and verifying the parameters passed to [createEncodedSdkData].
 */
@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
@IntentionallyWithoutEqualsHashCodeOrToString(description = "Not necessary for testing purposes")
public class TestSdkDataProvider : SdkDataProvider {

    private var sdkData: String? = TEST_SDK_DATA
    private var lastThreeDS2SdkVersion: String? = null
    private var lastPaymentMethodBehavior: PaymentMethodBehavior? = null

    override fun createEncodedSdkData(
        threeDS2SdkVersion: String?,
        paymentMethodBehavior: PaymentMethodBehavior,
    ): String? {
        lastThreeDS2SdkVersion = threeDS2SdkVersion
        lastPaymentMethodBehavior = paymentMethodBehavior
        return sdkData
    }

    /**
     * Asserts that the last call to [createEncodedSdkData] was made with the expected threeDS2SdkVersion.
     */
    public fun assertThreeDS2SdkVersionEquals(expected: String?) {
        Assertions.assertEquals(expected, lastThreeDS2SdkVersion)
    }

    /**
     * Asserts that the last call to [createEncodedSdkData] was made with the expected paymentMethodBehavior.
     */
    public fun assertPaymentMethodBehaviorEquals(expected: PaymentMethodBehavior?) {
        Assertions.assertEquals(expected, lastPaymentMethodBehavior)
    }

    public companion object {
        public const val TEST_SDK_DATA: String = "test_sdk_data"
    }
}
