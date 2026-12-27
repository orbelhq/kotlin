<p align="center">
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset=".github/art/orbel-logotype-reverse.svg">
    <img src=".github/art/orbel-logotype.svg" alt="Orbel" width="260">
  </picture>
</p>

<p align="center"><strong>Production APIs, domain by domain.</strong></p>

<p align="center">
  <a href="https://github.com/orbelhq/kotlin/actions/workflows/ci.yml"><img src="https://github.com/orbelhq/kotlin/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-MIT-blue" alt="License"></a>
</p>

## About Orbel

This is the starting point of a new API with [Orbel for Kotlin](https://github.com/orbelhq/kotlin-framework), an open source
framework for JSON APIs, organised by business domain. It starts empty, with its tests and a Docker setup:
`./orbel make resource` writes your first domain, and [`examples/`](examples) shows two.

> **Warning:** Orbel `0.1.0` is a release candidate: try it on a real project, and wait for `0.1.0` before production. Before 1.0, a
> minor version may still break the API.

## Getting Started

You need a JDK 21, and nothing else.

```bash
git clone https://github.com/orbelhq/kotlin my-api
cd my-api
cp .env.example .env
./orbel package com.acme.shop
./orbel make resource Product name:string price:number
./orbel migrate
./orbel serve
```

`com.acme.shop` stands for the package of your project: the domain of your organisation, reversed, then the name of the API.

Then try it:

```bash
curl localhost:8000/v1/products -H 'Content-Type: application/json' -d '{"name": "Lamp", "price": 35.5}'
curl 'localhost:8000/v1/products?sort=-id'
curl localhost:8000/openapi.json
```

`git config core.hooksPath .githooks` runs the checks before each commit and each push.

## Project Structure

| Path                             | What it holds                                                         |
| -------------------------------- | --------------------------------------------------------------------- |
| `bootstrap/App.kt`               | What every domain shares: the middlewares, the limit of each client   |
| `bootstrap/Routes.kt`            | The domains of each version, a line each, then the seeds              |
| `src/main/kotlin/<domain>/`      | A domain. The folder holds nothing else, but `Main.kt`                |
| ↳ `<Model>Routes.kt`             | Its endpoints                                                         |
| ↳ `<Model>Controller.kt`         | What answers each of them                                             |
| ↳ `<Model>Params.kt`             | What a client may send, validated                                     |
| ↳ `<Model>Response.kt`           | The public JSON                                                       |
| ↳ `<Model>Service.kt`            | The use cases                                                         |
| ↳ `<Model>.kt`                   | The model, with its rules                                             |
| `src/main/kotlin/Main.kt`        | The process: runs the command that it was started with                |
| `database/migrations/`           | The tables of the database, one `.sql` file per change                |
| `database/seeds/`                | The fake rows of `./orbel db seed`, a file per domain                 |
| `tests/`                         | `feature/` calls the API as a client does, `unit/` tests the rules    |
| `storage/`                       | The database of development and the cache                             |
| `orbel`                          | Builds the project, then runs a command of it                         |
| `.ai/skills/`                    | What an AI agent reads to add a domain, a route or a migration        |

Every source is in one package, the `group` of `build.gradle.kts`, which no folder repeats: `com.acme.shop.users` is
`src/main/kotlin/users/`. It is `app` until `./orbel package com.acme.shop` renames it, in the group, the sources and the
examples; the command works at any time.

Two examples show a domain, each one with its migration and its tests. Copy one over the project to run it,
`cp -R examples/flat/. .`, or delete `examples/`:

- [`examples/flat`](examples/flat): the users, a file per role. It is the form that `./orbel make resource` writes.
- [`examples/layered`](examples/layered): the orders, whose rules are pure Kotlin, in `domain/`, `application/`,
  `infrastructure/` and `interfaces/`. It is the form that `./orbel make domain --layered` writes.

[AGENTS.md](AGENTS.md) explains where code goes and the limits it keeps, for humans and coding agents. `./orbel check`
verifies the work, as CI does.

## Commands

| Command                                                  | What it does                                            |
| -------------------------------------------------------- | ------------------------------------------------------- |
| `./orbel list`                                           | List the commands                                       |
| `./orbel serve`                                          | Serve the API                                           |
| `./orbel make resource Product name:string price:number` | Write a flat domain, its migration and its tests        |
| `./orbel make domain Order customer:string --layered`    | Write a domain in layers                                |
| `./orbel make migration add_age_to_users`                | Write the next migration                                |
| `./orbel make migration idempotency`                     | Write the table that the `idempotent()` routes need     |
| `./orbel migrate`, `./orbel migrate status`              | Apply the migrations, or list them                      |
| `./orbel db seed`                                        | Fill the tables with fake rows                          |
| `./orbel routes`                                         | List the routes of every version                        |
| `./orbel openapi openapi.json`                           | Write the OpenAPI 3.1 document                          |
| `./orbel check`                                          | Run every check: the work is done when it passes        |
| `./orbel cache clear`, `./orbel cache prune`             | Empty the cache, or delete what expired                 |

A field is a `string`, `email`, `url`, `uuid`, `datetime`, `integer`, `number` or `boolean`. Add `--json` to any command for an
output that a program reads.

## The Database

The rows live in SQLite, in `storage/database.sqlite`: there is nothing to install. For PostgreSQL, MySQL or MariaDB, the
code of the domains stays the same:

1. Keep the driver of its database in `build.gradle.kts`: `runtimeOnly("org.postgresql:postgresql:42.7.15")` or
   `runtimeOnly("com.mysql:mysql-connector-j:26.10.0")`.
2. Set `DATABASE_URL` in `.env`, and write the migrations in its SQL.

| Database   | The column `id`                                      |
| ---------- | ---------------------------------------------------- |
| SQLite     | `id INTEGER PRIMARY KEY AUTOINCREMENT`               |
| PostgreSQL | `id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY` |
| MySQL      | `id BIGINT AUTO_INCREMENT PRIMARY KEY`               |

Prefer PostgreSQL for an API with `idempotent()` routes: SQLite has one writer, so every other write waits while such a
route runs. The tests run on SQLite, whatever `DATABASE_URL` says.

## In a Container

```bash
docker compose up --build
```

A first container applies the migrations, then the API answers on http://localhost:8000 with the settings of `.env`, as a user
without rights, and keeps its data in a volume. Without `.env`, it runs in production mode.

## Before Going Online

The routes that `./orbel make resource` writes are open to anyone: protect those that change something with a session, as the
skill [orbel-sessions](.ai/skills/orbel-sessions/SKILL.md) shows. Keep `APP_DEBUG=false` on a server, and set `APP_HOSTS`. Each
client may send 60 requests a minute, as `bootstrap/App.kt` says. Behind a proxy, set `TRUSTED_PROXIES`: otherwise every
client shares the limit of the proxy address. `GET /health` answers while the API runs, and `GET /ready` answers `503` while its
database is down, for a load balancer.

## Documentation

The [guide](https://github.com/orbelhq/kotlin-framework#readme) goes from an empty project to a server: the routes, the two
forms of a domain, the database, concurrent writes, sessions and tests. The skills of [`.ai/skills/`](.ai/skills) explain each
task.

## Contributing

Thank you for considering contributing to Orbel! Read the [contribution guide](CONTRIBUTING.md). Questions, bugs and ideas go
to the [issues of php-framework](https://github.com/orbelhq/php-framework/issues), whatever the language. Please respect the
[Code of Conduct](https://github.com/orbelhq/.github/blob/main/CODE_OF_CONDUCT.md), and report a security problem as the
[security policy](https://github.com/orbelhq/kotlin-framework/security/policy) says, never in a public issue.

## License

Orbel is open source software licensed under the [MIT license](LICENSE).
