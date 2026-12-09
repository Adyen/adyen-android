# Migration Notes

## 6.0.0-alpha01

See also:

- [docs/v6/README.md](docs/v6/README.md)
- [docs/v6/card.md](docs/v6/card.md)
- [docs/v6/theme.md](docs/v6/theme.md)
- [docs/v6/redirects.md](docs/v6/redirects.md)

### Core objects

#### Sessions flow

##### Before (v5)

```kotlin
val checkoutConfiguration = CheckoutConfiguration(
    environment = environment,
    clientKey = clientKey,
    shopperLocale = shopperLocale,
) {
    card {
        setHolderNameRequired(true)
    }

    adyen3DS2 {
        setThreeDSRequestorAppURL("https://your-app.example/adyen")
    }
}

when (val result = CheckoutSessionProvider.createSession(sessionModel, checkoutConfiguration)) {
    is CheckoutSessionResult.Success -> {
        val checkoutSession = result.checkoutSession
        // Pass checkoutSession to your payment-method-specific integration.
    }
    is CheckoutSessionResult.Error -> showError()
}
```

##### After (v6)

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
    shopperLocale = shopperLocale,
) {
    card(showCardholderName = true)
    authentication(threeDSRequestorAppURL = "https://your-app.example/adyen")
}

lifecycleScope.launch {
    when (val result = Checkout.setup(sessionResponse = sessionResponse, configuration = configuration)) {
        is Checkout.Result.Error -> showError(result.error.message.orEmpty())
        is Checkout.Result.Success -> {
            val sessionsContext = result.checkoutContext
            val paymentMethods = sessionsContext.paymentMethods.regular
            val storedPaymentMethods = sessionsContext.paymentMethods.stored
            // Use sessionsContext with your payment-method-specific integration.
        }
    }
}
```

`CheckoutContext.paymentMethods` exposes the regular and stored payment methods as SDK models, independent of the API response. Do not traverse the internal Sessions setup response. Missing payment-method data is represented by an empty list.

For a complete card example, see [docs/v6/card-session-flow.md](docs/v6/card-session-flow.md).

#### Advanced flow

##### Before (v5)

```kotlin
class CardActivity : AppCompatActivity() {
    private val viewModel: ExampleViewModel by viewModels()

    private fun setupCardView(
        paymentMethod: PaymentMethod,
        checkoutConfiguration: CheckoutConfiguration,
    ) {
        val cardComponent = CardComponent.PROVIDER.get(
            activity = this,
            paymentMethod = paymentMethod,
            checkoutConfiguration = checkoutConfiguration,
            callback = viewModel,
        )

        binding.cardView.attach(cardComponent, this)
    }
}

class ExampleViewModel : ViewModel(), ComponentCallback<CardComponentState> {
    override fun onSubmit(state: CardComponentState) {
        makePayment(state.data)
    }

    override fun onAdditionalDetails(actionComponentData: ActionComponentData) {
        sendPaymentDetails(actionComponentData)
    }

