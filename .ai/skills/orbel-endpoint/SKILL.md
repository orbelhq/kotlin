---
name: orbel-endpoint
description: Add or change an endpoint of an Orbel Kotlin API. Use when adding a route, a method of a controller, path parameters or a status code.
---

# Add an endpoint

1. The input, if any, in `ProductParams.kt`: `@Serializable data class PublishProductParams(val at: Instant)`.
2. The use case in `ProductService.kt`: `suspend fun publish(id: ProductId, params: PublishProductParams): Product`.
3. A method in `ProductController.kt`:
   `suspend fun publish(id: ProductId, params: PublishProductParams): ProductResponse = service.publish(id, params).toResponse()`.
4. The route, in the list of `ProductRoutes.kt`:

   ```kotlin
   put("/products/{id:int}/publication") {
       summary = "Publish a product"
       handle(products::publish)
   }
   ```

   A path names a thing, never an action: `PUT` a `publication`, not `POST` to `publish`.

5. A test in `tests/feature/products/ProductTest.kt`, then `./orbel check`.

A handler has three arguments at most, and the type of each one says what it reads:

| Type                                            | What it is                                                          |
| ----------------------------------------------- | ------------------------------------------------------------------- |
| `ProductId`, `Long`, `Uuid`, `String`           | The next parameter of the path: `{id:int}`, `{key:uuid}`, `{slug}`  |
| A `@Serializable` class                         | The query of a `GET` or a `DELETE`, the body of the others          |
| `PageRequest`                                   | `?page=2&per_page=20`                                               |
| `Precondition`                                  | `If-Match`: skill `orbel-response`                                  |
| `Session<Account>`                              | Who sends the request: skill `orbel-sessions`                       |
| `Call`                                          | The request itself, `call.request.headers["X-Client"]`              |

Routes that share a prefix, a session or a middleware are a group:

```kotlin
group("/products/{id:int}") {
    requireSession(sessions)
    patch("") { handle(products::update) }
    delete("") { handle(products::delete) }
}
```

A `POST` or a `PATCH` that must not run twice, such as a payment, says `idempotent()`: the client sends an `Idempotency-Key`, and
the same key gets the same answer. `./orbel make migration idempotency` writes its table, without which the API does not start.
The handler runs in a transaction: call no slow service in it. A key belongs to the account of the session, or else to the
`Authorization` of the request; without either, all the clients share the keys, so require a session.

What the method returns is in the skill `orbel-response`.
