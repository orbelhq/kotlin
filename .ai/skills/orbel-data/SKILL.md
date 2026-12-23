---
name: orbel-data
description: Store the data of an Orbel Kotlin API in its SQL database (tables, migrations, business rules, seeds). Use when writing a migration, a query, a rule on what is stored or fake rows.
---

# Store data

The service of a domain opens its table: `app.table<Product, ProductId>("products", Product::code)`, with the properties that no two
rows share. Every call is `suspend`:

| Call                                                               | What it does                                    |
| ------------------------------------------------------------------ | ----------------------------------------------- |
| `paginate(page) { Product::name eqIfSent name; sort("-id") }`      | A page of the rows that match                   |
| `find(id)`, `findOrNull(id)`, `findMany(ids)`, `first { ... }`     | One row, or many at once                        |
| `create(row)`                                                      | Adds a row, and gives it with its id            |
| `update(id, check) { it.copy(...) }`, `delete(id, check)`          | Changes or removes a row, once `check` accepts it |
| `change<E>(id, check) { ... }`                                     | The same, for a rule that answers `Changed`     |

A business rule is a method of the model that gives its next value, or throws a `Refusal`, answered with `409`:

```kotlin
fun deactivated(): User {
    if (!isActive) throw Refusal("The user is already deactivated.")
    return copy(isActive = false)
}
```

The service calls `table.update(id) { it.deactivated() }`: of two requests at once, the second gets what the first stored. Never
write the result of an earlier `find`.

`DATABASE_URL` is `sqlite:storage/database.sqlite` by default, `postgres://user:password@host:5432/name` or
`mysql://user:password@host:3306/name`; keep the driver of the last two in `build.gradle.kts`.

## Migrations

```sh
./orbel make migration create_products   # database/migrations/0002_create_products.sql
./orbel migrate                          # applies the new files, in order
./orbel migrate status                   # applied or pending
```

Write the SQL of your database, with an integer `id` that it gives itself, or a text one that the domain gives (`id VARCHAR(36)
PRIMARY KEY`, a `Uuid`), and a `UNIQUE` constraint for each unique field. `inStock` is the column `in_stock`. An applied migration is
never edited: add one.

## Queries

What a table does not say is SQL, with its values apart:

```kotlin
app.database.query("SELECT name, COUNT(*) AS sold FROM sales WHERE year = ? GROUP BY name", year) { Sold(it.text("name"), it.long("sold")) }
```

`app.database.transaction { ... }` holds several writes together. Paginate every list; never query inside a loop.

## Seeds

`database/seeds/<Domain>.kt` creates fake rows through the service, and `bootstrap/Routes.kt` declares it with
`app.seeds(::seedUsers)`: `examples/flat/database/seeds/Users.kt` is an example. `Fake` gives `name()`, `word()`, `sentence(6)`,
`number(1..100)`, `boolean()` and `pick(Status.entries)`. `./orbel db seed` runs them.
