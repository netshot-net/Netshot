# Devices

The Devices section is where you browse the devices Netshot manages, search across them, and start tasks to refresh their status or configure them.

A *device* is a network device as seen by Netshot. What Netshot can see and do with a device — vendor, family, data collected, automatic discovery and snapshots — depends entirely on the [device driver](device-drivers.md) loaded for it.

## Adding devices

Before adding a device, you must have created the required [credential sets](administration.md#device-credentials) in the Admin page. Adding devices requires a read-write role.

To add a single device:

- On the Devices page, click **Add device...**.
- Select the [domain](administration.md#device-domains) for the device.
- Enter the device's management IP address, or a hostname the Netshot server can resolve.
- Check **Autodiscover** to have Netshot identify the device driver via SNMP (requires a valid SNMP credential set); otherwise select the device driver manually.
- Optionally enter **Comments** and [**Tags**](#device-tags) for the device — they are applied as soon as the device is created (after a successful discovery, in autodiscovery mode).
- Once the driver is known, it is assigned to the device and Netshot starts a snapshot task to capture the device's data, including its current configuration.

To add many devices at once:

- **Add device...** dropdown → **Scan subnet(s) for devices...**
- Select the domain for the discovered devices.
- Enter one IP address (e.g. `1.2.3.4`, `2001:db8::1`) or subnet (e.g. `1.2.3.0/24`, `2001:db8::/120`) per entry, then click **Run**. The biggest subnets which can be scanned are `/22` in IPv4 and `/118` in IPv6 (1024 addresses). Only unicast addresses can be scanned.
- Netshot polls each address with the SNMP credential sets known for the domain and creates devices from the responses.

## Searching for devices

Type a device's name (or virtual name, e.g. a VDC) or IP address in the **Search...** box and press Enter. Click the clear (✕) button to remove the filter.

For more complex queries, open **Advanced search** and build a logical search expression with the provided buttons. Selecting a device driver lets you filter on fields specific to that driver.

An expression (typed in the box, starting with `[`, `(` or `not`, or built with the advanced search) is shown, once the search ran, as Netshot applies it: the same expression in its standard form (e.g. `[family]   IS "Cisco ISR"` becomes `[Family] is "Cisco ISR"`), which the page link keeps. If the expression is invalid, the reason (e.g. the position of a syntax error) is shown under the box.

To find devices by tag, use the **Tags** attribute in the advanced search (it suggests the existing tags), or type an expression such as `[Tag] is "core"` directly. All the text operators are supported (`is`, `contains`, `containsnocase`, `startswith`, `endswith`, `matches`); a device matches as soon as one of its tags matches. Clicking a tag badge on a device runs this search for you.

To find devices by IP address, use the `[IP]` attribute, which compares the management address and the interface addresses (IPv4 or IPv6) of the devices:

- `[IP] is 10.0.0.1`: the management address or an interface address is `10.0.0.1`.
- `[IP] is 10.0.0.1/24`: an interface has the address `10.0.0.1` with a `/24` mask.
- `[IP] in 10.0.0.0/16`: the management address or an interface address is in `10.0.0.0/16`.
- `[IP] contains 10.0.0.5`: the subnet of an interface contains `10.0.0.5` (for example an interface `10.0.0.1/24`).

In the text comparisons (`is`, `contains`, `startswith`...), the `%` and `_` characters match literally.

## Exporting the device list

The download button above the device list opens the **Export data** dialog of the [reports](reports.md#data-export), for the devices of the list: all the devices matching the current search or group, or only the selected devices (up to 500; select all to export the whole list). The format and the additional sheets are the same as in the reports. When only the selected devices are exported to Excel, the _Summary_ sheet gives their number (_Selected Devices_).

## Device groups

Groups let you organize devices for filtering, for running tasks over many devices at once, as the target of [compliance policies](compliance.md), and to break down [reports](reports.md). Managing groups requires a read-write role.

To create a group: **Add devices...** dropdown → **Add a group...**, then choose its type — **static** (devices selected manually) or **dynamic** (devices matched by a saved search expression, automatically re-evaluated whenever the group definition or a device changes). The type can't be changed after creation.

Selecting a group in the group tree filters the device list to its members and reveals **Edit**/**Delete** buttons.

- Arrange groups hierarchically by entering a folder path, e.g. `Backbone A/Core devices/P routers` — this only affects how groups are displayed.
- Check **Hide this group in reports** to keep a group usable for filtering/policies without it showing up in reports.
- Deleting a group also deletes any policy or scheduled task associated with it.

## Device information

Selecting a device in the list opens its detail view. The **General** tab shows:

| Field | Source |
|---|---|
| Name | Hostname, captured by the driver during snapshots |
| Management address | The address (IP or hostname) Netshot uses to reach the device |
| Management domain | The device's assigned domain |
| Location / Contact | Captured by the driver, often from SNMP location/contact |
| Network class | ROUTER, SWITCH, FIREWALL, LOAD-BALANCER, etc., set by the driver |
| Device driver | The driver used to talk to the device — cannot be changed without deleting the device |
| Family / Software version / Serial number | Captured by the driver |
| Creation date / Last change | Set by Netshot |
| Comments | Free text, set manually or by a script (run script, diagnostic, compliance rule) |
| Tags | Free-form labels, set manually or by a script — see [Device tags](#device-tags) |
| Member of | Groups the device belongs to |

Additional fields may appear depending on the driver. The **Interfaces** and **Modules** tabs are populated by the driver during snapshots, with accuracy depending on what the driver's CLI parsing can extract.

## Configuration history

The **Configurations** tab lists the device's configuration history. What's stored in a configuration entry — and what counts as *comparable* — is defined by the driver; typically anything that changes over time and is worth tracking.

Click a date to view that configuration's content. Click **Compare** to see the differences between two successive configurations in a new window (allow popups). Comparable items are diffed automatically. Use **Previous**/**Next** to step through history, or drag two non-successive dates onto the **Drop to Diff** targets and click **Compare**.

Long text items (e.g. a full running configuration) can be viewed in a new window via **View**, or downloaded via **Download**.

## Device properties

Editable via the wrench icon in the device toolbar (requires read-write role):

- **Name** — read-only, set by the driver.
- **Management address** — the IP or hostname Netshot uses to reach the device; can be changed if needed.
- **Domain** — the device's [management domain](administration.md#device-domains).
- **Credential sets** — which set(s) to try, in order, when connecting.
- **In case of failure, also try all known credentials** — falls back to every credential set associated with the device's domain (or with no domain) if the selected set(s) fail.
- **Comments** — free text.
- **Tags** — free-form labels; type a new tag and press Enter (or a comma), or pick one of the tags already used on other devices from the suggestions.

Depending on the device's driver, extra **driver-defined options** may also be editable here — admin-configurable settings the driver reads back at runtime (for example, a "take full backup archive" toggle). Which options exist, and their type, is defined by the driver — see [Device drivers](device-drivers.md).

A device can have several **network accesses** (management addresses), each independently configurable — see [Connection security](#connection-security) below for the per-access settings. Disabling a device (toolbar button) stops all snapshot tasks against it until re-enabled.

## Device tags

Tags are free-form, user-defined labels (e.g. `core`, `paris-dc1`, `to-be-replaced`) attached to a device, to classify devices along dimensions the drivers can't know about. A device can carry any number of tags; each tag is up to 255 characters long, surrounding whitespace is trimmed, and tags are case-sensitive.

- Tags are shown on the device's **General** tab; clicking one lists all devices having that tag.
- Tags are set when adding a device or in the device properties, or through the REST API.
- They are never overwritten by snapshots, but scripts can read and change them: [run scripts](#running-scripts-on-devices), [JavaScript/Python diagnostics](diagnostics.md#javascript-based-diagnostics) and [script-based compliance rules](compliance.md#script-based-rules) can call `device.get("tags")`, `device.add("tag", "name")` and `device.remove("tag", "name")`.
- Tags can be used in device searches (`[Tag] is "core"`), and therefore as the definition of dynamic groups — e.g. a compliance rule can tag non-compliant devices, and a dynamic group gathers them.

## Connection security

Each network access on a device — not just the primary one — carries its own connection-security settings, independent of the credential set used.

**SSH host key verification**, for SSH-based access:

- **Trust any** (the default) — accept any host key presented by the device (offers no protection against interception). No key is learned nor saved.
- **Trust known keys** — to choose in the access settings (web UI or REST API) to verify the host key. Trust on first use: while no key is known, the first host key presented is learned and saved on the access once the connection succeeds; afterwards, only a matching key is accepted, a different one fails the connection (the task log tells why), and a key of another algorithm is rejected rather than silently trusted. Known keys can also be pasted in manually (one per line, `<algorithm> <base64-key>`; a `known_hosts` line is accepted, its host names and comment are dropped). After an expected change of the key (device reinstalled), clear the known keys: the next connection learns the new key. The verification also applies to the additional SSH sessions opened by a driver to download files (SCP/SFTP).

**HTTPS certificate trust**, for HTTP(S)-based access:

- **System truststore** (the default) — validate against the JVM's default trust store; the connection hostname is verified against the certificate.
- **Custom CA** — validate against a CA certificate you paste in (PEM, one certificate or a bundle); the connection hostname is verified against the certificate.
- **Trust any** — accept any server certificate, no hostname check (offers no protection against interception).

!!! note
    Hostname verification isn't offered as an independent toggle: outside of **Trust any**, it's always enabled together with certificate validation — checking the hostname alone, without validating the certificate chain, wouldn't add real protection.

A device's management address can be an IPv4 address, an IPv6 address or a resolvable hostname.

- An IPv6 address is stored and shown in its canonical form (`2001:DB8:0:0::1` becomes `2001:db8::1`).
- A link-local IPv6 address (`fe80::/10`) is refused: it can only be reached through a given network interface.
- When a hostname resolves to both IPv4 and IPv6 addresses, the first one given by Java is used: IPv4 by default. Start Netshot with `-Djava.net.preferIPv6Addresses=true` (or `system`, to follow the order of the system) to change this. The other addresses aren't tried if the first one doesn't answer.

## Snapshots

Scheduling snapshots requires a read-write role.

During a snapshot, Netshot connects to the device — over SSH or Telnet, depending on the credentials available and what the [driver](device-drivers.md) supports — then delegates the actual data collection to the driver.

- Click **Snapshot** in the device toolbar to force one immediately.
- Like any other [task](tasks.md), snapshots can be scheduled to repeat.
- Snapshot a group of devices via **Schedule task...** in the main toolbar.
- If a device sends SNMP traps or Syslog messages on configuration change (and its driver supports detecting this), Netshot can trigger an automatic snapshot a few minutes later. This requires the device to be configured to send those messages to Netshot, and the [SNMP trap receiver](../configuration-reference.md#snmp-trap-receiver) or [Syslog server](../configuration-reference.md#syslog-server) to be enabled.

## Running scripts on devices

Custom JavaScript scripts can be written and run against a device (or a group of devices) — for example to push a configuration change. Open the run-script dialog via the **Play** button in the device toolbar.

A script must define a `run` function, its entry point, receiving two arguments:

- `cli` — runs commands on the device and collects output. `cli.macro("name")` runs a macro defined by the device driver (typically used to switch CLI mode); `cli.command("command")` runs a single command.
- `device` — represents the device, and can be used to read data collected by the last snapshot (`device.get(...)`). It can also update the device [tags](#device-tags) and comments: `device.add("tag", "name")`, `device.remove("tag", "name")`, `device.set("comments", "text")` (at most 4096 characters: a longer text is a script error).

Scripts can declare custom input parameters, requested from the user at run time:

```js
const Input = {
    snmpLocation: {
        label: "Location",
        description: "E.g. FR - Toulouse",
        regExp: /[A-Z]{2} - .+/,
    },
    snmpContact: {
        label: "Contact",
        optional: true,
    },
};

function run(cli, device) {
    // Change SNMP location and contact
    const { snmpLocation, snmpContact } = cli.userInputs;
    cli.macro("configure");
    cli.command(`snmp-server location ${snmpLocation}`);
    if (snmpContact) {
        cli.command(`snmp-server contact ${snmpContact}`);
    }
    else {
        cli.command(`no snmp-server contact`);
    }
    cli.macro("end");
    cli.macro("save");
}
```

When the script runs, Netshot shows a form for the declared inputs (here `snmpLocation` and `snmpContact`), and the values become available in `cli.userInputs`.

The fields of an input definition: `label` (the input name, capitalized, by default), `description`, `type` (`text` by default, or `boolean`), `optional` (`false` by default), `choices` (the allowed values of a text input), `regExp` (a regular expression the value of a text input must match), `default` and `secret`.

**Secret inputs.** A text input declared with `secret: true` takes a secret, such as a password (it can't have `choices` or a `default` value):

```js
const Input = {
    adminPassword: {
        label: "New admin password",
        secret: true,
    },
};
```

Its value is typed in a password field, or read from a Vault instance instead (the key button of the field picks the source, then type the path and key of the secret, as for the device credentials). Only the Vault instances allowing the [non-admin use](administration.md#vault-instances) are offered. Netshot stores the typed value encrypted, apart from the other inputs, and erases it as soon as the task ends, whatever its result. It is never shown back: the task shows *Secret (hidden)*, *Secret (erased when the task ended)* or the Vault instance and path. A Vault secret is read when the script runs.

The script gets the value in clear text in `cli.userInputs`, as any other input: Netshot doesn't hide it from the script, and doesn't mask it in the logs. So don't log it, and don't enable the full trace of the CLI session when running such a script (the dialog warns about it): the trace records whatever the script sends to the device, and the debug log is kept with the task.

A typed secret value is only given to one run: the next occurrences of a repeating task fail at start, saying the values aren't available anymore, and the task isn't repeated after them. To repeat a script with a secret input, read the secret from Vault.

Scripts can be organized into folders for easier management, and saved/reloaded with the **Load**/**Save** buttons. When running a script against a device, you can also ask Netshot to automatically take a snapshot afterwards, and/or chain a diagnostics run and a compliance check once the script completes.
