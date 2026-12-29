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
	name: "AlliedTelesisAWPlus",
	description: "Allied Telesis AlliedWare Plus",
	author: "Netshot Team",
	version: "1.0"
};

var Config = {
	"osVersion": {
		type: "Text",
		title: "AlliedWare Plus version",
		comparable: true,
		searchable: true,
		checkable: true,
		dump: {
			pre: "! AlliedWare Plus version:",
			preLine: "!  "
		}
	},
	"configuration": {
		type: "LongText",
		title: "Configuration",
		comparable: true,
		searchable: true,
		checkable: true,
		dump: {
			pre: "! Configuration (taken on %when%):",
			post: "! End of configuration"
		}
	}
};

var Device = {};

var CLI = {
	telnet: {
		macros: {
			enable: {
				options: [ "username", "password", "enable", "disable" ],
				target: "enable"
			},
			disable: {
				options: [ "username", "password", "enable", "disable" ],
				target: "disable"
			}
		}
	},
	ssh: {
		macros: {
			enable: {
				options: [ "enable", "disable" ],
				target: "enable"
			},
			disable: {
				options: [ "enable", "disable" ],
				target: "disable"
			}
		}
	},
	username: {
		prompt: /^login:\s?$/i,
		macros: {
			auto: {
				cmd: "$$NetshotUsername$$",
				options: [ "password", "usernameAgain" ]
			}
		}
	},
	usernameAgain: {
		prompt: /^login:\s?$/i,
		fail: "Authentication failed - Telnet authentication failure."
	},
	password: {
		prompt: /^Password:\s?$/i,
		macros: {
			auto: {
				cmd: "$$NetshotPassword$$",
				options: [ "passwordAgain", "disable", "enable" ]
			}
		}
	},
	passwordAgain: {
		prompt: /^Password:\s?$/i,
		fail: "Authentication failed - Telnet authentication failure."
	},
	disable: {
		prompt: /^([A-Za-z0-9\-_\.]+?)>\s?$/,
		pager: {
			match: /^--More--/,
			response: " "
		},
		macros: {
			enable: {
				cmd: "enable",
				options: [ "enable", "enablePassword" ],
				target: "enable"
			}
		}
	},
	enablePassword: {
		prompt: /^Password:\s?$/i,
		macros: {
			auto: {
				cmd: "$$NetshotSuperPassword$$",
				options: [ "enable", "enablePasswordAgain" ]
			}
		}
	},
	enablePasswordAgain: {
		prompt: /^Password:\s?$/i,
		fail: "Authentication failed - Enable password failure."
	},
	enable: {
		prompt: /^([A-Za-z0-9\-_\.]+?)#\s?$/,
		error: /^% (Invalid|Incomplete|Ambiguous|Unknown)/m,
		pager: {
			match: /^--More--/,
			response: " "
		},
		macros: {
			configure: {
				cmd: "configure terminal",
				options: [ "configure" ],
				target: "configure"
			}
		}
	},
	configure: {
		prompt: /^([A-Za-z0-9\-_\.]+?)\(config[^\)]*\)#\s?$/,
		error: /^% (Invalid|Incomplete|Ambiguous|Unknown)/m,
		macros: {
			end: {
				cmd: "end",
				options: [ "enable" ],
				target: "enable"
			}
		}
	}
};

function snapshot(cli, device, config) {
	cli.macro("enable");
	try {
		cli.command("terminal length 0");
	}
	catch (e) {
		cli.debug("terminal length 0 failed, continuing");
	}

	var showVersion = cli.command("show version");
	var configuration = cli.command("show running-config");

	var versionMatch = showVersion.match(/AlliedWare Plus \(TM\) ([0-9A-Za-z\.\-]+)/i) ||
	                   showVersion.match(/Software\s+Version\s*:\s*([0-9A-Za-z\.\-]+)/i);
	var osVersion = versionMatch ? versionMatch[1].trim() : "Unknown";
	device.set("softwareVersion", osVersion);
	config.set("osVersion", osVersion);

	var modelMatch = showVersion.match(/^(AT-[A-Za-z0-9\-]+)/m) ||
	                 showVersion.match(/System\s+Type\s*:\s*([A-Za-z0-9\-]+)/i) ||
	                 showVersion.match(/(IE300-[A-Za-z0-9\-]+|x[0-9]{3}-[A-Za-z0-9\-]+)/i);
	var family = modelMatch ? modelMatch[1].trim() : "AlliedWare Plus";
	device.set("family", family);
	device.set("networkClass", "SWITCH");

	var hostMatch = configuration.match(/^hostname\s+([^\r\n]+)/m);
	if (hostMatch) {
		device.set("name", hostMatch[1].trim());
	}

	var serialMatch = showVersion.match(/Serial\s+(?:number|no\.?)\s*:\s*([A-Za-z0-9\-]+)/i);
	var serialNo = serialMatch ? serialMatch[1].trim() : "";
	device.set("serialNumber", serialNo);
	if (serialNo || family) {
		device.add("module", {
			slot: "Chassis",
			partNumber: family,
			serialNumber: serialNo
		});
	}

	var locMatch = configuration.match(/^snmp-server location\s+([^\r\n]+)/m);
	device.set("location", locMatch ? locMatch[1].trim() : "");
	var contactMatch = configuration.match(/^snmp-server contact\s+([^\r\n]+)/m);
	device.set("contact", contactMatch ? contactMatch[1].trim() : "");

	if (typeof config.computeHash === "function") {
		config.computeHash(configuration);
	}
	config.set("configuration", configuration);
}

function analyzeTrap(trap) {
	return trap["1.3.6.1.6.3.1.1.4.1.0"] == "1.3.6.1.4.1.207.1.14.0.1";
}

function snmpAutoDiscover(sysObjectID, sysDesc) {
	return (sysObjectID && sysObjectID.indexOf("1.3.6.1.4.1.207.1.") === 0) ||
	       (sysDesc && /AlliedWare Plus|Allied Telesis/i.test(sysDesc));
}
