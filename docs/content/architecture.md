# Architecture

Netshot is a server application with a web front end. This page gives a map of its main components before you dive into installing, administering, or extending it.

## Overview

```mermaid
graph LR
  UI[Web UI\nReact] -->|REST API| Core
  API[External integrations] -->|REST API| Core
  Core[Core server\nJava] --> DB[(PostgreSQL)]
  Core --> Drivers[Device drivers\nJavaScript]
  Core -->|SSH / Telnet / HTTP / SNMP| Devices[Network devices]
  Core -->|optional| Vault[HashiCorp Vault\nor compatible]
  Core -->|webhooks| External[External systems]
```

## Core server

The core server is a Java application. It is organized into a set of packages under `net.netshot.netshot`, each responsible for one concern. The features (`task` to `hook` below) are the sub-packages of `feature` (`feature.task`, `feature.inventory`...), named here by their short names; `api`, `platform`, `boot` and `tools` are at the top level:

- **`task`** — the task engine, and the use cases which create tasks (`TaskService`, and `DeviceCreationService` which adds a device with its discovery or initial snapshot task). `Task` and its type-specific specifications (`TaskSpec`, under `task.type`) represent scheduled or on-demand jobs — snapshots, scans, script runs, diagnostics — with support for hierarchical (parent/child) tasks. The `task.engine` sub-package runs them: `TaskManager` schedules tasks, `MasterJob` drives execution on the cluster's elected master, and `TaskJob` runs a task on a runner (by calling the `TaskHandler` of the task type, found in `task.handler`; the group tasks use `ChildTaskOrchestrator` to track their child tasks), using `TaskLockManager` (PostgreSQL advisory locks in cluster mode) so that a task never runs twice and only one task works on a given device at a time.
- **`inventory`** — the device inventory model. `inventory.device` holds `Device`, its per-access connection settings (`DeviceAccess`), `NetworkInterface` and `Module`, with the custom device attributes in `inventory.device.attribute`; `inventory.group` the device groups (`StaticDeviceGroup`, `DynamicDeviceGroup`); `inventory.config` the collected `Config`s and their attributes (`inventory.config.attribute`); `inventory.diagnostic` and `inventory.compliance` the last results of the diagnostics and of the compliance checks on the devices (with the software `ConformanceLevel` of a device); and `inventory.search` the `Finder` query engine behind device search.
- **`domain`** — the management `Domain`s, which partition the devices and scope the credential sets, with their repository and use cases.
- **`driver`** — the device driver model: `DeviceDriver` (the driver descriptor and its JavaScript runtime) with its attribute and option definitions, the `DriverRegistry` (the loaded drivers, looked up by name or description), the `DriverLoader` (reads the drivers from the user folder and the bundled ones) and the `DriverConfigParser`, which reads the SSH, Telnet and HTTP settings of the driver accesses (`driver.protocol`).
- **`access`** — network access to the devices (SSH, Telnet, HTTP, SNMP clients, the shared SSH client service `SshClientService`, and `AccessManager`, which picks the access and the credentials to use). Its `access.collector` sub-package contains the servers used to pull data off a live session or receive it (SNMP traps, syslog, SSH/SCP).
- **`credentials`** — the CLI/HTTP/SNMP/SSH account and community types (`DeviceCredentialSet` and its records), whose fields are local or Vault-backed (`platform.secret.Secret`).
- **`devicescript`** — running scripts against a device (snapshot, diagnostic, user scripts) over SSH/Telnet/HTTP/SNMP, with the helpers exposed to the scripts under `devicescript.helper`. `userscript` contains `DeviceJsScript`, the stored user-defined device script.
- **`compliance`** — the rule engine: `Policy`, `Rule` and its kinds (`SoftwareRule`, `HardwareRule`, plus config rules), and `Exemption`; the results of the rules (`CheckResult`) are in `inventory.compliance`. The rule definitions are records; the way a config rule is evaluated lives in `compliance.check` (`ComplianceChecker`, one `RuleEvaluator` per rule type behind the `RuleEvaluators` registry, and the JavaScript/Python runtimes of the script rules).
- **`diagnostic`** — diagnostic definitions (`SimpleDiagnostic`, `JavaScriptDiagnostic`, `PythonDiagnostic`). Their typed results (`DiagnosticTextResult`, `DiagnosticNumericResult`, `DiagnosticBinaryResult`, `DiagnosticLongTextResult`) are part of the device data, in `inventory.diagnostic`. How a diagnostic is handed to a device script and how its value becomes a result is in `diagnostic.run` (one `DiagnosticAdapter` per diagnostic type behind the `DiagnosticAdapters` registry).
- **`aaa`** — authentication and authorization: local users (`User`, `UiUser`), API tokens (`ApiToken`) and the password policy in `aaa.user`, the user, API token and login use cases (`UserService`, `ApiTokenService`, `LoginService`), and the RADIUS, TACACS+, and OIDC (`Oidc`) integrations in `aaa.auth`.
- **`cluster`** — high-availability support: `ClusterManager` and `ClusterMember` implement the master/runner election model described in [Clustering and High Availability](clustering-ha.md); `ClusterService` gives the REST layer the members and the mastership status.
- **`system`** — general information about the running server (`ServerInfoService`: version and session idle timeout; `ServiceHealthService`: the state, health and statistics of the services).
- **`vault`** — the optional HashiCorp Vault (or compatible) integration for externally-stored credentials: `VaultInstance`/`HashicorpVaultKv2Instance` for configured backends, `VaultClient` for the HTTP calls, `VaultManager` and `VaultTokenRefresher` for lifecycle/token-refresh, `SecretResolver` to resolve the fields of a device credential (a locally-stored value, or a Vault path) and `VaultKeyPath` for the Vault paths. See [Vault instances](user-guide/administration.md#vault-instances).
- **`hook`** — outbound webhooks: `Hook`, `WebHook`, and the `HookTrigger`s that fire them, plus the `HookService` use cases. The hooks are executed by the webhook channel in `api.webhook`, which reacts to the `TaskFinished` event of the task engine. See [Webhooks](api/webhooks.md).
- **`api`** — the API layer: `api.webhook` (the webhook channel: `HookDispatcher`, `WebHookSender` and the payload DTOs in `api.webhook.payload`), `api.rest` (the web server `RestServer`, the Jersey application, security and logging filters, exception mapper) and `api.rest.v0` (the current REST API: one package of resources, DTOs and mappers per feature), which is the only way the Web UI talks to the core server, and is also available for external integrations. See [REST API](api/rest-api.md).
- **`platform`** — technical building blocks that do not depend on the features above: `platform.database` (the connection pools, the transactions, the jOOQ set-up with the classes generated from the schema in `platform.database.schema`, the encrypted-column support `LocalSecretConverter` used for secrets stored in the database, and the Liquibase data migrators in `platform.database.migrator`), `platform.secret` (the value of a credential field, `Secret`: a `LocalSecret`, decrypted only when it is used, or a `VaultSecret` reference), `platform.crypto` (password hashing such as `Argon2idHash` and `Sha2BasedHash`, reversible encryption for stored secrets such as `Sha2AesPasswordBasedEncryptor`, password generation), `platform.tls` (HTTPS trust policies and the Bouncy Castle loader), `platform.rest` (the serialization views of the cluster wire format), `platform.event` (`DomainEvents`, a synchronous in-process publish/subscribe), `platform.config` (the configuration snapshots and the declared settings, reloaded on `HUP`), `platform.lifecycle` (the services and the `ServiceManager` which starts and stops them), `platform.concurrent` (the named thread factory of the executors), `platform.runtime` (the version of the build, the local hostname, the instrumentation the JVM gives to the agent entry point, and the `ClassScanner` which finds classes from their bytecode: the classes declaring settings, the `@V1Component` helpers of the v1 API), `platform.net` (the IPv4, IPv6 and MAC address types) and `platform.script` (the script toolbox loaded into the JavaScript and Python contexts, and the JavaScript value helpers).
- **`boot`** — the composition root, used by the entry points (`Netshot.main`, which runs the server or a tool, the tests): `Bootstrap` initializes the process, once per JVM (loads the configuration store, sets up the logging, the crypto libraries, the truststore), `Wiring` builds the long-lived objects without side effect, as module records (`CoreModule` with the `Repositories`, `TaskModule`, `InventoryModule`..., one per feature), with the `ServiceManager` of the services of the server in start order, and `Application` runs it (migrate the database schema, start the services, reload, close); `Signals` stops the services on shutdown and reloads the configuration on `HUP`. `Bootstrap.settingCatalog()` builds the catalog of the configuration settings, `LoggingSetup` sets the logging up from the configuration. See [Configuration and services](extending/backend-architecture.md#configuration-and-services).
- **`tools`** — the code of the commands of the command line other than `start` (run by `Netshot.main`, see [Command line](configuration-reference.md#command-line)): the demo data creator (`demo generate`).

The layering rules, the conventions and the way the REST layer is being restructured are described in [Backend architecture](extending/backend-architecture.md).

## Persistence

Netshot stores its inventory, configurations, compliance results, and settings in **PostgreSQL**, accessed with [jOOQ](https://www.jooq.org) through the `platform.database` package; the schema is created and upgraded by Liquibase at startup. Device credential secrets are encrypted at rest by default, or can be delegated to an external Vault instance (see above).

## Device drivers

Support for a given device platform is implemented as a **JavaScript driver** — a single script file under `src/main/resources/drivers`, loaded (and reloadable at runtime) by the core server. Drivers declare how to connect to a device, what to collect (running/startup configuration, hardware/software versions, modules, interfaces...), and expose diagnostics and script hooks. See [Device drivers](user-guide/device-drivers.md) for the concept and [Writing a new driver](extending/writing-a-driver.md) to add support for a new platform.

## Web UI

The Web UI is a React single-page application, served by the core server and talking to it exclusively through the REST API. It provides the device inventory, compliance, diagnostics, reports, tasks, and administration screens described in the [user guide](user-guide/devices.md).

## REST API

Every action available in the Web UI — and more — is exposed over the REST API, which is also the supported way to integrate Netshot with external systems (CMDBs, automation pipelines, monitoring). See [REST API](api/rest-api.md).
