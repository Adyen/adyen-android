/*
 * Copyright (c) 2024 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ozgur on 1/10/2024.
 */

package com.adyen.checkout.core.common.helper

/**
 * Possible validation results for card number validation. (@see [CardNumberValidator.validateCardNumber]
 */
public abstract class CardNumberValidationResult internal constructor() {
    public class Valid : CardNumberValidationResult()
    public abstract class Invalid internal constructor() : CardNumberValidationResult() {
        public class IllegalCharacters : Invalid()
        public class TooLong : Invalid()
        public class TooShort : Invalid()
        public class LuhnCheck : Invalid()
    }
}
