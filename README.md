# Netshot
Configuration and Compliance Management Software

https://www.netshot.net

## Features

* Configuration backup and history
* Many devices supported
  * Cisco IOS, NX-OS, IOS-XR, ACE, ASA, StarOS
  * Juniper JUNOS
  * Huawei NE
  * Brocade FastIron
  * Fortinet FortiOS
  * Alcatel-Lucent TiMOS
  * Oracle Acme Packet OS
  * Citrix NetScaler SDX
  * ...
  * Check the [complete list of included drivers](src/main/resources/drivers)
* Network inventory
* Software compliance
* Hardware compliance
* Configuration compliance
* Extensibility
* Change automation
* User authentication
* Free

## How to start

Go to https://docs.netshot.net for installation and other instructions.

## Development with Docker Compose

* Basic dev stack: Netshot built from source, live-reloading web UI, simulated devices.

  ```bash
  docker compose -f compose.dev.yaml up --build
  ```

* With demo data (about 5000 more devices, created the first time only):

  ```bash
  docker compose -f compose.dev.yaml -f compose.dev.demo.yaml up --build
  ```

* With a local OIDC identity provider:

  ```bash
  docker compose -f compose.dev.yaml -f compose.dev.oidc.yaml up --build
  ```

* With clustering enabled (two Netshot nodes):

  ```bash
  docker compose -f compose.dev.yaml -f compose.dev.cluster.yaml up --build
  ```

The additional files can be combined. The demo data need Docker Compose 5.3 or later (init containers).

Once the stack is up, open the web interface at https://localhost:8443/ (self-signed certificate, served through the `rproxy` container).

The `router1`, `router2` and `router3` simulated devices are added to Netshot, with their domain and credentials, a group, a diagnostic and examples of compliance rules (text, JavaScript, Python, software and hardware), by the `add-devices` container (script: `dev/add_devices.py`), which runs at each `docker compose up`, then exits. It uses the API with the default `admin` / `netshot` account, and adds nothing if the password of this account was changed. What you delete from these is added again by the next `up`: disable it instead. The credentials of the devices are `admin` / `admin`, with `admin` as enable password (*super password* of the credential set) for `router1` and `router3` (Cisco IOS).

`router3` is only reachable over IPv6: its network has no IPv4. `docker compose -f compose.dev.yaml exec router3 hostname -I` gives its address, to scan its subnet for example (with an SNMP v2c credential set, community `public`). This network needs Docker Engine 28 or later, and IPv6 enabled in the kernel of the host.

In the dev stack, the Netshot image is rebuilt (`--build`) only for backend changes: its jar doesn't embed the web UI (served by Vite from the `webui` container), and the device drivers are read from the working tree (`src/main/resources/drivers`, mounted as the user drivers folder), so a driver change only needs a *Reload drivers* from the admin page.

## Contact

contact@netshot.net

## Related Projects

* https://github.com/scaleway/netbox2netshot
