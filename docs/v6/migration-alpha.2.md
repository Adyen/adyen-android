# Migrating from 6.0.0-alpha.1 to 6.0.0-alpha.2

This guide lists the changes you need to make to update an integration from `6.0.0-alpha.1` to `6.0.0-alpha.2`. To migrate from v5, see [MIGRATION.md](../../MIGRATION.md). For the current v6 API, see [README.md](README.md).

## Requirements

- The minimum supported Android version is now 7.0 (API level 24).
- The SDK is now compiled with a Java 17 target. Building an integration requires JDK 17 or later.
- The SDK is now built with Kotlin 2.4. Building an integration requires Kotlin 2.3 or later.

## Payment methods

`CheckoutController(...)` now takes a payment method from `CheckoutContext.paymentMethods` instead of a `CheckoutTarget`. `CheckoutTarget` is removed.

### Before (6.0.0-alpha.1)

```kotlin
val controller = CheckoutController(
    target = CheckoutTarget.PaymentMethod(PaymentMethodTypes.SCHEME),
    context = checkoutContext,
    callbacks = callbacks,
    coroutineScope = lifecycleScope,
)
```

### After (6.0.0-alpha.2)

```kotlin
val card = checkoutContext.paymentMethods.regular.firstOrNull { it.type == PaymentMethodTypes.SCHEME }
    ?: return

val controller = CheckoutController(
    paymentMethod = card,
    context = checkoutContext,
    callbacks = callbacks,
    coroutineScope = lifecycleScope,
)
```

- `CheckoutContext.paymentMethods` lists the available payment methods, split into `regular` and `stored`. Each payment method has an `id`, `type` and `name`. See [Available payment methods](README.md#available-payment-methods).
- `CheckoutContext.Advanced.paymentMethods` now returns these payment methods instead of the `/paymentMethods` response.
- Pass a payment method from the same `CheckoutContext` that you create the controller with.

The models of the `/paymentMethods` response are renamed, so the new payment method models can use the shorter names:

| Before (6.0.0-alpha.1) | After (6.0.0-alpha.2) |
| --- | --- |
| `PaymentMethods` | `PaymentMethodsResponse` |
| `PaymentMethod` | `RegularPaymentMethodResponse` |
| `StoredPaymentMethod` | `StoredPaymentMethodResponse` |
| Subclasses, for example `CardPaymentMethod` | `CardPaymentMethodResponse` |

`PaymentMethod`, `PaymentMethods` and, for example, `CardPaymentMethod` still exist, but they are now the new payment method models in `com.adyen.checkout.core.components.paymentmethod`. If you used the response models, rename them instead of only updating your imports.

## Rendering and the `onAction` callback

`CheckoutPaymentFlow(...)` is removed. Render `CheckoutPaymentMethod(...)` while the shopper enters their details, and `CheckoutAction(...)` when the SDK handles an action, such as 3D Secure 2 or a redirect. The new, required `onAction` callback tells you when to switch.

### Before (6.0.0-alpha.1)

```kotlin
val callbacks = SessionCheckoutCallbacks(
    onComplete = { result -> showResult(result.resultCode) },
    onFailure = { error -> showError() },
)

CheckoutPaymentFlow(
    controller = controller,
    theme = theme,
    localizationProvider = localizationProvider,
)
```

### After (6.0.0-alpha.2)

```kotlin
var isHandlingAction by remember { mutableStateOf(false) }

val callbacks = SessionCheckoutCallbacks(
    onAction = { isHandlingAction = true },
    onComplete = { result -> showResult(result.resultCode) },
    onFailure = { error -> showError() },
)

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

- `AdvancedCheckoutCallbacks` also requires `onAction`.
- `onAction` receives the `ActionData` of the action that the SDK is about to handle.
- The action does not progress until you render `CheckoutAction(...)`.
- `CheckoutController.navigation` and `CheckoutRoute` are removed. Use `onAction` to decide which composable to render.
- `CheckoutSecondary` and `CheckoutRoute.Secondary` are removed. `CheckoutPaymentMethod(...)` now shows the secondary screens of a payment method, such as pickers, so you no longer render them yourself.

For more details, see [Rendering the Compose flow](README.md#rendering-the-compose-flow).

## Configuration

- `amount` is removed from `CheckoutConfiguration`. For the Sessions flow, the amount is taken from the `/sessions` response.
- `card()`, `googlePay()` and `authentication()` can now only be called inside the `CheckoutConfiguration` block, and no longer return the `CheckoutConfiguration`. You can no longer change a `CheckoutConfiguration` after you create it.
- `CheckoutConfiguration`, `CardConfiguration` and `GooglePayConfiguration` are now data classes.
- `CheckoutConfiguration.CREATOR` is now a `Parcelable.Creator<CheckoutConfiguration>` instead of a companion object.

### Before (6.0.0-alpha.1)

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
    amount = Amount(currency = "USD", value = 10_00),
) {
    card(showCardholderName = true)
}
```

### After (6.0.0-alpha.2)

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
) {
    card(showCardholderName = true)
}
```

## Sessions result

`SessionCheckoutResult.sessionData` is replaced by `SessionCheckoutResult.sessionResult`. To get the result of the payment, send `sessionId` and `sessionResult` from your server to the `/sessions/{sessionId}` endpoint. `sessionResult` can be `null`, so check it first.

### Before (6.0.0-alpha.1)

```kotlin
onComplete = { result ->
    sendToServer(result.sessionId, result.sessionData)
}
```

### After (6.0.0-alpha.2)

```kotlin
onComplete = { result ->
    result.sessionResult?.let { sessionResult ->
        sendToServer(result.sessionId, sessionResult)
    }
}
```

## Logging

`AdyenLogger` and `AdyenLogLevel` are replaced by `Checkout.setLogLevel(CheckoutLogLevel)`.

### Before (6.0.0-alpha.1)

```kotlin
import com.adyen.checkout.core.common.AdyenLogLevel
import com.adyen.checkout.core.common.AdyenLogger

