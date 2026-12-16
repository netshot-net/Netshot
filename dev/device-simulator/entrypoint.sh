#!/bin/sh
# Starts real snmpd (config as reported by the driver's own script - see
# "snmp config" below), real sshd, and a real telnetd (via socat, since
# telnetd itself only knows how to run under inetd) for the driver named by
# NETSHOT_SIMULATOR_DRIVER (default: Cisco_IOS).
#
# NETSHOT_SIMULATOR_DRIVER must match one of the driver filenames under
# src/main/resources/drivers/ (case sensitive), e.g. Cisco_IOS, Juniper_Junos.
# Adding a new simulated device only requires dropping a matching .js file
# into this folder - nothing here needs to change.
#
# Each script is a tiny multi-command CLI of its own:
#   node <script>.js snmp config    - print a full snmpd.conf, or nothing
#   node <script>.js ssh start      - start the CLI already "authenticated"
#                                     (real sshd already did password auth)
#   node <script>.js telnet start   - prompt for credentials itself first (a
#                                     real device's CLI does the same over
#                                     Telnet - there's no transport-level
#                                     auth to rely on), then start the CLI
#
# NETSHOT_SIMULATOR_NAME/_VERSION/_MGMT_IP/_LOCATION/_CONTACT/_SERIAL (all
# optional, each script defaults to its own canned value when unset) let one
# customize the device identity - e.g. to run several distinct-looking
# instances of the same driver side by side in a demo. sshd/telnetd don't
# forward the container's environment into the session they start, so those
# values are baked as literal exports into the generated wrapper scripts
# below instead of being left to environment inheritance.
#
# NETSHOT_SIMULATOR_MGMT_IP gives the addresses the device shows for its
# management interface (it doesn't change how the container is reached):
#   "auto"            the actual IPv4 and IPv6 addresses of the container
#   "auto4", "auto6"  the ones of one family only
#   a list            addresses with their prefix length, separated by commas:
#                     "192.0.2.5/24,2001:db8::5/64"
# The scripts get the resulting list ("none" if it is empty). Arista_MOS,
# Cisco_AsyncOS and ZPE_NodeGrid only show an IPv4 address.
#
# NETSHOT_SIMULATOR_VARIANT (optional) picks a platform variant in the
# scripts that model several, e.g. Cisco_Sx "sx220", or HPE_ArubaOSSwitch
# "commander" - see each script's header for the ones it knows.
#
# NETSHOT_SIMULATOR_USERNAME/_PASSWORD (default admin/admin) are the
# SSH/Telnet login credentials. Telnet checks them itself (see each script's
# "telnet start" - a real device's CLI does its own prompting, there's no
# transport-level auth to rely on), but SSH auth happens at the OS/PAM level
# before our script ever runs, so the matching Linux account is created (or
# renamed/re-passworded, if it already exists as a leftover from a previous
# driver's env) right here, every time the container starts.
set -e

DRIVER="${NETSHOT_SIMULATOR_DRIVER:-Cisco_IOS}"
USERNAME="${NETSHOT_SIMULATOR_USERNAME:-admin}"
PASSWORD="${NETSHOT_SIMULATOR_PASSWORD:-admin}"
SCRIPT_DIR="/opt/netshot-device-simulator"
SHELL_PATH="/usr/local/bin/netshot-simulator-cli"
TELNET_PATH="/usr/local/bin/netshot-simulator-telnet"
SCRIPT="${SCRIPT_DIR}/${DRIVER}.js"

