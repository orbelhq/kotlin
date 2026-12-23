---
name: orbel-versioning
description: Version the routes of an Orbel Kotlin API and document them. Use when a change would break clients, when adding /v2, or when deprecating a version.
---

# Versions

- `app.version(1, productRoutes(app))` of `bootstrap/Routes.kt` is version 1, served under `/v1`. A client may also send
  `Accept-Version: 1` on a path without a prefix.
- A breaking change goes in a new version: `app.version(2, productRoutesV2(app), orderRoutes(app))`, with every domain that `v2` has. Give
  the domain that breaks a second function of routes, in the same file. Adding a field or a route is not breaking.
- Announce the end of an old version:

  ```kotlin
  app.deprecate(1, Deprecation(Instant.parse("2027-01-01T00:00:00Z"), Instant.parse("2027-07-01T00:00:00Z"), "https://example.com/v2"))
  ```

  Its responses then carry `Deprecation`, `Sunset` and `Link`.

# Documentation

- `./orbel openapi openapi.json` writes the OpenAPI 3.1 document. With `APP_DEBUG=true`, http://localhost:8000/openapi.json serves it.
- The types of the handler give the input and the output of a route; `summary` names the operation, and `header(name, description)`
  describes a header of its answer.
