> [!IMPORTANT]
> On Android, **use** AGP 9.4.1 or later, because older AGP versions bundle an R8 version that breaks native 3D Secure 2 payments in release builds. Alternatively, pin R8 9.4.18 or later in your `android/settings.gradle`.

### New
- For the Drop-in payment method list: When `/paymentMethods` returns a disclaimer for a payment method, the list now shows the disclaimer below the payment method.
  - When the shopper selects the link in the disclaimer, the link opens in an in-app browser (Custom Tab).
  - To style the disclaimer, use the `AdyenCheckout.DropIn.PaymentMethodDisclaimer` style.
- If you build your own payment method list: `PaymentMethod.configuration` now includes the disclaimer that `/paymentMethods` can return for a payment method, so that you can show it to the shopper:
  - `disclaimerMessage`: The text of the disclaimer. Replace its `%{linkText}` placeholder with `disclaimerLinkText`.
  - `disclaimerLinkText`: The text of the link.
  - `disclaimerLink`: The URL that the link opens.

### Fixed
- Shoppers can now reach switches, such as **Save for my next payment**, with a hardware keyboard. Previously, the Tab key skipped them.
- For cards:
  - Accessibility services, such as TalkBack, now announce the **Billing address** title as a heading.
  - Accessibility services no longer announce the list of card brand logos as an empty list.
