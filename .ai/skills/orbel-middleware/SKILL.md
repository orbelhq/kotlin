---
name: orbel-middleware
description: Add behaviour around the requests of an Orbel Kotlin API (CORS, rate limit, cache, a middleware of your own). Use when a browser app calls the API, when limiting clients, caching a result or writing a middleware.
---

# Middlewares

| Scope       | Where                                                                  |
| ----------- | ---------------------------------------------------------------------- |
| Every route | `use(...)` in `bootstrap/App.kt`, the first one outermost              |
| Some routes | `group("/admin") { use(...) ... }`, in the routes of the domain        |
| One route   | `use(...)` in the block of the route                                   |

- Rate limit: `throttle(requests = 60, window = 1.minutes)` answers `429` with `Retry-After`; a stricter one for a sign-in:
  `throttle(5, 1.minutes)`. Behind a proxy, `TRUSTED_PROXIES=10.0.0.0/8` in `.env` counts each client by its own address.
- Browsers of other origins: `cors("https://app.example.com")`, outside the throttle.

# Write one

It is a value, in a file of `bootstrap/middleware/`. It throws an `HttpProblem` to refuse. `app` is
the `group` of `build.gradle.kts`: write that of the project.

```kotlin
package app.bootstrap.middleware

import com.orbelhq.orbel.http.HttpProblem
import com.orbelhq.orbel.http.Middleware

/** Refuses a request that does not name its client. */
val requireClient =
    Middleware { exchange, next ->
        if ("X-Client" !in exchange.request.headers) throw HttpProblem(403, "Name your client in X-Client.")
        next()
    }
```

`next()` gives the response of what follows: `next().with("X-Served-By" to "orbel")`. A test of `tests/feature/` covers the refused and
the accepted request, then `./orbel check`.

# Cache

`app.cache.remember("stats.total", 5.minutes) { count() }` gives the value of the key, or that of the block, then kept for this time.
Requests that ask at once wait for one computation. `./orbel cache clear` empties it, the sessions included.
`cache(1.hours)` on a route lets the clients keep its answer.
