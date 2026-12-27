---
name: orbel-testing
description: Test an Orbel Kotlin API. Use when adding or changing an endpoint, or when ./orbel check fails.
---

# Test

The tests run with `kotlin.test` on JUnit: `./gradlew test`, or `./gradlew test --tests '*ProductTest'`. They keep the limits of
AGENTS.md. `tests/feature/<domain>/` calls the routes of a domain as a client does:

```kotlin
class ProductTest {
    /** Runs a test on an API where a lamp was created. */
    private fun withLamp(test: suspend (TestClient) -> Unit) =
        testApi(::api) { client ->
            client.post("/v1/products", """{"name": "Lamp", "price": 35.5}""")
            test(client)
        }

    @Test
    fun `refuses an empty name`() =
        withLamp { client ->
            val refused = client.patch("/v1/products/1", """{"name": ""}""")
            assertEquals(422, refused.status)
        }
}
```

- `api` is the function that the build writes: `bootstrap/App.kt`, then every domain. `testApi(::api)` gives each test an API of its own: a database in a new file, whose tables
  the migrations just created, and an empty cache. It calls the API without a server: `get`, `post`, `put`, `patch` and `delete`.
- `response.data<ProductResponse>()` reads the value, `response.json().at("errors.name.0")` a part of the JSON, and
  `response.headers["ETag"]` a header.
- Headers come last: `client.get("/v1/me", "Authorization" to "Bearer $token")`.
- `testApp(::api) { app -> ... }` gives the declaration, for what no request does: `app.seed()`.
- A rule with many cases is tested on the model, without HTTP, in `tests/unit/`:
  `assertFailsWith<Refusal> { user.deactivated() }`.
- Requests at once: `withContext(Dispatchers.Default) { List(20) { async { client.patch(...) } }.awaitAll() }`.
- A test is never skipped, weakened or mocked to pass: fix the code.
