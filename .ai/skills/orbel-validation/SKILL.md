---
name: orbel-validation
description: Validate the input of an Orbel Kotlin endpoint. Use when a route takes a body or a query string.
---

# Validate input

The input is a `@Serializable data class` of `ProductParams.kt`, an argument of the handler:

```kotlin
@Serializable
data class CreatePhotoParams(
    @Email @Max(254) val email: String,
    @Min(1) @Max(80) val title: String,
    @Max(10) val tags: List<Tag> = emptyList(),
)
```

Only its properties reach the controller. A failure answers `422` with every wrong field, before the controller runs:
`{"errors": {"email": ["The email field must be a valid email address."]}}`. Write no check of a field in a controller.

- The rules, of `com.orbelhq.orbel.validation`: `@Email`, `@Url`, `@Min`, `@Max`, `@Pattern("[A-Z]{3}")`, `@OneOf("a", "b")` and
  `@MultipleOf`. `@Min` and `@Max` count the characters of a text, the elements of a list, or bound a number.
- Bound every text and every list with `@Max`, and every number that has a limit.
- An `enum class`, an `Instant` (`2026-12-31T10:00:00Z`) and a `Uuid` say their rule by their type.
- A property with a default may be left out. `inStock` is `in_stock` in JSON.
- A query is read by the same class: `?rank=2` gives `2` to an `Int`. The sorts of a list are named:
  `@OneOf("id", "-id", "name") val sort: String = "id"`.
- In a `PATCH`, only the fields sent change: `val title: String? = null`, then `params.title.or(it.title)`. A field that a client
  may clear is `val note: Sent<String?> = Sent.Nothing`, then `params.note.or(it.note)`.
- A unique value is an argument of the table, `app.table<User, UserId>("users", User::email)`, which answers `422`; keep a `UNIQUE`
  constraint in the migration too.
- That another resource exists is a rule of the service: `venues.find(params.venueId)` answers `404` when it does not.
- A form, `multipart/form-data`, answers `415`: this version takes JSON only.