    override fun onError(componentError: ComponentError) {
        showError(componentError.errorMessage)
    }
}
```

##### After (v6)

```kotlin
class CardActivity : AppCompatActivity() {
    private var checkoutController by mutableStateOf<CheckoutController?>(null)
    private var isHandlingAction by mutableStateOf(false)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            checkoutController?.let { controller ->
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
            }
        }

        lifecycleScope.launch {
            when (val result = Checkout.setup(paymentMethods = paymentMethods, configuration = configuration)) {
                is Checkout.Result.Error -> showError(result.error.message.orEmpty())
                is Checkout.Result.Success -> {
                    val checkoutContext = result.checkoutContext
                    val card = checkoutContext.paymentMethods.regular
                        .firstOrNull { it.type == PaymentMethodTypes.SCHEME }
                    if (card == null) {
                        showError("Card payments are not available.")
                        return@launch
                    }

                    checkoutController = CheckoutController(
                        paymentMethod = card,
                        context = checkoutContext,
                        callbacks = AdvancedCheckoutCallbacks(
                            onSubmit = { data ->
                                callPayments(data)
                            },
                            onAction = {
                                isHandlingAction = true
                            },
                            onAdditionalDetails = { data ->
                                callDetails(data)
                            },
                            onFailure = { error ->
                                showError(error.message.orEmpty())
                            },
                        ) {
                            card()
                        },
                        coroutineScope = lifecycleScope,
                    )
                }
            }
        }
    }
}
```

This is one minimal host pattern. Keep the `CheckoutController` in state, then render `CheckoutPaymentMethod(...)` from your `@Composable` UI once setup succeeds, and switch to `CheckoutAction(...)` when `onAction` reports that an action is being handled.

For a complete card example, see [docs/v6/card-advanced-flow.md](docs/v6/card-advanced-flow.md).

#### Summary

- `Checkout.setup(...)` replaces `CheckoutSessionProvider.createSession(...)` and the legacy component-first setup as the main public v6 flow entry point.
- `CheckoutConfiguration` now refers to the new `com.adyen.checkout.core.components.CheckoutConfiguration` type.
- `CheckoutContext.Sessions` and `CheckoutContext.Advanced` represent the initialized flow state.
- `CheckoutContext.paymentMethods.regular` and `.stored` expose the available payment methods across checkout flows, as `RegularPaymentMethod` and `StoredPaymentMethod`.
  - Cards, including Bancontact, are a `CardPaymentMethod`, with `brands` and `fundingSource`. Check `type` to tell `scheme` from `bcmc`, and `fundingSource` to tell split credit and debit cards apart.
  - Stored cards, including stored Bancontact cards, are a `StoredCardPaymentMethod`, with `brand`, `lastFour`, `expiryMonth` and `expiryYear`.
  - Other payment methods only expose `id`, `type` and `name`. More specific types might be added later, so always handle a payment method of a type you don't check for.
- `CheckoutController(...)` binds a payment method from `CheckoutContext.paymentMethods` and callbacks for rendering.
- `CheckoutPaymentMethod(...)` and `CheckoutAction(...)` become the Compose rendering entry points, switched by the required `onAction` callback.
- `SessionComponentCallback.onFinished(SessionPaymentResult)` moves to `SessionCheckoutCallbacks(onComplete = { ... })`, which receives a `SessionCheckoutResult`. `SessionCheckoutResult.sessionResult` is nullable because the `/sessions/{sessionId}/payments` and `/sessions/{sessionId}/paymentDetails` responses can omit it. Check it for `null` before passing it to the `/sessions/{sessionId}` endpoint.

### Logging

#### Logger API

##### Before (v5)

```kotlin
import com.adyen.checkout.core.AdyenLogLevel
import com.adyen.checkout.core.AdyenLogger

AdyenLogger.setLogLevel(AdyenLogLevel.VERBOSE)
```

##### After (v6)

```kotlin
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutLogLevel

Checkout.setLogLevel(CheckoutLogLevel.VERBOSE)
```

- `AdyenLogger.setLogLevel(...)` moves to `Checkout.setLogLevel(...)`, and `AdyenLogLevel` becomes `CheckoutLogLevel`. `Checkout` and `CheckoutLogLevel` are both in `com.adyen.checkout.core.components`.
- `AdyenLogLevel.NONE` becomes `CheckoutLogLevel.OFF`.
- The deprecated `AdyenLogger.setLogLevel(Int)`, which took `android.util.Log` priorities, was removed. Use `CheckoutLogLevel` instead.
- Logging is off by default. In v5, Drop-in enabled `DEBUG` logging in debuggable apps unless you had set a level yourself. In v6, call `Checkout.setLogLevel(...)` to enable logging.
- Custom loggers are no longer supported: `AdyenLogger.setLogger(...)`, `AdyenLogger.resetLogger()` and implementing the `AdyenLogger` interface were removed. The SDK writes its logs to Logcat, with tags that start with `CO.`.

For more details, see [Logging](docs/v6/README.md#logging).

### Card component

#### Configuration object

##### Before (v5)

```kotlin
val checkoutConfiguration = CheckoutConfiguration(
    environment = environment,
    clientKey = clientKey,
) {
    card {
        setHolderNameRequired(true)
        setShowStorePaymentField(true)
        setHideCvcStoredCard(false)
        setAddressConfiguration(AddressConfiguration.PostalCode())
    }
}
```

##### After (v6)

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
) {
    card(
        billingAddressMode = BillingAddressMode.PostalCode(),
        showCardholderName = true,
        showSecurityCode = true,
        showSecurityCodeForStoredCard = true,
        showStorePaymentMethod = true,
    )
}
```

