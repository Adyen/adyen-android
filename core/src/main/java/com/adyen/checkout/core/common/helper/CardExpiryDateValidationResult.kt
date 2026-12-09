/*
 * Copyright (c) 2024 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 24/7/2024.
 */

package com.adyen.checkout.core.common.helper

/**
 * Possible validation results for expiry date validation. (@see [CardExpiryDateValidator.validateExpiryDate]
 */
public sealed interface CardExpiryDateValidationResult {
    public class Valid : CardExpiryDateValidationResult
    public interface Invalid : CardExpiryDateValidationResult {
        public class TooFarInTheFuture : Invalid
        public class TooOld : Invalid
        public class NonParseableDate : Invalid
    }
}
