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
import java.net.UnknownHostException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * The text forms of the IP addresses: strict reading of the literals (never any name resolution), canonical writing
 * (RFC 5952 for IPv6: lower case, the longest run of zeros compressed).
 */
public final class IpAddresses {

	private static final String HEXTET = "[0-9A-Fa-f]{1,4}";

	/** Strict dotted quad (each octet 0-255). */
	public static final String IPV4_REGEX = "(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)";

	/** IPv6 address, possibly compressed or with an embedded IPv4 address, not followed by another address character. */
	public static final String IPV6_REGEX = ipv6Regex();

	private static final Pattern IPV4 = Pattern.compile(IPV4_REGEX);

	/** An IPv6 address, with an optional zone (the name or the index of a network interface). */
	private static final Pattern SCOPED_IPV6 = Pattern.compile("(?<ip>" + IPV6_REGEX + ")(?:%(?<zone>[A-Za-z0-9_.:@-]{1,32}))?");

	private IpAddresses() {
		// Static helpers only
	}

	private static String ipv6Regex() {
		StringBuilder regex = new StringBuilder("(?:");
		// Not compressed: 8 groups, the last two ones possibly as an IPv4 address
		regex.append("(?:").append(HEXTET).append(":){7}").append(HEXTET);
		regex.append("|(?:").append(HEXTET).append(":){6}").append(IPV4_REGEX);
		// Compressed: at most 7 groups around the "::", given the number of groups on its left
		for (int left = 0; left <= 7; left++) {
			String start = left == 0 ? "" : HEXTET + "(?::" + HEXTET + "){" + (left - 1) + "}";
			if (left <= 5) {
				regex.append('|').append(start).append("::(?:").append(HEXTET).append(":){0,").append(5 - left).append('}').append(IPV4_REGEX);
			}
			regex.append('|').append(start).append("::");
			if (left <= 6) {
				regex.append("(?:").append(HEXTET).append("(?::").append(HEXTET).append("){0,").append(6 - left).append("})?");
			}
		}
		return regex.append(")(?![0-9A-Fa-f:.])").toString();
	}

	/**
	 * Reads a literal IP address, without its zone if it has one. An IPv4-mapped IPv6 address isn't accepted.
	 *
	 * @param text the text
	 * @return the address, or null if the text isn't a literal address
	 */
	public static InetAddress parse(String text) {
		if (text == null) {
			return null;
		}
		boolean v4 = IPV4.matcher(text).matches();
		Matcher v6 = SCOPED_IPV6.matcher(text);
		if (!v4 && !v6.matches()) {
			return null;
		}
		try {
			// A literal: no name resolution
			InetAddress address = InetAddress.getByName(v4 ? text : v6.group("ip"));
			return v4 == address instanceof Inet4Address ? address : null;
		}
		catch (UnknownHostException e) {
			return null;
		}
	}

	/**
	 * Gets the zone of a literal IPv6 address.
	 *
	 * @param text the text
	 * @return the zone ({@code eth0} for {@code fe80::1%eth0}), or null if there is none, or the text isn't a literal IPv6 address
	 */
	public static String zone(String text) {
		if (text == null) {
			return null;
		}
		Matcher matcher = SCOPED_IPV6.matcher(text);
		return matcher.matches() ? matcher.group("zone") : null;
	}

	/**
	 * Writes an address in its canonical form, without its zone.
	 *
	 * @param address the address
	 * @return the text, or null for a null address
	 */
	public static String format(InetAddress address) {
		if (address == null) {
			return null;
		}
		byte[] bytes = address.getAddress();
		if (bytes.length != 16) {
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
	 * Writes an address in its canonical form, with its zone if it has one.
	 *
	 * @param address the address
	 * @return the text, or null for a null address
	 */
	public static String formatScoped(InetAddress address) {
		String text = format(address);
		if (address instanceof Inet6Address ip6) {
			if (ip6.getScopedInterface() != null) {
				return text + "%" + ip6.getScopedInterface().getName();
			}
			if (ip6.getScopeId() > 0) {
				return text + "%" + ip6.getScopeId();
			}
		}
		return text;
	}

	/**
	 * Normalizes an address given by a user: a literal IP address is written in its canonical form (its zone is kept),
	 * any other text (a host name) is left as is.
	 *
	 * @param address the address
	 * @return the normalized address
	 */
	public static String canonical(String address) {
		InetAddress literal = parse(address);
		if (literal == null) {
			return address;
		}
		String zone = zone(address);
		return zone == null ? format(literal) : format(literal) + "%" + zone;
	}

	/**
	 * Writes a host for the authority of a URI (or before a port): an IPv6 address is enclosed in brackets, without its
	 * zone, which only means something to the local host.
	 *
	 * @param host the host (literal IP address or name)
	 * @return the host
	 */
	public static String uriHost(String host) {
		return parse(host) instanceof Inet6Address ip6 ? "[" + format(ip6) + "]" : host;
	}
}
