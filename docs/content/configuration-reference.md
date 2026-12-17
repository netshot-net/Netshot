# Configuration file (netshot.conf) reference

Netshot's global settings are configured in a file called `netshot.conf`. On startup, Netshot looks for this file in the current directory, then in `/etc/netshot.conf`. Netshot won't start if no such file is found.

Each line has the form:

```
parameter = value
```

Lines starting with `#` are ignored.

Netshot reloads its configuration when it receives a `HUP` signal (e.g. `systemctl reload netshot`). The **Reload** column of the tables below tells whether a parameter is applied by such a reload (**Yes**), or only at the next start of Netshot (**Restart**; Netshot logs a warning when such a parameter is changed by a reload). If the configuration can't be read on a reload (no readable configuration file, unreadable secret file), Netshot logs an error and keeps its current configuration. A reload reads the configuration file Netshot was started with (`-c` option, or the first readable one of `netshot.conf` and `/etc/netshot.conf`). A `HUP` signal received while Netshot starts reloads the configuration too (the services already started apply it, the next ones read it when they start). If Netshot is started with `nohup` (or with `HUP` ignored by another way), it can't receive the signal: Netshot logs a warning at startup, and the configuration is only applied at the next start.

A warning is logged for each `netshot.*` parameter (or `NETSHOT_*` environment variable) which doesn't match any known parameter, typically a typo.

Some parameters define the items of a numbered list, with `N` in their name: the RADIUS servers (`netshot.aaa.radiusN.*`), the TACACS+ servers (`netshot.aaa.tacacsN.*`) and the remote Syslog destinations (`netshot.log.syslogN.*`). `N` is a number starting at `1`, without leading zero (`radius1`, `radius2`, ...). The number of items isn't limited, and the numbers don't need to follow each other: they only give the order of the items. An item is defined by its main parameter (the IP address of a server, the host of a Syslog destination): when it isn't set, or is empty, the other parameters of the item are ignored, with a warning at startup and on each reload. Setting the main parameter alone to an empty value (e.g. with an environment variable) disables an item, without warning.