AdyenLogger.setLogLevel(AdyenLogLevel.VERBOSE)
```

### After (6.0.0-alpha.2)

```kotlin
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutLogLevel

Checkout.setLogLevel(CheckoutLogLevel.VERBOSE)
```

- `AdyenLogLevel.NONE` becomes `CheckoutLogLevel.OFF`.
- Custom loggers are no longer supported: `AdyenLogger.setLogger(...)`, `AdyenLogger.resetLogger()` and implementing the `AdyenLogger` interface are removed.

For more details, see [Logging](README.md#logging).

## Cards

- `FieldVisibility` is renamed to `CheckoutFieldVisibility`, and moved from `com.adyen.checkout.card` to `com.adyen.checkout.core.common`.
- `CardType` is removed. Use the predefined brands on `CardBrand` instead. For example, use `CardBrand.VISA` instead of `CardBrand(CardType.VISA)`.
- `CardType.getByBrandName(String)` is removed. Create a `CardBrand` with its `txVariant` instead. For example, `CardBrand("visa")`.
- Some predefined `CardBrand` values are renamed. The `txVariant` of each brand is unchanged.

| Before (6.0.0-alpha.1) | After (6.0.0-alpha.2) |
| --- | --- |
| `CARTEBANCAIRE` | `CARTE_BANCAIRE` |
| `CUP` | `CHINA_UNION_PAY` |
| `VISAALPHABANKBONUS` | `VISA_ALPHA_BANK_BONUS` |
| `MCALPHABANKBONUS` | `MC_ALPHA_BANK_BONUS` |
| `VISADANKORT` | `VISA_DANKORT` |
| `KARENMILLER` | `KAREN_MILLEN` |

## Stored payment methods

When the shopper pays with a stored payment method, the payment method object in the payment data has a new type:

| Payment method | Before (6.0.0-alpha.1) | After (6.0.0-alpha.2) |
| --- | --- | --- |
| Stored card | `CardDetails` | `StoredCardDetails` |
| Stored BLIK | `BlikDetails` | `GenericStoredDetails` |

## Google Pay

- `GooglePayButtonStyling` is renamed to `GooglePayButtonAppearance`. Its `buttonTheme` and `buttonType` fields are renamed to `theme` and `type`, and the `googlePayButtonStyling` parameter of `googlePay()` is renamed to `appearance`.
- `MerchantInfo.merchantId` is removed, because Google Pay on Android does not use it.
- Prepaid cards are now allowed by default. To keep blocking them, set `allowPrepaidCards = false` in `GooglePayAllowedPaymentMethods.Card`.
- A missing `merchantAccount` is now reported with the `InvalidConfiguration` error code instead of `Generic`.

### Before (6.0.0-alpha.1)

```kotlin
googlePay(
    googlePayButtonStyling = GooglePayButtonStyling(
        buttonTheme = GooglePayButtonTheme.DARK,
        buttonType = GooglePayButtonType.PAY,
    ),
)
```

### After (6.0.0-alpha.2)

```kotlin
googlePay(
    appearance = GooglePayButtonAppearance(
        theme = GooglePayButtonTheme.DARK,
        type = GooglePayButtonType.PAY,
    ),
)
```

For more details, see [google-pay.md](google-pay.md).

## Currencies

`CheckoutCurrency` is no longer part of the public API. Remove any references to it. To set the currency of an `Amount`, use its ISO 4217 currency code, for example `Amount(currency = "USD", value = 10_00)`.

## Localization

`CheckoutLocalizationKey` is no longer an enum. You can still use keys as `CheckoutLocalizationKey.<NAME>`, but:

- `entries`, `valueOf()`, `name` and `ordinal` are no longer available.
- A `when` on a key needs an `else` branch.
- Keys are no longer `Serializable`.

The keys and the string resource names are renamed to follow a naming convention that is shared with the iOS SDK. If you override any strings, through a `CheckoutLocalizationProvider` or through string resources, update the keys or resource names that you use.

### Before (6.0.0-alpha.1)

```kotlin
val localizationProvider = StringResourceLocalizationProvider(
    mapOf(
        CheckoutLocalizationKey.CARD_NUMBER to R.string.checkout_card_number_custom,
        CheckoutLocalizationKey.CARD_SECURITY_CODE to R.string.checkout_card_security_code_custom,
    ),
)
```

### After (6.0.0-alpha.2)

```kotlin
val localizationProvider = StringResourceLocalizationProvider(
    mapOf(
        CheckoutLocalizationKey.CARD_NUMBER_LABEL to R.string.checkout_card_number_custom,
        CheckoutLocalizationKey.CARD_SECURITY_CODE_LABEL to R.string.checkout_card_security_code_custom,
    ),
)
```

Some keys changed in more than their name:

- `CARD_STORE_PAYMENT_METHOD` is renamed to `CARD_STORE_DETAILS_LABEL`. For payment methods other than cards, use the new `STORE_DETAILS_LABEL`.
- `CARD_SECURITY_CODE_HINT_3_DIGITS` and `CARD_SECURITY_CODE_HINT_4_DIGITS` are renamed to `CARD_SECURITY_CODE_HINT_THREE_DIGITS` and `CARD_SECURITY_CODE_HINT_FOUR_DIGITS`.
- `CARD_SECURITY_CODE_INVALID` is removed. Use the matching `CARD_SECURITY_CODE_ERROR_EMPTY_*` or `CARD_SECURITY_CODE_ERROR_INCOMPLETE_*` key instead.
- The legacy security code string resources are replaced by the `adyen_checkout_card_security_code_*` resources.
- `CARD_DUAL_BRAND_SELECTOR_TITLE` and its string resource `adyen_checkout_card_dual_brand_selector_title` are removed, because they were not used. If you override it, remove the override.

## Encryption

The `cse` module has a new encryption API, `CheckoutEncryptor`. The old API is deprecated:

| Deprecated | Replacement |
| --- | --- |
| `CardEncrypter`, `GenericEncrypter` | `CheckoutEncryptor.encrypt(card, publicKey)` and `CheckoutEncryptor.encrypt(field, value, publicKey)` |
| `UnencryptedCard` | `CheckoutCard` |
| `EncryptedCard` in `com.adyen.checkout.cse.old` | `CheckoutEncryptedCard` |
| `EncryptionException` | `CheckoutEncryptor.Error` |

Both `encrypt` functions return a `Result`. Failures are returned as `CheckoutEncryptor.Error` instead of being thrown.

## Behavior changes

These changes need no code changes, but you might notice them:

- All components now show a submit button by default. For payment methods that do not need input from the shopper, `CheckoutController.requiresUserInteraction()` returns `false`, so you can skip the button and call `CheckoutController.submit()` right away.
- The card and stored card components block screenshots, screen recordings, and the preview in the recent apps screen while they are shown. When a component is shown in a dialog or bottom sheet, the activity behind it is blocked as well. This does not apply to debuggable builds.
- Text that the shopper enters in payment forms is no longer kept in the saved instance state, so it is not restored after the app process is recreated.
- Errors that occur while creating a `CheckoutController` are now reported as a `CheckoutException` instead of an internal error type.
- An unsupported action type no longer crashes the payment flow. The error is reported through `onFailure`.
- Localized strings with format arguments are now formatted with the shopper locale instead of the device locale.
- The card component has a new design, aligned with iOS, with updated copy for its fields and errors.

## New in this release

- Drop-in, for the Sessions flow. See [drop-in.md](drop-in.md), and [redirects.md](redirects.md#drop-in) for handling redirect returns.
  The Drop-in API in `6.0.0-alpha.1` was not functional, and has been replaced: `DropInService` and the Advanced flow `DropIn.start(...)` are removed, and `DropIn.start(...)` no longer takes a service class.
- Full billing address collection for cards, with `BillingAddressMode.Full`. See [card.md](card.md).
- `Checkout.isPaymentMethodAvailable(...)`, to check whether a payment method can be used before you offer it. See [Available payment methods](README.md#available-payment-methods).
- `CheckoutEncryptor` for client-side encryption. See [Encryption](#encryption).
- Translations of the v6 strings for all supported languages.
