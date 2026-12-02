/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 4/11/2026.
 */

package com.adyen.checkout.cse.internal

import com.adyen.checkout.cse.CheckoutCard
import com.adyen.checkout.cse.CheckoutEncryptedCard
import com.adyen.checkout.cse.CheckoutEncryptor

/**
 * Echoes the values it encrypts.
 */
class TestEncryptor : Encryptor {

    var shouldFailCardEncryption = false
    var shouldFailFieldEncryption = false

    override fun encrypt(
        card: CheckoutCard,
        publicKey: String
    ): Result<CheckoutEncryptedCard> = result(shouldFailCardEncryption) {
        CheckoutEncryptedCard(
            encryptedCardNumber = card.number,
            encryptedExpiryMonth = card.expiryMonth,
            encryptedExpiryYear = card.expiryYear,
            encryptedSecurityCode = card.securityCode,
        )
    }

    override fun encrypt(
        field: CheckoutEncryptor.Field,
        value: String,
        publicKey: String
    ): Result<String> = result(shouldFailFieldEncryption) { value }

    private fun <T> result(shouldFail: Boolean, value: () -> T): Result<T> {
        return if (shouldFail) {
            Result.failure(
                CheckoutEncryptor.Error(CheckoutEncryptor.Error.Code.ENCRYPTION_FAILED, "Failed for testing purposes"),
            )
        } else {
            Result.success(value())
        }
    }
}