if [ -n "$NETSHOT_SIMULATOR_MGMT_IP" ]; then
	NETSHOT_SIMULATOR_MGMT_IP=$(node -e '
		const setting = process.env.NETSHOT_SIMULATOR_MGMT_IP;
		const families = { auto: ["IPv4", "IPv6"], auto4: ["IPv4"], auto6: ["IPv6"] }[setting];
		const addresses = !families ? setting.split(",") : Object.values(os.networkInterfaces()).flat()
			.filter((a) => !a.internal && families.includes(a.family) && !/^fe[89ab]/i.test(a.address)).map((a) => a.cidr);
		console.log(addresses.map((address) => {
			const [ip, length, ...rest] = address.trim().split("/");
			const bits = { 4: 32, 6: 128 }[net.isIP(ip)];
			if (!bits || ip.includes("%") || rest.length > 0 || !/^\d{1,3}$/.test(length) || +length > bits) {
				console.error(`Invalid NETSHOT_SIMULATOR_MGMT_IP "${address}": auto, auto4, auto6 or a list of address/length is expected`);
				process.exit(1);
			}
			return `${bits === 32 ? ip : new URL(`http://[${ip}]`).hostname.slice(1, -1)}/${+length}`;
		}).join() || "none");
	')
fi

if [ ! -f "$SCRIPT" ]; then
	echo "Unknown NETSHOT_SIMULATOR_DRIVER: ${DRIVER}" >&2
	echo "Available drivers:" >&2
	for f in "${SCRIPT_DIR}"/*.js; do
		echo "  $(basename "$f" .js)" >&2
	done
	exit 1
fi

# By default, snmpd and socat only listen on IPv4
SNMP_LISTEN="udp:161"
TELNET_LISTEN="TCP4-LISTEN:23"
if grep -q . /proc/net/if_inet6 2> /dev/null; then
	SNMP_LISTEN="udp:161,udp6:161"
	TELNET_LISTEN="TCP6-LISTEN:23,ipv6only=0"
fi

SNMP_CONFIG=$(node "$SCRIPT" snmp config)
if [ -n "$SNMP_CONFIG" ]; then
	printf '%s\n' "$SNMP_CONFIG" > /etc/snmp/snmpd.conf
	# "rocommunity" only applies to the IPv4 clients
	printf '%s\n' "$SNMP_CONFIG" | sed -n 's/^rocommunity /rocommunity6 /p' >> /etc/snmp/snmpd.conf
	/usr/sbin/snmpd -Lo -u root -g root "$SNMP_LISTEN"
fi

cat > "$SHELL_PATH" << WRAPPER
#!/bin/sh
export NETSHOT_SIMULATOR_NAME="${NETSHOT_SIMULATOR_NAME}"
export NETSHOT_SIMULATOR_VERSION="${NETSHOT_SIMULATOR_VERSION}"
export NETSHOT_SIMULATOR_MGMT_IP="${NETSHOT_SIMULATOR_MGMT_IP}"
export NETSHOT_SIMULATOR_LOCATION="${NETSHOT_SIMULATOR_LOCATION}"
export NETSHOT_SIMULATOR_CONTACT="${NETSHOT_SIMULATOR_CONTACT}"
export NETSHOT_SIMULATOR_SERIAL="${NETSHOT_SIMULATOR_SERIAL}"
export NETSHOT_SIMULATOR_VARIANT="${NETSHOT_SIMULATOR_VARIANT}"
export NETSHOT_SIMULATOR_USERNAME="${USERNAME}"
export NETSHOT_SIMULATOR_PASSWORD="${PASSWORD}"
export NETSHOT_SIMULATOR_ENABLE_SECRET="${NETSHOT_SIMULATOR_ENABLE_SECRET}"
exec node "$SCRIPT" ssh start
WRAPPER
chmod 755 "$SHELL_PATH"

cat > "$TELNET_PATH" << WRAPPER
#!/bin/sh
export NETSHOT_SIMULATOR_NAME="${NETSHOT_SIMULATOR_NAME}"
export NETSHOT_SIMULATOR_VERSION="${NETSHOT_SIMULATOR_VERSION}"
export NETSHOT_SIMULATOR_MGMT_IP="${NETSHOT_SIMULATOR_MGMT_IP}"
export NETSHOT_SIMULATOR_LOCATION="${NETSHOT_SIMULATOR_LOCATION}"
export NETSHOT_SIMULATOR_CONTACT="${NETSHOT_SIMULATOR_CONTACT}"
export NETSHOT_SIMULATOR_SERIAL="${NETSHOT_SIMULATOR_SERIAL}"
export NETSHOT_SIMULATOR_VARIANT="${NETSHOT_SIMULATOR_VARIANT}"
export NETSHOT_SIMULATOR_USERNAME="${USERNAME}"
export NETSHOT_SIMULATOR_PASSWORD="${PASSWORD}"
export NETSHOT_SIMULATOR_ENABLE_SECRET="${NETSHOT_SIMULATOR_ENABLE_SECRET}"
exec node "$SCRIPT" telnet start
WRAPPER
chmod 755 "$TELNET_PATH"

# The Linux account backing SSH's own (PAM/password) authentication - not
# built into the image, since the username/password are only known at
# container start time.
if id "$USERNAME" > /dev/null 2>&1; then
	usermod -s "$SHELL_PATH" "$USERNAME"
else
	useradd -m -s "$SHELL_PATH" "$USERNAME"
fi
echo "${USERNAME}:${PASSWORD}" | chpasswd

socat "${TELNET_LISTEN},reuseaddr,fork" EXEC:"/usr/sbin/telnetd -E ${TELNET_PATH}" &

ssh-keygen -A
exec /usr/sbin/sshd -D -e
