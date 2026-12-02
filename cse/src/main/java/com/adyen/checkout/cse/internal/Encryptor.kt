/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 4/11/2026.
 */

package com.adyen.checkout.cse.internal

import androidx.annotation.RestrictTo
import com.adyen.checkout.cse.CheckoutCard
import com.adyen.checkout.cse.CheckoutEncryptedCard
import com.adyen.checkout.cse.CheckoutEncryptor

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
interface Encryptor {

    fun encrypt(card: CheckoutCard, publicKey: String): Result<CheckoutEncryptedCard>

    fun encrypt(field: CheckoutEncryptor.Field, value: String, publicKey: String): Result<String>
}
