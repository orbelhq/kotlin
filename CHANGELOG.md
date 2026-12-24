# Changelog

All notable changes are documented here. The format follows [Keep a Changelog](https://keepachangelog.com/en/1.1.0/)
and the project uses [Semantic Versioning](https://semver.org/).

## [Unreleased]

### Changed

- A new project uses Orbel `0.1.0-alpha.2`, whose `cache.delete` answers `false` for a value whose time is over,
  and whose log leaves every query string out.
- `.env.example` shows `DATABASE_TIMEOUT` and `MAX_CONNECTIONS`, and `compose.yaml` starts the API again when it stops.

## [0.1.0-alpha.1] - 2026-12-24

### Added

- An empty API with Orbel for Kotlin: `bootstrap/App.kt` for what every domain shares, `bootstrap/Routes.kt` for the domains of
  each version, and `Main.kt`, whose one line serves the API or runs a command.
- `./orbel`, which builds the project and runs a command of it: `./orbel make resource` writes the first domain.
- `examples/flat`, the users, with a file per role, and `examples/layered`, the orders, whose rules are pure Kotlin and which are
  placed once per `Idempotency-Key`. The CI checks both as projects.
- A `Dockerfile` and a `compose.yaml` that applies the migrations before the API starts.
- `.ai/skills/`: what an AI agent reads before each kind of work.
