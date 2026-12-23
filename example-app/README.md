# Example app

The `example-app` module is used for development and testing purposes. It should not be used as a template for your own integration. Check out the [docs](https://docs.adyen.com/online-payments/build-your-integration/) for best practices on integration.

## Running the app

Steps to run the example app:
1. Build a server that acts as a proxy between the app and the Adyen Checkout API.
    * Your server should mirror the necessary endpoints for your flow (for example [/sessions](https://docs.adyen.com/api-explorer/Checkout/latest/post/sessions) for the sessions flow and [/paymentMethods](https://docs.adyen.com/api-explorer/Checkout/latest/post/paymentMethods), [/payments](https://docs.adyen.com/api-explorer/Checkout/latest/post/payments) and [/payments/details](https://docs.adyen.com/api-explorer/Checkout/latest/post/payments/details) for the advanced flow).
    * The API key should be managed on the server.
2. Duplicate `example.local.gradle` and name it `local.gradle`. Make sure the file is placed in the `example-app` directory.
3. Replace the predefined values:
    * `MERCHANT_SERVER_URL`: the URL to your server.
    * `CLIENT_KEY`: your client key. Find out how to obtain it [here](https://docs.adyen.com/development-resources/client-side-authentication/#get-your-client-key).
    * `MERCHANT_ACCOUNT`: your merchant account identifier.
    * `AUTHORIZATION_HEADER_NAME`: the name of the authorization header as expected by your server. You can use an empty string if this is not applicable for you.
    * `AUTHORIZATION_HEADER_VALUE`: the value for the authorization header. You can use an empty string if this is not applicable for you.
4. Set `org.gradle.dependency.verification=lenient` in the project's `gradle.properties` file. This is required because the example app's dependencies might not be listed in the verification metadata.
5. Sync the project.
6. Run on any device or emulator.

> [!WARNING]
> In case you don't have your own server you can connect to the Adyen Checkout API directly for testing purposes only. Be aware this could potentially leak your credentials, the market-ready application must never connect to Adyen API directly.

To connect to the Adyen Checkout API directly you can use the following values:
* `MERCHANT_SERVER_URL`: `https://checkout-test.adyen.com/{VERSION}/` (check [here](https://docs.adyen.com/api-explorer/Checkout/latest/overview) for the latest version).
* `AUTHORIZATION_HEADER_NAME`: `x-api-key`.
* `AUTHORIZATION_HEADER_VALUE`: your API key.

## Password protected server

The app can connect to a server that uses [Netlify password protection](https://docs.netlify.com/manage/security/secure-access-to-sites/password-protection/), for example `https://checkout-web-dev.adyen.com/api/`:
1. Set `MERCHANT_SERVER_URL` to the URL of the protected server.
2. In the app, open **Settings** > **Server authentication** and enter the **Server password**. The password is stored on the device only.
3. Keep **Use authentication cookie** on. It is on by default.

The app logs in with the password and sends the returned cookie in the `Cookie` header of requests to that server. When the cookie expires, the app logs in again. When the password is wrong, requests fail and the app shows an error.

Turn off **Use authentication cookie** or leave the password empty to send requests without logging in.
