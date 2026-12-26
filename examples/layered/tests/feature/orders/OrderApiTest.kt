package app.orders

import app.bootstrap.api
import app.orders.interfaces.OrderResponse
import com.orbelhq.orbel.http.Response
import com.orbelhq.orbel.testing.TestClient
import com.orbelhq.orbel.testing.at
import com.orbelhq.orbel.testing.data
import com.orbelhq.orbel.testing.json
import com.orbelhq.orbel.testing.testApi
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlin.test.Test
import kotlin.test.assertEquals

private const val ORDER = """{"customer": "Ada", "lines": [{"product": "Lamp", "quantity": 2, "unit_price": 3550}]}"""

private const val UNKNOWN = "/v1/orders/0195f3a0-0000-7000-8000-000000000001"

class OrderApiTest {
    private suspend fun place(
        client: TestClient,
        key: String,
    ): Response = client.post("/v1/orders", ORDER, "Idempotency-Key" to key)

    /** Runs a test on an API where an order was placed, with its path. */
    private fun withOrder(test: suspend (TestClient, String) -> Unit) =
        testApi(::api) { client -> test(client, place(client, "first").headers["Location"].orEmpty()) }

    @Test
    fun `places an order with its total, then shows it`() =
        withOrder { client, path ->
            val shown = client.get(path)
            val order = shown.data<OrderResponse>()
            assertEquals(200 to "\"1\"", shown.status to shown.headers["ETag"])
            assertEquals("placed" to 7100L, order.status to order.total)
            assertEquals(path, "/v1/orders/${order.id}")
        }

    @Test
    fun `places one order for twenty requests at once with the same key`() =
        testApi(::api) { client ->
            val answers =
                withContext(Dispatchers.Default) { List(20) { async { place(client, "same") } }.awaitAll() }
            val replayed = place(client, "same")
            val places = (answers + replayed).mapNotNull { it.headers["Location"] }
            assertEquals(1, places.distinct().size)
            assertEquals(1, answers.count { it.status == 201 && "Idempotent-Replayed" !in it.headers })
            assertEquals("true", replayed.headers["Idempotent-Replayed"])
        }

    @Test
    fun `wants a key, and refuses it for another order`() =
        withOrder { client, _ ->
            assertEquals(400, client.post("/v1/orders", ORDER).status)
            val other = ORDER.replace("Ada", "Grace")
            assertEquals(422, client.post("/v1/orders", other, "Idempotency-Key" to "first").status)
        }

    @Test
    fun `pays an order on the version that the client read`() =
        withOrder { client, path ->
            val paid = client.post("$path/pay", "", "If-Match" to "\"1\"")
            assertEquals(200 to "\"2\"", paid.status to paid.headers["ETag"])
            assertEquals("paid", paid.data<OrderResponse>().status)
            assertEquals(412, client.post("$path/cancel", "", "If-Match" to "\"1\"").status)
            assertEquals(428, client.post("$path/cancel", "").status)
        }

    @Test
    fun `does not cancel a paid order`() =
        withOrder { client, path ->
            client.post("$path/pay", "", "If-Match" to "\"1\"")
            val refused = client.post("$path/cancel", "", "If-Match" to "\"2\"")
            assertEquals(409, refused.status)
            assertEquals("\"The order is closed\"", "${refused.json().at("title")}")
            assertEquals("\"The order is already paid.\"", "${refused.json().at("detail")}")
        }

    @Test
    fun `answers in the words of the domain for an order that does not exist`() =
        testApi(::api) { client ->
            val answers = listOf(client.get(UNKNOWN), client.post("$UNKNOWN/pay", "", "If-Match" to "\"1\""))
            assertEquals(listOf(404, 404), answers.map { it.status })
            assertEquals(setOf("\"No order has this id.\""), answers.map { "${it.json().at("detail")}" }.toSet())
        }
}
