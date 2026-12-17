# Drop-in

Drop-in shows the available payment methods in its own activity and handles the whole payment, including actions such as 3D Secure and redirects. It uses the session flow: your backend starts checkout with `/sessions`, and Drop-in makes the rest of the calls to Checkout API itself.

For the shared v6 concepts, see [README.md](README.md).

## Imports

Import the APIs used by this guide:

```kotlin
import android.util.Log
import androidx.lifecycle.lifecycleScope
import com.adyen.checkout.card.card
import com.adyen.checkout.core.common.CheckoutResultCode
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.components.Checkout
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.dropin.DropIn
import com.adyen.checkout.dropin.DropInResult
import com.adyen.checkout.dropin.dropIn
import com.adyen.checkout.dropin.rememberLauncherForDropInResult
import com.adyen.checkout.ui.theme.CheckoutTheme
import kotlinx.coroutines.launch
```

## Register for the result

Drop-in reports its result to a `DropInResultCallback`. Register it to get a `DropInLauncher`, which you pass to `DropIn.start(...)` later.

In an activity or fragment, register before it is started, for example as a property:

```kotlin
private val dropInLauncher = DropIn.registerForResult(this) { result ->
    handleDropInResult(result)
}
```

In Compose, use `rememberLauncherForDropInResult(...)`:

```kotlin
val dropInLauncher = rememberLauncherForDropInResult { result ->
    handleDropInResult(result)
}
```

## Start Drop-in

Set up a session with `Checkout.setup(...)`, then start Drop-in with the `CheckoutContext.Sessions` it returns:

```kotlin
val configuration = CheckoutConfiguration(
    environment = Environment.TEST,
    clientKey = clientKey,
) {
    card(showCardholderName = true)
    dropIn(hideStoredPaymentMethods = false)
}

lifecycleScope.launch {
    when (val result = Checkout.setup(sessionResponse = sessionResponse, configuration = configuration)) {
        is Checkout.Result.Error -> showError(result.error.message.orEmpty())
        is Checkout.Result.Success -> DropIn.start(
            launcher = dropInLauncher,
            dropInContext = result.checkoutContext,
            theme = CheckoutTheme(),
        )
    }
}
```

The payment method configuration you register in `CheckoutConfiguration`, such as `card(...)`, `googlePay(...)` and `authentication(...)`, applies in Drop-in too. Drop-in always shows its own submit button and ignores `showSubmitButton`.

Drop-in only lists the payment methods that can be used, so methods whose module is not included in your integration, or whose availability check fails, are left out. See [README.md](README.md#available-payment-methods).

## Configure Drop-in

Register `dropIn(...)` inside `CheckoutConfiguration` to change how Drop-in behaves:

| API | Purpose | Default |
| --- | --- | --- |
| `hideStoredPaymentMethods` | Leaves the shopper's stored payment methods off the payment method list. | `false` |
| `startWithLastStoredPaymentMethod` | Opens Drop-in on the stored payment method the shopper used last, instead of on the payment method list. Only applies if the shopper has a stored payment method, and is not affected by `hideStoredPaymentMethods`. | `true` |

The shopper can remove their stored payment methods in Drop-in when you set `showRemovePaymentMethodButton` to `true` in your `/sessions` request.

## Handle the result

Drop-in calls your callback once, when it closes:

```kotlin
private fun handleDropInResult(result: DropInResult) {
    when (result) {
        is DropInResult.Completed -> showResult(result.resultCode)
        is DropInResult.Failed -> {
            Log.e(TAG, "Drop-in failed: ${result.error}")
            showError()
        }
        is DropInResult.Cancelled -> showCancelled()
        else -> showError()
    }
}
```

- `Completed`: the payment finished. This does not mean it succeeded: check `resultCode`, for example for `CheckoutResultCode.AUTHORISED` or `CheckoutResultCode.REFUSED`.
- `Failed`: an error stopped the payment. `error` describes it for logging and is not meant for the shopper.
- `Cancelled`: the shopper closed Drop-in before the payment finished.

More results might be added later, so always handle a result you don't check for, as the `else` branch does above.

## Theme

Pass a `CheckoutTheme` to `DropIn.start(...)`. It applies to every Drop-in screen and is fixed when Drop-in starts. See [theme.md](theme.md#drop-in).

## Redirects

To receive the shopper's return from a redirect, declare `DropInRedirectHandlingActivity` in your manifest with an intent filter that matches the `returnUrl` in your `/sessions` request. Drop-in does not declare it for you. See [redirects.md](redirects.md#drop-in).

## Limitations in alpha

- Drop-in only supports the session flow.
- `CheckoutLocalizationProvider` is not supported in Drop-in yet. Drop-in uses `shopperLocale` from `CheckoutConfiguration`, or otherwise the one from the session, and falls back to the device locale.
- Drop-in does not expose the session callbacks, such as `onBeforeSubmit`.

## Complete working example

- [Starting Drop-in and registering for the result](../../example-app/src/main/java/com/adyen/checkout/example/ui/main/MainActivity.kt)
- [Session setup and result handling](../../example-app/src/main/java/com/adyen/checkout/example/ui/main/MainViewModel.kt)

## Related docs

- [v6 foundations](README.md)
- [Checkout theme](theme.md)
- [Redirects](redirects.md)
- [Migration notes](../../MIGRATION.md)
