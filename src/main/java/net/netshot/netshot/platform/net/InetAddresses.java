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
package net.netshot.netshot.platform.net;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;

/**
 * What {@link InetAddress} misses for the IP addresses of the hosts: strict reading of the literals (never any name
 * resolution), canonical text (RFC 5952 for IPv6: lower case, the longest run of zeros compressed), kind of address.
 */
public final class InetAddresses {

	private InetAddresses() {
		// Static helpers only
	}

	/**
	 * Reads a literal IP address: a dotted quad, or an IPv6 address without zone (an IPv4-mapped one isn't accepted).
	 *
	 * @param text the text
	 * @return the address, or null if the text isn't a literal address
	 */
	public static InetAddress parse(String text) {
		if (text == null || text.indexOf('[') >= 0 || text.indexOf('%') >= 0) {
			return null;
		}
		InetAddress address;
		try {
			address = InetAddress.ofLiteral(text);
		}
		catch (IllegalArgumentException e) {
			return null;
		}
		// Java also reads an IPv4 address with fewer parts (10.1 is 10.0.0.1), and an IPv4-mapped one as the IPv4 one
		if (address instanceof Inet4Address && (text.indexOf(':') >= 0 || text.chars().filter(c -> c == '.').count() != 3)) {
			return null;
		}
		return address;
	}

	/**
	 * Reads a literal IP address, as {@link #parse}.
	 *
	 * @param text the text
	 * @return the address
	 * @throws IllegalArgumentException if the text isn't a literal address
	 */
	public static InetAddress of(String text) {
		InetAddress address = parse(text);
		if (address == null) {
			throw new IllegalArgumentException("Invalid IP address '%s'".formatted(text));
		}
		return address;
	}

	/**
	 * Writes an address in its canonical form.
	 *
	 * @param address the address
	 * @return the text, or null for a null address
	 */
	public static String format(InetAddress address) {
		if (address == null) {
			return null;
		}
		byte[] bytes = address.getAddress();
		if (address instanceof Inet4Address) {
			return address.getHostAddress();
		}
		int[] groups = new int[8];
		for (int i = 0; i < groups.length; i++) {
			groups[i] = (bytes[2 * i] & 0xFF) << 8 | bytes[2 * i + 1] & 0xFF;
		}
		// The first of the longest runs of at least two null groups
		int zeros = -1;
		int zerosLength = 1;
		for (int i = 0; i < groups.length; i++) {
			int end = i;
			while (end < groups.length && groups[end] == 0) {
				end++;
			}
			if (end - i > zerosLength) {
				zeros = i;
				zerosLength = end - i;
			}
			i = Math.max(i, end - 1);
		}
		StringBuilder text = new StringBuilder();
		for (int i = 0; i < groups.length; i++) {
			if (i == zeros) {
				text.append("::");
				i += zerosLength - 1;
				continue;
			}
			if (!text.isEmpty() && text.charAt(text.length() - 1) != ':') {
				text.append(':');
			}
			text.append(Integer.toHexString(groups[i]));
		}
		return text.toString();
	}

	/**
	 * Writes an address as the host of a URI (or before a port): an IPv6 address is enclosed in brackets.
	 *
	 * @param address the address
	 * @return the host
	 */
	public static String uriHost(InetAddress address) {
		return address instanceof Inet6Address ? "[" + format(address) + "]" : format(address);
	}

	/**
	 * Gets the number of bits of an address: the prefix length of a single host.
	 *
	 * @param address the address
	 * @return 32 for an IPv4 address, 128 for an IPv6 one
	 */
	public static int bits(InetAddress address) {
		return address.getAddress().length * 8;
	}

	/**
	 * Checks whether a host can have the address on the network: not a loopback, unspecified, multicast, broadcast or
	 * reserved one, nor an IPv6 link-local one, which can only be reached through a given network interface.
	 *
	 * @param address the address
	 * @return true for a unicast address
	 */
	public static boolean isUnicast(InetAddress address) {
		if (address.isAnyLocalAddress() || address.isLoopbackAddress() || address.isMulticastAddress()) {
			return false;
		}
		byte[] bytes = address.getAddress();
		if (address instanceof Inet4Address) {
			// 0.0.0.0/8 ("this network") and 240.0.0.0/4 (never allocated, with the broadcast address)
			return bytes[0] != 0 && (bytes[0] & 0xF0) != 0xF0;
		}
		if (address.isLinkLocalAddress()) {
			return false;
		}
		// ::/96 (the deprecated IPv4-compatible addresses)
		for (int i = 0; i < 12; i++) {
			if (bytes[i] != 0) {
				return true;
			}
		}
		return false;
	}

	/**
	 * Checks whether a connection can be opened to the address: a unicast one, or a loopback one (a local tunnel).
	 *
	 * @param address the address
	 * @return true if a connection can be opened to the address
	 */
	public static boolean isConnectable(InetAddress address) {
		return isUnicast(address) || address.isLoopbackAddress();
	}
}
