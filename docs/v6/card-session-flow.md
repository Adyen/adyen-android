# Card component: session flow

Use this guide when your backend starts checkout with `/sessions`.

For shared card configuration, see [card.md](card.md). For shared v6 concepts, see [README.md](README.md).

## When to use session flow

Use session flow when you want the SDK to manage the checkout flow from a `SessionResponse`.

## Example

Create the controller in a `ViewModel`, and pass its `viewModelScope`:

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
    shopperLocale = Locale.forLanguageTag("en-US"),
) {
    card(
        showCardholderName = true,
        showSecurityCode = true,
    )
    authentication(threeDSRequestorAppURL = "https://your-app.example/adyen")
}

viewModelScope.launch {
    when (val result = Checkout.setup(sessionResponse = sessionResponse, configuration = configuration)) {
        is Checkout.Result.Error -> {
            showError(result.error.message.orEmpty())
        }
        is Checkout.Result.Success -> {
            val checkoutContext = result.checkoutContext
            val card = checkoutContext.paymentMethods.regular.firstOrNull { it.type == PaymentMethodTypes.SCHEME }
            if (card == null) {
                showError("Card payments are not available.")
                return@launch
            }

            val controller = CheckoutController(
                paymentMethod = card,
                context = checkoutContext,
                callbacks = SessionCheckoutCallbacks(
                    onAction = {
                        showActionScreen()
                    },
                    onComplete = { checkoutResult ->
                        showSuccess(checkoutResult.resultCode.value)
                    },
                    onFailure = { error ->
                        showError(error.message.orEmpty())
                    },
                ) {
                    card(
                        onBinChange = OnBinChangeCallback { bin ->
                            println("BIN: $bin")
                        },
                        onBinLookup = OnBinLookupCallback { data ->
                            println("BIN lookup: $data")
                        },
                    )
                },
                coroutineScope = viewModelScope,
            )
        }
    }
}
```

## Session-controlled card settings

When you use `/sessions`, some card settings are determined by the session instead of component-level `card(...)` parameters:

- `showStorePaymentMethod` cannot be overridden from `CardConfiguration`. Set the server-side `/sessions` request parameter `storePaymentMethodMode` when creating the session. `askForConsent` shows the toggle, while `enabled` and `disabled` hide it.
- `installmentConfiguration` and `showInstallmentAmount` are also determined by the session and cannot be overridden from component-level configuration.

Configure these values in your `/sessions` request and do not rely on component-level values to override them.

Once you have the controller, render it from your `@Composable` UI. Start with `CheckoutPaymentMethod(...)` so the shopper can enter their card details. When the SDK calls `onAction`, the payment needs an additional step, such as 3D Secure authentication, and you must switch to `CheckoutAction(...)`.

How you track this switch is up to you. In the example above, `showActionScreen()` stands for your own code. For example, it can set a `showAction` flag in your UI state that your composable reads:

```kotlin
if (showAction) {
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

Pass the same `CheckoutTheme` and optional `CheckoutLocalizationProvider` to both composables. See [theme.md](theme.md) and [README.md](README.md#localization). For the full rendering contract, see [README.md](README.md#rendering-the-compose-flow).

## Complete working example

- [ViewModel setup and callbacks](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6SessionsViewModel.kt)
- [Activity host](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6SessionsActivity.kt)
- [Compose rendering](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6Screen.kt)

## Related docs

- [Card component overview](card.md)
- [Card component: advanced flow](card-advanced-flow.md)
- [Checkout theme](theme.md)
- [Migration notes](../../MIGRATION.md)
