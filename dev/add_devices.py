"""
Adds the simulated devices of the dev stack to Netshot, through its API, with a diagnostic and compliance rules for
them. What already exists (looked up by name or address) is left as it is. Run by the add-devices service
(compose.dev.yaml).
"""
import json
import sys
import time
from urllib.error import HTTPError
from urllib.parse import urlencode
from urllib.request import Request, urlopen

API = "http://netshot:8080/api/v1"

DEVICES = {"router1": "CiscoIOS12", "router2": "JuniperJunos", "router3": "CiscoIOS12"}

DESCRIPTION_RULE = r"""
/**
 * Checks that the Ethernet interfaces which aren't disabled have a description.
 */
function check(device) {
    let missing;
    if (device.get("type") === "Cisco IOS and IOS-XE") {
        missing = Toolbox.ConfigTree.parse(device.get("runningConfig"))
            .findWithoutChild(/^interface (\S*Ethernet\S+)/, /^(description .+|shutdown)$/);
    }
    else if (device.get("type") === "Juniper Junos") {
        missing = Toolbox.ConfigTree.parse(device.get("configuration"), { syntax: "braces" })
            .find(/^interfaces$/)
            .flatMap((node) => node.findWithoutChild(/^([gx]e-\S+)$/, /^(description .+|disable)$/));
    }
    else {
        return NOTAPPLICABLE;
    }
    if (missing.length > 0) {
        return {
            result: NONCONFORMING,
            comment: `No description on ${missing.map((node) => node.match[1]).join(", ")}`,
        };
    }
    return CONFORMING;
}
"""

NTP_RULE = r'''
from netshot.toolbox import ConfigTree

def check(device):
    """Checks that a NTP server is configured."""
    if device.get("type") == "Cisco IOS and IOS-XE":
        config = ConfigTree.parse(device.get("running_config"))
        servers = config.find_values(r"^ntp server (\S+)")
    elif device.get("type") == "Juniper Junos":
        config = ConfigTree.parse(device.get("configuration"), syntax="braces")
        servers = [server for system in config.find(r"^system$") for ntp in system.find(r"^ntp$")
                   for server in ntp.find_values(r"^server (\S+)")]
    else:
        return result_option.NOTAPPLICABLE
    if not servers:
        return {"result": result_option.NONCONFORMING, "comment": "No NTP server"}
    return {"result": result_option.CONFORMING, "comment": "NTP server: " + ", ".join(servers)}
'''

headers = {"Content-Type": "application/json", "Accept": "application/json"}


def call(method, path, body=None):
    data = json.dumps(body).encode() if body else None
    with urlopen(Request(API + path, data, headers, method=method), timeout=30) as response:
        if response.headers["Set-Cookie"]:
            # By hand: a cookie jar doesn't send a Secure cookie over HTTP
            headers["Cookie"] = response.headers["Set-Cookie"].split(";")[0]
        return json.load(response)


def login():
    print("Waiting for Netshot to start")
    for _ in range(120):
        try:
            return call("POST", "/auth/session", {"username": "admin", "password": "netshot"})
        except HTTPError as e:
            if e.code == 401:
                sys.exit("The default admin account was changed: simulated devices not added")
        except OSError:
            pass
        time.sleep(1)
    sys.exit("Netshot doesn't answer: simulated devices not added")


def find_or_create(path, body, *keys):
    """Gets the ID of the object having the given properties (by default the name) of the body, created if there is none."""
    query = urlencode({key: body[key] for key in keys or ["name"]})
    found = call("GET", f"{path}?{query}")["results"]
    if found:
        return found[0]["id"]
    created = call("POST", path, body)
    # The answer about a new device is its snapshot task
    print("Added", path.strip("/"), body.get("name") or ", ".join(str(body[key]) for key in keys))
    return created["id"]


def add_compliance(group):
    """Adds the diagnostic and the rules, before the devices: they are then applied after their first snapshot."""
    find_or_create("/diagnostics", {"name": "System image", "type": "SIMPLE", "resultType": "TEXT", "enabled": True,
        "targetGroup": group, "driver": "CiscoIOS12", "cliMode": "enable", "command": "show version",
        "modifierPattern": r'(?s).*System image file is "(.*?)".*', "modifierReplacement": "$1"})

    policy = find_or_create("/compliance/policies", {"name": "Simulated devices", "targetGroups": [group]})
    for rule in (
        {"name": "SSH only on the VTY lines", "type": "TEXT", "driver": "CiscoIOS12", "field": "runningConfig",
            "context": "^line vty .*", "text": r"(?m)^ *transport input ssh$", "regExp": True},
        {"name": "Description of the interfaces", "type": "JAVASCRIPT", "script": DESCRIPTION_RULE.lstrip()},
        {"name": "NTP server", "type": "PYTHON", "script": NTP_RULE.lstrip()},
    ):
        find_or_create("/compliance/rules", {**rule, "policy": policy, "enabled": True}, "name", "policy")

    for rule in (
        {"driver": "CiscoIOS12", "softwareVersion": r"^15\..*", "softwareVersionRegExp": True, "level": "BRONZE"},
        {"driver": "JuniperJunos", "level": "GOLD"},
    ):
        find_or_create("/compliance/software-rules", {**rule, "targetGroup": group}, "driver", "targetGroup")
    # Dates for the example, not the ones of Cisco
    find_or_create("/compliance/hardware-rules", {"driver": "CiscoIOS12", "partNumber": "CSR1000V", "targetGroup": group,
        "eosDate": "2025-06-30", "eolDate": "2030-06-30"}, "partNumber", "targetGroup")


def main():
    login()
    # The server address is required, but not used by the simulated devices
    domain = find_or_create("/domains", {"name": "Simulated", "server4Address": "192.0.2.1"})
    credentials = find_or_create("/credential-sets", {"name": "Simulated", "type": "SSH",
        "username": "admin", "password": "admin", "superPassword": "admin"})
    group = find_or_create("/groups", {"name": "Simulated devices", "type": "DYNAMIC", "query": f"[Domain] is {domain}"})
    add_compliance(group)
    for address, driver in DEVICES.items():
        find_or_create("/devices", {"mgmtAddress": address, "driver": driver, "mgmtDomain": domain,
            "accesses": [{"accessName": "ssh", "globalCredentialSet": credentials}]}, "mgmtAddress")
    print("The simulated devices are in Netshot")


if __name__ == "__main__":
    try:
        main()
    except HTTPError as e:
        sys.exit(f"{e} on {e.url}: {e.read().decode()}")
