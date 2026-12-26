---
name: orbel-domain
description: Add a business domain to an Orbel Kotlin API (model, params, service, controller, response, routes, tests). Use when the API needs a new kind of thing, such as products or orders.
---

# Add a domain

```sh
./orbel make resource Product name:string price:number in_stock:boolean
./orbel migrate
```

The first word is the name of the model in PascalCase, then come its fields: `string`, `email`, `url`, `uuid`, `datetime`,
`integer`, `number` or `boolean`. It writes a flat folder, `src/main/kotlin/products/`, with a file per role:

| File                                      | Holds                                                                        |
| ----------------------------------------- | ---------------------------------------------------------------------------- |
| `ProductRoutes.kt`                        | `productRoutes(app)`: the list of its endpoints                              |
| `ProductController.kt`                    | What answers each route                                                      |
| `ProductParams.kt`                        | `CreateProductParams`, `UpdateProductParams` and `ListProductsParams`        |
| `ProductResponse.kt`                      | The public JSON, and `toResponse()`                                          |
| `ProductService.kt`                       | `list`, `find`, `create`, `update`, `delete`, on its table                   |
| `Product.kt`                              | `Product` and `ProductId`: what is stored, and its business rules            |
| `database/migrations/<number>_create_products.sql` | Its table                                                           |
| `tests/feature/products/ProductTest.kt`   | The tests that call its routes as a client does                              |

It adds `productRoutes(app)` to the last version of `bootstrap/Routes.kt`. Then tighten the bounds of each field in
`ProductParams.kt`, add a `UNIQUE` constraint to the migration where one is needed, and run `./orbel check`.

- Another domain reaches the products through `ProductService`, received in its constructor. It never opens the table `products`.
- Related models hold the id of the other: a post has `val userId: UserId`, and the service of the posts lists those of a user
  with `paginate(page) { Post::userId eq userId }`.
- A business rule lives in the model or in the service, never in a controller: skill `orbel-data`.

# In layers

When the rules of a domain weigh more than its storage:

```sh
./orbel make domain Order customer:string --layered
```

AGENTS.md says what each layer holds and may use, and `examples/layered/` shows the orders. In a project without the examples,
they are at https://github.com/orbelhq/kotlin/tree/HEAD/examples/layered.

1. `domain/`: the entity and its rules, `Order.pay()`; its sealed errors, `OrderError`; the port of its storage, `Orders`. Its values
   go in `domain/values/`.
2. `application/`: a class for each use case, `PlaceOrder`, that receives the port and has one method, `run`.
3. `infrastructure/`: the adapter of the port, `SqlOrders`, which turns a missing row into the error of the domain.
4. `interfaces/`: the routes, the controller, the params and the response.
5. `OrderModule.kt`: `orderModule(app)` builds them all, gives each error a status with `app.problems<OrderError> { ... }`, and gives the
   routes. `bootstrap/Routes.kt` lists it in a version.
