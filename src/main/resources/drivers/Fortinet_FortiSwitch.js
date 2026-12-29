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

const Info = {
	name: "FortinetFortiSwitch",
	description: "Fortinet FortiSwitch",
	author: "Netshot Team",
	version: "1.1"
};

const Config = {
	"osVersion": {
		type: "Text",
		title: "FortiSwitchOS version",
		comparable: true,
		searchable: true,
		checkable: true,
		dump: {
			pre: "## FortiSwitchOS version:",
			preLine: "##  "
		}
	},
	"configuration": {
		type: "LongText",
		title: "Configuration",
		comparable: true,
		searchable: true,
		checkable: true,
		dump: {
			pre: "## Configuration (taken on %when%):",
			post: "## End of configuration"
		}
	}
};

const Device = {
	"haPeer": {
		type: "Text",
		title: "HA peer name",
		searchable: true,
		checkable: true,
	},
	"haGroupName": {
		type: "Text",
		title: "HA group name",
		searchable: true,
		checkable: true,
	},
	"haGroupId": {
		type: "Text",
		title: "HA group ID",
		searchable: true,
		checkable: true
	},
	"haMode": {
		type: "Text",
		title: "HA mode",
		searchable: true,
		checkable: true
	}
};

const CLI = {
	telnet: {
		macros: {
			basic: {
				options: [ "login", "password", "basic", "postLoginBanner" ],
				target: "basic"
			}
		}
	},
	ssh: {
		macros: {
			basic: {
				options: [ "basic", "postLoginBanner" ],
				target: "basic"
			}
		}
	},
	login: {
		prompt: / login: $/i,
		macros: {
			auto: {
				cmd: "$$NetshotUsername$$",
				options: [ "password" ]
			}
		}
	},
	password: {
		prompt: /^Password: $/i,
		macros: {
			auto: {
				cmd: "$$NetshotPassword$$",
				options: [ "loginAgain", "basic" ]
			}
		}
	},
	loginAgain: {
		prompt: / login: $/i,
		fail: "Authentication failed - Telnet authentication failure."
	},
	postLoginBanner: {
		prompt: /^\(Press 'a' to accept\):/,
		macros: {
			auto: {
				cmd: "a",
				noCr: true,
				options: [ "basic" ]
			}
		}
	},
	basic: {
		prompt: /^[A-Za-z0-9_\-\~\.\:\/]+?\s?(\([A-Za-z0-9_\-\~\.\#\s]+?\)\s?)?[#$]\s?$/,
		error: /^(Unknown action|Command fail)/m,
		pager: {
			match: /^--More-- /,
			response: " "
		},
		macros: {}
	}
};

function snapshot(cli, device, config) {
	cli.macro("basic");

	const status = cli.command("get system status");

	const versionMatch = status.match(/Version:\s*(FortiSwitch[^\s]*|FortiSwitchRugged[^\s]*|FortiOS[^\s]*)?\s*v([0-9\.\w\-]+)/i) ||
	                     status.match(/Version:\s*(.*?)\s+v([0-9\.\w\-]+)/i);
	const family = (versionMatch && versionMatch[1] ? versionMatch[1].trim() : "FortiSwitch");
	device.set("family", family);
	const osVersion = (versionMatch && versionMatch[2] ? versionMatch[2].trim() : "Unknown");
	device.set("softwareVersion", osVersion);
	config.set("osVersion", osVersion);

	device.set("networkClass", "SWITCH");

	let useScp = false;
	let globalConfig = null;

	let vdomMode = true;
	try {
		cli.command("config global", { clearPrompt: true });
	}
	catch (e) {
		vdomMode = false;
	}

	try {
		const getSystemGlobalAdminScp = cli.command("get system global | grep admin-scp");
		if (getSystemGlobalAdminScp.match(/enable/)) {
			useScp = true;
		}
	}
	catch (e) {}

	const showSystemInterface = cli.command("show system interface | grep .");
	const showSystemSnmp = cli.command("show system snmp sysinfo | grep .");
	let getHa = "";
	try {
		getHa = cli.command("get system ha status | grep .");
	}
	catch (e) {}
	let showHa = "";
	try {
		showHa = cli.command("show full-configuration system ha | grep .");
	}
	catch (e) {}

	if (vdomMode) {
		try {
			cli.command("end", { clearPrompt: true });
		}
		catch (e) {}
	}

	let configuration = null;
	if (useScp) {
		try {
			configuration = device.textDownload("sys_config", { method: "scp" });
		}
		catch (e) {
			cli.debug("Error with SCP method, falling back to show command");
			useScp = false;
		}
	}

	if (!useScp) {
		try {
			configuration = cli.command("show | grep .", { timeout: 120000 });
		}
		catch (e) {
			configuration = cli.command("show full-configuration | grep .", { timeout: 120000 });
		}
	}

	let hostname = status.match(/Hostname:\s*(.*)$/m);
	if (hostname) {
		device.set("name", hostname[1].trim());
	}
	const serial = status.match(/Serial-Number:\s*(.*)/i);
	if (serial) {
		const serialNo = serial[1].trim();
		const module = {
			slot: "Chassis",
			partNumber: family,
			serialNumber: serialNo
		};
		device.add("module", module);
		device.set("serialNumber", serialNo);
	}
	else {
		device.set("serialNumber", "");
	}

	device.set("contact", "");
	device.set("location", "");
	const sysInfos = cli.findSections(showSystemSnmp, /config system snmp sysinfo/);
	for (const s in sysInfos) {
		const contact = sysInfos[s].config.match(/set contact-info "(.*)"/);
		if (contact) {
			device.set("contact", contact[1]);
		}
		const location = sysInfos[s].config.match(/set location "(.*)"/);
		if (location) {
			device.set("location", location[1]);
		}
	}

	if (getHa) {
		const peerPattern = /^(?:(Master|Slave|Primary|Secondary) *: *)?(.+?) *, +([A-Z0-9]+)(, HA cluster index = [0-9]|, cluster index = [0-9])*$/gm;
		while (true) {
			const match = peerPattern.exec(getHa);
			if (!match) break;
			if (match[2] != device.get("name")) {
				device.set("haPeer", match[2]);
				break;
			}
		}
	}

	if (showHa) {
		const haInfos = cli.findSections(showHa, /config system ha/);
		for (const s in haInfos) {
			const haName = haInfos[s].config.match(/set group-name "(.*)"/);
			device.set("haGroupName", haName ? haName[1] : "");
			const haId = haInfos[s].config.match(/set group-id (.*)/);
			device.set("haGroupId", haId ? haId[1] : "");
			var haMode = haInfos[s].config.match(/set mode (.*)/);
			device.set("haMode", haMode ? haMode[1] : "");
			if (haMode) break;
		}
	}

	const ifMacs = {};
	try {
		const ifconfig = cli.command("fnsysctl ifconfig");
		const macPattern = /^(.+?)\s+Link encap:(.+?)\s+HWaddr ([0-9a-fA-F:]+)/mg;
		while (true) {
			const macMatch = macPattern.exec(ifconfig);
			if (!macMatch) break;
			ifMacs[macMatch[1]] = macMatch[3];
		}
	}
	catch (err) {
		cli.debug("fnsysctl ifconfig failed, MAC addresses cannot be retrieved");
	}

	const interfaces = cli.findSections(showSystemInterface, /^ *edit "(.*)"/m);
	for (const i in interfaces) {
		const networkInterface = {
			name: interfaces[i].match[1],
			ip: []
		};
		const interfaceConfig = interfaces[i].config;
		const ipAddress = interfaceConfig.match(/set ip (\d+\.\d+\.\d+\.\d+) (\d+\.\d+\.\d+\.\d+)/);
		if (ipAddress) {
			const ip = {
				ip: ipAddress[1],
				mask: ipAddress[2],
				usage: "PRIMARY"
			};
			networkInterface.ip.push(ip);
		}
		const vdomMatch = interfaceConfig.match(/set vdom "(.*?)"/);
		if (vdomMatch) {
			networkInterface.virtualDevice = vdomMatch[1];
		}
		if (interfaceConfig.match(/set status down/)) {
			networkInterface.disabled = true;
		}
		const descMatch = interfaceConfig.match(/set description "(.+)"/);
		if (descMatch) {
			networkInterface.description = descMatch[1];
		}
		if (ifMacs[networkInterface.name]) {
			networkInterface.mac = ifMacs[networkInterface.name];
		}
		device.add("networkInterface", networkInterface);
	}

	const removeChangingParts = function(text) {
		if (!text) return "";
		let cleaned = text;
		cleaned = cleaned.replace(/^#conf_file_ver=.*/mg, "");
		cleaned = cleaned.replace(/^ *set (passphrase|password|passwd|secondary-secret) ENC .*$/mg, "");
		cleaned = cleaned.replace(/^ *set private-key "(.|[\r\n])*?"$/mg, "");
		return cleaned;
	}

	if (typeof config.computeHash === "function") {
		config.computeHash(removeChangingParts(configuration));
		config.set("configuration", configuration);
	}
	else {
		config.set("configuration", configuration);
	}
}

function analyzeTrap(trap) {
	return trap["1.3.6.1.6.3.1.1.4.1.0"] == "1.3.6.1.4.1.12356.101.6.0.1003" ||
		trap["1.3.6.1.6.3.1.1.4.1.0"] == "1.3.6.1.4.1.12356.106.6.0.1003" ||
		trap["1.3.6.1.6.3.1.1.4.1.0"] == "1.3.6.1.2.1.47.2.0.1";
}

function snmpAutoDiscover(sysObjectID, sysDesc) {
	return (sysObjectID && sysObjectID.indexOf("1.3.6.1.4.1.12356.106.") === 0) ||
	       (sysDesc && /FortiSwitch/i.test(sysDesc));
}
