# AGENTS.md

Instructions for AI coding agents working in this repository.

## Project overview

Netshot is a network configuration and compliance management application: a
Java core server, a React web UI, and JavaScript device drivers. See
[docs/content/architecture.md](docs/content/architecture.md) for the component map before
making non-trivial changes — it explains what each Java package
(`task`, `inventory`, `driver`, `access`, `compliance`, `aaa`, `cluster`, `vault`, `api`, `platform`, ...) is
responsible for.

## Repo layout

- `src/main/java/net/netshot/netshot/` — core server (Java): the features under `feature/` (`feature.inventory`, `feature.task`...; the docs name them by their short names), and the layers `platform`, `api`, `boot`, `tools` at the top level (`ArchitectureTest` rejects any other top-level package)
- `src/test/java/net/netshot/netshot/` — core server tests (JUnit 5), in the package of the code they test; shared helpers (test kind annotations, fakes, API client, contract helpers) in `testing` (see "Test layout" in [docs/content/extending/backend-architecture.md](docs/content/extending/backend-architecture.md))
- `src/main/resources/drivers/` — device drivers (JavaScript, one file per platform)
- `src/main/resources/webui/` — React + TypeScript web UI (own `package.json`)
- `docs/content/` — user/admin/developer documentation source (Markdown), built with [Zensical](docs/content/index.md); `docs/` itself also holds the Zensical/uv tooling (`docs/pyproject.toml`, `docs/uv.lock`) — keep it that way, content must stay under `docs/content/` and out of `docs/` directly, or the build breaks (Zensical copies everything under `docs_dir` verbatim, and a stray `docs/.venv` silently kills the theme asset build)
- `dev/device-simulator/`, `dev/oidc-idp/` — containers used by the Docker Compose dev stack and by driver tests
- `dev/add_devices.py` — adds the simulated devices to Netshot in the dev stack, with a diagnostic and compliance rules
- `dev/radius-server/`, `dev/tacacs-server/` — RADIUS (FreeRADIUS) and TACACS+ (tac_plus-ng) servers with test users, used by the RADIUS/TACACS+ tests (`aaa.auth`)
- `compose.dev*.yaml` — dev stacks (basic, demo data, OIDC, clustering)

## Building and running

Always use the Maven wrapper (`./mvnw`), not a system-installed `mvn` — it pins the Maven version the build expects.

- Core server compile-only sanity check: `./mvnw package` (or `./mvnw compile` for a quicker check). Requires a JDK matching the version in `pom.xml`.
- **Live testing (needed to actually exercise a change end-to-end, backend or frontend): use the Docker Compose dev stack, not a bare host process.** It builds the core from source, live-reloads the web UI, and gives you simulated devices to test against:
  ```bash
  docker compose -f compose.dev.yaml up --build
  ```
  Add `-f compose.dev.demo.yaml` for demo data (about 5000 devices, created the first time only; Docker Compose 5.3 or later), `-f compose.dev.oidc.yaml` for a local OIDC IdP, or `-f compose.dev.cluster.yaml` for two clustered nodes. UI at `https://localhost:8443/`. The `router1`/`router2`/`router3` simulated devices are added to Netshot through its API, with their domain and credentials (`admin`/`admin`, enable password `admin`), a diagnostic and examples of compliance rules, by the one-shot `add-devices` container (`dev/add_devices.py`), at each `up` (unless the default `admin`/`netshot` account was changed). `router3` is only reachable over IPv6 (its network has no IPv4). Rebuild (`--build`) after backend changes; the web UI hot-reloads on its own (the dev image doesn't embed it), and the drivers are read from the working tree (`src/main/resources/drivers`, mounted as the user drivers folder): after a driver change, reload the drivers (admin page) instead of rebuilding.
- Docs: managed with `uv` (see `docs/pyproject.toml` / `docs/uv.lock`) — use `uv run`/`uv sync` rather than bare `pip`/`venv` for anything under `docs/`.

## Tests and checks

These mirror what CI (`.github/workflows/build.yml`) enforces. **Always run the relevant ones after making a change, before calling it done** — don't leave verification to the next person:

- Changed any Java code (`src/main/java`, `src/test/java`) → run **all** of:
  - `./mvnw checkstyle:check` (style — config in `checkstyle.xml`; also catches a missing/incorrect license header)
  - A compiler warnings check, as the IDE (Eclipse / VS Code Java, i.e. ECJ) reports them: javac and CI don't flag unused variables, lambda parameters or imports, dead code, etc., but they are treated as defects. Run the ECJ batch compiler (`org.eclipse.jdt:ecj`, or the `org.eclipse.jdt.core.compiler.batch_*.jar` shipped with the VS Code Java extension) with Lombok as `-javaagent`, at the source level from `pom.xml`, with the warning set the VS Code Java extension uses (the default set plus `+redundantSuperinterface`, minus `serial` and `forbidden`; other extra `-warn` options flag things the IDE doesn't show), `-enableJavadoc` (the IDE reads the Javadoc: without it, an import used only by a `{@link}` is reported as unused) and `-d none` (writing classes into `target/` corrupts the Maven build): `java -javaagent:<lombok.jar> -jar <ecj.jar> -<level> -encoding UTF-8 -proceedOnError -enableJavadoc -d none -warn:+redundantSuperinterface -warn:-serial -warn:-forbidden -cp "target/classes:target/test-classes:<test classpath>" src/main/java src/main/jooq src/test/java`. The batch run is not exhaustive: it can miss some warnings the IDE shows (e.g. unused pattern variables in empty `case` blocks), so also review the code you touched for unused variables. Leave no new warnings (since Java 22, use `_` for unused pattern variables).
  - `./mvnw test` (Java tests). The database, REST API, contract and device simulator tests (`@DatabaseTest`, `@ApiTest`, `@ContractTest`, `@SimulatorTest`) start Testcontainers-based PostgreSQL and device simulator containers, so **Docker must be running and reachable** (the CI job mounts `/var/run/docker.sock`). For a quick loop while working, `./mvnw test -Pfast` runs only the unit and script engine tests (no Docker); still run the full `./mvnw test` before calling a change done.
  - Changed the Liquibase changelog (`src/main/resources/migration/`) → regenerate the jOOQ classes with `./mvnw -Pjooq-codegen process-test-classes` and commit `src/main/jooq` (`JooqSchemaTest` fails otherwise).
  - Every new test class needs a kind annotation from `net.netshot.netshot.testing` (`TestLayoutTest` enforces it) — see "Test layout" in [docs/content/extending/backend-architecture.md](docs/content/extending/backend-architecture.md).
