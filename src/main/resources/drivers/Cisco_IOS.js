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

var Info = {
	name: "CiscoIOS12",
	description: "Cisco IOS, IOS-XE, Catalyst, ISR, IE, Aironet & WLC",
	author: "Netshot Team",
	version: "2.9"
};

var Config = {
	"iosImageFile": {
		type: "Text",
		title: "IOS image file",
		comparable: true,
		searchable: true,
		checkable: true,
		dump: {
			pre: "!! IOS image file:",
			preLine: "!!  "
		}
	},
	"iosVersion": {
		type: "Text",
		title: "IOS version",
		comparable: true,
		searchable: true,
		checkable: true
	},
	"runningConfig": {
		type: "LongText",
		title: "Running configuration",
		comparable: true,
		searchable: true,
		checkable: true,
		dump: {
			pre: "!! Running configuration (taken on %when%):",
			post: "!! End of running configuration"
		}
	},
	"sdwanRunningConfig": {
		type: "LongText",
		title: "SDWAN Running configuration",
		comparable: true,
		searchable: true,
		checkable: true,
		dump: {
			pre: "!! SDWAN running configuration (taken on %when%):",
			post: "!! End of SDWAN running configuration"
		}
	}
};

var Device = {
	"mainMemorySize": {
		type: "Numeric",
		title: "Main memory size (MB)",
		searchable: true,
		checkable: true,
	},
	"configRegister": {
		type: "Text",
		title: "IOS config register",
		searchable: true,
		checkable: true,
	},
	"configurationSaved": {
		type: "Binary",
		title: "Configuration saved",
		searchable: true,
		checkable: true,
	}
};