`AddressConfiguration` becomes `BillingAddressMode`:

- `AddressConfiguration.None` becomes `BillingAddressMode.None()`.
- `AddressConfiguration.PostalCode()` becomes `BillingAddressMode.PostalCode()`.
- `AddressConfiguration.FullAddress(supportedCountryCodes = ...)` becomes `BillingAddressMode.Full(supportedCountryCodes = ...)`, which takes a `Set` of uppercase ISO 3166-1 alpha-2 codes.
- `CardAddressFieldPolicy.OptionalForCardTypes(brands)` becomes `hideForCardBrands` on `BillingAddressMode.PostalCode()` or `BillingAddressMode.Full()`, which takes a `Set` of `CardBrand`: `OptionalForCardTypes(brands = listOf("jcb"))` becomes `hideForCardBrands = setOf(CardBrand.JCB)`. For these brands the billing address is hidden instead of optional.
- `defaultCountryCode` and `CardAddressFieldPolicy.Optional` have no v6 equivalent. The first country the shopper can pick is preselected, in the order the backend lists them, and the selected country's form decides which fields are required.

#### Callback migration

- `ComponentCallback<CardComponentState>.onSubmit(...)` moves to `AdvancedCheckoutCallbacks(onSubmit = { ... })`.
- `ComponentCallback<CardComponentState>.onAdditionalDetails(...)` moves to `AdvancedCheckoutCallbacks(onAdditionalDetails = { ... })`.
- `AdvancedCheckoutCallbacks` and `SessionCheckoutCallbacks` require an `onAction` callback, which is invoked with the `ActionData` of the action the SDK is about to handle.
- Card-specific callbacks such as BIN events are registered inside the `card(...)` block on your checkout callbacks.
- For end-to-end callback examples, see [docs/v6/card-session-flow.md](docs/v6/card-session-flow.md) and [docs/v6/card-advanced-flow.md](docs/v6/card-advanced-flow.md).

#### Rendering migration

##### Before (v5)

```kotlin
val cardComponent = CardComponent.PROVIDER.get(
    owner = activity,
    paymentMethod = paymentMethod,
    checkoutConfiguration = checkoutConfiguration,
    callback = callback,
)

binding.cardView.attach(cardComponent, activity)
```

##### After (v6)

Rendering now happens from your Compose UI layer once your state holder has a `CheckoutController`. Render the payment method until `onAction` reports an action, and the action from that point on:

```kotlin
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

#### Theme and localization migration

- Theme customization moves from legacy XML-oriented guidance to `CheckoutTheme` passed to the composable you render.
- Locale selection still starts from `shopperLocale` on `CheckoutConfiguration`.
- Targeted string overrides move to `CheckoutLocalizationProvider` or `StringResourceLocalizationProvider` passed to the composable you render.

### Google Pay

#### Configuration object

##### Before (v5)

```kotlin
val checkoutConfiguration = CheckoutConfiguration(
    environment = environment,
    clientKey = clientKey,
    amount = amount,
) {
    googlePay {
        setCountryCode("US")
        setCheckoutOption("COMPLETE_IMMEDIATE_PURCHASE")
        setGooglePayEnvironment(WalletConstants.ENVIRONMENT_TEST)
    }
}
```

##### After (v6)

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
) {
    googlePay(
        countryCode = "US",
        checkoutOption = "COMPLETE_IMMEDIATE_PURCHASE",
    )
}
```

Prepaid cards are now allowed by default. In v5 they were blocked unless you called `setAllowPrepaidCards(true)`. To keep blocking them, pass `GooglePayAllowedPaymentMethods(card = GooglePayAllowedPaymentMethods.Card(allowPrepaidCards = false))` as `allowedPaymentMethods`.