- Changed any web UI code (`src/main/resources/webui/src`) → run **all** of, from `src/main/resources/webui`:
  - `npm run lint` (eslint) — on the full project this can OOM the default Node heap; if it does, `export NODE_OPTIONS="--max-old-space-size=4096"` first, and prefer the default "stylish" formatter over `-f json` for full-project runs.
  - `npm run tsx` (TypeScript type-check, no emit) — if Chakra UI theme tokens/recipes changed, regenerate typings first with `npm run chakra:typegen` and commit the resulting diff under `src/`, or the CI type-check diverges from what's committed.
  - `npm run i18n:check` (i18next-cli: keys used in the code but missing from `en.json` or `fr.json`, keys of the files used nowhere, hardcoded strings). Don't run `i18next-cli extract` without `--dry-run`: it rewrites the resource files.
  - For UI-visible changes, also do a sanity build with `npm run build` and, where practical, check the change in the running dev stack.
- Changed a device driver (`src/main/resources/drivers/*.js`) → run `./mvnw test` (exercises drivers against the simulators in `dev/device-simulator/`) in addition to the Java checks above if you touched any Java driver-support code.

## Conventions

- **License header**: every Java source file must start with the GPL header in `.license-header`; checkstyle enforces this (`Header` module) on `src/main/java` and `src/test/java` — copy it verbatim into new files, tests included.
- **Java style**: tabs for indentation, max line length 200 (see `checkstyle.xml`).
- **Web UI style**: Prettier config in `src/main/resources/webui/.prettierrc.json` (2-space indent, no semicolons, double quotes, 100 print width). Follow existing component/hook patterns under `src/main/resources/webui/src/features/`.
- **i18n**: `src/main/resources/webui/src/i18n/en.json` and `fr.json` are kept in sync — when adding/changing a UI string, update both, and remove the keys you stop using. The keys are typed from `en.json` (`src/i18n/i18next.d.ts`), so `t()` only accepts an existing key. For the checks to see every key:
  - pass `t()` a literal key; a key stored for later (`label`/`labelKey` of an option list or a config object, a returned key...) is wrapped in `tKey("...")` and typed `TranslationKey` (`src/i18n/tKey.ts`), with `{ count: 0 }` as second argument for a plural key;
  - a key built at runtime uses a variable typed with a union or an enum (``t(`task.type.${type as TaskType}`)``), or an explicit map of `tKey()` keys, never a free string;
  - plural keys have their `_one` and `_other` forms;
  - don't pass `t()` anything which isn't a key: query syntax, driver attribute titles, raw enum values.
