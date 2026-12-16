# Card component

This guide covers the card component in Android v6 alpha, using the session flow: your backend starts checkout with `/sessions`, and the SDK manages the rest of the payment.

For the shared v6 concepts, see [README.md](README.md).

## Imports

Import the APIs used by this guide:

```kotlin
import com.adyen.checkout.card.BillingAddressMode
import com.adyen.checkout.card.OnBinChangeCallback
import com.adyen.checkout.card.OnBinLookupCallback
import com.adyen.checkout.card.card
import com.adyen.checkout.authentication.authentication
import com.adyen.checkout.core.common.CardBrand
import com.adyen.checkout.core.common.CheckoutFieldVisibility
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutAction
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.CheckoutController
import com.adyen.checkout.core.components.CheckoutPaymentMethod
import com.adyen.checkout.core.components.SessionCheckoutCallbacks
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodTypes
import java.util.Locale
```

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

## Configure the card component

Register card configuration inside `CheckoutConfiguration`:

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
) {
    card(
        billingAddressMode = BillingAddressMode.PostalCode(),
        koreanAuthenticationVisibility = CheckoutFieldVisibility.SHOW,
        showCardholderName = true,
        showSecurityCode = true,
        showSecurityCodeForStoredCard = true,
        showSupportedCardBrandLogos = true,
        socialSecurityNumberVisibility = CheckoutFieldVisibility.HIDE,
        supportedCardBrands = listOf(CardBrand.VISA, CardBrand.MASTERCARD),
        showCardScanner = true,
    )
}
```

### Public `card(...)` configuration parameters

| API | Purpose |
| --- | --- |
| `billingAddressMode` | Controls billing-address collection for the card flow. |
| `koreanAuthenticationVisibility` | Shows or hides the Korean card authentication field. |
| `showCardholderName` | Shows or hides the cardholder-name field. |
| `showSecurityCode` | Shows or hides the security-code field for regular cards. |
| `showSecurityCodeForStoredCard` | Shows or hides the security-code field for stored cards. |
| `showStorePaymentMethod` | Shows or hides the “store payment method” toggle, unless the session overrides it. See [Session-controlled card settings](#session-controlled-card-settings). |
| `showSupportedCardBrandLogos` | Controls whether supported-card logos are shown. |
| `socialSecurityNumberVisibility` | Shows or hides the CPF/CNPJ field. |
| `supportedCardBrands` | Restricts the supported card brands for the flow. |
| `showCardScanner` | Shows or hides the card scanner entry point. |
| `installmentConfiguration` | Ignored in the session flow. See [Session-controlled card settings](#session-controlled-card-settings). |

## Session-controlled card settings

Some card settings are determined by the session instead of component-level `card(...)` parameters:

- `showStorePaymentMethod` is overridden by the session. When the `/sessions` response says whether to show the toggle, that value is used, and `showStorePaymentMethod` only applies when the response doesn't. Control it with the `/sessions` request parameter `storePaymentMethodMode`: `askForConsent` shows the toggle, while `enabled` and `disabled` hide it.
- `installmentConfiguration`, including its `showInstallmentAmount` field, cannot be overridden from `CardConfiguration`. Set the `/sessions` request parameters `installmentOptions` and `showInstallmentAmount` instead.

Configure these values in your `/sessions` request and do not rely on component-level values to override them.

## Public billing-address coverage in alpha

Android v6 currently exposes these public billing-address modes:

- `BillingAddressMode.None()`
- `BillingAddressMode.PostalCode()`
- `BillingAddressMode.Full()`

With `BillingAddressMode.Full()`, the card form shows a billing-address row. Tapping it opens the address form, where the shopper picks a country and fills in the fields that country needs. The shopper must save an address before paying, and the card sends it with the payment.

To limit the countries the shopper can pick, pass their ISO 3166-1 alpha-2 codes in uppercase. When `supportedCountryCodes` is empty, every country is available.

```kotlin
card(
    billingAddressMode = BillingAddressMode.Full(supportedCountryCodes = setOf("NL", "US")),
)
```

To skip the billing address for some card brands, pass them in `hideForCardBrands`, available on both `PostalCode()` and `Full()`. Once BIN lookup identifies one of these brands, or the shopper picks one of them on a dual-branded card, the postal-code field or the billing-address row is hidden, and it is neither validated nor sent with the payment. If the brand changes, it is shown again with what the shopper already entered.

```kotlin
card(
    billingAddressMode = BillingAddressMode.Full(hideForCardBrands = setOf(CardBrand.JCB)),
)
```

This guide intentionally documents only the currently public API surface.

## Card callbacks

Register card-specific callbacks in the trailing block of `SessionCheckoutCallbacks(...)`, with `card(...)`, as shown in the [example](#example).

### Public card callbacks

| API | Purpose |
| --- | --- |
| `OnBinChangeCallback` | Receives BIN updates while the shopper types. |
| `OnBinLookupCallback` | Receives the card-brand lookup result for the current input. |

## 3D Secure configuration

3DS2-specific settings are configured with `authentication(...)`, not `card(...)`:

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
) {
    card(showCardholderName = true)
    authentication(
        threeDSRequestorAppURL = "https://your-app.example/adyen",
    )
}
```

## Complete working example

- [ViewModel setup and callbacks](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6SessionsViewModel.kt)
- [Activity host](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6SessionsActivity.kt)
- [Compose rendering](../../example-app/src/main/java/com/adyen/checkout/example/ui/v6/V6Screen.kt)

## Related docs

- [v6 foundations](README.md)
- [Checkout theme](theme.md)
- [Redirects](redirects.md)
- [Migration notes](../../MIGRATION.md)
