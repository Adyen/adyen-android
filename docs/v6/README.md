# Adyen Android v6 alpha

This guide covers the v6 checkout entry points and the shared concepts used by the Android v6 alpha documentation set.

For card-specific configuration and flow guides, see [card.md](card.md), [card-session-flow.md](card-session-flow.md), and [card-advanced-flow.md](card-advanced-flow.md). For Google Pay, see [google-pay.md](google-pay.md). For Compose theme customization, see [theme.md](theme.md). For returning to your app after a redirect, see [redirects.md](redirects.md). For migration notes, including Google Pay migration notes, see [../../MIGRATION.md](../../MIGRATION.md).

## Alpha status

This documentation set describes the current public Android v6 alpha API.

- The documented flow is Compose-first.
- The documented scope is limited to the currently public API surface.
- Drop-in is out of scope for this alpha guide set.
- Card billing address coverage is limited to the public modes that exist today.

## Overview

The public integration surface is centered around four concepts:

- `Checkout.setup(...)` initializes the checkout flow.
- `CheckoutConfiguration` is the shared configuration container.
- `CheckoutController(...)` binds a payment method from `CheckoutContext.paymentMethods` to callbacks for either sessions or advanced flow.
- `CheckoutPaymentMethod(...)` and `CheckoutAction(...)` render the Compose UI for the active checkout controller.

Depending on the flow, `Checkout.setup(...)` returns either `CheckoutContext.Sessions` or `CheckoutContext.Advanced`.

## Imports

Import the APIs used by these examples:

```kotlin
import androidx.compose.runtime.Composable
import androidx.lifecycle.lifecycleScope
import com.adyen.checkout.card.BillingAddressMode
import com.adyen.checkout.card.card
import com.adyen.checkout.authentication.authentication
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.common.localization.CheckoutLocalizationKey
import com.adyen.checkout.core.common.localization.StringResourceLocalizationProvider
import com.adyen.checkout.core.common.localization.CheckoutLocalizationProvider
import com.adyen.checkout.core.components.AnalyticsConfiguration
import com.adyen.checkout.core.components.AnalyticsLevel
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutAction
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.CheckoutLogLevel
import com.adyen.checkout.core.components.CheckoutPaymentMethod
import com.adyen.checkout.ui.theme.CheckoutTheme
import java.util.Locale
import kotlinx.coroutines.launch
```

## CheckoutConfiguration

`CheckoutConfiguration` is the checkout-wide container for:

- environment and client key
- optional shopper locale, analytics, and submit-button behavior
- payment-method configuration registered through the builder block
- action configuration such as authentication

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
    shopperLocale = Locale.forLanguageTag("en-US"),
    analyticsConfiguration = AnalyticsConfiguration(AnalyticsLevel.ALL),
    showSubmitButton = true,
) {
    card(
        billingAddressMode = BillingAddressMode.PostalCode(),
        showCardholderName = true,
        showSecurityCode = true,
        showSecurityCodeForStoredCard = true,
        showStorePaymentMethod = true,
    )

    authentication(
        threeDSRequestorAppURL = "https://your-app.example/adyen",
    )
}
```

Use the builder block to register payment-method and action configuration that should apply to the flow.

In session flow, the amount comes from the `/sessions` response. For card-specific session-controlled settings such as `showStorePaymentMethod`, `installmentConfiguration`, and `showInstallmentAmount`, see [card-session-flow.md](card-session-flow.md).

## Session flow

Use the session flow when your backend starts checkout with `/sessions`.
The example below reuses the shared `configuration` from [CheckoutConfiguration](#checkoutconfiguration).

```kotlin
lifecycleScope.launch {
    when (val result = Checkout.setup(sessionResponse = sessionResponse, configuration = configuration)) {
        is Checkout.Result.Error -> {
            showError(result.error.message.orEmpty())
        }
        is Checkout.Result.Success -> {
            val sessionsContext = result.checkoutContext
            // Pass sessionsContext to your payment-method-specific integration.
        }
    }
}
```

For a complete card example that creates `CheckoutController(...)` and renders the checkout UI, see [card-session-flow.md](card-session-flow.md).

## Advanced flow

Use the advanced flow when your backend starts checkout with `/paymentMethods` and handles `/payments` and `/payments/details`.

```kotlin
lifecycleScope.launch {
    when (val result = Checkout.setup(paymentMethods = paymentMethods, configuration = configuration)) {
        is Checkout.Result.Error -> {
            showError(result.error.message.orEmpty())
        }
        is Checkout.Result.Success -> {
            val advancedContext = result.checkoutContext
            // Pass advancedContext to your payment-method-specific integration.
        }
    }
}
```

For a complete card example that wires `AdvancedCheckoutCallbacks(...)` and renders the checkout UI, see [card-advanced-flow.md](card-advanced-flow.md).

## Available payment methods

Use `checkoutContext.paymentMethods` to inspect the available regular and stored payment methods in any checkout flow:

```kotlin
val paymentMethods = checkoutContext.paymentMethods.regular // List<RegularPaymentMethod>
val storedPaymentMethods = checkoutContext.paymentMethods.stored // List<StoredPaymentMethod>
```

Both lists preserve the response order. They are empty when no methods are available, including for an action-only checkout context. Each payment method exposes its `id`, `type` and `name`. For a stored payment method, `id` is the stored payment method id. For a regular payment method, `id` is assigned by the SDK, so treat it as an opaque value.

Some payment methods additionally depend on device capabilities, installed apps, or SDK configuration to work. For example, Google Pay requires a passing `isReadyToPay` check. Use `Checkout.isPaymentMethodAvailable(...)` to check whether a payment method can actually be used before offering it in your own UI:

```kotlin
lifecycleScope.launch {
    val availablePaymentMethods = checkoutContext.paymentMethods.regular
        .filter { Checkout.isPaymentMethodAvailable(it, checkoutContext) }
}
```

The method never throws. It returns `false` when the payment method is not part of the checkout context, when its module is not included in the integration, or when its availability check fails. Payment methods without environment requirements are always available. A stored payment method is available when its module is included in the integration.

Pass payment methods from the same `CheckoutContext` you use them with, both here and when you create a `CheckoutController(...)`. Drop-in applies the same checks automatically and removes unavailable methods from the list.

## Rendering the Compose flow

Rendering is split into two composables, and the required `onAction` callback tells you when to switch between them. Render `CheckoutPaymentMethod(...)` while the shopper provides input, and `CheckoutAction(...)` once `onAction` reports that an action is being handled:

```kotlin
var isHandlingAction by remember { mutableStateOf(false) }

