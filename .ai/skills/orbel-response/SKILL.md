---
name: orbel-response
description: Shape what an endpoint of an Orbel Kotlin API returns (public JSON, status codes, preconditions, RFC 9457 errors). Use when writing the return value of a controller, a response or an error.
---

# Shape a response

| Returned by the handler                                | Answer                                             |
| ------------------------------------------------------ | -------------------------------------------------- |
| `ProductResponse`                                      | `200` with `{"data": ...}`                         |
| `Page<ProductResponse>`, by `page.map(Product::toResponse)` | `200` with `data` and `meta`                  |
| `Created(product)`                                     | `201` with `Location`, the path and the `id`       |
| `Created(payment, "/v1/payments/7")`                   | `201` with this `Location`                         |
| `Accepted(job, "/v1/jobs/9", retryAfter = 5.seconds)`  | `202`, for work that ends later                    |
| `Reply(user, "Set-Cookie" to cookie)`                  | `200` with headers of its own                      |
| nothing                                                | `204`                                              |

`ProductResponse` is the public JSON, never the model: a field that it does not list is never sent.

# Two clients at once

A `GET` has an `ETag`, and answers `304` to a matching `If-None-Match`. A handler that changes a resource takes a `Precondition`, and
its check runs on the row that the table holds:

```kotlin
suspend fun update(id: ProductId, params: UpdateProductParams, precondition: Precondition): ProductResponse =
    service.update(id, params) { precondition.shown(it.toResponse()) }.toResponse()
```

`412` when `If-Match` names another version. `requirePrecondition()` on the route answers `428` to a write without it. A response
that implements `Versioned` has its version for `ETag`; `precondition.version(row.version)` compares it, and
`precondition.expectedVersion()` gives it to a use case in layers. A handler that takes a `Precondition` and compares nothing is a
logged `500`.

# Errors

| Refusal                                                          | Answer                                       |
| ---------------------------------------------------------------- | -------------------------------------------- |
| An unknown id, a taken unique value                              | `404`, `422`, by the table itself            |
| A wrong input                                                    | `422`, by its class: never build it by hand  |
| `throw Refusal("Already published.")`, in the model or the service | `409`                                      |
| An error of a domain in layers, given to `app.problems<OrderError>` | The status given there                    |
| `throw HttpProblem(403, "...")`, in a controller or a middleware | The status, for a refusal of HTTP            |

Every error is a problem document (RFC 9457). Any other one answers `500`, is logged, and shows its cause only when
`APP_DEBUG=true`.
