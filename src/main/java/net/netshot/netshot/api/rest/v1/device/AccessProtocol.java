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
package net.netshot.netshot.api.rest.v1.device;

import net.netshot.netshot.feature.driver.DeviceDriver.DriverProtocol;

/**
 * The protocols of the accesses of the drivers, as the v1 API names them (the SNMP versions as the types of the
 * credential sets: SNMP_V1, SNMP_V2C, SNMP_V3).
 */
public enum AccessProtocol {
	/** Telnet. */
	TELNET,
	/** SSH. */
	SSH,
	/** SNMP v1. */
	SNMP_V1,
	/** SNMP v2c. */
	SNMP_V2C,
	/** SNMP v3. */
	SNMP_V3,
	/** HTTP. */
	HTTP,
	/** HTTPS. */
	HTTPS;

	/**
	 * Gets the protocol of a driver protocol.
	 *
	 * @param protocol the driver protocol (null gives null)
	 * @return the protocol
	 */
	public static AccessProtocol of(DriverProtocol protocol) {
		if (protocol == null) {
			return null;
		}
		return switch (protocol) {
			case TELNET -> TELNET;
			case SSH -> SSH;
			case SNMPV1 -> SNMP_V1;
			case SNMPV2C -> SNMP_V2C;
			case SNMPV3 -> SNMP_V3;
			case HTTP -> HTTP;
			case HTTPS -> HTTPS;
		};
	}
}
