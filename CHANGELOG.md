# Changelog

All notable changes are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Changed

- **Breaking:** Orbel finds the domains, so `bootstrap/Routes.kt` goes: a folder of `src/main/kotlin/` is served by its
  `UserRoutes.kt` or its `OrderModule.kt`. `bootstrap/App.kt` holds `configure(app)`, with what the project adds. It needs the version of
  Orbel after `0.1.0-rc.1`, whose `UPGRADE.md` says how to move a project.

## [0.1.0-rc.1] - 2026-12-27

### Added

- The first steps name the package of the project, with `./orbel package com.acme.shop`.

### Changed

- The skill `orbel-endpoint` publishes a product with `PUT /products/{id}/publication`, where its example had a verb in the
  path, and says that a path names a thing.
- In the example in layers, the folder `http/` becomes `interfaces/`, the name that Orbel asks for.
- `./orbel check` holds the role of each file of a domain: the tables stay in the service, or in `infrastructure/`. `AGENTS.md` says
  it.
- A new project uses Orbel `0.1.0-rc.1`, which bounds the connections, the queries and the memory of the API: its `UPGRADE.md`
  says what to set behind a proxy.
- `.env.example` shows `DATABASE_TIMEOUT`, `MAX_CONNECTIONS` and `DATABASE_READ_URL`, a replica read only where the code asks
  for it, and `compose.yaml` starts the API again when it stops.
- `compose.yaml` gives the API 30 seconds to end its requests before Docker kills it, instead of 10.
- The `Dockerfile` gives Java half of the memory of the container, instead of a quarter: `JAVA_OPTS` changes it.

## [0.1.0-alpha.1] - 2026-12-24

### Added

- An empty API with Orbel for Kotlin: `bootstrap/App.kt` for what every domain shares, `bootstrap/Routes.kt` for the domains of
  each version, and `Main.kt`, whose one line serves the API or runs a command.
- `./orbel`, which builds the project and runs a command of it: `./orbel make resource` writes the first domain.
- `examples/flat`, the users, with a file per role, and `examples/layered`, the orders, whose rules are pure Kotlin and which are
  placed once per `Idempotency-Key`. The CI checks both as projects.
- A `Dockerfile` and a `compose.yaml` that applies the migrations before the API starts.
- `.ai/skills/`: what an AI agent reads before each kind of work.
