# Contributing to the Orbel Kotlin skeleton

Thank you for helping. This repository is the starting point of an Orbel project: every file is an example to copy, and it
holds no framework code. The rules and the review process are those of the core: read
[its contributing guide](https://github.com/orbelhq/kotlin-framework/blob/HEAD/CONTRIBUTING.md).

- Read [AGENTS.md](AGENTS.md): it says where code goes and the limits it keeps.
- A bug goes to [orbelhq/php-framework](https://github.com/orbelhq/php-framework/issues), the tracker of every Orbel
  repository: say that the Kotlin skeleton is concerned. A feature of the framework goes to
  [the core](https://github.com/orbelhq/kotlin-framework), not here.
- Before a pull request, `./orbel check` and `sh scripts/examples.sh` pass, and `CHANGELOG.md` is updated under `Unreleased`.
- One commit, following [Conventional Commits](https://www.conventionalcommits.org/). A code owner reviews it, then it is
  merged by squash.

The skeleton needs a version of the core that Maven Central has. To try it on a core that is not released, see
[RELEASES.md of the core](https://github.com/orbelhq/kotlin-framework/blob/HEAD/RELEASES.md): the words after
`sh scripts/examples.sh` go to Gradle, `--init-script` included.
