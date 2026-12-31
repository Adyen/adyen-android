/*
 * Copyright (c) 2026 Adyen N.V.
 *
 * This file is open source and available under the MIT license. See the LICENSE file for more info.
 *
 * Created by oscars on 12/1/2026.
 */

package com.adyen.checkout.dropin.internal.data

import app.cash.turbine.test
import com.adyen.checkout.core.common.Environment
import com.adyen.checkout.core.components.CheckoutConfiguration
import com.adyen.checkout.core.components.data.model.paymentmethod.GenericPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.PaymentMethodsResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredCardPaymentMethodResponse
import com.adyen.checkout.core.components.data.model.paymentmethod.StoredPaymentMethodResponse
import com.adyen.checkout.core.components.paymentmethod.PaymentMethodType
import com.adyen.checkout.core.components.paymentmethod.internal.PaymentMethodTypeSupport
import com.adyen.checkout.dropin.internal.helper.PaymentMethodSupportCheck
import com.adyen.checkout.dropin.internal.helper.testSessionsCheckoutContext
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultPaymentMethodRepositoryTest {

    @Test
    fun `when initialized with payment methods, then regulars are set`() {
        val repository = createRepository(
            paymentMethods = listOf(GenericPaymentMethodResponse(id = "cards-id", type = "scheme", name = "Cards")),
        )

        assertEquals(listOf(PaymentMethodType.SCHEME to "Cards"), repository.paymentMethods.map { it.type to it.name })
    }

    @Test
    fun `when initialized with empty payment methods, then regulars are empty`() {
        val repository = createRepository()

        assertTrue(repository.paymentMethods.isEmpty())
    }

    @Test
    fun `when the response of a regular payment method is requested, then it is returned`() {
        val card = GenericPaymentMethodResponse(id = "cards-id", type = "scheme", name = "Cards")
        val repository = createRepository(paymentMethods = listOf(card))

        val result = repository.findPaymentMethodResponse(repository.paymentMethods.single())

        assertEquals(card, result)
    }

    @Test
    fun `when regular payment methods share a type, then each one finds its own response`() {
        val givex = GenericPaymentMethodResponse(id = "givex-id", type = "giftcard", name = "Givex")
        val svs = GenericPaymentMethodResponse(id = "svs-id", type = "giftcard", name = "SVS")
        val repository = createRepository(paymentMethods = listOf(givex, svs))

        val result = repository.paymentMethods.map { repository.findPaymentMethodResponse(it) }

        assertEquals(listOf(givex, svs), result)
    }

    @Test
    fun `when a regular payment method is not supported, then it is not exposed`() {
        val card = GenericPaymentMethodResponse(id = "cards-id", type = "scheme", name = "Cards")
        val unsupported = GenericPaymentMethodResponse(
            id = "unsupported-id",
            type = PaymentMethodTypeSupport.UNSUPPORTED_PAYMENT_METHODS.first().value,
            name = "Unsupported",
        )
        val repository = createRepository(paymentMethods = listOf(card, unsupported))

        assertEquals(listOf("cards-id"), repository.paymentMethods.map { it.id })
    }

    @Test
    fun `when a stored payment method does not support Ecommerce, then it is not exposed`() = runTest {
        val repository = createRepository(
            storedPaymentMethods = listOf(
                storedCard("1"),
                storedCard("2", supportedShopperInteractions = listOf("ContAuth")),
            ),
        )

        assertEquals(listOf(storedCard("1")), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when a stored payment method type is not supported, then it is not exposed`() = runTest {
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1"), storedCard("2", type = "unknown_type")),
        )

        assertEquals(listOf(storedCard("1")), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when a stored payment method has no id, then it is not exposed`() = runTest {
        val repository = createRepository(storedPaymentMethods = listOf(storedCard("1"), storedCard("")))

        assertEquals(listOf(storedCard("1")), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when initialized with stored payment methods, then stored payment methods are set`() = runTest {
        val storedPaymentMethods = listOf(storedCard("123"))
        val repository = createRepository(storedPaymentMethods = storedPaymentMethods)

        assertEquals(storedPaymentMethods, repository.storedPaymentMethods.first())
    }

    @Test
    fun `when initialized with empty stored payment methods, then stored payment methods are empty`() = runTest {
        val repository = createRepository()

        assertEquals(emptyList<StoredCardPaymentMethodResponse>(), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when removeStoredPaymentMethod is called, then the stored payment method is passed to the remover`() =
        runTest {
            val removed = mutableListOf<StoredPaymentMethodResponse>()
            val repository = createRepository(
                storedPaymentMethods = listOf(storedCard("1"), storedCard("2")),
                remover = {
                    removed += it
                    Result.success(Unit)
                },
                coroutineScope = backgroundScope,
            )

            repository.removeStoredPaymentMethod("1")

            assertEquals(listOf(storedCard("1")), removed)
        }

    @Test
    fun `when the removal succeeds, then success is returned and the item is no longer stored`() = runTest {
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1"), storedCard("2")),
            remover = { Result.success(Unit) },
            coroutineScope = backgroundScope,
        )

        val result = repository.removeStoredPaymentMethod("1")

        assertTrue(result.isSuccess)
        assertEquals(listOf(storedCard("2")), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when the removal fails, then the failure is returned and stored payment methods remain unchanged`() = runTest {
        val error = IOException("network down")
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1"), storedCard("2")),
            remover = { Result.failure(error) },
            coroutineScope = backgroundScope,
        )

        val result = repository.removeStoredPaymentMethod("1")

        assertEquals(error, result.exceptionOrNull())
        assertEquals(listOf(storedCard("1"), storedCard("2")), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when removeStoredPaymentMethod is called with unknown id, then failure is returned and nothing is removed`() =
        runTest {
            val removed = mutableListOf<StoredPaymentMethodResponse>()
            val repository = createRepository(
                storedPaymentMethods = listOf(storedCard("1")),
                remover = {
                    removed += it
                    Result.success(Unit)
                },
                coroutineScope = backgroundScope,
            )

            val result = repository.removeStoredPaymentMethod("999")

            assertTrue(result.isFailure)
            assertEquals(emptyList<StoredPaymentMethodResponse>(), removed)
            assertEquals(listOf(storedCard("1")), repository.storedPaymentMethods.first())
        }

    @Test
    fun `when the remover throws, then the failure is returned and stored payment methods remain unchanged`() = runTest {
        val error = IllegalStateException("unexpected")
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1")),
            remover = { throw error },
            coroutineScope = backgroundScope,
        )

        val result = repository.removeStoredPaymentMethod("1")

        assertEquals(error, result.exceptionOrNull())
        assertEquals(listOf(storedCard("1")), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when the caller is cancelled during the removal, then the removal still completes`() = runTest {
        val response = CompletableDeferred<Result<Unit>>()
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1"), storedCard("2")),
            remover = { response.await() },
            coroutineScope = backgroundScope,
        )
        val caller = launch { repository.removeStoredPaymentMethod("1") }
        runCurrent()

        // Stands in for the shopper leaving the management screen while the call is running.
        caller.cancel()
        response.complete(Result.success(Unit))
        runCurrent()

        assertEquals(listOf(storedCard("2")), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when the same item is removed twice at once, then the remover is called once and both get its result`() =
        runTest {
            val response = CompletableDeferred<Result<Unit>>()
            var removerCalls = 0
            val repository = createRepository(
                storedPaymentMethods = listOf(storedCard("1")),
                remover = {
                    removerCalls++
                    response.await()
                },
                coroutineScope = backgroundScope,
            )
            val first = async { repository.removeStoredPaymentMethod("1") }
            val second = async { repository.removeStoredPaymentMethod("1") }
            runCurrent()

            response.complete(Result.success(Unit))

            assertTrue(first.await().isSuccess)
            assertTrue(second.await().isSuccess)
            assertEquals(1, removerCalls)
        }

    @Test
    fun `when a removal is running, then its id is being removed until it finishes`() = runTest {
        val response = CompletableDeferred<Result<Unit>>()
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1"), storedCard("2")),
            remover = { response.await() },
            coroutineScope = backgroundScope,
        )

        repository.storedPaymentMethodIdsBeingRemoved.test {
            assertEquals(emptySet<String>(), awaitItem())

            launch { repository.removeStoredPaymentMethod("1") }
            assertEquals(setOf("1"), awaitItem())

            response.complete(Result.failure(IOException("network down")))
            assertEquals(emptySet<String>(), awaitItem())
        }
    }

    @Test
    fun `when several removals are running, then each id is being removed until its own removal finishes`() =
        runTest {
            val responses = mapOf(
                "1" to CompletableDeferred<Result<Unit>>(),
                "2" to CompletableDeferred<Result<Unit>>(),
            )
            val repository = createRepository(
                storedPaymentMethods = listOf(storedCard("1"), storedCard("2"), storedCard("3")),
                remover = { responses.getValue(it.id).await() },
                coroutineScope = backgroundScope,
            )

            repository.storedPaymentMethodIdsBeingRemoved.test {
                assertEquals(emptySet<String>(), awaitItem())

                launch { repository.removeStoredPaymentMethod("1") }
                assertEquals(setOf("1"), awaitItem())

                launch { repository.removeStoredPaymentMethod("2") }
                assertEquals(setOf("1", "2"), awaitItem())

                responses.getValue("1").complete(Result.success(Unit))
                assertEquals(setOf("2"), awaitItem())

                responses.getValue("2").complete(Result.failure(IOException("network down")))
                assertEquals(emptySet<String>(), awaitItem())
            }
        }

    @Test
    fun `when a removal failed, then the same item can be removed again`() = runTest {
        var result = Result.failure<Unit>(IOException("network down"))
        var removerCalls = 0
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1")),
            remover = {
                removerCalls++
                result
            },
            coroutineScope = backgroundScope,
        )
        repository.removeStoredPaymentMethod("1")
        result = Result.success(Unit)

        val retry = repository.removeStoredPaymentMethod("1")

        assertTrue(retry.isSuccess)
        assertEquals(2, removerCalls)
        assertEquals(emptyList<StoredPaymentMethodResponse>(), repository.storedPaymentMethods.first())
    }

    @Test
    fun `when a removal fails, then its id is reported as a failed removal`() = runTest {
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1")),
            remover = { Result.failure(IOException("network down")) },
            coroutineScope = backgroundScope,
        )

        repository.storedPaymentMethodRemovalFailures.test {
            launch { repository.removeStoredPaymentMethod("1") }

            assertEquals("1", awaitItem())
        }
    }

    @Test
    fun `when a removal succeeds, then no failed removal is reported`() = runTest {
        val repository = createRepository(
            storedPaymentMethods = listOf(storedCard("1")),
            remover = { Result.success(Unit) },
            coroutineScope = backgroundScope,
        )

        repository.storedPaymentMethodRemovalFailures.test {
            repository.removeStoredPaymentMethod("1")

            expectNoEvents()
        }
    }

    private fun createRepository(
        paymentMethods: List<GenericPaymentMethodResponse> = emptyList(),
        storedPaymentMethods: List<StoredPaymentMethodResponse> = emptyList(),
        remover: StoredPaymentMethodRemover = StoredPaymentMethodRemover { Result.success(Unit) },
        coroutineScope: CoroutineScope = TestScope(),
    ) = DefaultPaymentMethodRepository(
        checkoutContext = testSessionsCheckoutContext(
            paymentMethods = PaymentMethodsResponse(
                paymentMethods = paymentMethods,
                storedPaymentMethods = storedPaymentMethods,
            ),
            checkoutConfiguration = CheckoutConfiguration(environment = Environment.TEST, clientKey = CLIENT_KEY),
        ),
        storedPaymentMethodRemover = remover,
        paymentMethodSupportCheck = PaymentMethodSupportCheck(),
        coroutineScope = coroutineScope,
    )

    private fun storedCard(
        id: String,
        type: String = "scheme",
        supportedShopperInteractions: List<String> = listOf("Ecommerce"),
    ) = StoredCardPaymentMethodResponse(
        type = type,
        id = id,
        name = "MasterCard",
        supportedShopperInteractions = supportedShopperInteractions,
        brand = "mc",
        lastFour = "1234",
        expiryMonth = "01",
        expiryYear = "2030",
        holderName = null,
        fundingSource = null,
    )

    private companion object {
        private const val CLIENT_KEY = "test_qwertyuiopasdfgh"
    }
}
