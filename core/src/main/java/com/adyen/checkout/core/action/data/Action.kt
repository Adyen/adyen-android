/*
 * Copyright (c) 2025 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by ararat on 14/7/2025.
 */
package com.adyen.checkout.core.action.data

import com.adyen.checkout.core.common.internal.model.ModelObject
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.error.CheckoutError
import com.adyen.checkout.core.error.CheckoutException
import org.json.JSONObject

/**
 * An Action is an object from the response of the /payments API call that indicates what needs to be done to complete
 * the payment.
 * Each type of Action contains different properties, so we use polymorphism to parse which type of Action we are
 * dealing with.
 *
 * [Action.SERIALIZER] can be used to serialize and deserialize the subclasses of [Action] without having to know the
 * exact type of the subclass.
 */
public abstract class Action internal constructor() : ModelObject() {
    public abstract val type: ActionType
    public abstract val paymentData: String?
    public abstract val paymentMethodType: PaymentMethodType?

    public companion object {
        public const val TYPE: String = "type"
        public const val PAYMENT_DATA: String = "paymentData"
        public const val PAYMENT_METHOD_TYPE: String = "paymentMethodType"

        @Suppress("TooGenericExceptionThrown")
        @JvmField
        public val SERIALIZER: Serializer<Action> = object : Serializer<Action>() {
            override fun serialize(modelObject: Action): JSONObject {
                return getChildSerializer(modelObject.type).serialize(modelObject)
            }

            override fun deserialize(jsonObject: JSONObject): Action {
                val actionType = ActionType(jsonObject.getString(TYPE))
                val serializer = getChildSerializer(actionType)
                return serializer.deserialize(jsonObject)
            }

            private fun getChildSerializer(actionType: ActionType): Serializer<Action> {
                val childSerializer = when (actionType) {
                    AwaitAction.ACTION_TYPE -> AwaitAction.SERIALIZER
                    RedirectAction.ACTION_TYPE -> RedirectAction.SERIALIZER
                    Threeds2Action.ACTION_TYPE -> Threeds2Action.SERIALIZER
                    else -> {
                        val error = CheckoutError(
                            code = CheckoutError.ErrorCode.GENERIC,
                            message = "Action type not found - ${actionType.value}",
                        )
                        throw CheckoutException(error)
                    }
                }
                @Suppress("UNCHECKED_CAST")
                return childSerializer as Serializer<Action>
            }
        }
    }
}
