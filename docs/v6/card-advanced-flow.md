# Card component: advanced flow

Use this guide when your backend starts checkout with `/paymentMethods` and handles `/payments` and `/payments/details`.

For shared card configuration, see [card.md](card.md). For shared v6 concepts, see [README.md](README.md).

## When to use advanced flow

Use advanced flow when your backend manages payment submission and additional details explicitly.

## Example

Create the controller in a `ViewModel`, and pass its `viewModelScope`:

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
    shopperLocale = Locale.forLanguageTag("en-US"),
) {
    card(
        billingAddressMode = BillingAddressMode.PostalCode(),
        showCardholderName = true,
        showSecurityCode = true,
        showStorePaymentMethod = true,
    )
    authentication(threeDSRequestorAppURL = "https://your-app.example/adyen")
}

viewModelScope.launch {
    when (val result = Checkout.setup(paymentMethods = paymentMethods, configuration = configuration)) {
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
                callbacks = AdvancedCheckoutCallbacks(
                    onSubmit = { data ->
                        callPayments(data)
                    },
                    onAction = {
                        showActionScreen()
                    },
                    onAdditionalDetails = { data ->
                        callDetails(data)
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

`callPayments(...)` should return `SubmitResult`, and `callDetails(...)` should return `AdditionalDetailsResult`.

Pass a payment method from the same `CheckoutContext` you create the controller with. See [README.md](README.md#available-payment-methods).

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

- [ViewModel setup and callbacks](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6ViewModel.kt)
- [Activity host](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6Activity.kt)
- [Compose rendering](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6Screen.kt)

## Related docs

- [Card component overview](card.md)
- [Card component: session flow](card-session-flow.md)
- [Checkout theme](theme.md)
- [Migration notes](../../MIGRATION.md)
