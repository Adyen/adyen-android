/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 17/6/2025.
 */
package com.adyen.checkout.core.common

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

/**
 * This class represents a card scheme. Use one of the predefined brands, or the constructor with a `txVariant` to
 * create a [CardBrand] with a scheme that is not predefined. Can be used to configure the supported card schemes with
 * `CardConfiguration.supportedCardBrands`.
 *
 * @param value The `txVariant` of the card scheme, for example `visa` or `mc`.
 */
@Parcelize
@JvmInline
public value class CardBrand(public val value: String) : Parcelable {

    public companion object {

        public val AMERICAN_EXPRESS: CardBrand = CardBrand("amex")
        public val ARGENCARD: CardBrand = CardBrand("argencard")
        public val BCMC: CardBrand = CardBrand("bcmc")
        public val BIJENKORF_CARD: CardBrand = CardBrand("bijcard")
        public val CABAL: CardBrand = CardBrand("cabal")
        public val CARTE_BANCAIRE: CardBrand = CardBrand("cartebancaire")
        public val CHINA_UNION_PAY: CardBrand = CardBrand("cup")
        public val CODENSA: CardBrand = CardBrand("codensa")
        public val DANKORT: CardBrand = CardBrand("dankort")
        public val DINERS: CardBrand = CardBrand("diners")
        public val DISCOVER: CardBrand = CardBrand("discover")
        public val ELO: CardBrand = CardBrand("elo")
        public val FORBRUGSFORENINGEN: CardBrand = CardBrand("forbrugsforeningen")
        public val HIPER: CardBrand = CardBrand("hiper")
        public val HIPERCARD: CardBrand = CardBrand("hipercard")
        public val JCB: CardBrand = CardBrand("jcb")
        public val KAREN_MILLEN: CardBrand = CardBrand("karenmillen")
        public val LASER: CardBrand = CardBrand("laser")
        public val MAESTRO: CardBrand = CardBrand("maestro")
        public val MAESTRO_UK: CardBrand = CardBrand("maestrouk")
        public val MASTERCARD: CardBrand = CardBrand("mc")
        public val MC_ALPHA_BANK_BONUS: CardBrand = CardBrand("mcalphabankbonus")
        public val MIR: CardBrand = CardBrand("mir")
        public val NARANJA: CardBrand = CardBrand("naranja")
        public val OASIS: CardBrand = CardBrand("oasis")
        public val SHOPPING: CardBrand = CardBrand("shopping")
        public val SOLO: CardBrand = CardBrand("solo")
        public val TROY: CardBrand = CardBrand("troy")
        public val UATP: CardBrand = CardBrand("uatp")
        public val VISA: CardBrand = CardBrand("visa")
        public val VISA_ALPHA_BANK_BONUS: CardBrand = CardBrand("visaalphabankbonus")
        public val VISA_DANKORT: CardBrand = CardBrand("visadankort")
        public val WAREHOUSE: CardBrand = CardBrand("warehouse")
    }
}
