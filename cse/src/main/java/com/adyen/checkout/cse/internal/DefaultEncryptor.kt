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

internal class DefaultEncryptor(
    private val genericEncryptor: BaseGenericEncryptor,
) : Encryptor {

    @Suppress("ComplexCondition")
    override fun encrypt(card: CheckoutCard, publicKey: String): Result<CheckoutEncryptedCard> = runEncryptionCatching {
        if (card.number == null && card.expiryMonth == null && card.expiryYear == null && card.securityCode == null) {
            throw CheckoutEncryptor.Error(
                CheckoutEncryptor.Error.Code.INVALID_CARD,
                "Cannot encrypt a card without any fields set.",
            )
        }
        ensurePublicKeyValid(publicKey)

        CheckoutEncryptedCard(
            encryptedCardNumber = card.number?.let { encryptValue(CheckoutEncryptor.Field.CardNumber, it, publicKey) },
            encryptedExpiryMonth = card.expiryMonth?.let {
                encryptValue(CheckoutEncryptor.Field.ExpiryMonth, it, publicKey)
            },
            encryptedExpiryYear = card.expiryYear?.let {
                encryptValue(CheckoutEncryptor.Field.ExpiryYear, it, publicKey)
            },
            encryptedSecurityCode = card.securityCode?.let {
                encryptValue(CheckoutEncryptor.Field.SecurityCode, it, publicKey)
            },
        )
    }

    override fun encrypt(
        field: CheckoutEncryptor.Field,
        value: String,
        publicKey: String
    ): Result<String> = runEncryptionCatching {
        ensurePublicKeyValid(publicKey)
        encryptValue(field, value, publicKey)
    }

    private fun ensurePublicKeyValid(publicKey: String) {
        if (!ValidationUtils.isPublicKeyValid(publicKey)) {
            throw CheckoutEncryptor.Error(
                CheckoutEncryptor.Error.Code.INVALID_PUBLIC_KEY,
                "Encryption failed because the public key is invalid.",
            )
        }
    }

    private fun encryptValue(field: CheckoutEncryptor.Field, value: String, publicKey: String): String {
        return genericEncryptor.encryptField(field.key, value, publicKey)
    }

    @Suppress("TooGenericExceptionCaught")
    private inline fun <T> runEncryptionCatching(block: () -> T): Result<T> {
        return try {
            Result.success(block())
        } catch (e: CheckoutEncryptor.Error) {
            Result.failure(e)
        } catch (e: Throwable) {
            Result.failure(
                CheckoutEncryptor.Error(CheckoutEncryptor.Error.Code.ENCRYPTION_FAILED, "Encryption failed.", e),
            )
        }
    }
}
