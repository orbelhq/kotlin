package app.users

import app.bootstrap.api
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

private const val ADA = """{"email": "ada@example.com", "name": "Ada"}"""

private val ada = UserResponse(UserId(1), "ada@example.com", "Ada", isActive = true)

class UserTest {
    /** Runs a test on an API where Ada was created. */
    private fun withAda(test: suspend (TestClient) -> Unit) =
        testApi(::api) { client ->
            client.post("/v1/users", ADA)
            test(client)
        }

    @Test
    fun `creates a user, active, with its location`() =
        testApi(::api) { client ->
            val created = client.post("/v1/users", ADA)
            assertEquals(201 to "/v1/users/1", created.status to created.headers["Location"])
            assertEquals(ada, created.data())
            assertEquals(ada, client.get("/v1/users/1").data())
        }

    @Test
    fun `lists the users with their page`() =
        withAda { client ->
            client.post("/v1/users", """{"email": "grace@example.com", "name": "Grace"}""")
            val listed = client.get("/v1/users?name=Ada&sort=-id")
            assertEquals(listOf(ada), listed.data())
            assertEquals("""{"page":1,"per_page":20,"total":1,"last_page":1}""", "${listed.json().at("meta")}")
        }

    @Test
    fun `changes only the fields sent`() =
        withAda { client ->
            assertEquals(ada.copy(name = "Ada L"), client.patch("/v1/users/1", """{"name": "Ada L"}""").data())
            assertEquals(ada.copy(name = "Ada L"), client.get("/v1/users/1").data())
        }

    @Test
    fun `refuses an empty text like any other wrong value`() =
        withAda { client ->
            val refused = client.patch("/v1/users/1", """{"email": ""}""")
            assertEquals(422, refused.status)
            assertEquals("\"The email field must be a valid email address.\"", "${refused.json().at("errors.email.0")}")
        }

    @Test
    fun `takes an email once, whatever its case`() =
        withAda { client ->
            val refused = client.post("/v1/users", """{"email": "Ada@Example.com", "name": "Other"}""")
            assertEquals(422, refused.status)
            assertEquals("\"The email field is already taken.\"", "${refused.json().at("errors.email.0")}")
        }

    @Test
    fun `lets one of twenty changes made from the same version win`() =
        withAda { client ->
            val read = client.get("/v1/users/1").headers["ETag"].orEmpty()
            val answers =
                withContext(Dispatchers.Default) {
                    List(20) { async { client.patch("/v1/users/1", """{"name": "Ada $it"}""", "If-Match" to read) } }.awaitAll()
                }
            assertEquals(mapOf(200 to 1, 412 to 19), answers.groupingBy { it.status }.eachCount())
        }

    @Test
    fun `deactivates a user once`() =
        withAda { client ->
            assertEquals(ada.copy(isActive = false), client.post("/v1/users/1/deactivate", "").data())
            val again = client.post("/v1/users/1/deactivate", "")
            assertEquals(409, again.status)
            assertEquals("\"The user is already deactivated.\"", "${again.json().at("detail")}")
        }

    @Test
    fun `deletes a user`() =
        withAda { client ->
            assertEquals(204, client.delete("/v1/users/1").status)
            assertEquals(404, client.get("/v1/users/1").status)
        }
}