A renamed parameter is still read under its former name (when the new one isn't set), with a warning at startup and on each reload telling the new name: `netshot.db.driver_class` (now `netshot.db.driverclass`), `netshot.db.encryptionPassword` (now `netshot.db.encryptionpassword`), `netshot.syslog.disabled` (now `netshot.syslog.enabled`, inverted) and `netshot.snmptrap.disabled` (now `netshot.snmptrap.enabled`, inverted).

Every parameter can also be passed as an environment variable: replace `.` with `_` and upper-case it. For example, `netshot.log.file` becomes `NETSHOT_LOG_FILE`. The environment variables take precedence over the configuration file. To ignore them (e.g. when the environment of the process can't be controlled), start Netshot with the `-E` (`--ignore-env`) [global option](#command-line).

## Command line

```
java -jar netshot.jar [-c <file>] [-E] [command] [options]
```

The global options come first, then the command, `start` if none is given (`demo` is a group of commands: its command follows it, e.g. `demo generate`), then the options of the command:

| Command | Description |
|---|---|
| `start` | Starts the Netshot server (the default: `java -jar netshot.jar -c /etc/netshot.conf` starts the server). |
| `version` | Prints the version of Netshot, then exits. |
| `demo generate` | Fills the database with demo data (domains, about 5000 devices with configurations, groups, a diagnostic), then exits. It updates the database schema first, and refuses to run if the database already has a domain, unless `--force` is given. For tests and demos only. |

Global options (before the command):

* `-c <file>` (or `--config <file>`): the configuration file, by default `netshot.conf` in the current directory, then `/etc/netshot.conf`, e.g. `java -jar netshot.jar -c /etc/netshot.conf demo generate`.
* `-E` (or `--ignore-env`): ignores the `NETSHOT_*` environment variables (including the `NETSHOT_*_FILE` secret file variables): the configuration comes from the configuration file only, at startup and on each reload. The variables stay in the environment of the process (visible e.g. to user-written Python scripts if `netshot.python.allowallaccess` is enabled).

Options of the commands:

* `-h` (or `--help`, any command, and without command): prints the help of the command (e.g. `java -jar netshot.jar demo generate -h`), and exits. The help without command lists the commands.
* `--force` (`demo generate` only): creates the demo data even if the database already has domains. The demo data are created in a single transaction: if one of their names is already taken (the domains `Domain 1` to `Domain 3`, the group `All`, the diagnostic `Reload reason`, e.g. when the demo data are already loaded), nothing is created.

The exit code is `0` on success, `1` if the command fails (e.g. the server can't start), `2` if the command line is invalid (unknown command or option, the usage is printed).

In a container, run the commands in the Netshot container, e.g. `docker compose exec netshot java -jar /usr/local/netshot/netshot.jar demo generate` (the `NETSHOT_*` environment variables of the container apply). The commands must be run with `java -jar` (not with `java -cp netshot.jar <class>`): Netshot needs the Java agent the jar declares.

## Secrets in files

Secret parameters can be read from a file instead of being set inline: set the parameter name followed by `.file` (or `_FILE` for the environment variable) to the path of the file containing the secret. For example, `NETSHOT_DB_PASSWORD_FILE=/run/secrets/db_password` makes Netshot read the database password from `/run/secrets/db_password`. This is the recommended way to pass secrets to a container (Docker/Compose secrets, Kubernetes secrets mounted as files).

!!! warning
    Prefer secret files over environment variables: the environment of the Netshot process is visible to anyone who can inspect the process or the container, and to user-written Python scripts if `netshot.python.allowallaccess` is enabled (or with Netshot versions older than 0.25.1).

This applies to the following parameters:

* `netshot.db.url`, `netshot.db.readurl`, `netshot.db.username`, `netshot.db.password`, `netshot.db.encryptionpassword`
* `netshot.http.ssl.keystore.pass`
* `netshot.snmptrap.community`, `netshot.snmptrap.user`
* `netshot.aaa.radiusN.secret`, `netshot.aaa.tacacsN.secret`, `netshot.aaa.oidc.clientsecret`

Rules:

* The file takes precedence over the inline parameter. A warning is logged if the parameter is also set as an environment variable, which should then be removed.
* The whole file content is used as the secret, except trailing line breaks.
* If the file is set but can't be read, is empty, or is larger than 64 KB, Netshot fails to start, or keeps its current configuration on a reload (it doesn't fall back to the inline value or to the default value).
* Secrets are read again on each reload, like the other parameters: a changed secret is applied by a reload if its parameter is reloadable (see the **Reload** column).

## Logging

| Parameter | Description | Reload |
|---|---|---|
| `netshot.log.file` | Location of the main log file. Use `CONSOLE` to log to stdout instead (useful for debugging or container deployments). Default: `netshot.log` in the current directory. | Yes |
| `netshot.log.maxsize` | Maximum size (MB) of the log file before rotation. Default: `2`. | Yes |
| `netshot.log.count` | Number of rotated log files to keep. Default: `5`. | Yes |
| `netshot.log.level` | Global log level: `OFF`, `ERROR`, `WARN`, `INFO`, `DEBUG`, `TRACE`, `ALL`. Default: `WARN`. | Yes |
| `netshot.log.class.<ClassName>` | Overrides the log level for a specific class or package logger, e.g. `netshot.log.class.org.apache.sshd = DEBUG`. Only read from the configuration file, not from environment variables. An invalid level is reported as an error and leaves the logger level unchanged. | Yes |
| `netshot.log.audit.file` | Enables audit logging (authentication, authorization) to the given file. Also requires `netshot.log.audit.level`. | Yes |
| `netshot.log.audit.level` | Log level for audit messages. | Yes |
| `netshot.log.audit.count` | Number of rotated audit log files to keep. Default: `5`. | Yes |
| `netshot.log.audit.maxsize` | Maximum size (MB) of the audit log file before rotation. Default: `2`. | Yes |
| `netshot.log.syslogN.host` | Enables remote Syslog logging to the given host. Use other numbers (`syslog1`, `syslog2`, ...) for more destinations, see the numbered parameters at the top of this page. | Yes |
| `netshot.log.syslogN.port` | Remote Syslog port. | Yes |
| `netshot.log.syslogN.facility` | Remote Syslog facility. | Yes |

## Database

| Parameter | Description | Reload |
|---|---|---|
| `netshot.db.url` | JDBC URI of the database, e.g. `jdbc:postgresql://localhost:5432/netshot01?sslmode=disable`. | Restart |
| `netshot.db.username` | Database username. | Restart |
| `netshot.db.password` | Database password. | Restart |
| `netshot.db.encryptionpassword` | Password used to encrypt sensitive data (such as device credentials) stored in the database. Default: `NETSHOT` — **change this in production**. | Restart |
| `netshot.db.encryptionpassword.required` | Set to `true` to prevent Netshot from starting if `netshot.db.encryptionpassword` isn't set (instead of using the default value). Enabled in the container image. Default: `false`. | Restart |
| `netshot.db.readurl` | JDBC URI of a secondary, read-only database. See [Clustering and High Availability](clustering-ha.md). | Restart |
| `netshot.db.driverclass` | JDBC driver class. Default: `org.postgresql.Driver`. | Restart |

Netshot opens its PostgreSQL sessions without JIT compilation (`jit=off`, given to the JDBC driver as the `options` connection parameter, `-c jit=off`): its queries are short, and compiling the plans of its large generated statements (device searches, dynamic groups) took longer than running them. An `options` parameter in `netshot.db.url` (e.g. `?options=-c%20jit%3Don`) replaces it. If a connection pooler such as PgBouncer sits between Netshot and PostgreSQL, it must accept the `options` startup parameter (or ignore it, with PgBouncer's `ignore_startup_parameters = options`).

Advanced connection pool tuning (see the [c3p0 documentation](https://www.mchange.com/projects/c3p0/#configuration) for details):

| Parameter | Default | Reload |
|---|---|---|
| `netshot.db.pooler.minpoolsize` | `5` | Restart |
| `netshot.db.pooler.maxpoolsize` | `50` | Restart |
| `netshot.db.pooler.maxstatements` | `50` | Restart |
| `netshot.db.pooler.maxidletimeout` | `1800` | Restart |
| `netshot.db.pooler.maxconnectionage` | `0` | Restart |
| `netshot.db.pooler.testconnectiononcheckout` | `true` | Restart |
| `netshot.db.pooler.testconnectiononcheckin` | `false` | Restart |
| `netshot.db.pooler.idleconnectiontestperiod` | `0` | Restart |
| `netshot.db.pooler.connectionisvalidtimeout` | `0` | Restart |
| `netshot.db.pooler.unreturnedconnectiontimeout` | `1800` | Restart |
| `netshot.db.pooler.checkouttimeout` | `0` (ms to wait for a free connection when the pool is exhausted, `0` = wait indefinitely) | Restart |
| `netshot.db.pooler.system.minpoolsize` | `1` | Restart |
| `netshot.db.pooler.system.maxpoolsize` | `5` | Restart |

A running device task (snapshot, diagnostics, script) holds a connection of the main pool for most of its execution, so `netshot.db.pooler.maxpoolsize` must comfortably exceed `netshot.tasks.threadcount` (at least 10 more; Netshot logs a warning at startup otherwise). The `system` pool is a small, separate pool used for task dispatch and cluster bookkeeping, so that these can't be starved by running tasks. Make sure the total number of connections (each Netshot instance: main pool + system pool + 2, plus the read-only pool if configured) stays below PostgreSQL's `max_connections`.

## Embedded HTTP server

| Parameter | Description | Reload |
|---|---|---|
| `netshot.http.enabled` | Enables the embedded HTTP(S) server (the Web UI/REST API listener). Default: `true`. | Restart |
| `netshot.http.ssl.enabled` | Enables HTTPS (vs plain HTTP). Default: `true`. | Restart |
| `netshot.http.ssl.keystore.file` | Path to the keystore holding the HTTPS certificate. Default: `netshot.jks` in the current directory — required when SSL is enabled. | Restart |
| `netshot.http.ssl.keystore.pass` | Password of the HTTPS keystore. Default: `netshotpass`. | Restart |
| `netshot.http.baseurl` | Base URL Netshot advertises itself as, e.g. behind a reverse proxy. Default: `http://localhost:8443` (SSL) or `http://localhost:8080` (plain). | Restart |
| `netshot.http.baseport` | TCP port of the embedded server. Default: `8443`. | Restart |
| `netshot.http.staticpath` | URL path under which the Web UI static assets are served. Default: `/`. | Restart |
| `netshot.http.apipath` | URL path under which the REST API is served (the v1 API is served under `<apipath>/v1`). Default: `/api`. | Restart |
| `netshot.http.api.v0.enabled` | Serves the [legacy REST API](api/rest-api.md) (v0, under `netshot.http.apipath`), for the existing integrations; the Web UI uses the [v1 API](api/rest-api-v1.md). Default: `false`. | Restart |
| `netshot.http.api.pagesize.default` | Number of items of a page of a v1 API list when the request gives no `limit`. Default: `100`. | Yes |
| `netshot.http.api.export.maxrows` | Maximum number of rows of a list exported as CSV or Excel by the v1 API (an export isn't paginated; a larger one is refused with a 400 error). Default: `100000` (1 to 5000000). | Yes |
| `netshot.http.trustxforwardedfor` | Trust the `X-Forwarded-For` header to log the real client IP (used in AAA audit) when behind a proxy. Default: `false`. | Yes |
| `netshot.http.sessioncookiename` | Name of the session cookie. | Restart |
| `netshot.http.securecookie` | Sets the `Secure` flag on the session cookie, so that browsers only send it over HTTPS. Default: `true` if `netshot.http.ssl.enabled` or `netshot.http.trustxforwardedfor` is enabled (Netshot serving HTTPS, or behind a reverse proxy, expected to serve HTTPS), `false` otherwise. Set to `false` if users access Netshot over plain HTTP through a reverse proxy, otherwise browsers won't keep the session. | Restart |

## SSL / TLS

| Parameter | Description | Reload |
|---|---|---|
| `netshot.ssl.truststore.file` | Path to an additional Java truststore to use, e.g. to trust an internal CA when Netshot makes outbound HTTPS calls (Vault, webhooks, device HTTPS access). | Restart |

## Syslog server

The embedded Syslog server listens for messages that indicate a device configuration may have changed.

| Parameter | Description | Reload |
|---|---|---|
| `netshot.syslog.port` | UDP port to listen on. Default: `514` (requires root on Linux). | Yes |
| `netshot.syslog.listenaddress` | IP address to bind to. Default: `0.0.0.0` (every IPv4 and IPv6 address of the host). | Yes |
| `netshot.syslog.enabled` | Enables the embedded Syslog server. Default: `true`. Formerly `netshot.syslog.disabled` (inverted), still read. | Yes |

To avoid running as root, listen on a high port (e.g. `1514`) and redirect with `iptables`, as described in the [installation guide](installation/linux.md).

## SNMP trap receiver

The embedded SNMP trap receiver listens for traps that indicate a device configuration may have changed.

| Parameter | Description | Reload |
|---|---|---|
| `netshot.snmptrap.port` | UDP port to listen on. Default: `162` (requires root on Linux). | Yes |
| `netshot.snmptrap.listenaddress` | IP address to bind to. Default: `0.0.0.0` (every IPv4 and IPv6 address of the host). | Yes |
| `netshot.snmptrap.community` | SNMP community (or space-separated list of communities) accepted from devices. No SNMP v1/v2c trap is accepted unless set. | Yes |
| `netshot.snmptrap.engineid` | SNMP engine ID, as hexadecimal bytes separated by colons (e.g. `80:00:1f:88:80:...`). Default: auto-generated at startup. | Yes |
| `netshot.snmptrap.user` | SNMPv3 user(s) allowed to send traps, space-separated for multiple entries. Format: `username protocols [authkey] [privkey]`, where `protocols` is a pipe-separated list of auth (`MD5`, `SHA`, `HMAC128SHA224`, `HMAC192SHA256`, `HMAC256SHA384`, `HMAC384SHA512`) and privacy (`DES`, `3DES`, `AES128`, `AES192`, `AES256`) protocols. No SNMPv3 user is defined by default. | Yes |
| `netshot.snmptrap.threadcount` | Number of worker threads processing incoming traps. Default: `2`. | Yes |
| `netshot.snmptrap.enabled` | Enables the embedded SNMP trap receiver. Default: `true`. Formerly `netshot.snmptrap.disabled` (inverted), still read. | Yes |

As with Syslog, listen on a high port and redirect with `iptables` to avoid running as root.

## Embedded SSH server

Netshot embeds an SSH server, primarily so managed devices can push their backup archive to Netshot over SCP or SFTP (e.g. Fortinet FortiManager/FortiAnalyzer).

| Parameter | Description | Reload |
|---|---|---|
| `netshot.sshserver.enabled` | Enables the embedded SSH server. Default: `true`. | Restart |
| `netshot.sshserver.sftp.enabled` | Enables the SFTP server (requires the SSH server). Default: `true`. | Restart |
| `netshot.sshserver.scp.enabled` | Enables the SCP server (requires the SSH server). Default: `true`. | Restart |
| `netshot.sshserver.port` | TCP port to listen on. Default: `2022`. | Restart |
| `netshot.sshserver.externalport` | External TCP port as seen by managed devices, if different from `.port` (e.g. behind NAT). Defaults to `.port`. | Restart |
| `netshot.sshserver.listenaddress` | IP address to bind to. Default: `0.0.0.0` (every IPv4 and IPv6 address of the host). | Restart |
| `netshot.sshserver.hostkeypath` | Path to persist SSH host keys. Defaults to the system temp folder (keys regenerate on reboot) — set this explicitly in production so device-side host key pinning stays valid across restarts. | Restart |
| `netshot.sshserver.maxconcurrentsessions` | Maximum concurrent SSH server sessions. Default: `10`. | Restart |
| `netshot.sshserver.kexalgorithms` | Comma-separated list of key exchange algorithms. | Restart |
| `netshot.sshserver.hostkeyalgorithms` | Comma-separated list of host key algorithms. | Restart |
| `netshot.sshserver.ciphers` | Comma-separated list of ciphers. | Restart |
| `netshot.sshserver.macs` | Comma-separated list of MAC algorithms. | Restart |
| `netshot.sshserver.compressionalgorithms` | Comma-separated list of compression algorithms. | Restart |

Some devices (e.g. Cisco ISE) require the server on TCP/22. To avoid binding the reserved port directly or conflicting with the system's own OpenSSH server, listen on a high port and redirect with `iptables`:

```
netshot.sshserver.port = 11022
netshot.sshserver.externalport = 22
```

```bash
iptables -t nat -A PREROUTING -p tcp --dport 22 -j REDIRECT --to-port 11022 -s 10.255.255.0/24
```

## User authentication

Local authentication / password policy:

| Parameter | Description | Reload |
|---|---|---|
| `netshot.aaa.passwordpolicy.maxhistory` | Number of previous password hashes kept per user, to prevent reuse. | Yes |
| `netshot.aaa.passwordpolicy.maxduration` | Days before a local user must change their password. | Yes |
| `netshot.aaa.passwordpolicy.mintotalchars` | Minimum password length. | Yes |
| `netshot.aaa.passwordpolicy.minspecialchars` | Minimum number of special characters (`` !"#$%&'()*+,-./:;<=>?@\[\]^_{}|~ ``). | Yes |
| `netshot.aaa.passwordpolicy.minnumericalchars` | Minimum number of digits. | Yes |
| `netshot.aaa.passwordpolicy.minlowercasechars` | Minimum number of lower-case letters. | Yes |
| `netshot.aaa.passwordpolicy.minuppercasechars` | Minimum number of upper-case letters. | Yes |

RADIUS authentication:

| Parameter | Description | Reload |
|---|---|---|
| `netshot.aaa.radiusN.ip`, `.authport`, `.acctport`, `.secret` | Defines RADIUS server `N` (`radius1`, `radius2`, ..., without limit). The servers are first tried in the order of their numbers; after a failover, the server which answered is tried first. Ports default to `1812` (authentication) and `1813` (accounting). | Yes |
| `netshot.aaa.radiusN.timeout` | Timeout (seconds) for that server. Default: `5`. | Yes |
| `netshot.aaa.radius.method` | Auth method: `mschapv2` (default), `pap`, `chap`, `eap-md5`, or `eap-mschapv2`. | Yes |
| `netshot.aaa.radius.nasidentifier` | NAS-Identifier attribute added to requests. Unset by default. | Yes |

TACACS+ authentication:

| Parameter | Description | Reload |
|---|---|---|
| `netshot.aaa.tacacsN.ip`, `.port`, `.secret` | Defines TACACS+ server `N` (`tacacs1`, `tacacs2`, ..., without limit), listed in the order of their numbers. Port defaults to `49`. Authentication always uses the ASCII method. | Yes |
| `netshot.aaa.tacacs.timeout` | Timeout (seconds) for TACACS+ requests. Default: `5`. | Yes |
| `netshot.aaa.tacacs.accounting` | Logs all write requests as TACACS+ accounting messages. | Yes |
| `netshot.aaa.tacacs.role.attributename` | Name of the server-returned attribute holding the user's role. | Yes |
| `netshot.aaa.tacacs.role.readonlyrole` | Role value that maps to the Read-only permission level. Default: `read-only`. | Yes |
| `netshot.aaa.tacacs.role.operatorrole` | Role value that maps to the Operator permission level. Default: `operator`. | Yes |
| `netshot.aaa.tacacs.role.readwriterole` | Role value that maps to the Read-write permission level. Default: `read-write`. | Yes |
| `netshot.aaa.tacacs.role.executereadwriterole` | Role value that maps to the Execute-scripts permission level. Default: `execute-read-write`. | Yes |
| `netshot.aaa.tacacs.role.adminrole` | Role value that maps to the Admin permission level. Default: `admin`. | Yes |

Single Sign-On / OIDC authentication — see [Single Sign-On (OIDC)](user-guide/administration.md#single-sign-on-oidc) for the full setup walkthrough:

| Parameter | Description | Reload |
|---|---|---|
| `netshot.aaa.oidc.idp.url` | URL of the OIDC Identity Provider. | Yes |
| `netshot.aaa.oidc.clientid` | OIDC client ID. With the client secret, enables the OIDC login (SSO) of the Web UI; without them, the IdP can still be used for the JWT access tokens of the API only (`netshot.aaa.oidc.jwt.enabled`). | Yes |
| `netshot.aaa.oidc.clientsecret` | OIDC client secret. | Yes |
| `netshot.aaa.oidc.usernameclaimname` | ID token claim used as the Netshot username. | Yes |
| `netshot.aaa.oidc.role.defaultlevel` | Default permission level for an OIDC user when no role claim is present. | Yes |
| `netshot.aaa.oidc.role.claimname` | Name of the ID token claim carrying the user's role. | Yes |
| `netshot.aaa.oidc.role.readonlyrole` | Role claim value that maps to the Read-only permission level. Default: `read-only`. | Yes |
| `netshot.aaa.oidc.role.operatorrole` | Role claim value that maps to the Operator permission level. Default: `operator`. | Yes |
| `netshot.aaa.oidc.role.readwriterole` | Role claim value that maps to the Read-write permission level. Default: `read-write`. | Yes |
| `netshot.aaa.oidc.role.executereadwriterole` | Role claim value that maps to the Execute-scripts permission level. Default: `execute-read-write`. | Yes |
| `netshot.aaa.oidc.role.adminrole` | Role claim value that maps to the Admin permission level. Default: `admin`. | Yes |
| `netshot.aaa.oidc.idp.refreshinterval` | How often (ms) Netshot refreshes the IdP's published metadata/keys. Default: `43200000` (12h). | Yes |
| `netshot.aaa.oidc.idp.retryinterval` | Retry interval (ms) after a failed metadata fetch. Default: `30000`. | Yes |
| `netshot.aaa.oidc.jwt.enabled` | Accepts the JWT access tokens issued by the OIDC IdP on the REST API (`Authorization: Bearer <token>`), for instance obtained by a script with the client credentials grant: the signature (keys published by the IdP), the issuer, the audience and the expiration are checked, the username and the permission level are read from the same claims as an OIDC login (the username claim falls back to `sub`). Default: `false`. | Yes |
| `netshot.aaa.oidc.jwt.audience` | Audience (`aud` claim) the JWT access tokens must be issued for. Default: the OIDC client ID; required when no client is configured (JWT only, without SSO), the tokens are refused otherwise. | Yes |

Other:

| Parameter | Description | Reload |
|---|---|---|
| `netshot.aaa.maxidletime` | Idle time (seconds) before a logged-in user is disconnected. Default: `1800`. | Yes |

## Vault integration

Optional integration with a HashiCorp Vault-compatible backend for externally-stored device credentials — see [Vault instances](user-guide/administration.md#vault-instances) for how to configure a Vault instance and point credentials at it. These settings tune the client behavior; Vault instance connection details (URL, auth method, mount paths) are configured through the Web UI, not `netshot.conf`.

| Parameter | Description | Reload |
|---|---|---|
| `netshot.vault.token.renewmarginms` | How long (ms) before expiry Netshot renews a Vault auth token, at most half the token's lease (a token without lease is kept until Vault refuses it). Default: `30000`. | Yes |
| `netshot.vault.secret.cachettlms` | How long (ms) a secret fetched from Vault is cached before being re-fetched. Default: `60000`. | Yes |
| `netshot.vault.http.connecttimeoutms` | HTTP connect timeout (ms) for calls to Vault, and to the identity provider issuing the JWT (JWT authentication). Default: `5000`. | Yes |
| `netshot.vault.http.readtimeoutms` | HTTP read timeout (ms) for calls to Vault, and to the identity provider issuing the JWT (JWT authentication). Default: `10000`. | Yes |
| `netshot.vault.token.refreshpollintervalseconds` | How often (seconds) the background daemon checks whether Vault auth tokens need renewing. Default: `60` (minimum `5`). | Yes |

## Device drivers

| Parameter | Description | Reload |
|---|---|---|
| `netshot.drivers.path` | Extra directory to load [device drivers](user-guide/device-drivers.md) from, in addition to the embedded ones. If it doesn't exist, no extra driver is loaded (logged at `INFO`). | Yes |

## Snapshots

| Parameter | Description | Reload |
|---|---|---|
| `netshot.snapshots.dump` | Directory to save a copy of each device configuration after every snapshot, in a file named after the device (path separators in the name are replaced by `_`). No dump is written unless set. | Yes |
| `netshot.snapshots.auto.interval` | Minutes to wait after a detected change before triggering an automatic snapshot. Default: `10`. | Yes |
| `netshot.snapshots.auto.anyip` | Match a device by any of its known IP addresses (not just management IPs) when identifying the source of a trap/Syslog message. Disabled by default. | Yes |
| `netshot.snapshots.binary.path` | Directory to save binary file extracts from devices, for drivers that support this. | Yes |

## Tasks

| Parameter | Description | Reload |
|---|---|---|
| `netshot.tasks.threadcount` | Number of tasks that can run concurrently. Default: `10`. Keep it well below `netshot.db.pooler.maxpoolsize` (see [Database](#database)). | Restart |
| `netshot.tasks.devicelock.pollintervalms` | Interval (ms) at which a task waiting for its turn on a device checks whether the device is free. Default: `3000`. | Yes |
| `netshot.tasks.sequentialpollintervalms` | Interval (ms) at which a group task running its devices sequentially checks whether the current device task has finished. Default: `3000` (range `500`–`60000`). | Yes |
| `netshot.shutdown.timeout` | Max time (seconds) Netshot waits, when it stops (`SIGTERM`, e.g. `systemctl stop` or `docker stop`), for the running tasks to end; the tasks still running after it are marked as failed (the next occurrence of a repeating task is scheduled; a group task resumes at the next start, see [Tasks](user-guide/tasks.md#interrupted-tasks)). Default: `20`. Keep it below the stop timeout of the service manager (Docker: 10 s by default, see `stop_grace_period`; Kubernetes: `terminationGracePeriodSeconds`, 30 s by default; systemd: `TimeoutStopSec`, 90 s by default). | Yes |

## CLI (SSH / Telnet) connections to devices

| Parameter | Description | Reload |
|---|---|---|
| `netshot.cli.telnet.connectiontimeout` | Max time (ms) to establish a Telnet session. | Yes |
| `netshot.cli.telnet.receivetimeout` | Max time (ms) to wait for data on a Telnet session. | Yes |
| `netshot.cli.telnet.commandtimeout` | Max time (ms) to wait for a command's output over Telnet. | Yes |
| `netshot.cli.ssh.connectiontimeout` | Max time (ms) to establish an SSH session, and for the device to complete the authentication. A device which doesn't answer in time is reported as unreachable ("Unable to connect"), not as rejecting the credentials, and the other credential sets of the access aren't tried. | Yes |
| `netshot.cli.ssh.receivetimeout` | Max time (ms) to wait for data on an SSH session, also between two reads of an SCP download (a device which doesn't answer the `scp` command). | Yes |
| `netshot.cli.ssh.commandtimeout` | Max time (ms) to wait for a command's output over SSH. | Yes |
| `netshot.cli.ssh.kexalgorithms` | Comma-separated key exchange algorithms for device SSH connections. Default: `curve25519-sha256, curve25519-sha256@libssh.org, ecdh-sha2-nistp256, ecdh-sha2-nistp384, ecdh-sha2-nistp521, diffie-hellman-group18-sha512, diffie-hellman-group16-sha512, diffie-hellman-group14-sha256, diffie-hellman-group14-sha1, diffie-hellman-group-exchange-sha256, diffie-hellman-group-exchange-sha1, diffie-hellman-group1-sha1`. | Yes |
| `netshot.cli.ssh.hostkeyalgorithms` | Comma-separated host key algorithms for device SSH connections. | Yes |
| `netshot.cli.ssh.ciphers` | Comma-separated ciphers for device SSH connections. | Yes |
| `netshot.cli.ssh.macs` | Comma-separated MAC algorithms for device SSH connections. | Yes |
| `netshot.cli.ssh.compressionalgorithms` | Comma-separated compression algorithms for device SSH connections. | Yes |
| `netshot.cli.ssh.rekeytimelimit` | Re-key device SSH sessions after this time (ms). Default: `3600000` (1h). `0` disables this limit. | Yes |
| `netshot.cli.ssh.rekeydatalimit` | Re-key device SSH sessions after this amount of data (bytes). Default: `1073741824` (1 GiB). `0` disables this limit. | Yes |
| `netshot.cli.ssh.rekeyblockslimit` | Re-key device SSH sessions after this number of cipher blocks. Default: `0` (no limit). | Yes |
| `netshot.cli.ssh.rekeypacketslimit` | Re-key device SSH sessions after this number of packets. Default: `2147483648` (2³¹). `0` disables this limit. | Yes |

## HTTP connections to devices

| Parameter | Description | Reload |
|---|---|---|
| `netshot.httpclient.connectiontimeout` | Max time (ms) to establish the connection to a device's HTTP(S) API. Default: `5000`. | Yes |
| `netshot.httpclient.receivetimeout` | Max time (ms) to wait for data from a device's HTTP(S) API (between two reads, not for the whole response). Default: `60000`. | Yes |

## SNMP requests to devices

Used by the device type discovery and by the drivers' SNMP requests (SNMPv1, v2c and v3).

| Parameter | Description | Reload |
|---|---|---|
| `netshot.snmp.timeout` | Max time (ms) to wait for the response to an SNMP request, before sending it again. Default: `1500`. | Yes |
| `netshot.snmp.retries` | Number of times an SNMP request without response is sent again (`0` to `100`). Default: `2`. | Yes |

## JavaScript VM

| Parameter | Description | Reload |
|---|---|---|
| `netshot.javascript.maxexecutiontime` | Max time (ms) a JavaScript compliance rule may run. Default: `60000`. | Yes |

## Python VM

These options apply to Python compliance rules (not to Python diagnostics). To use additional packages, see [Python virtualenv for additional packages](extending/python-virtualenv.md).

| Parameter | Description | Reload |
|---|---|---|
| `netshot.python.virtualenv` | Path to the (Graal) Python virtual environment. | Yes |
| `netshot.python.maxexecutiontime` | Max time (ms) a Python compliance rule may run. Default: `60000`. | Yes |
| `netshot.python.allowallaccess` | Allow all types of host access from Python scripts. **Insecure** — off by default. | Yes |
| `netshot.python.filesystemfilter` | Set to `false` to disable filesystem access restrictions for Python scripts. **Insecure** — restrictions are on by default (read-only access to the GraalPy libraries, the virtualenv, and system-wide `/proc` entries, but not to the Netshot process's own `/proc` entries; the other files can't be listed, and their existence, size, dates and link targets aren't visible either). | Yes |
| `netshot.python.allowcreateprocess` | Allow Python scripts to spawn OS processes. **Insecure** — off by default. | Yes |
| `netshot.python.allowcreatethread` | Allow Python scripts to create threads (needed by some packages, see [Python virtualenv](extending/python-virtualenv.md#troubleshooting)). **Insecure** — off by default. | Yes |
| `netshot.python.allowhostfileaccess` | Allow Python scripts to access the host filesystem. **Insecure** — off by default. | Yes |
| `netshot.python.allowhostsocketaccess` | Allow Python scripts to open host sockets. **Insecure** — off by default. | Yes |
| `netshot.python.allownativeaccess` | Allow Python scripts native access. **Insecure** — off by default. | Yes |

## Cryptographic libraries

| Parameter | Description | Reload |
|---|---|---|
| `netshot.cryptolibs.load` | Loads additional embedded crypto libraries (Bouncy Castle) needed for certain device SSH algorithms. Default: `true`. | Restart |
| `netshot.cryptolibs.tmppath` | Temporary directory used to extract those libraries at startup. | Restart |

## Clustering

See [Clustering and High Availability](clustering-ha.md) for the full model.

| Parameter | Description | Reload |
|---|---|---|
| `netshot.cluster.enabled` | Enables clustering mode. Default: `false`. | Restart |
| `netshot.cluster.id` | Statically assigns this instance's cluster member ID (20 lowercase letters/digits). Recommended when clustering is enabled. Without it, the ID is generated from the main MAC address and the HTTP port (or randomly, if no MAC address is available). | Restart |
| `netshot.cluster.master.priority` | Priority to become cluster master (higher wins). | Restart |
| `netshot.cluster.runner.priority` | Priority to be selected as a task runner (higher wins). | Restart |
| `netshot.cluster.runner.weight` | Relative weight for task distribution once selected as a runner. | Restart |
| `netshot.cluster.domainipoverride` | Overrides the domain IP address advertised by this node (e.g. for the embedded SSH server), formatted as `real_ip\|advertised_ip` pairs separated by spaces, e.g. `10.0.0.1\|10.0.0.2 2001:db8::1\|2001:db8::2`. Each pair applies to the IPv4 or the IPv6 address of the domains; both IP addresses of a domain can be overridden. Only unicast IP addresses are accepted: a pair with another address or a host name is ignored, with a warning in the log. | Yes |
