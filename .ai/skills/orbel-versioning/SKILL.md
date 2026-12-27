---
name: orbel-versioning
description: Version the routes of an Orbel Kotlin API and document them. Use when a change would break clients, when adding /v2, or when deprecating a version.
---

# Versions

- Every domain is in version 1, under `/v1`. A client may also send `Accept-Version: 1` on a path without a prefix.
- A breaking change goes in a new version. Write `ProductRoutesV2.kt` beside `ProductRoutes.kt`, with `productRoutesV2(app)` and every
  route that `/v2/products` has. A domain in layers has an `OrderModuleV2.kt`, which leaves `app.problems` to the first module. Adding a
  field or a route is not breaking.
- `app.versions(2)`, in `bootstrap/App.kt`, opens `/v2`. The domains without an entry for it answer as in `/v1`; one that leaves it has
  an entry without a route. Until this line, `./orbel routes` names what is not served.
- Announce the end of an old version, in `bootstrap/App.kt`:

  ```kotlin
  app.deprecate(1, Deprecation(Instant.parse("2027-01-01T00:00:00Z"), Instant.parse("2027-07-01T00:00:00Z"), "https://example.com/v2"))
  ```

  Its responses then carry `Deprecation`, `Sunset` and `Link`.

# Documentation

- `./orbel openapi openapi.json` writes the OpenAPI 3.1 document. With `APP_DEBUG=true`, http://localhost:8000/openapi.json serves it.
- The types of the handler give the input and the output of a route; `summary` names the operation, and `header(name, description)`
  describes a header of its answer.
