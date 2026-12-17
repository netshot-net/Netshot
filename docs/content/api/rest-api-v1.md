# REST API v1

The v1 REST API is served under `/api/v1`, beside the [legacy API](rest-api.md) (`/api`), which is unchanged. It shares the authentication of the legacy API (API tokens, `Authorization: Bearer` with an API token or a [JWT access token](rest-api.md#jwt-access-tokens-oidc), session cookie) and its permission levels.

The Web UI is built on the v1 API: any feature of the Web UI has its endpoints here. The OpenAPI document describes every endpoint: `https://<server:port>/api/v1/openapi.json` (or `.yaml`); an API browser is built into the Web UI (**Help** menu).

## Formats

Requests and responses are JSON (default), XML or YAML, chosen with the `Content-Type` and `Accept` headers. The three formats carry the same representation:

- Dates are ISO-8601 strings in UTC, with milliseconds: `2026-10-30T09:12:44.000Z`. Dates in requests and filters may have any offset (`2026-10-30T10:00:00+01:00`); a date without offset is refused.
- The properties which are days (the end-of-sale and end-of-life dates) are dates without time, the same in any time zone, in the representations, requests and filters: `2030-01-01` (a date and time is refused).
- Every property is written, `null` included (`xsi:nil="true"` in XML).
- In XML, the root element is the kind of object (`<domain>`, `<device>`, `<list>` for a page, `<problem>` for an error), and a list is the repetition of its element, without wrapper (`<tags>core</tags><tags>edge</tags>`), in requests as in responses.

## Objects

Every object has an `id`, a `url` (the path of the object, e.g. `/api/v1/domains/3`) and a `display` name. Every object which can be changed also has a `revision`, which is also its `ETag`, and a `changeDate`. The revision changes with every change of the object as `GET` reads it: of its own properties and of the lists it holds (the accesses, interfaces, modules and attributes of a device, the target groups of a policy, the exemptions of a rule, the triggers of a hook...). Two exceptions: the dates of the last snapshot of a device, and the values computed from other objects (the compliance of a device, the members of a dynamic group, the position of a software rule when another one moves). The API tokens can't be changed: they only have a `changeDate`, the date they were created. A configuration never changes either: it has no revision (nor `ETag`).

A reference to another object (the domain of a device, its groups...) is always an object, never a bare ID: by default its brief view (`id`, `url`, `display` and a few identifying properties), its full view with `expand`. In requests, a reference is given by its ID (`"mgmtDomain": 3`) or by an object with its ID (`"mgmtDomain": {"id": 3}`, so the object read can be sent back).

A device driver is a reference too, identified by its name instead of an ID: `"driver": {"name": "CiscoIOS12", "description": "Cisco IOS and IOS-XE"}` by default, the whole driver with `expand=driver`. When the driver isn't loaded anymore, only its `name` is known (`description` is `null`). In requests, it is given by its name (`"driver": "CiscoIOS12"`) or by an object with its name; the filters, `sort` and `groupBy` on `driver` use the name.

Secrets (passwords, keys, communities...) are write-only: they are never returned, not even masked; `hasPassword`-like properties tell whether they are set. In a `PUT` or a `PATCH`, an absent secret is unchanged and a `null` one is cleared (where it is optional).

## Methods and statuses

| Request | Effect | Success |
|---|---|---|
| `GET /things` | List (see below) | 200 |
| `GET /things/{id}` | Get one object | 200, with its `ETag` |
| `POST /things` | Create | 201, with `Location` and the new object |
| `PUT /things/{id}` | Replace: an absent optional property takes its default value, an absent required one is refused | 200, with the object |
| `PATCH /things/{id}` | Update the given properties only ([JSON merge patch](https://www.rfc-editor.org/rfc/rfc7396), `Content-Type: application/merge-patch+json`; `null` clears a property; a list is replaced as a whole) | 200, with the object |
| `DELETE /things/{id}` | Delete | 204 |
| `POST /things/{id}/<action>` | Action starting a task (snapshot, compliance check...) | 202, with `Location` and the task |

The OpenAPI document declares the exact statuses of each operation: its success status with its headers (`Location`, `ETag`; `Link` and `X-Total-Count` for the exports), and the error statuses it can answer (as `Problem` documents, see [Errors](#errors)).

An unknown object is always a 404. `PUT`, `PATCH` and `DELETE` accept an `If-Match` header holding the ETag (revision) the object must still be at: if it was changed meanwhile, the request is refused with a 412. Without `If-Match`, a change can't fail because of a concurrent one: the object is locked while it is changed, and a `PATCH` applies to its latest version.

The answers can't be cached (`Cache-Control: no-store`), and `If-None-Match` isn't supported: a `GET` always gives the current state. The ETag only tells whether the object itself was changed: its representation also has computed values and properties of other objects (the compliance of a device, its domain...), which don't change its revision.

The read-only properties of an object (`id`, `url`, `revision`, dates...) are ignored in a request body, so an object read with `GET` can be modified and sent back with `PUT`. Adding a device and the actions of a device (`snapshot`, `run-script`...) are the exceptions: their body isn't the object they answer, so any property they don't take is refused. A body is read strictly, and refused (400) with an unknown property, a property given twice, a `null` for a required property or as an item of a list, decimals for an integer, a text longer than its maximum length, or anything after the object. The maximum lengths (`maxLength`) are in the OpenAPI document; the one of a secret is in bytes (UTF-8), as it is stored encrypted.

## Lists

A list answers one page, in an envelope (here with `count=true`):

```json
{
  "count": 1234,
  "limit": 100,
  "next": "/api/v1/devices?count=true&cursor=eyJ2IjoxLCJzIjoi...&limit=100",
  "results": [ ... ]
}
```

- `limit` is the size of the page. Without `limit`, a page holds `netshot.http.api.pagesize.default` items (100, see the [configuration reference](../configuration-reference.md#embedded-http-server)); there is no maximum. `limit=0` gives all the matching items in one answer (`limit` is then `0` in the answer, and `next` is `null`).
- The pages follow each other by cursor (keyset paging): `next` is the path of the next page, with a `cursor` parameter (the position of the last item of the page), or `null` on the last page (a page with a `next` link is full, and the next one isn't empty). Follow `next` as it is: the cursor is opaque (don't parse or build it), and a page starts after the last item of the previous one, even if items were added or removed meanwhile (none is skipped or given twice, unlike with an offset). A cursor continues its own list only: same path, filters, `q` and `sort`; only `limit`, `count` and the selection parameters (`view`, `fields`, `omit`, `expand`) can change from a page to the next one, anything else is refused (400, on `cursor`). There is no `offset` (400) nor previous page; a cursor doesn't expire.
- `count` is the total number of matching items, given with `count=true` only (absent otherwise): counting costs more than reading a page on a large list.
- `sort=name,-changeDate` sorts the list (`-` for a descending order); the empty values come last in both directions (with `sort=-lastSnapshotSuccessDate`, the devices never snapshotted are at the end); the ID always ends the order, in the direction of the last sorted field (`sort=-name` orders the devices of the same name by decreasing ID), so that the pages are defined. Without `sort`, a list is in the order of its IDs (the cheapest, indexed order), except where its resource tells otherwise (tasks: newest first; configurations: by decreasing change date; software rules: by priority; compliance results: by device, then rule).
- `q=<text>` searches the text in the main text properties (case-insensitive).

### Filters

Any other parameter is a filter on a property, NetBox style: `<property>=<value>` for an exact match, or `<property>__<lookup>=<value>`:

| Lookup | Meaning | Lookup | Meaning |
|---|---|---|---|
| (none) | equal to | `n` | not equal to |
| `ie` | equal to, ignoring case | `nie` | not equal to, ignoring case |
| `ic` | contains, ignoring case | `nic` | doesn't contain, ignoring case |
| `isw` | starts with, ignoring case | `nisw` | doesn't start with, ignoring case |
| `iew` | ends with, ignoring case | `niew` | doesn't end with, ignoring case |
| `regex` | matches a regular expression | `iregex` | matches, ignoring case |
| `lt`, `lte`, `gt`, `gte` | lower / greater than (numbers, dates) | `empty` | `true`: null or empty, `false`: has a value |
| `net` | IP address within a subnet (`10.0.0.0/8`) | | |

A parameter given several times matches any of its values (`status=INPRODUCTION&status=PREPRODUCTION`), and none of them for the negated lookups; different parameters must all match. The bounds (`lt`, `lte`, `gt`, `gte`) and `empty` take a single value: repeated, they are refused (400). A reference to another object (`mgmtDomain`, `group`, `device`, `policy`...) is filtered by its ID, with the exact match, `n` and `empty` only (no `empty` for the group of a device, which can be in several ones; nor for the `id`, never empty). Wildcards (`%`, `_`) are literal. A date is a date (`2026-10-30`, midnight UTC) or a date and time with offset.

A list under an object (`/api/v1/devices/{id}/configs`, `/api/v1/groups/{id}/devices`, `/api/v1/compliance/policies/{id}/rules`...) is restricted to that object: it has no filter on it (`device`, `group`, `policy`...), which is refused (400).

The OpenAPI document declares the filters of each list (one parameter per property and lookup), and lists the properties it can be sorted, searched and (statistics) grouped by. An unknown parameter, an unknown property, a lookup which doesn't apply to the property or an invalid value is refused with a 400 error naming the parameter.

### Views and fields

- `view=brief` or `view=full`: a list answers the brief view of its items by default, a single object its full view.
- `fields=name,mgmtDomain.description`: only these properties (and `id`); a dotted path selects in a nested object (`mgmtDomain.id`: only the ID of the domain).
- `omit=attributes,accesses`: every property but these.
- `expand=mgmtDomain,ownerGroups`: the full view of these referenced objects instead of their brief view (the OpenAPI document lists the references of each representation, `DeviceExpand`...). An expanded reference is written even when the view or `fields` doesn't include it (`GET /api/v1/devices?expand=mgmtDomain` gives the brief view of the devices with their full domain); expanding an omitted property is refused (400), and so is `expand` on an object which refers to no other one.

The brief view of an object is meant to name it and tell what it is, in a list as in the objects which refer to it. Besides `id`, `url` and `display`, it has:

| Object | Properties of the brief view |
|---|---|
| Device | `name`, `mgmtAddress`, `status`, `family`, `driver`, `networkClass` |
| Device driver | `name`, `description` |
| Domain | `name`, `description` |
| Group | `name`, `folder`, `type` |
| Configuration | `device`, `changeDate`, `author` |
| Task | `type`, `status`, `creationDate`, `executionDate` |
| Diagnostic | `name`, `type`, `resultType`, `enabled` |
| Policy | `name` |
| Rule | `type`, `name`, `enabled` |
| Script | `name`, `folder`, `driver`, `creator` |
| Credential set, Vault instance | `name`, `type` |
| Hook | `type`, `name`, `enabled`, `targetUrl` |

Use `fields` to get other properties in a list, such as the compliance of the devices (`fields=name,compliant`) or the policy of the rules (`fields=name,policy`). The OpenAPI document gives the brief view of every object (`DeviceBrief`...).

These parameters also apply to the answer of a change (`POST`, `PUT`, `PATCH`): an invalid one is refused (400) before anything is changed. An operation without an object to answer (a deletion, a download, the statistics) doesn't take them.

Omitting the heavy properties also makes the request lighter on the server (for instance, a device list which only needs summary properties doesn't load the attributes and accesses of the devices).

### Export (CSV and Excel)

The lists can be exported as a file instead of JSON, XML or YAML, with the `Accept` header of the list request: `text/csv` (RFC 4180, UTF-8 without BOM, header row) or `application/vnd.openxmlformats-officedocument.spreadsheetml.sheet` (an Excel workbook with one sheet).

```bash
curl -H "X-Netshot-API-Token: <token>" -H "Accept: text/csv" -o devices.csv \
  'https://<server:port>/api/v1/devices?status=INPRODUCTION&fields=name,mgmtAddress,mgmtDomain'
```

The export is the same list as in JSON: same filters, `q`, `sort` and selection (`view`, `fields`, `omit`). The answer is an attachment (`Content-Disposition: attachment; filename="devices-20261101-120000.csv"`), without the list envelope; the number of matching items is in the `X-Total-Count` header (with `count=true`). A client which prefers JSON, or accepts `*/*`, gets JSON; only the lists can be exported (406 otherwise).

- Columns: the properties of the items (the brief view by default: `view=full` or `fields` for more). A nested object gives dotted columns (`mgmtDomain.description`, selected with `fields`), a reference gives its `display`, a driver the columns `driver.name` and `driver.description`, a list gives one cell (`;`-separated), an empty value an empty cell. Dates are ISO-8601 (UTC); in Excel, numbers, booleans and dates (UTC) are typed cells. In CSV, a text starting with `=`, `+`, `-` or `@` gets a leading `'`, so spreadsheet applications don't run it as a formula.
- An export isn't paginated: it has all the matching items, unless `limit` is given; the next rows are then given by the `Link` header (`<...cursor=...>; rel="next"`, absent on the last rows), and the `cursor` of a list page can be exported too. It can't have more than `netshot.http.api.export.maxrows` rows (100000 by default, see the [configuration reference](../configuration-reference.md#embedded-http-server)): beyond, the request is refused (400), asking for filters or `limit`.

## Statistics

The lists which can be counted have a `stats` sub-resource (`/api/v1/devices/stats`, `/api/v1/configs/stats`, `/api/v1/tasks/stats`), which counts the objects matching the filters of the list (with `q`, and `query` for the devices):

- `groupBy=status,mgmtDomain`: counts by the values of up to two fields (the fields which can be grouped by are given by each resource). A reference field gives a reference (`{"id", "url", "display"}`); an object can be counted once per value of a multivalued field (the groups or the tags of a device), with `null` for none.
- `interval=hour|day|week|month`: counts by time bucket, on a date field (`on`, default given by each resource), over a range: `from` (included) and `to` (excluded), ISO-8601 dates or days (the start of the day in the time zone); by default, the current bucket and the previous ones: 24 hours, 7 days (today included), 12 weeks or 12 months. The buckets are aligned in `timeZone` (an IANA name, `UTC` by default: days at midnight, weeks on Monday, months on the first day), and every bucket of the range is given, with a count of 0 if empty. A request with more than 1000 buckets is refused.
- Only the combinations of values which have objects are given: a value without any (a task status no task has, for instance) has no row, and no series with `interval`, rather than a count of 0. Within a series, every bucket of the range is given.

```json
GET /api/v1/devices/stats?groupBy=softwareLevel&group=12
{
  "count": 42,
  "groupBy": ["softwareLevel"],
  "interval": null, "on": null, "from": null, "to": null, "timeZone": null,
  "results": [
    {"softwareLevel": "GOLD", "count": 30},
    {"softwareLevel": "SILVER", "count": 10},
    {"softwareLevel": "UNKNOWN", "count": 2}
  ]
}
```

`count` is the number of matching objects. With `interval`, a row has a `start`, and the rows are by grouped value, then by time; without, by decreasing count. The paging, sort and selection parameters don't apply (400).

## Errors

Errors are [problem details (RFC 9457)](https://www.rfc-editor.org/rfc/rfc9457), as `application/problem+json` (or `application/problem+xml`, or YAML, after the `Accept` header):

```json
{
  "type": "urn:netshot:error:duplicate-domain",
  "title": "Duplicate domain",
  "status": 409,
  "detail": "A domain with this name already exists.",
  "instance": "/api/v1/domains",
  "code": "NETSHOT_DUPLICATE_DOMAIN",
  "errorCode": 111,
  "errors": null
}
```

`code` and `errorCode` are the Netshot error codes of the legacy API. `errors` lists the faulty parameters or properties (`[{"field": "name__ic", "message": "..."}]`). The statuses: 400 invalid request (syntax, parameter, property, validation), 401 authentication required, 403 insufficient permission, 404 unknown object, 409 conflict (duplicate, object in use, task which can't be cancelled), 412 revision mismatch (`If-Match`). Unlike the legacy API, a 412 never means anything else.

## Resources

### Domains

`/api/v1/domains`: list (read-only level), create, replace, update and delete (admin level). Filters: `id`, `name`, `description`, `server4Address` and `server6Address` (IP addresses), `changeDate`; sort: `id`, `name`, `changeDate`; `q` searches the name and description. `server4Address` and `server6Address` are the IPv4 and IPv6 addresses of Netshot as seen by the devices of the domain: each one can be null, but not both (400, `NETSHOT_INVALID_IP_ADDRESS`).

### Devices

`/api/v1/devices`: list and get (read-only level); add, replace (`PUT`), update (`PATCH`) and delete (read-write level), with `If-Match`. The brief view of a device (the default of the lists, and of a device referenced by another object) has `name`, `mgmtAddress`, `status`, `family`, `driver` (a reference) and `networkClass`; `view=full` or `fields` for the other properties. These ones and `softwareLevel`, `compliant`, `endOfLife` and `endOfSale` are read with a light query: a list which selects nothing else (`fields=name,status,compliant,softwareLevel`) costs little. The collections of a device (`tags`, `virtualDevices`, `vrfInstances`, `attributes`, `accesses`, `ownerGroups`) are loaded only when selected: select only the properties you need for lists of many devices.

Filters: `id`, `name`, `mgmtAddress`, `status`, `mgmtDomain` (domain ID), `family`, `driver`, `networkClass`, `softwareVersion`, `softwareLevel`, `serialNumber`, `location`, `contact`, `comments`, `creator`, `cachedIpAddress`, `creationDate`, `changeDate`, `eolDate`, `eosDate`, `group` (member of the group of this ID), `tag` (has this tag; `tag__empty=true` for the devices without tag), `compliant` (`true`: no non-conforming compliance result). `q` searches the name, management address, family, software version, serial number, location, contact and comments. `query` takes a device search query in the [Netshot query language](../user-guide/devices.md#searching-for-devices), combined with the other filters:

```bash
curl -H "X-Netshot-API-Token: <token>" \
  'https://<server:port>/api/v1/devices?query=%5BFamily%5D%20is%20%22Cisco%20ISR%22&location__isw=paris&fields=name,mgmtAddress'
```

With a `query`, the list (`/devices`, `/groups/{id}/devices`) also gives the query as it is applied, in its canonical form, as `query` next to `results` (`"query": "[Family] is \"Cisco ISR\""`); an invalid query is a 400 (`NETSHOT_INVALID_SEARCH_STRING`, on the `query` parameter).

`GET /api/v1/devices/stats` counts the devices (see [Statistics](#statistics)): `groupBy` `status`, `mgmtDomain`, `family`, `driver`, `networkClass`, `softwareVersion`, `softwareLevel`, `location`, `eolDate`, `eosDate`, `group`, `tag`, `compliant`; time buckets on `creationDate` (default), `changeDate`, `eolDate`, `eosDate` (days: in UTC only), `lastSnapshotSuccessDate` or `lastSnapshotFailureDate`. For instance the compliance of the devices of each group: `/api/v1/devices/stats?groupBy=group,compliant`.

`lastSnapshotSuccessDate` and `lastSnapshotFailureDate` (full view; null if never) tell when the last snapshot of the device succeeded and failed. They are maintained by the snapshot tasks (a cancelled snapshot changes neither) and read-only; at upgrade, they are initialized from the task history. They can be filtered and sorted on, for instance the devices in production without successful snapshot for a week: `/api/v1/devices?status=INPRODUCTION&lastSnapshotSuccessDate__lt=2026-10-25T00:00:00Z&sort=lastSnapshotSuccessDate`.

**Excel workbook of the devices**: with the Excel format, `include` gives a multi-sheet workbook instead of the single list sheet, for the devices matching the filters, `q` and `query` of the request: `GET /api/v1/devices?fields=name,mgmtAddress,location&include=interfaces,inventory,compliance` with `Accept: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet`. It has a `Summary` sheet (with the domains and groups of the `mgmtDomain` and `group` filters, and the number of selected devices if the request has an `id` filter), a `Devices` sheet which is the list (its columns are selected with `view`, `fields` and `omit`, as for the list export), and one sheet per `include` item: `interfaces`, `inventory` (the current modules), `inventoryHistory` (the removed modules too), `compliance` (configuration compliance), `groups` (groups and memberships), `driverAttributes`. An empty `include=` gives the `Summary` and `Devices` sheets only. `include` with another format is refused (400): a CSV export is always the list alone.

**Adding a device** is asynchronous: `POST /api/v1/devices` answers `202 Accepted` with the task and its `Location: /api/v1/tasks/{id}`. Without `driver`, a discovery task finds the driver of the device (an SNMP community must exist for the domain), and the device is only created if the discovery succeeds (`accesses` and `options` are then refused). With `driver`, the device is created at once, with a snapshot task. Properties: `mgmtAddress` (IPv4 or IPv6 address, or host name; an IPv6 address is given back in its canonical form, compressed and in lower case) and `mgmtDomain` (required), `driver`, `comments`, `tags`, `options`, `accesses`. An address already used by another active (not disabled) device, in any domain and whatever its case, is a 409 (`NETSHOT_DUPLICATE_DEVICE`), for a creation as for an update (`PUT`, `PATCH`); a discovery task fails in that case.

**Replacing a device** (`PUT`) takes its editable properties: `mgmtAddress`, `mgmtDomain`, `status`, `comments`, `tags`, `options`, `accesses`. The rest (family, serial number, software...) is read-only and ignored when sent back, so a device read can be modified and sent back. As any `PUT`, it is a full replacement: absent `accesses`, `tags` or `options` are emptied. `PATCH` changes the given properties only (`accesses` is replaced as a whole).

**Accesses**: each access has `accessName` (as declared by the driver: `ssh`, `telnet`, `snmp`...), `address`, `port`, `sshHostKeyVerification` (`TRUST_ANY` by default, or `TRUST_KNOWN`), `sshTrustedHostKeys` (one key per line; `null` or empty clears them, so that the next connection learns the key again), `httpsCaTrustMode` (`SYSTEM_TRUSTSTORE` by default, `CUSTOM_CA` or `TRUST_ANY`), `httpsCustomCaCertificate`, and at most one of `globalCredentialSet` (a reference to a global credential set) and `specificCredentialSet` (credentials of this device only: a `type` and the properties of a credential set, without name nor domain; secrets write-only, as for the credential sets). An access which isn't listed anymore is removed, with its specific credentials.

**Actions** create a task and answer `202` with it (and its `Location`):

| Action | Level | Body |
|---|---|---|
| `POST /api/v1/devices/{id}/snapshot` | operator | `runDiagnostics`, `checkCompliance` (`true` if absent) |
| `POST /api/v1/devices/{id}/check-compliance` | operator | |
| `POST /api/v1/devices/{id}/run-diagnostics` | operator | `checkCompliance` (`true` if absent) |
| `POST /api/v1/devices/{id}/run-script` | execute-read-write | `savedScript` (a reference) or `script` and `driver`; `userInputValues`, `secretInputs`, `runSnapshot`, `runDiagnostics`, `checkCompliance` |

**Secret script inputs**: the values of the inputs a script declares with `secret: true` are given in `userInputValues` as the others, but stored apart, encrypted, and erased when the task ends; or they are read from a Vault instance (one allowing the non-admin use, `nonAdminUse`), with `secretInputs`: by input name, a `vaultInstance` (a reference) and a `path` (the path and key of the secret), as the Vault locations of the credential sets. The `parameters` of the task never give the values: `userInputValues` leaves the secret inputs out, and `secretInputs` gives, by input name, either the Vault location (`vaultInstance`, an object with its `id`, and `path`) or `valueStored` (whether the value given at creation is still stored: until the end of the task). The next occurrence of a repeating task doesn't get the values (it fails).

The body is optional (except for the scripts), and takes the scheduling properties of the tasks too: `comments`, `scheduleType` (`ASAP` by default, `AT`, `HOURLY`, `DAILY`, `WEEKLY`, `MONTHLY`), `scheduleReference`, `scheduleFactor`, `priority` (1 to 9, 5 by default), `debugEnabled`.

**Sub-resources** (read-only level; 404 for an unknown device):

- `GET /api/v1/devices/{id}/interfaces`: the network interfaces (`name`, `description`, `enabled`, `macAddress`, `ipAddresses`, `vrf`, `virtualDevice`, `level3`...). Filters: `name`, `description`, `vrf`, `virtualDevice`, `enabled`, `level3`, `macAddress`, `ipAddress` (`ipAddress__net=10.0.0.0/24`); `q` searches the name and description.
- `GET /api/v1/devices/{id}/modules`: the current modules (`slot`, `partNumber`, `serialNumber`, `firstSeenDate`, `lastSeenDate`, `removed`); with `includeRemoved=true`, the modules removed from the device (kept for the history) too. Filter on `removed` to get one kind only (`removed=true`: the removed modules).
- `GET /api/v1/devices/{id}/tasks`, `/configs`, `/diagnostic-results`, `/compliance-results`: the tasks, configurations and results of the device (see these resources).

The interfaces and modules have an `id` and a `display`, but no `url` (they aren't addressable on their own).

### Configurations

`GET /api/v1/configs` (read-only level) lists the configurations of all the devices, the latest first, in their brief view by default (`device` reference, `changeDate`, `author`). Filters: `id`, `device`, `changeDate`, `author`, `mgmtDomain`, `group`; `q` searches the author. `GET /api/v1/devices/{id}/configs` is the same list for a device.

- `GET /api/v1/configs/stats` counts the configurations (the configuration changes, see [Statistics](#statistics)): `groupBy` `device` or `author`; time buckets on `changeDate`. For instance the changes of the last 7 days, by day: `/api/v1/configs/stats?interval=day`.
- `GET /api/v1/configs/{id}` gives a configuration with its `attributes` (`name`, `type`, and the `value` of the numeric, text and binary ones; for the long texts and files, the `url` to download them: they are never inlined).
- `GET /api/v1/configs/{id}/items/{item}` downloads a long text (`text/plain`) or a file (`application/octet-stream`) item, as an attachment.
- `GET /api/v1/configs/{id}/diff?with={otherId}` compares the configuration (the revised one) with `with` (the original one; by default, the previous configuration of the device): `original` and `revised` references, `deltas` by compared item.

### Catalogs

Read-only lists of the values found in the inventory (read-only level), with filters on every property, sort and `q`; these aggregates have no `id` nor `url`:

- `GET /api/v1/device-families`: `driver` (a reference), `family`, `deviceCount`.
- `GET /api/v1/device-tags`: `name`, `deviceCount`.
- `GET /api/v1/part-numbers`: `partNumber`, `moduleCount`.
- `GET /api/v1/software-versions`: `version`, `deviceCount`.
- `GET /api/v1/device-drivers`: the loaded drivers, in their brief view by default (`name`, `description`); with `view=full`, all their properties (`version`, `author`, `priority`, `protocols` (`SSH`, `TELNET`, `SNMP_V1`, `SNMP_V2C`, `SNMP_V3`, `HTTP`, `HTTPS`, as the access `protocol`), `cliMainModes`, `attributes`, `options`, `accesses`...). `POST /api/v1/device-drivers/reload` (admin level) reloads the drivers from their files, on every member of the cluster (204).

### Groups

`/api/v1/groups`: list and get (read-only level), create, replace, update and delete (read-write level). `type` is `STATIC` or `DYNAMIC` and can't change. The devices of a static group are given by `devices` (references, in order: their IDs, or objects with an `id`), which is write-only: it isn't part of the group representation, and when it is absent from a `PUT` or a `PATCH` the members are unchanged. The members of a dynamic group follow its `query`, which is required (400 when it is absent or `null`); an empty query selects all the devices. `query` is refused for a static group, and `devices` for a dynamic one (400).

`GET /api/v1/groups/{id}/devices` lists the devices of a group, with the parameters of the device list (it is the device list filtered on `group={id}`).

Filters: `id`, `name`, `folder`, `type`, `hiddenFromReports`, `query`, `changeDate`, `device` (the groups a device is a member of); sort: `id`, `name`, `folder`, `type`, `changeDate`; `q` searches the name, folder and query.

### Tasks

`/api/v1/tasks`: list and get (read-only level), the latest first. A task has a `type` (`TAKE_SNAPSHOT`, `TAKE_GROUP_SNAPSHOT`, `RUN_DIAGNOSTICS`, `RUN_GROUP_DIAGNOSTICS`, `CHECK_COMPLIANCE`, `CHECK_GROUP_COMPLIANCE`, `CHECK_GROUP_SOFTWARE`, `RUN_DEVICE_SCRIPT`, `RUN_DEVICE_GROUP_SCRIPT`, `DISCOVER_DEVICE_TYPE`, `SCAN_SUBNETS` or `PURGE_DATABASE`), its `creator`, a `status`, its target `device` or `group` and its `parentTask` (for the per-device tasks of a group task) as references, its schedule, its `log` and the `parameters` of its type (the options of a snapshot, the script of a script task...).

- `POST /api/v1/tasks/{id}/cancel` (read-write level) cancels a scheduled task, or requests the cancellation of a running group task, or of a device task still waiting for its device (`cancelRequested`); a task in another status can't be cancelled (409).
- `POST /api/v1/tasks` (operator level) creates a task (`202` with the task): `type` (as the `type` of the tasks; `DISCOVER_DEVICE_TYPE` can't be created), the target `device`, `group` or `deviceList` (references) depending on the type, its `parameters` (the keys the `parameters` of a task show), and the scheduling properties of the device actions, `scheduleMode` and `stopOnFailure`. Running scripts needs the execute-read-write level, scanning subnets the read-write level, purging the database the admin level.
- `GET /api/v1/tasks/{id}/debug-log` (read-write level, `text/plain`) gives the debug log of a task run with debug enabled.
- `GET /api/v1/tasks/stats` counts the tasks (see [Statistics](#statistics)): `groupBy` `type`, `status`, `creator`, `scheduleType`, `device`, `group`, `runnerId`; time buckets on `executionDate` (default; the tasks which haven't run aren't counted), `creationDate`, `changeDate`, `scheduleReference` or `date`. For instance the finished tasks of the last day, by hour and status: `/api/v1/tasks/stats?interval=hour&groupBy=status&status=SUCCESS&status=FAILURE&status=CANCELLED`.
- The number of tasks by status is `GET /api/v1/tasks/stats?groupBy=status` (the statuses without task aren't listed), for the children of a task with `parentTask=<id>`. The number of task threads is a statistic of the `task-manager` service (`threads`, see `GET /api/v1/system/services`).

Filters: `id`, `type`, `status`, `creator`, `target`, `comments`, `priority`, `scheduleType`, `scheduleReference`, `creationDate`, `changeDate`, `executionDate`, `date`, `activity`, `device`, `group`, `parentTask`, `childOrder`, `runnerId`, `debugEnabled`; `q` searches the creator, target and comments. `date` is the execution date of a task, or its change date if it hasn't run; `activity` ranks the status, the active tasks first (0 running, 1 waiting, 2 scheduled, 3 new, 4 done): `sort=activity,-date` lists the active tasks first, then the latest ones.

### Diagnostics

`/api/v1/diagnostics`: list and get (read-only level); create, replace (`PUT`), update (`PATCH`) and delete (execute-read-write level). A diagnostic collects a piece of data from the devices of a group, and has a `type`: `SIMPLE` (a CLI command, with `driver`, `cliMode`, `command` and an optional `modifierPattern`/`modifierReplacement` applied to the output; it only runs on the devices with this driver), `JAVASCRIPT` or `PYTHON` (a `script`). The properties of the other types are null, and refused in a request (400), as are an unknown driver and an invalid pattern. `resultType` is `TEXT`, `LONGTEXT`, `NUMERIC` or `BINARY`. The target group is the `targetGroup` reference; in requests it is given by its ID (`"targetGroup": 3`, or an object with an `id`, such as the one read), and cleared with `null`. The type of a diagnostic can't change. Changing the target group deletes the results of the diagnostic; deleting a diagnostic deletes its results. With `If-Match`.

Filters: `id`, `name`, `type`, `resultType`, `enabled`, `targetGroup`, `driver`; `q` searches the name. Sort: `name`, `type`, `resultType`, `enabled`, `driver` (default `id`).

### Diagnostic results of a device

`GET /api/v1/devices/{id}/diagnostic-results` (read-only level): the last result of each diagnostic run on the device (404 for an unknown device), in their full view by default. A result has the `diagnostic` (reference, `expand=diagnostic` for the full diagnostic), its `type` (`TEXT`, `LONGTEXT`, `NUMERIC` or `BINARY`), its typed `value` (a string, a number or a boolean), and the `creationDate` (when the diagnostic first gave this value) and `lastCheckDate`.

Filters: `diagnostic`, `diagnosticName`, `type`, `creationDate`, `lastCheckDate`; `q` searches the diagnostic name. Sort: `diagnosticName`, `type`, `creationDate`, `lastCheckDate`.

### Scripts

`/api/v1/scripts`: list, get, create, replace (`PUT`), update (`PATCH`), delete and validation (execute-read-write level), with `If-Match`. A script is a JavaScript command script written for a device driver (`driver`), kept in a `folder`; its `creator` is the user who created it (a change keeps it). A new or changed script is validated (driver, name, code). The list is in its brief view by default (`name`, `folder`, `driver`, `creator`, without the code). `userInputDefinitions` (the user inputs the script asks for, extracted by evaluating it) are written when a script is read, created or validated, and in a list only when asked for.

`POST /api/v1/scripts/validate` checks a script definition (driver, name, code) without saving it: 200 with the script as it would be created (`id` 0, no `url`) and its user inputs, or 400 with the problem.

Filters: `id`, `name`, `folder`, `driver`, `creator`; `q` searches the name, folder and creator. Sort: `name`, `folder`, `driver`, `creator` (default `id`).

### Credential sets

`/api/v1/credential-sets`: list and get (read-only level); create, replace (`PUT`), update (`PATCH`) and delete (admin level), with `If-Match`. The global credential sets are the accounts and SNMP communities Netshot tries on the devices.

- `type`: `SSH`, `SSH_KEY`, `TELNET`, `HTTP`, `SNMP_V1`, `SNMP_V2C` or `SNMP_V3`; it is chosen at creation and can't change. A property which doesn't apply to the type is refused (400).
- The secrets (`password`, `superPassword`, `privateKey`, `community`, `authKey`, `privKey`) are write-only; the representation has `hasPassword`, `hasSuperPassword`, `hasPrivateKey`, `hasCommunity`, `hasAuthKey`, `hasPrivKey` (`null` where they don't apply). A required secret can't be cleared.
- Required at creation: `username` and `password` for `SSH`, `TELNET` and `HTTP`; `username` and `privateKey` for `SSH_KEY` (`password` is then the optional key passphrase); `community` for `SNMP_V1` and `SNMP_V2C`; `username` for `SNMP_V3`, with `authKey` and `privKey` unless `authType` / `privType` is `NONE` (the default).
- `mgmtDomain` is a reference (none for all domains).
- A field can be read from a Vault instance instead of being given by value: `usernameVault`, `passwordVault`, `superPasswordVault`, `privateKeyVault`, `communityVault`, `authKeyVault`, `privKeyVault`, each `{"vaultInstance": <reference>, "path": "app/creds/key"}`. Give the value or the location, not both. A location isn't a secret: it is returned.
- The device-specific credential sets (owned by the access of a device) aren't listed by default: `deviceSpecific=true` lists them. They can be read, not changed or deleted here (409).

Deleting a credential set which is in use isn't refused: the device accesses and the tasks using it lose it.

Filters: `id`, `name`, `type`, `mgmtDomain` (`mgmtDomain__empty=true` for none), `deviceSpecific`, `username`, `changeDate`; `q` searches the name and username.

### Vault instances

`/api/v1/vault-instances`: list and get (read-only level); create, replace, update and delete (admin level), with `If-Match`. A Vault instance is an external secret store (HashiCorp Vault KV v2, `type` `HASHICORP_KV2`) the credential fields can be read from; it can't be deleted while a credential field refers to it (409).

- `authMethod` `APPROLE` needs `appRoleId` and `appRoleSecretId`; `JWT` needs `jwtIdpTokenEndpoint`, `jwtClientId`, `jwtVaultRole` and `jwtClientSecret`. The secrets `appRoleSecretId` and `jwtClientSecret` are write-only (`hasAppRoleSecretId`, `hasJwtClientSecret`).
- Defaults: `httpsCaTrustMode` `SYSTEM_TRUSTSTORE` (`CUSTOM_CA` needs a certificate), `kvMountPath` `secret`, `appRoleMountPath` `approle`, `jwtMountPath` `jwt`.
- `nonAdminUse` (`false` if absent, filterable) tells whether the users who are not administrators can use the instance, to declare secrets on the devices: only such an instance is accepted in the credential set specific to a device access (`accesses[].specificCredentialSet` of the devices), which refuses the other instances (400, field `...Vault`). A user who is not an administrator only lists and gets these instances (404 for the others); where a credential set refers to another instance, only the name and type of the instance are given to this user (the settings are `null`).
- `POST /api/v1/vault-instances/{id}/test` tests a saved instance, `POST /api/v1/vault-instances/test` a complete definition (secrets included) which isn't saved. Both answer 200 with `{"success": true|false, "message": ...}`: a failed connection isn't an error status.

Filters: `id`, `name`, `type`, `baseUrl`, `namespace`, `authMethod`, `changeDate`; `q` searches the name and base URL.

### Compliance

The compliance resources are read with the read-only level, changed with the read-write level, with `If-Match`.

**Policies** (`/api/v1/compliance/policies`): list, get, create, replace, update, delete. A policy has a `name` and `targetGroups` (references to groups). Removing a group from a policy deletes the compliance results of the devices of that group. `GET /api/v1/compliance/policies/{id}/rules` lists the rules of the policy, with the parameters of the rule list. Filters: `id`, `name`, `targetGroup`; `q` searches the name.

**Rules** (`/api/v1/compliance/rules`): list, get, create, replace, update, delete. A rule has a `type`: `TEXT` (`field`, `context`, `text`, `regExp`, `invert`, `anyBlock`, `matchAll`, `normalize`, `driver`, which must exist), `JAVASCRIPT` or `PYTHON` (`script`, the template script if absent), and in every case a `name`, `enabled` (false if absent) and its `policy` (required at creation). The type and the policy of a rule can't change. Filters: `id`, `name`, `type`, `enabled`, `policy`, `field`, `driver`, `text`; `q` searches the name and text.

- `GET /api/v1/compliance/rules/{id}/exemptions`: the devices exempted from the rule (`device` reference, `expirationDate`); filters `device`, `expirationDate`.
- `PUT /api/v1/compliance/rules/{id}/exemptions` with `{"results": [{"device": 12, "expirationDate": "2030-01-01T00:00:00.000Z"}]}` replaces the whole set (an empty list removes it) and answers the whole new set. The complete list, as read, can be sent back; a page of it (with a `next`) is refused. The exemptions belong to the rule: the change increments the revision of the rule, and `If-Match` takes the revision of the rule, which the `ETag` of the answer gives.
- `POST /api/v1/compliance/rules/test` with `{"rule": {<rule definition>}, "device": 12}` checks a rule definition (not stored) against a device, and answers `{"result": ..., "log": ..., "comment": ...}` (`CONFORMING`, `NONCONFORMING`, `NOTAPPLICABLE`, `INVALIDRULE`...). A device without configuration gives `NOTAPPLICABLE`; an unknown device is a 404.

**Software rules** (`/api/v1/compliance/software-rules`): list, get, create, replace, update, delete. Properties: `priority`, `level` (`GOLD`, `SILVER`, `BRONZE`), `targetGroup`, `driver`, `family`, `familyRegExp`, `softwareVersion`, `softwareVersionRegExp`, `partNumber`, `partNumberRegExp`. The rules are checked in order and the first match wins: `priority` is the position of the rule, from 1. A new rule is the last one unless `priority` is given; writing `priority` moves the rule to that position and shifts the others; without it, a rule keeps its position. Filters on all the properties; default order: the priority.

**Hardware rules** (`/api/v1/compliance/hardware-rules`): list, get, create, replace, update, delete. Properties: `partNumber`, `partNumberRegExp`, `eosDate` (end of sale) and `eolDate` (end of life), as days (`2030-01-01`), `targetGroup`, `driver`, `family`, `familyRegExp`; filters on all of them. For the software and hardware rules, an unknown group or driver, or an invalid regular expression, is a 400.

**Compliance results of a device**: `GET /api/v1/devices/{id}/compliance-results` lists the rules of the policies applying to the device (through its groups): `rule` and `policy` references, `result` (null if never checked), `comment`, `checkDate`, `exemptionExpirationDate`. Filters: `rule`, `ruleName`, `policy`, `policyName`, `result`, `checkDate`, `exemptionExpirationDate`; `q` searches the rule and policy names. An unknown device is a 404.

### Compliance results

`GET /api/v1/compliance-results` (read-only level) lists the compliance results across the devices: the result of the last check of each rule on each device, one row per device and rule (paginated). A result links a device and a rule: it has no `id` nor `url` (and no `id` filter), and a list of results always ends its order with the device and the rule, so that the pages are stable. Properties: `device`, `rule`, `policy` (references), `result` (`CONFORMING`, `NONCONFORMING`, `EXEMPTED`, `INVALIDRULE`, `DISABLED`, `NOTAPPLICABLE`), `comment`, `checkDate`, `exemptionExpirationDate`; the brief view has `device`, `rule`, `policy`, `result` and `checkDate`. Filters: `device`, `deviceName`, `mgmtDomain`, `group` (the groups of the device), `rule`, `ruleName`, `policy`, `policyName`, `result`, `checkDate`, `exemptionExpirationDate`; `q` searches the device, rule and policy names. Default order: device (ID), then rule (ID).

`GET /api/v1/devices/{id}/compliance-results` lists the results of a device; unlike the list above, it also lists the rules which apply to the device but were never checked on it (with a null `result`).

`GET /api/v1/compliance-results/stats` counts the results (see [Statistics](#statistics)): `groupBy` `result`, `policy`, `rule`, `device`, `group`, `mgmtDomain`; time buckets on `checkDate` (default) or `exemptionExpirationDate`. For instance `/api/v1/compliance-results/stats?groupBy=policy,result`.

### Reports

The v1 API has no report endpoints: the reports of the legacy API are queries on the lists and their statistics.

| Legacy report | v1 query |
|---|---|
| Configuration compliance of the groups | `GET /api/v1/devices/stats?groupBy=group,compliant` |
| Software compliance of the groups | `GET /api/v1/devices/stats?groupBy=group,softwareLevel` |
| Hardware support (end of sale/life) statistics | `GET /api/v1/devices/stats?groupBy=eosDate` (or `eolDate`) |
| Configuration changes of the last days | `GET /api/v1/configs/stats?interval=day` |
| Devices without successful snapshot | `GET /api/v1/devices?status=INPRODUCTION&lastSnapshotSuccessDate__lt=<date>` (`lastSnapshotSuccessDate__empty=true`: never) |
| Configuration compliance statuses | `GET /api/v1/compliance-results?...` (counts: `/api/v1/compliance-results/stats?groupBy=policy,result`) |
| Non-compliant devices of a group | `GET /api/v1/compliance-results?group=<id>&result=NONCONFORMING` |
| Devices of a group by software level | `GET /api/v1/devices?group=<id>&softwareLevel=<level>` |
| Devices reaching end of sale/life | `GET /api/v1/devices?eosDate__lte=<date>` (or `eolDate__lte`) |

### Authentication

`POST /api/v1/auth/session` logs in and creates a session (the `NetshotSessionID` cookie, HttpOnly): `{"username": "...", "password": "..."}`, or `{"authorizationCode": "...", "redirectUri": "..."}` for OIDC (one form only); `newPassword` changes the password while logging in (required when it has expired). Answer: `201` with `Location: /api/v1/auth/session` and the session (`url`, `creationDate`, `maxIdleTime` in seconds, `user`); the session ID is only in the cookie. Logging in drops the session the client sent, if any, and creates a new one; a 401 drops it too, the other errors leave it as it is. Errors: 401 wrong credentials (the same answer for an unknown user), 403 expired password (`NETSHOT_EXPIRED_PASSWORD`), 400 invalid body or new password refused by the password policy. The answer is not cacheable (`Cache-Control: no-store`).

`GET /api/v1/auth/session` describes the current session (401 without authentication, 404 for a request authenticated otherwise, by an API token for instance). `DELETE /api/v1/auth/session` logs out: always `204`, even without a session; for a user who isn't local, when OIDC is available, the `X-OIDC-EndSessionEndpoint` header gives the endpoint of the identity provider to end the session there too.

`GET /api/v1/auth/me` (read-only level) describes who the request is authenticated as, whatever the method: `kind` (`USER` or `API_TOKEN`), `authMethod` (`SESSION`, `JWT` or `API_TOKEN`), `username` and `local` (null for an API token), `level` and `role`. `POST /api/v1/auth/me/password` with `{"currentPassword": "...", "newPassword": "..."}` changes the password of the current user (`204`), who must be a local one (400 otherwise, for a wrong current password, or for a password refused by the policy).

### Users

`/api/v1/users`: list, get, create, replace, update and delete (admin level). A user is local (`local: true`, authenticated by its password) or remote (RADIUS, TACACS+ or OIDC: Netshot only gives it its `level`). `username`, `local` and `level` are required; `password` is write-only (required to create a local user, absent to keep the current one, ignored for a remote user), `hasPassword` tells whether there is one. With `If-Match`. A user can't edit nor delete itself (403). Filters: `id`, `username`, `local`, `level`; `q` searches the username.

### API tokens

`/api/v1/api-tokens`: list, get, create and delete (admin level). `POST` takes `{"description": "...", "level": 100}`, and optionally the `token` value to register (32 alphanumeric characters; a random one is generated otherwise). An optional `expirationDate` (in the future) tells when the token stops being accepted: its requests then get a `401`, and the token remains listed until it is deleted. Without it, the token never expires. It can't be changed afterwards. The `201` answer holds the value in `token`: it is the only time it is given (Netshot only keeps a hash of it), and the answer is not cacheable. Filters: `id`, `description`, `level`, `creationDate`, `expirationDate`.

### Hooks

`/api/v1/hooks`: list, get, create, replace, update and delete (admin level). A hook has a `type` (`WEB`: posts the event to a URL), a `name`, `enabled` (true if absent), its `triggers` (`[{"type": "POST_TASK", "item": "TAKE_SNAPSHOT"}]`: the `item` of a `POST_TASK` trigger is a type of task, as the `type` of the tasks; replaced as a whole) and, for a `WEB` hook, `action` (`POST_JSON`, `POST_XML` or `POST_YAML`), `targetUrl`, `httpsCaTrustMode` and `httpsCustomCaCertificate`. The `targetUrl` is returned: it shouldn't carry credentials. The type of a hook can't change. With `If-Match`. Filters: `id`, `name`, `type`, `enabled`, `targetUrl`.

### System

- `GET /api/v1/system/info` (read-only level): `version`, `serverTime`, `sessionMaxIdleTime`.
- `GET /api/v1/system/cluster/members` (admin level): the members of the cluster (empty without clustering), in a single page (selection parameters only: no paging, sort, search or filter).
- `GET /api/v1/system/cluster/master` (no authentication): `clusterEnabled`, `master`, `currentMasterId`; `200` on the master (or without clustering), `503` on another member, so a load balancer can use it to reach the master only.
- `GET /api/v1/system/services` (admin level): the services of the server (task manager, Syslog server, web server...) with their `state`, `healthy` and `stats`, in a single page (selection parameters only). The `name` of a service is its stable identifier (`database`, `device-drivers`, `oidc-discovery`, `task-lock-manager`, `cluster-manager`, `vault-token-refresher`, `ssh-client`, `task-manager`, `syslog-server`, `snmp-trap-receiver`, `ssh-server`, `rest-server`), `display` its label.
- `GET /api/v1/health` (no authentication): `{"status": "UP"}` (`200`) when all the services run and are healthy, `{"status": "DOWN"}` (`503`) otherwise, including while the server starts or stops. It tells nothing else. For a Kubernetes probe: `httpGet: {path: /api/v1/health, port: 8443, scheme: HTTPS}`.
