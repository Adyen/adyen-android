/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 18/5/2026.
 */

package com.adyen.checkout.core.common.internal

import androidx.annotation.RestrictTo
import androidx.annotation.VisibleForTesting
import androidx.appcompat.app.AppCompatDelegate
import com.adyen.checkout.core.common.CheckoutContext
import com.adyen.checkout.core.common.internal.helper.LocaleUtil
import com.adyen.checkout.core.common.internal.helper.adyenLog
import com.adyen.checkout.core.components.AnalyticsConfiguration
import com.adyen.checkout.core.components.AnalyticsLevel
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.components.PrefillData
import com.adyen.checkout.core.components.internal.AnalyticsParams
import com.adyen.checkout.core.components.internal.AnalyticsParamsLevel
import com.adyen.checkout.core.components.internal.PrefillParams
import com.adyen.checkout.core.sessions.CheckoutSession
import com.adyen.checkout.core.sessions.internal.model.SessionInstallmentConfiguration
import com.adyen.checkout.core.sessions.internal.model.SessionInstallmentOptionsParams
import java.util.Locale

@RestrictTo(RestrictTo.Scope.LIBRARY_GROUP)
public class CheckoutParamsFactory @VisibleForTesting internal constructor(
    private val deviceLocaleProvider: () -> Locale,
) {

    public constructor() : this(
        deviceLocaleProvider = {
            AppCompatDelegate.getApplicationLocales().takeUnless { it.isEmpty }?.get(0) ?: Locale.getDefault()
        },
    )

    public fun create(context: CheckoutContext): CheckoutParams {
        return create(
            configuration = context.checkoutConfiguration,
            session = (context as? CheckoutContext.Sessions)?.checkoutSession,
            publicKey = context.publicKey,
            checkoutAttemptId = context.checkoutAttemptId,
        )
    }

    public fun create(
        configuration: CheckoutConfiguration,
        session: CheckoutSession?,
        publicKey: String?,
        checkoutAttemptId: String,
    ): CheckoutParams {
        return CheckoutParams(
            shopperLocale = configuration.shopperLocale ?: session?.getShopperLocale() ?: deviceLocaleProvider(),
            environment = session?.environment ?: configuration.environment,
            clientKey = session?.clientKey ?: configuration.clientKey,
            analyticsParams = AnalyticsParams(
                level = getAnalyticsLevel(configuration.analyticsConfiguration),
            ),
            amount = session?.sessionSetupResponse?.amount,
            showSubmitButton = configuration.showSubmitButton ?: true,
            publicKey = publicKey,
            checkoutAttemptId = checkoutAttemptId,
            additionalConfigurations = configuration.getAvailableConfigurations(),
            additionalSessionParams = session?.createAdditionalSessionParams(),
            prefillParams = configuration.prefillData?.toPrefillParams(),
        )
    }

    private fun PrefillData.toPrefillParams() = PrefillParams(
        shopperName = shopperName?.let {
            PrefillParams.ShopperName(firstName = it.firstName, lastName = it.lastName)
        },
        shopperEmail = shopperEmail,
        phoneNumber = phoneNumber?.let {
            PrefillParams.PhoneNumber(callingCode = it.callingCode, number = it.number)
        },
        billingAddress = billingAddress?.let {
            PrefillParams.Address(
                street = it.street,
                houseNumberOrName = it.houseNumberOrName,
                postalCode = it.postalCode,
                city = it.city,
                stateOrProvince = it.stateOrProvince,
                country = it.country,
            )
        },
        socialSecurityNumber = socialSecurityNumber,
    )

    private fun CheckoutSession.getShopperLocale(): Locale? {
        val shopperLocaleString = sessionSetupResponse.shopperLocale ?: return null
        return LocaleUtil.fromLanguageTagOrNull(shopperLocaleString) ?: run {
            // if we cannot parse the locale coming from the API we should not fail the payment
            adyenLog(CheckoutLogLevel.ERROR) { "Failed to parse sessions locale $shopperLocaleString" }
            null
        }
    }

    private fun getAnalyticsLevel(analyticsConfiguration: AnalyticsConfiguration?): AnalyticsParamsLevel {
        return when (analyticsConfiguration?.level) {
            null -> AnalyticsParamsLevel.ALL // default is ALL
            AnalyticsLevel.ALL -> AnalyticsParamsLevel.ALL
            AnalyticsLevel.NONE -> AnalyticsParamsLevel.INITIAL
        }
    }

    private fun CheckoutSession.createAdditionalSessionParams(): AdditionalSessionParams {
        val setupConfig = sessionSetupResponse.configuration
        return AdditionalSessionParams(
            sessionId = sessionSetupResponse.id,
            enableStoreDetails = setupConfig?.enableStoreDetails,
            installmentConfiguration = SessionInstallmentConfiguration(
                installmentOptions = setupConfig?.installmentOptions?.mapValues { entry ->
                    entry.value?.let {
                        SessionInstallmentOptionsParams(
                            plans = it.plans,
                            preselectedValue = it.preselectedValue,
                            values = it.values,
                        )
                    }
                },
                showInstallmentAmount = setupConfig?.showInstallmentAmount,
            ),
            showRemovePaymentMethodButton = setupConfig?.showRemovePaymentMethodButton,
            returnUrl = sessionSetupResponse.returnUrl,
        )
    }
}