- **Device drivers**: are plain JavaScript files under `src/main/resources/drivers/`, one per platform, loaded (and reloadable) by the core server. See [docs/content/extending/writing-a-driver.md](docs/content/extending/writing-a-driver.md) before writing or modifying one, and [docs/content/user-guide/device-drivers.md](docs/content/user-guide/device-drivers.md) for the runtime concept. Driver behavior is exercised by the `driver.*DriverTest` classes (one per simulated driver, base `WithDeviceSimulatorTest`) against the simulators in `dev/device-simulator/`. **Whenever you modify a driver file, bump its `Info.version` string** (e.g. `"4.2"` → `"4.3"`) in the same change.
- **Backend layering**: read [docs/content/extending/backend-architecture.md](docs/content/extending/backend-architecture.md) before touching the server-side structure — packages and API channels, dependency rules (`ArchitectureTest`), transactions (`Transactions`), errors (`NetshotException`/`ErrorCode`), DTO conventions, wiring (`boot.Wiring`) and the checklist for adding or changing a REST endpoint.
- **REST API**: the web UI talks to the core exclusively through the v1 API, the resources of `net.netshot.netshot.api.rest.v1` (one package per feature, served on `/api/v1` by `net.netshot.netshot.api.rest.RestServer`; conventions in [docs/content/api/rest-api-v1.md](docs/content/api/rest-api-v1.md), structure in the v1 section of the backend architecture page). Every v1 endpoint must be covered by a test (`@V1Endpoints`, `V1EndpointCoverageTest`) and follow the conventions checked by `V1ConventionSweepTest`. The UI's API types are generated from the v1 OpenAPI document: after a change of the v1 API, run `V1OpenApiSnapshotTest` with `-Dnetshot.contract.update=true`, then `npm run api:types` in the web UI, and commit both. The legacy API (`api.rest.v0`, on `/api`, off by default: `netshot.http.api.v0.enabled`) is kept unchanged for the existing integrations: don't extend it, keep its contract goldens unchanged, and add no v0 tests (see [docs/content/api/rest-api.md](docs/content/api/rest-api.md)). The tests of each API version stay in its own packages (`api.rest.vN`, `testing.api.vN`), checked by `TestLayoutTest`: see the test layout in [docs/content/extending/backend-architecture.md](docs/content/extending/backend-architecture.md).
- **Documentation**: update the relevant page(s) under `docs/content/` in the same change whenever behavior users/admins/integrators rely on changes — new or changed config options (`docs/content/configuration-reference.md`), REST endpoints (`docs/content/api/rest-api.md`), webhooks (`docs/content/api/webhooks.md`), driver-writing conventions (`docs/content/extending/writing-a-driver.md`), install/upgrade steps (`docs/content/installation/`, `docs/content/upgrading.md`), or user-facing features (`docs/content/user-guide/`). Don't leave docs stale for the sake of a smaller diff.

## Commit style

History uses Conventional Commits, `type(scope): :emoji: summary`, e.g.:

```
feat(web): :lipstick: rework the clustering view
fix(driver): :package: fix backward compatibility for drivers with options
test(driver): :white_check_mark: update the driver tests to use simulator containers
build(core): :hammer: refactor dev Compose files
docs: :memo: update documentation
```

The gitmoji is optional but preferred when the type already implies a natural one (`:sparkles:` for a new feature, `:bug:`/`:package:` for a fix, `:zap:`/`:fire:` for perf, `:art:` for style, `:white_check_mark:`/`:bricks:` for tests, `:memo:` for docs, `:hammer:`/`:arrow_up:`/`:truck:` for build, `:rewind:` for revert...) — don't force one otherwise.

**Types** (in order of frequency in history): `feat`, `fix`, `refactor`, `build`, `perf`, `style`, `test`, `chore`, `revert`, `docs`, `ci`.

**Scopes** — use one of the following, matching the area actually touched; omit the scope entirely (`type: summary`, no parens) for changes that don't fit one of these (e.g. repo-wide docs or chores):

- `web` — web UI (`src/main/resources/webui`)
- `core` — core server Java code, excluding drivers/db/api specifics below
- `driver` — device drivers (`src/main/resources/drivers`)
- `db` — persistence/schema/migrations
- `api` — REST API surface specifically
- `docs` — documentation site (`docs/`)
- `deps` — dependency bumps

Match this format for new commits unless told otherwise.
