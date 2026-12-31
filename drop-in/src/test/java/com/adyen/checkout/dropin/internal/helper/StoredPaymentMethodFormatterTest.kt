/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 10/2/2026.
 */

package com.adyen.checkout.dropin.internal.helper

import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.components.data.model.Amount
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredACHDirectDebitPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredBLIKPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCashAppPayPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPayByBankUSPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPayToPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredUnsupportedPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.dropin.internal.ui.UiText
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.util.Locale

internal class StoredPaymentMethodFormatterTest {

    @Test
    fun `when type is scheme, then icon is brand`() {
        val storedPaymentMethod = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            brand = "brand",
            lastFour = "1234",
            expiryMonth = "01",
            expiryYear = "2030",
            holderName = null,
            fundingSource = null,
        )

        val result = StoredPaymentMethodFormatter.getIcon(storedPaymentMethod)

        assertEquals("brand", result)
    }

    @Test
    fun `when type is not scheme, then icon is type`() {
        val storedPaymentMethod = StoredACHDirectDebitPaymentMethodResponse(
            type = PaymentMethodType.ACH.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            bankAccountNumber = "123456789",
        )

        val result = StoredPaymentMethodFormatter.getIcon(storedPaymentMethod)

        assertEquals(PaymentMethodType.ACH.value, result)
    }

    @Test
    fun `when type is cash app pay, then title is cashtag`() {
        val storedPaymentMethod = StoredCashAppPayPaymentMethodResponse(
            type = PaymentMethodType.CASH_APP_PAY.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            cashtag = "cashtag",
        )

        val result = StoredPaymentMethodFormatter.getTitle(storedPaymentMethod)

        assertEquals("cashtag", result)
    }

    @Test
    fun `when type is pay by bank us, then title is label`() {
        val storedPaymentMethod = StoredPayByBankUSPaymentMethodResponse(
            type = PaymentMethodType.PAY_BY_BANK_US.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            label = "label",
        )

        val result = StoredPaymentMethodFormatter.getTitle(storedPaymentMethod)

        assertEquals("label", result)
    }

    @Test
    fun `when type is pay to, then title is label`() {
        val storedPaymentMethod = StoredPayToPaymentMethodResponse(
            type = PaymentMethodType.PAY_TO.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            label = "label",
        )

        val result = StoredPaymentMethodFormatter.getTitle(storedPaymentMethod)

        assertEquals("label", result)
    }

    @Test
    fun `when type is unsupported, then title is name`() {
        val storedPaymentMethod = StoredUnsupportedPaymentMethodResponse(
            type = PaymentMethodType.PAYPAL.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
        )

        val result = StoredPaymentMethodFormatter.getTitle(storedPaymentMethod)

        assertEquals("name", result)
    }

    @Test
    fun `when type is ach, then title shows last four digits of account number`() {
        val storedPaymentMethod = StoredACHDirectDebitPaymentMethodResponse(
            type = PaymentMethodType.ACH.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            bankAccountNumber = "123456789",
        )

        val result = StoredPaymentMethodFormatter.getTitle(storedPaymentMethod)

        assertEquals("•••• 6789", result)
    }

    @Test
    fun `when type is scheme, then title is lastFour`() {
        val storedPaymentMethod = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            brand = "mc",
            lastFour = "1234",
            expiryMonth = "01",
            expiryYear = "2030",
            holderName = null,
            fundingSource = null,
        )

        val result = StoredPaymentMethodFormatter.getTitle(storedPaymentMethod)

        assertEquals("•••• 1234", result)
    }

    @Test
    fun `when type is other, then title is name`() {
        val storedPaymentMethod = StoredBLIKPaymentMethodResponse(
            type = "other",
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
        )

        val result = StoredPaymentMethodFormatter.getTitle(storedPaymentMethod)

        assertEquals("name", result)
    }

    @Test
    fun `when type is ach, then subtitle is name`() {
        val storedPaymentMethod = StoredACHDirectDebitPaymentMethodResponse(
            type = PaymentMethodType.ACH.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            bankAccountNumber = "123456789",
        )

        val result = StoredPaymentMethodFormatter.getSubtitle(storedPaymentMethod)

        assertEquals("name", result)
    }

    @Test
    fun `when type is cash app pay, then subtitle is name`() {
        val storedPaymentMethod = StoredCashAppPayPaymentMethodResponse(
            type = PaymentMethodType.CASH_APP_PAY.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            cashtag = "cashtag",
        )

        val result = StoredPaymentMethodFormatter.getSubtitle(storedPaymentMethod)

        assertEquals("name", result)
    }

    @Test
    fun `when type is unsupported, then subtitle is null`() {
        val storedPaymentMethod = StoredUnsupportedPaymentMethodResponse(
            type = PaymentMethodType.PAYPAL.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
        )

        val result = StoredPaymentMethodFormatter.getSubtitle(storedPaymentMethod)

        assertNull(result)
    }

    @Test
    fun `when type is pay by bank us, then subtitle is name`() {
        val storedPaymentMethod = StoredPayByBankUSPaymentMethodResponse(
            type = PaymentMethodType.PAY_BY_BANK_US.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            label = "label",
        )

        val result = StoredPaymentMethodFormatter.getSubtitle(storedPaymentMethod)

        assertEquals("name", result)
    }

    @Test
    fun `when type is pay to, then subtitle is name`() {
        val storedPaymentMethod = StoredPayToPaymentMethodResponse(
            type = PaymentMethodType.PAY_TO.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            label = "label",
        )

        val result = StoredPaymentMethodFormatter.getSubtitle(storedPaymentMethod)

        assertEquals("name", result)
    }

    @Test
    fun `when type is scheme, then subtitle is name`() {
        val storedPaymentMethod = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
            brand = "mc",
            lastFour = "1234",
            expiryMonth = "01",
            expiryYear = "2030",
            holderName = null,
            fundingSource = null,
        )

        val result = StoredPaymentMethodFormatter.getSubtitle(storedPaymentMethod)

        assertEquals("name", result)
    }

    @Test
    fun `when type is other, then subtitle is null`() {
        val storedPaymentMethod = StoredBLIKPaymentMethodResponse(
            type = "other",
            name = "name",
            id = "id",
            supportedShopperInteractions = emptyList(),
        )

        val result = StoredPaymentMethodFormatter.getSubtitle(storedPaymentMethod)

        assertNull(result)
    }

    @Test
    fun `when type is scheme, then removal title is name and last four`() {
        val storedPaymentMethod = StoredCardPaymentMethodResponse(
            type = PaymentMethodType.SCHEME.value,
            name = "Visa",
            id = "id",
            supportedShopperInteractions = emptyList(),
            brand = "visa",
            lastFour = "1234",
            expiryMonth = "01",
            expiryYear = "2030",
            holderName = null,
            fundingSource = null,
        )

        val result = StoredPaymentMethodFormatter.getRemovalTitle(storedPaymentMethod)

        assertEquals("Visa •••• 1234", result)
    }

    @Test
    fun `when type is ach, then removal title is name and last four digits of account number`() {
        val storedPaymentMethod = StoredACHDirectDebitPaymentMethodResponse(
            type = PaymentMethodType.ACH.value,
            name = "ACH",
            id = "id",
            supportedShopperInteractions = emptyList(),
            bankAccountNumber = "123456789",
        )

        val result = StoredPaymentMethodFormatter.getRemovalTitle(storedPaymentMethod)

        assertEquals("ACH •••• 6789", result)
    }

    @Test
    fun `when type is cash app pay, then removal title is name`() {
        val storedPaymentMethod = StoredCashAppPayPaymentMethodResponse(
            type = PaymentMethodType.CASH_APP_PAY.value,
            name = "Cash App Pay",
            id = "id",
            supportedShopperInteractions = emptyList(),
            cashtag = "cashtag",
        )

        val result = StoredPaymentMethodFormatter.getRemovalTitle(storedPaymentMethod)

        assertEquals("Cash App Pay", result)
    }

    @Test
    fun `when amount is null, then description asks to pay without an amount`() {
        val result = StoredPaymentMethodFormatter.getDescription(createStoredCard(), null, Locale.US)

        assertEquals(
            UiText.Localized(CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION, listOf("Visa")),
            result,
        )
    }

    @Test
    fun `when amount is zero, then description asks to save details`() {
        val result = StoredPaymentMethodFormatter.getDescription(createStoredCard(), Amount("USD", 0L), Locale.US)

        assertEquals(
            UiText.Localized(
                CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_SAVE_DETAILS,
                listOf("Visa"),
            ),
            result,
        )
    }

    @Test
    fun `when amount is positive, then description asks to pay the formatted amount`() {
        val result = StoredPaymentMethodFormatter.getDescription(createStoredCard(), Amount("USD", 999L), Locale.US)

        assertEquals(
            UiText.Localized(
                CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT,
                listOf("Visa", "$9.99"),
            ),
            result,
        )
    }

    @Test
    fun `when amount is negative, then description asks to pay the formatted amount`() {
        val result = StoredPaymentMethodFormatter.getDescription(createStoredCard(), Amount("USD", -999L), Locale.US)

        assertEquals(
            UiText.Localized(
                CheckoutLocalizationKey.DROPIN_STORED_PAYMENT_METHOD_DESCRIPTION_WITH_AMOUNT,
                listOf("Visa", "-$9.99"),
            ),
            result,
        )
    }

    private fun createStoredCard() = StoredCardPaymentMethodResponse(
        type = PaymentMethodType.SCHEME.value,
        name = "Visa",
        id = "id",
        supportedShopperInteractions = emptyList(),
        brand = "visa",
        lastFour = "1234",
        expiryMonth = "01",
        expiryYear = "2030",
        holderName = null,
        fundingSource = null,
    )
}