`MerchantInfo.merchantId` was removed. Google Pay on Android does not use it: production access is tied to your app's registration and signing key. Remove it from your `MerchantInfo`.

#### Flow migration

Google Pay now follows the same `Checkout.setup(...)` + `CheckoutController(...)` + `CheckoutPaymentMethod(...)` host pattern as the other public v6 payment methods.

```kotlin
lifecycleScope.launch {
    when (val result = Checkout.setup(paymentMethods = paymentMethods, configuration = configuration)) {
        is Checkout.Result.Error -> showError(result.error.message.orEmpty())
        is Checkout.Result.Success -> {
            val checkoutContext = result.checkoutContext
            val googlePay = checkoutContext.paymentMethods.regular
                .firstOrNull { it.type == PaymentMethodTypes.GOOGLE_PAY }
            if (googlePay == null) {
                showError("Google Pay is not available.")
                return@launch
            }

            val controller = CheckoutController(
                paymentMethod = googlePay,
                context = checkoutContext,
                callbacks = AdvancedCheckoutCallbacks(
                    onSubmit = { data ->
                        callPayments(data)
                    },
                    onAction = {
                        isHandlingAction = true
                    },
                    onAdditionalDetails = { data ->
                        callDetails(data)
                    },
                    onFailure = { error ->
                        showError(error.message.orEmpty())
                    },
                ),
                coroutineScope = lifecycleScope,
            )
        }
    }
}
```

If your payment-method response still returns `googlepay_legacy`, look for `PaymentMethodTypes.GOOGLE_PAY_LEGACY` instead.

### Redirects

#### Standalone components

- `RedirectComponent.handleIntent(intent)` becomes `CheckoutController.handleReturn(intent)`, called from `onNewIntent` of the activity that hosts the controller.
- Make that activity `singleTask`, so the return closes the browser tab opened above it.

#### Drop-in

v5 Drop-in declared a default intent filter for `adyencheckout://<applicationId>` on `com.adyen.checkout.dropin.internal.ui.DropInActivity`, and `RedirectComponent.getReturnUrl(context)` returned that URL. v6 Drop-in has no default return URL and declares no intent filter:

- Declare `com.adyen.checkout.dropin.DropInRedirectHandlingActivity` in your manifest with `android:exported="true"` and an intent filter, and send a matching `returnUrl` for Drop-in payments.
- If you declared your own intent filter on `com.adyen.checkout.dropin.internal.ui.DropInActivity` in v5, remove that declaration, including any `android:exported` or `tools:replace` override, and move the filter to `DropInRedirectHandlingActivity`. v6 doesn't export `DropInActivity`, so keeping the v5 declaration causes a manifest merge conflict, or, with `tools:replace`, an exported `DropInActivity` that bypasses the redirect handling activity.
- `DropIn.setRedirectHandlingEnabled(context, enabled)` turns the redirect handling activity on or off at runtime.
- `DropInActivity` and `DropInRedirectHandlingActivity` declare `android:taskAffinity="${applicationId}"`. If your app sets `android:taskAffinity`, for example `taskAffinity=""` on `<application>`, give the root activity of the task that launches Drop-in the same affinity.

For the manifest snippets, task affinity, and troubleshooting, see [docs/v6/redirects.md](docs/v6/redirects.md).

#### Package migration guide

| v5 style | v6 style |
| --- | --- |
| `com.adyen.checkout.components.core.CheckoutConfiguration` | `com.adyen.checkout.core.components.CheckoutConfiguration` |
| `com.adyen.checkout.card.*` | `com.adyen.checkout.card.*` (package unchanged) |
| `com.adyen.checkout.googlepay.old.googlePay` | `com.adyen.checkout.googlepay.googlePay` |
| `CheckoutSessionProvider.createSession(...)` | `Checkout.setup(sessionResponse = ..., configuration = ...)` |
| `ComponentCallback<CardComponentState>` | `AdvancedCheckoutCallbacks` |
| `SessionComponentCallback<CardComponentState>` | `SessionCheckoutCallbacks` |
