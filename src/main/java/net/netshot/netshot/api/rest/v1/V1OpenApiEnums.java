/**
 * Copyright 2013-present Netshot
 * 
 * This file is part of Netshot project.
 * 
 * Netshot is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 * 
 * Netshot is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 * 
 * You should have received a copy of the GNU General Public License
 * along with Netshot.  If not, see <http://www.gnu.org/licenses/>.
 */
package net.netshot.netshot.api.rest.v1;

import java.util.Map;

/**
 * The descriptions of the enumerations of the v1 OpenAPI document, by schema name: what the enumeration is, and the
 * meaning of each of its values (the clients get them without reading the code).
 */
final class V1OpenApiEnums {

	private static final Map<String, String> DESCRIPTIONS = Map.ofEntries(
		Map.entry("AttributeLevel", describe("What a driver attribute describes",
			"DEVICE", "the device (one current value)",
			"CONFIG", "each configuration")),
		Map.entry("AttributeType", describe("Type of an attribute",
			"TEXT", "short text",
			"LONGTEXT", "long text (downloaded apart for a configuration)",
			"NUMERIC", "number",
			"BINARY", "true or false",
			"BINARYFILE", "file (downloaded apart)",
			"DATE", "date",
			"ENUM", "one of a list of values")),
		Map.entry("ClusterMemberStatus", describe("Status of a cluster member",
			"MASTER", "the master: it assigns the tasks",
			"MEMBER", "an active member, not the master",
			"NEGOTIATING", "starting: the master is being chosen",
			"EXPIRED", "not seen for a while")),
		Map.entry("ComplianceResultValue", describe("Result of the check of a rule on a device",
			"CONFORMING", "the device conforms to the rule",
			"NONCONFORMING", "the device does not conform to the rule",
			"NOTAPPLICABLE", "the rule does not apply to the device",
			"EXEMPTED", "the device is exempted from the rule",
			"DISABLED", "the rule is disabled",
			"INVALIDRULE", "the rule is invalid, or its evaluation failed")),
		Map.entry("ConfigDeltaType", describe("Type of a difference between two configurations",
			"CHANGE", "changed lines",
			"INSERT", "added lines",
			"DELETE", "removed lines")),
		Map.entry("ConformanceLevel", describe("Level of a software version, given by the software rules",
			"GOLD", "gold",
			"SILVER", "silver",
			"BRONZE", "bronze",
			"UNKNOWN", "no rule matches the device")),
		Map.entry("CredentialSetType", describe("Type of credential set",
			"SSH", "SSH user name and password",
			"SSH_KEY", "SSH user name and private key",
			"TELNET", "Telnet user name and password",
			"HTTP", "HTTP(S) user name and password",
			"SNMP_V1", "SNMP v1 community",
			"SNMP_V2C", "SNMP v2c community",
			"SNMP_V3", "SNMP v3 user")),
		Map.entry("DeviceAttributeType", describe("Type of an attribute of a device",
			"TEXT", "short text",
			"LONGTEXT", "long text",
			"NUMERIC", "number",
			"BINARY", "true or false")),
		Map.entry("DeviceNetworkClass", describe("Kind of network device",
			"FIREWALL", "firewall",
			"LOADBALANCER", "load balancer",
			"ROUTER", "router",
			"SERVER", "server",
			"SWITCH", "switch",
			"SWITCHROUTER", "layer 3 switch",
			"ACCESSPOINT", "wireless access point",
			"WIRELESSCONTROLLER", "wireless controller",
			"CONSOLESERVER", "console server",
			"VOICEGATEWAY", "voice gateway",
			"UNKNOWN", "not known")),
		Map.entry("DeviceStatus", describe("Administrative status of a device",
			"INPRODUCTION", "in production",
			"PREPRODUCTION", "in pre-production",
			"DISABLED", "disabled: no snapshot, script nor compliance check")),
		Map.entry("DiagnosticResultType", describe("Type of the result of a diagnostic",
			"TEXT", "short text",
			"LONGTEXT", "long text",
			"NUMERIC", "number",
			"BINARY", "true or false")),
		Map.entry("DiagnosticType", describe("Type of diagnostic",
			"SIMPLE", "the output of a CLI command",
			"JAVASCRIPT", "a JavaScript script",
			"PYTHON", "a Python script")),
		Map.entry("DriverLocationType", describe("Where a driver comes from",
			"EMBEDDED", "the drivers shipped with Netshot",
			"FILE", "a file of the user drivers folder")),
		Map.entry("DriverProtocol", describe("Protocol of an access to a device",
			"SSH", "SSH",
			"TELNET", "Telnet",
			"SNMP_V1", "SNMP v1",
			"SNMP_V2C", "SNMP v2c",
			"SNMP_V3", "SNMP v3",
			"HTTP", "HTTP",
			"HTTPS", "HTTPS")),
		Map.entry("DriverValueType", describe("Type of an option of a driver, or of an input of a script",
			"TEXT", "text",
			"BOOLEAN", "true or false")),
		Map.entry("GroupType", describe("Type of device group",
			"STATIC", "a fixed list of devices",
			"DYNAMIC", "the devices matching a query")),
		Map.entry("HookTriggerType", describe("Event which triggers a hook",
			"POST_TASK", "the end of a task (of the type given by the item)")),
		Map.entry("HttpsCaTrustMode", describe("How the certificate of an HTTPS server is trusted",
			"SYSTEM_TRUSTSTORE", "issued by an authority of the system trust store, for this host name",
			"CUSTOM_CA", "issued by the given authority, for this host name",
			"TRUST_ANY", "any certificate (no verification)")),
		Map.entry("IpAddressUsage", describe("Usage of an IP address of an interface",
			"PRIMARY", "primary address",
			"SECONDARY", "secondary address",
			"VRRP", "VRRP virtual address",
			"HSRP", "HSRP virtual address",
			"SECONDARYVRRP", "secondary VRRP virtual address",
			"SECONDARYHSRP", "secondary HSRP virtual address")),
		Map.entry("ServiceState", describe("State of a service of the server",
			"NEW", "not started yet",
			"STARTING", "being started",
			"RUNNING", "started",
			"STOPPING", "being stopped",
			"STOPPED", "stopped",
			"FAILED", "failed to start or to stop")),
		Map.entry("SnmpV3AuthProtocol", describe("SNMP v3 authentication protocol",
			"NONE", "no authentication",
			"MD5", "HMAC-MD5-96",
			"SHA", "HMAC-SHA-96",
			"HMAC128SHA224", "HMAC-128-SHA-224",
			"HMAC192SHA256", "HMAC-192-SHA-256",
			"HMAC256SHA384", "HMAC-256-SHA-384",
			"HMAC384SHA512", "HMAC-384-SHA-512")),
		Map.entry("SnmpV3PrivProtocol", describe("SNMP v3 privacy protocol",
			"NONE", "no encryption",
			"DES", "DES",
			"DES3", "triple DES",
			"AES128", "AES with a 128-bit key",
			"AES192", "AES with a 192-bit key",
			"AES256", "AES with a 256-bit key")),
		Map.entry("SshHostKeyVerification", describe("How the SSH host key of a device is verified",
			"TRUST_ANY", "any key (no verification)",
			"TRUST_KNOWN", "the known keys only (the first key is learned when none is known)")),
		Map.entry("TaskScheduleMode", describe("How the device tasks of a group task run",
			"PARALLEL", "at the same time (as far as there are threads)",
			"SEQUENTIAL", "one after the other")),
		Map.entry("TaskScheduleType", describe("When a task runs",
			"ASAP", "as soon as possible, once",
			"AT", "once, at the reference date",
			"HOURLY", "every N hours from the reference date (N: the schedule factor)",
			"DAILY", "every N days",
			"WEEKLY", "every N weeks",
			"MONTHLY", "every N months")),
		Map.entry("TaskStatus", describe("Status of a task",
			"NEW", "created, not scheduled yet",
			"SCHEDULED", "planned, its date has not come yet",
			"WAITING", "its date has come, it waits for a thread or for a server to run it",
			"RUNNING", "being executed",
			"SUCCESS", "finished without error",
			"FAILURE", "finished with an error (see its log)",
			"CANCELLED", "cancelled before its end",
			"DELAYED", "not used anymore")),
		Map.entry("TaskType", describe("Type of task",
			"TAKE_SNAPSHOT", "captures the configuration of a device",
			"RUN_DIAGNOSTICS", "runs the diagnostics of a device",
			"CHECK_COMPLIANCE", "checks the compliance of a device",
			"RUN_DEVICE_SCRIPT", "runs a script on a device",
			"DISCOVER_DEVICE_TYPE", "finds the driver of a new device (created by the server only)",
			"SCAN_SUBNETS", "scans subnets for new devices",
			"PURGE_DATABASE", "deletes old data",
			"TAKE_GROUP_SNAPSHOT", "captures the configuration of the devices of a group or list",
			"CHECK_GROUP_COMPLIANCE", "checks the configuration compliance of the devices of a group or list",
			"CHECK_GROUP_SOFTWARE", "checks the software and hardware compliance of the devices of a group or list",
			"RUN_GROUP_DIAGNOSTICS", "runs the diagnostics of the devices of a group or list",
			"RUN_DEVICE_GROUP_SCRIPT", "runs a script on the devices of a group or list")),
		Map.entry("VaultAuthMethod", describe("How Netshot authenticates to a Vault instance",
			"APPROLE", "AppRole (role ID and secret ID)",
			"JWT", "JWT of an identity provider (client credentials)")),
		Map.entry("WebHookAction", describe("What a web hook sends",
			"POST_JSON", "a POST request with a JSON body",
			"POST_XML", "a POST request with an XML body",
			"POST_YAML", "a POST request with a YAML body")));

	private V1OpenApiEnums() {
	}

	private static String describe(String description, String... values) {
		StringBuilder text = new StringBuilder(description).append(":");
		for (int i = 0; i < values.length; i += 2) {
			text.append("\n- `").append(values[i]).append("`: ").append(values[i + 1]);
		}
		return text.toString();
	}

	/**
	 * Gets the description of an enumeration.
	 *
	 * @param schema the name of the schema of the enumeration
	 * @return the description (Markdown), or null if the enumeration isn't described
	 */
	static String descriptionOf(String schema) {
		return DESCRIPTIONS.get(schema);
	}
}