if (isHandlingAction) {
    CheckoutAction(
        controller = controller,
        theme = theme,
        localizationProvider = localizationProvider,
    )
} else {
    CheckoutPaymentMethod(
        controller = controller,
        theme = theme,
        localizationProvider = localizationProvider,
    )
}
```

Set the flag from the `onAction` callback you pass to `AdvancedCheckoutCallbacks(...)` or `SessionCheckoutCallbacks(...)`:

```kotlin
onAction = {
    isHandlingAction = true
}
```

The action does not progress until you render `CheckoutAction(...)`, because that composable hosts the launcher an action needs. Secondary screens of a payment method, such as pickers, are drawn on top of `CheckoutPaymentMethod(...)` without any extra handling.

## Theme

Use `CheckoutTheme` to customize the Compose checkout UI. For the full guide, see [theme.md](theme.md).

## Localization

Android v6 uses two separate concepts for localization:

- `shopperLocale` on `CheckoutConfiguration` sets the shopper locale used by the checkout flow.
- `CheckoutLocalizationProvider` lets you override specific checkout strings at render time.

Use `StringResourceLocalizationProvider` when you want targeted string overrides backed by your app resources:

```kotlin
val localizationProvider = StringResourceLocalizationProvider(
    mapOf(
        CheckoutLocalizationKey.CARD_NUMBER_LABEL to R.string.checkout_card_number_custom,
        CheckoutLocalizationKey.CARD_SECURITY_CODE_LABEL to R.string.checkout_card_security_code_custom,
    ),
)

CheckoutPaymentMethod(
    controller = controller,
    theme = theme,
    localizationProvider = localizationProvider,
)
```

Use `shopperLocale` when you want the checkout flow to follow a specific shopper locale. Use a localization provider when you want to override selected strings without replacing the full locale handling.

## Logging

The SDK writes its logs to Logcat, with tags that start with `CO.`. Nothing is logged by default. To enable logging, set a log level, for example, in your `Application` class:

```kotlin
Checkout.setLogLevel(CheckoutLogLevel.VERBOSE)
```

Messages at the given level and above are logged. From most to least verbose, the levels are `VERBOSE`, `DEBUG`, `INFO`, `WARN`, `ERROR` and `ASSERT`. `OFF`, the default, disables logging. The level applies to the whole app and can be set at any time, also before `Checkout.setup(...)`. It does not affect analytics.

`DEBUG` and `VERBOSE` can include sensitive data: `DEBUG` logs redirect URLs and redirect results, and `VERBOSE` also logs request and response bodies and response headers. Only use these levels during development.

## Next steps

- [Card component overview](card.md)
- [Card component: session flow](card-session-flow.md)
- [Card component: advanced flow](card-advanced-flow.md)
- [Google Pay component](google-pay.md)
- [Checkout theme](theme.md)
- [Redirects](redirects.md)
- [Migration notes](../../MIGRATION.md)