var CLI = {
	telnet: {
		macros: {
			enable: {
				options: [ "username", "password", "enable", "disable" ],
				target: "enable"
			},
			configure: {
				options: [ "username", "password", "enable", "disable" ],
				target: "configure"
			}
		}
	},
	ssh: {
		macros: {
			enable: {
				options: [ "enable", "disable" ],
				target: "enable"
			},
			configure: {
				options: [ "enable", "disable" ],
				target: "configure"
			}
		}
	},
	username: {
		prompt: /^[Uu]sername:\s?$/,
		macros: {
			auto: {
				cmd: "$$NetshotUsername$$",
				options: [ "password", "usernameAgain" ]
			}
		}
	},
	password: {
		prompt: /^[Pp]assword:\s?$/,
		macros: {
			auto: {
				cmd: "$$NetshotPassword$$",
				options: [ "usernameAgain", "disable", "enable" ]
			}
		}
	},
	usernameAgain: {
		prompt: /^[Uu]sername:\s?$/,
		fail: "Authentication failed - Telnet authentication failure."
	},
	disable: {
		prompt: /^([A-Za-z\-_0-9\.\/]+\>)$/,
		pager: {
			avoid: "terminal length 0",
			match: /^--More--$/,
			response: " "
		},
		macros: {
			enable: {
				cmd: "enable",
				options: [ "enable", "disable", "enableSecret" ],
				target: "enable"
			},
			configure: {
				cmd: "enable",
				options: [ "enable", "disable", "enableSecret" ],
				target: "configure"
			}
		}
	},
	enableSecret: {
		prompt: /^[Pp]assword: /m,
		macros: {
			auto: {
				cmd: "$$NetshotSuperPassword$$",
				options: [ "disable", "enable", "enableSecretAgain" ]
			}
		}
	},
	enableSecretAgain: {
		prompt: /^[Pp]assword: /m,
		fail: "Authentication failed - Wrong enable password."
	},

	enable: {
		prompt: /^([A-Za-z\-_0-9\.\/]+#)$/,
		error: /^% (.*)/m,
		pager: {
			avoid: "terminal length 0",
			match: /^ --More--$/,
			response: " "
		},
		macros: {
			configure: {
				cmd: "configure terminal",
				options: [ "enable", "configure" ],
				target: "configure"
			},
			save: {
				cmd: "copy running-config startup-config",
				options: [ "enable", "saveTarget", "saveOverwrite" ],
				target: "enable"
			}
		}
	},
	saveTarget: {
		prompt: /Destination filename \[startup-config\]/,
		macros: {
			auto: {
				cmd: "",
				options: [ "enable", "saveOverwrite" ]
			}
		}
	},
	saveOverwrite: {
		prompt: /Overwrite the previous NVRAM configuration/,
		macros: {
			auto: {
				cmd: "",
				options: [ "enable" ]
			}
		}
	},

	configure: {
		prompt: /^([A-Za-z\-_0-9\.\/]+\(conf[0-9\-a-zA-Z]+\)#)$/,
		error: /^% (.*)/m,
		clearPrompt: true,
		macros: {
			end: {
				cmd: "end",
				options: [ "enable", "configure" ],
				target: "enable"
			}
		}
	}
};

function snapshot(cli, device, config) {

	var configCleanup = function(config) {
		if (!config) return "";
		config = config.replace(/^ntp clock-period [0-9]+$/m, "");
		var p = config.search(/^[a-z]/m);
		if (p > 0) {
			config = config.slice(p);
		}
		return config;
	};

	cli.macro("enable");
	var runningConfig = cli.command("show running-config");

	var changePattern = /^\! Last configuration change at (.+?)( by (.+))?$/m;
	var runningChangeMatch = runningConfig.match(changePattern);
	if (runningChangeMatch && runningChangeMatch[3]) {
		config.set("author", runningChangeMatch[3]);
	}
	runningConfig = configCleanup(runningConfig);
	config.set("runningConfig", runningConfig);

	var configSaved = false;
	if (runningChangeMatch) {
		try {
			var startupComments = cli.command("show startup-config | i ^! .*");
			var startupChangeMatch = startupComments.match(changePattern);
			if (startupChangeMatch && runningChangeMatch[1] === startupChangeMatch[1]) {
				configSaved = true;
			}
		}
		catch (e) {}
	}
	if (!configSaved) {
		try {
			var startupConfig = cli.command("show startup-config");
			startupConfig = configCleanup(startupConfig);
			if (startupConfig == runningConfig) {
				configSaved = true;
			}
		}
		catch (e) {}
	}
	device.set("configurationSaved", configSaved);

	var sdwanRunningConfig = null;
	try {
		sdwanRunningConfig = cli.command("show sdwan running-config");
		config.set("sdwanRunningConfig", sdwanRunningConfig);
	}
	catch (e) {
		sdwanRunningConfig = null;
	}

	var showVersion = cli.command("show version");

	var hostname = showVersion.match(/^ *(.*) uptime is/m);
	if (hostname != null) {
		device.set("name", hostname[1].trim());
	}

	var version = showVersion.match(/(?:Cisco )?(?:IOS|IOS-XE).*Software.*Version ([0-9\.A-Za-z\(\):]+),/m) ||
	              showVersion.match(/(?:Cisco )?(?:IOS|IOS-XE).*Software.*Version ([0-9\.A-Za-z\(\):]+)/m);
	if (version) {
		version = version[1];
		device.set("softwareVersion", version);
		config.set("iosVersion", version);
	}
	var image = showVersion.match(/^System image file is "(.*)"/m);
	if (image != null) {
		image = image[1];
		config.set("iosImageFile", image);
	}

	if (typeof config.computeHash === "function") {
		config.computeHash(runningConfig, sdwanRunningConfig, version, image);
	}

	var versionDetails = showVersion.match(/^(.*) with (\d+)K(\/(\d+)K)? bytes of /m);
	device.set("networkClass", "ROUTER");
	device.set("family", "Cisco IOS device");
	if (versionDetails) {
		var memory = parseInt(versionDetails[2]);
		if (typeof(versionDetails[4]) != "undefined") {
			memory += parseInt(versionDetails[4]);
		}
		memory = Math.round(memory / 1024);
		device.set("mainMemorySize", memory);
		var system = versionDetails[1];
		if (system.match(/.*CSC4.*/)) {
			device.set("family", "Cisco AGS+");
		}
		else if (system.match(/.*1900.*/)) {
			device.set("family", "Cisco Catalyst 1900");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/(^cisco )?(AS)?25[0-9][0-9].*/)) {
			device.set("family", "Cisco 2500");
			device.set("networkClass", "CONSOLESERVER");
		}
		else if (system.match(/.*26[12][01].*/)) {
			device.set("family", "Cisco 2600");
		}
		else if (system.match(/.*Cisco C?8\d\d[^\d]/i) || system.match(/887VAG/i) || system.match(/C887/i)) {
			device.set("family", "Cisco ISR 800");
		}
		else if (system.match(/^Cisco IR?8\d\d[^\d]/i)) {
			device.set("family", "Cisco IR 800");
		}
		else if (system.match(/.*Cisco C9\d\d[^\d]/i)) {
			device.set("family", "Cisco ISR 900");
		}
		else if (system.match(/^cisco C11\d\d/i) || system.match(/C1117/i) || system.match(/ISR11\d\d/i)) {
			device.set("family", "Cisco ISR 1000");
		}
		else if (system.match(/.*cisco IR11\d\d[^\d]/i)) {
			device.set("family", "Cisco IR 1100");
		}
		else if (system.match(/^cisco C10\d\d-/i) || system.match(/C1000/i) || system.match(/Catalyst 1000/i)) {
			device.set("family", "Cisco Catalyst 1000");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*Cisco 18\d\d .*/i)) {
			device.set("family", "Cisco ISR 1800");
		}
		else if (system.match(/.*Cisco 28\d\d .*/i)) {
			device.set("family", "Cisco ISR 2800");
		}
		else if (system.match(/.*WS-C29.*/i) || system.match(/2960/i)) {
			device.set("family", "Cisco Catalyst 2960");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*CISCO19\d\d.*/i)) {
			device.set("family", "Cisco ISR-G2 1900");
		}
		else if (system.match(/.*CISCO29\d\d.*/i)) {
			device.set("family", "Cisco ISR-G2 2900");
		}
		else if (system.match(/.*WS-C355.*/i)) {
			device.set("family", "Cisco Catalyst 3550");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*WS-C356.*/i) || system.match(/3560CG/i) || system.match(/3560CX/i) || system.match(/3560X/i)) {
			device.set("family", "Cisco Catalyst 3560");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*WS-C35.*/i)) {
			device.set("family", "Cisco Catalyst 3500XL");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/^36[0246][0-9].*/i)) {
			device.set("family", "Cisco 3600");
		}
		else if (system.match(/^([Cc]isco )?37.*/i)) {
			device.set("family", "Cisco 3700");
		}
		else if (system.match(/^([Cc]isco )?17[0-9][0-9]/i)) {
			device.set("family", "Cisco 1700");
		}
		else if (system.match(/.*WS-C3650.*/i)) {
			device.set("family", "Cisco Catalyst 3650");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*WS-C3750.*/i)) {
			device.set("family", "Cisco Catalyst 3750");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/cisco ME-3400.*/i)) {
			device.set("family", "Cisco ME3400");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*WS-C3850.*/i) || system.match(/3850-24S/i) || system.match(/3850/i)) {
			device.set("family", "Cisco Catalyst 3850");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/^(Cisco )?38\d\d.*/i)) {
			device.set("family", "Cisco ISR 3800");
		}
		else if (system.match(/.*CISCO39\d\d.*/i)) {
			device.set("family", "Cisco ISR-G2 3900");
		}
		else if (system.match(/cisco ISR4\d\d\d/i) || system.match(/4331/i) || system.match(/4431/i)) {
			device.set("family", "Cisco ISR 4000");
		}
		else if (system.match(/.*WS-C4[59].*/i) || system.match(/C4507/i) || system.match(/C4500X/i)) {
			device.set("family", "Cisco Catalyst 4500");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*6000.*/i)) {
			device.set("family", "Cisco Catalyst 6000");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/.*WS-C65.*/i)) {
			device.set("family", "Cisco Catalyst 6500");
			device.set("networkClass", "SWITCHROUTER");
		}
		else if (system.match(/cisco ME-C65\d\d/i)) {
			device.set("family", "Cisco ME6500");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/Cisco C68\d\d-/i)) {
			device.set("family", "Cisco Catalyst 6800");
			device.set("networkClass", "SWITCHROUTER");
		}
		else if (system.match(/IE-?2000/i) || system.match(/IE-?3000/i) || system.match(/IE-?3200/i) || system.match(/1783-BMS/i)) {
			device.set("family", "Cisco Industrial Ethernet (IE)");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/AIR-AP/i) || system.match(/Aironet/i) || system.match(/AP1562/i) || system.match(/AP2702/i) || system.match(/AP2802/i) || system.match(/C9120/i) || system.match(/C9130/i)) {
			device.set("family", "Cisco Aironet / Catalyst AP");
			device.set("networkClass", "WIRELESSCONTROLLER");
		}
		else if (system.match(/.*720[246].*/i)) {
			device.set("family", "Cisco 7200");
		}
		else if (system.match(/[Cc]isco 7300/i)) {
			device.set("family", "Cisco 7300");
		}
		else if (system.match(/.*(OSR-|CISCO)76.*/i)) {
			device.set("family", "Cisco 7600");
		}
		else if (system.match(/.* ASR100[0-9].*/i)) {
			device.set("family", "Cisco ASR 1000");
		}
		else if (system.match(/cisco ASR-920-.*/i)) {
			device.set("family", "Cisco ASR 920");
		}
		else if (system.match(/cisco OS-CIGESM.*/i)) {
			device.set("family", "Cisco CIGESM Blade");
		}
		else if (system.match(/Cisco IOSv/i)) {
			device.set("family", "Cisco IOSv");
		}
		else if (system.match(/[Cc]isco CSR1000V/i)) {
			device.set("family", "Cisco CSR1000V");
		}
		else if (system.match(/[Cc]isco C8000V/i)) {
			device.set("family", "Cisco Catalyst 8000V");
		}
		else if (system.match(/WS-CBS3/i)) {
			device.set("family", "Cisco CBS");
		}
		else if (system.match(/Cisco VG2\d\d/i)) {
			device.set("family", "Cisco VG200");
			device.set("networkClass", "UNKNOWN");
		}
		else if (system.match(/cisco C8200/i)) {
			device.set("family", "Cisco Catalyst 8200");
		}
		else if (system.match(/cisco C8300/i)) {
			device.set("family", "Cisco Catalyst 8300");
		}
		else if (system.match(/cisco C8500/i)) {
			device.set("family", "Cisco Catalyst 8500");
		}
		else if (system.match(/cisco C9200/i) || system.match(/C9200/i)) {
			device.set("family", "Cisco Catalyst 9200");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/cisco C9300/i) || system.match(/C9300/i)) {
			device.set("family", "Cisco Catalyst 9300");
			device.set("networkClass", "SWITCH");
		}
		else if (system.match(/cisco C94\d\d/i)) {
			device.set("family", "Cisco Catalyst 9400");
			device.set("networkClass", "SWITCHROUTER");
		}
		else if (system.match(/cisco C95\d\d/i)) {
			device.set("family", "Cisco Catalyst 9500");
			device.set("networkClass", "SWITCHROUTER");
		}
		else if (system.match(/cisco C98\d\d/i) || system.match(/C9800/i) || system.match(/Catalyst 9800/i)) {
			device.set("family", "Cisco Catalyst 9800");
			device.set("networkClass", "WIRELESSCONTROLLER");
		}
	}
	var configRegister = showVersion.match(/^Configuration register is (.*)/m);
	if (configRegister != null) {
		device.set("configRegister", configRegister[1]);
	}

	var location = runningConfig.match(/^snmp-server location (.*)/m);
	if (location) {
		device.set("location", location[1].trim());
	}
	else {
		device.set("location", "");
	}
	var contact = runningConfig.match(/^snmp-server contact (.*)/m);
	if (contact) {
		device.set("contact", contact[1].trim());
	}
	else {
		device.set("contact", "");
	}

	var processorId = showVersion.match(/^Processor board ID (.+)/m);
	if (processorId) {
		device.set("serialNumber", processorId[1].trim());
	}

	try {
		var showInventory = cli.command("show inventory");
		var inventoryPattern = /NAME: \"(.*)\", +DESCR: \"(.*)\"[\r\n]+PID: (.*?) *, +VID: (.*), +SN: (.*)/g;
		var match;
		while (match = inventoryPattern.exec(showInventory)) {
			var module = {
				slot: match[1].trim(),
				partNumber: match[3].trim(),
				serialNumber: match[5].trim()
			};
			device.add("module", module);
			if (module.slot.match(/[Cc]hassis/)) {
				device.set("serialNumber", module.serialNumber);
			}
		}
	}
	catch (e) {
		cli.debug("show inventory failed or not supported");
	}

	try {
		var showCellular = cli.command("show cellular 0 hardware | inc Modem|Serial|IMEI|Model");
		var modemModel = showCellular.match(/Modem Model\s*:\s*(.*)/i) || showCellular.match(/Model\s*:\s*(.*)/i);
		var modemSn = showCellular.match(/Serial Number\s*:\s*(.*)/i) || showCellular.match(/IMEI\s*:\s*(.*)/i);
		if (modemModel) {
			device.add("module", {
				slot: "Cellular0",
				partNumber: modemModel[1].trim(),
				serialNumber: modemSn ? modemSn[1].trim() : "-"
			});
		}
	}
	catch (e) {}

	var vrfPattern = /^(?:ip vrf|vrf definition) (.+)/mg;
	while (match = vrfPattern.exec(runningConfig)) {
		device.add("vrf", match[1].trim());
	}

	var interfaces = cli.findSections(runningConfig, /^interface ([^ ]+)/m);
	for (var i in interfaces) {
		var networkInterface = {
			name: interfaces[i].match[1],
			ip: []
		};
		var description = interfaces[i].config.match(/^ *description (.+)/m);
		if (description) {
			networkInterface.description = description[1].trim();
		}
		var vrf = interfaces[i].config.match(/^ *(?:ip )?vrf forwarding (.+)$/m);
		if (vrf) {
			networkInterface.vrf = vrf[1].trim();
		}
		if (interfaces[i].config.match(/^ *switchport$/m)) {
			networkInterface.level3 = false;
		}
		var ipPattern = /^ *ip address (\d+\.\d+\.\d+\.\d+) (\d+\.\d+\.\d+\.\d+)( secondary)?/mg;
		while (match = ipPattern.exec(interfaces[i].config)) {
			var ip = {
				ip: match[1],
				mask: match[2],
				usage: "PRIMARY"
			};
			if (match[3] == " secondary") {
				ip.usage = "SECONDARY";
			}
			networkInterface.ip.push(ip);
		}
		var fhrpPattern = /^ *(standby|vrrp|glbp)( [0-9]+)? ip (\d+\.\d+\.\d+\.\d+)( secondary)?/mg;
		while (match = fhrpPattern.exec(interfaces[i].config)) {
			var ip = {
				ip: match[3],
				mask: 32,
				usage: "HSRP"
			};
			if (match[1] == "vrrp") {
				ip.usage = "VRRP";
			}
			if (match[4] == " secondary") {
				ip.usage = "SECONDARY" + ip.usage;
			}
			networkInterface.ip.push(ip);
		}
		var ipv6Pattern = /^ *ipv6 address ([0-9A-Fa-f:]+)\/(\d+)/mg;
		while (match = ipv6Pattern.exec(interfaces[i].config)) {
			var ip = {
				ipv6: match[1],
				mask: parseInt(match[2]),
				usage: "PRIMARY"
			};
			networkInterface.ip.push(ip);
		}

		try {
			var showInterface = cli.command("show interface " + networkInterface.name + " | inc address|line protocol");
			var macAddress = showInterface.match(/address is ([0-9a-fA-F]{4}\.[0-9a-fA-F]{4}\.[0-9a-fA-F]{4})/);
			if (macAddress) {
				networkInterface.mac = macAddress[1];
			}
			if (showInterface.match(/ is administratively down/)) {
				networkInterface.enabled = false;
			}
			if (interfaces[i].config.match(/^ *ip address (negotiated|dhcp)/m)) {
				var ipPattern = /^ *Internet address is (\d+\.\d+\.\d+\.\d+)\/(\d+)/mg;
				while (match = ipPattern.exec(showInterface)) {
					networkInterface.ip.push({
						ip: match[1],
						mask: parseInt(match[2]),
						usage: "PRIMARY"
					});
				}
			}
		}
		catch (e) {}
		device.add("networkInterface", networkInterface);
	}

}

function analyzeSyslog(message) {
	if (message.match(/%SYS\-5\-CONFIG_I: Configured from (.*) by (.*)/)) {
		return true;
	}
	return false;
}

function analyzeTrap(trap, debug) {
	for (var t in trap) {
		if (trap[t] === "3" && t.startsWith("1.3.6.1.4.1.9.9.43.1.1.6.1.5")) {
			return true;
		}
		if (t === "1.3.6.1.6.3.1.1.4.1.0" && trap[t] === "1.3.6.1.4.1.9.9.43.2.0.2") {
			return true;
		}
	}
	return false;
}

function snmpAutoDiscover(sysObjectID, sysDesc) {
	if ((sysObjectID && sysObjectID.match(/^1\.3\.6\.1\.4\.1\.9\.1(\..*|$)/))
		|| (sysDesc && sysDesc.match(/Cisco (IOS|Internetwork Operating System|IOS-XE|C1000|C1100|C9200|C9300|C9800|IE2000|IE3000|IE3200|Aironet|AP)/i))) {
		return true;
	}
	return false;
}
