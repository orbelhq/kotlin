package app

import app.bootstrap.api
import com.orbelhq.orbel.testing.testApi
import kotlin.test.Test
import kotlin.test.assertEquals

class ApiTest {
    @Test
    fun `is ready as soon as it starts`() =
        testApi(::api) { client ->
            assertEquals(listOf(200, 200), listOf("/health", "/ready").map { client.get(it).status })
            assertEquals(404, client.get("/v1/anything").status)
        }
}
