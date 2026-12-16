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

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * An IPv6 address.
 */
public final class Network6Address extends NetworkAddress {

	private static final String HEXTET = "[0-9A-Fa-f]{1,4}";

	/** IPv6 address, possibly compressed or with an embedded IPv4 address, not followed by another address character. */
	public static final String REGEX = buildRegex();

	/** An IPv6 address, with an optional zone (the name or the index of a network interface). */
	private static final Pattern SCOPED_PATTERN = Pattern.compile("(?<ip>" + REGEX + ")(?:%(?<zone>[A-Za-z0-9_.:@-]{1,32}))?");

	private static String buildRegex() {
		StringBuilder regex = new StringBuilder("(?:");
		// Not compressed: 8 groups, the last two ones possibly as an IPv4 address
		regex.append("(?:").append(HEXTET).append(":){7}").append(HEXTET);
		regex.append("|(?:").append(HEXTET).append(":){6}").append(Network4Address.REGEX);
		// Compressed: at most 7 groups around the "::", given the number of groups on its left
		for (int left = 0; left <= 7; left++) {
			String start = left == 0 ? "" : HEXTET + "(?::" + HEXTET + "){" + (left - 1) + "}";
			if (left <= 5) {
				regex.append('|').append(start).append("::(?:").append(HEXTET).append(":){0,").append(5 - left).append('}').append(Network4Address.REGEX);
			}
			regex.append('|').append(start).append("::");
			if (left <= 6) {
				regex.append("(?:").append(HEXTET).append("(?::").append(HEXTET).append("){0,").append(6 - left).append("})?");
			}
		}
		return regex.append(")(?![0-9A-Fa-f:.])").toString();
	}

	/**
	 * Reads the literal IPv6 address of a host, with its zone if it has one, without any name resolution. The zone
	 * doesn't need to exist on the local host.
	 *
	 * @param text the text
	 * @return the address, or null if the text isn't a literal IPv6 address (or is an IPv4-mapped one)
	 */
	static Network6Address parseHost(String text) {
		Matcher matcher = SCOPED_PATTERN.matcher(text);
		if (!matcher.matches() || !(InetAddress.ofLiteral(matcher.group("ip")) instanceof Inet6Address ip6Address)) {
			return null;
		}
		Network6Address address = new Network6Address(ip6Address, 128);
		address.zone = matcher.group("zone");
		return address;
	}

	private static String zoneOf(Inet6Address address) {
		if (address.getScopedInterface() != null) {
			return address.getScopedInterface().getName();
		}
		return address.getScopeId() > 0 ? Integer.toString(address.getScopeId()) : null;
	}

	/**
	 * Int to ip.
	 *
	 * @param address1 the address1
	 * @param address2 the address2
	 * @return the string
	 */
	public static String intToIP(long address1, long address2) {
		InetAddress address = longToInetAddress(address1, address2);
		return address.getHostAddress();
	}

	/**
	 * Long to inet address.
	 *
	 * @param address1 the address1
	 * @param address2 the address2
	 * @return the inet address
	 */
	public static InetAddress longToInetAddress(long address1, long address2) {
		ByteBuffer buffer = ByteBuffer.allocate(16);
		buffer.putLong(address1);
		buffer.putLong(address2);
		try {
			return InetAddress.getByAddress(buffer.array());
		}
		catch (UnknownHostException e) {
			return null;
		}
	}

	/** The address, stored as a native PostgreSQL "inet" column. */
	private InetAddress address;

	/** The prefix length. */
	private int prefixLength;

	/** The zone (network interface) of the address, if any: neither stored, nor compared (as for an InetAddress). */
	private String zone;

	/**
	 * Instantiates a new network6 address.
	 */
	protected Network6Address() {

	}

	/**
	 * Builds an address from the columns it is stored in.
	 *
	 * @param address the address (inet column), or null
	 * @param prefixLength the prefix length, or null for a host address
	 * @param usage the name of the usage, or null for the default one
	 * @return the address, or null if there is no address
	 */
	public static Network6Address fromColumns(InetAddress address, Integer prefixLength, String usage) {
		if (address == null) {
			return null;
		}
		try {
			Network6Address result = new Network6Address((Inet6Address) address, prefixLength == null ? 128 : prefixLength);
			if (usage != null) {
				result.setAddressUsage(AddressUsage.valueOf(usage));
			}
			return result;
		}
		catch (ClassCastException e) {
			throw new IllegalStateException("Invalid stored address " + address, e);
		}
	}

	/**
	 * Instantiates a new network6 address.
	 *
	 * @param address the address
	 * @param prefixLength the prefix length
	 */
	public Network6Address(Inet6Address address, int prefixLength) {
		this.address = address;
		this.prefixLength = prefixLength;
		this.zone = address == null ? null : zoneOf(address);
	}

	/**
	 * Instantiates a new network6 address.
	 *
	 * @param address the address
	 * @throws UnknownHostException the unknown host exception
	 */
	public Network6Address(String address) throws UnknownHostException {
		this(address, 128);
	}

	/**
	 * Instantiates a new network6 address.
	 *
	 * @param address the address
	 * @param prefixLength the prefix length
	 * @throws UnknownHostException the unknown host exception
	 */
	public Network6Address(String address, int prefixLength) throws UnknownHostException {
		if (prefixLength < 0 || prefixLength > 128) {
			throw new UnknownHostException("Invalid prefix length");
		}
		if (!(parse(address) instanceof Network6Address literal)) {
			throw new UnknownHostException("Unable to parse the IPv6 address '%s'".formatted(address));
		}
		this.prefixLength = prefixLength;
		this.address = literal.address;
	}

	/**
	 * Instantiates a new network6 address.
	 *
	 * @param address the address
	 * @param length the length
	 * @throws UnknownHostException the unknown host exception
	 */
	public Network6Address(String address, String length) throws UnknownHostException {
		this(address, Integer.parseInt(length));
	}

	/*(non-Javadoc)
	 * @see java.lang.Object#equals(java.lang.Object)
	 */
	@Override
	public boolean equals(Object obj) {
		if (this == obj) {
			return true;
		}
		if (obj == null) {
			return false;
		}
		if (!(obj instanceof Network6Address)) {
			return false;
		}
		Network6Address other = (Network6Address) obj;
		return Objects.equals(address, other.address) && (prefixLength == other.prefixLength);
	}

	/**
	 * Gets the address, mapped to a native "inet" column.
	 *
	 * @return the address
	 */
	public InetAddress getAddress() {
		return address;
	}

	/**
	 * Sets the address.
	 *
	 * @param address the new address
	 */
	public void setAddress(InetAddress address) {
		this.address = address;
	}

	/**
	 * Gets the high-order 64 bits of the address.
	 *
	 * @return the address1
	 */
	public long getAddress1() {
		return this.address == null ? 0 : ByteBuffer.wrap(this.address.getAddress()).getLong(0);
	}

	/**
	 * Gets the low-order 64 bits of the address.
	 *
	 * @return the address2
	 */
	public long getAddress2() {
		return this.address == null ? 0 : ByteBuffer.wrap(this.address.getAddress()).getLong(8);
	}

	/*(non-Javadoc)
	 * @see net.netshot.netshot.platform.net.NetworkAddress#getInetAddress()
	 */
	@Override
	public InetAddress getInetAddress() {
		return this.address;
	}

	/*(non-Javadoc)
	 * @see net.netshot.netshot.platform.net.NetworkAddress#getIP()
	 */
	@Override
	public String getIp() {
		return Network6Address.intToIP(this.getAddress1(), this.getAddress2());
	}

	@Override
	public String getCanonicalIp() {
		if (this.address == null) {
			return null;
		}
		byte[] bytes = this.address.getAddress();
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

	@Override
	public String getZone() {
		return this.zone;
	}

	@Override
	public String getUriHost() {
		return "[" + this.getCanonicalIp() + "]";
	}

	/**
	 * Gets the prefix.
	 *
	 * @return the prefix
	 */
	@Override
	public String getPrefix() {
		return getIp() + "/" + prefixLength;
	}

	/**
	 * Gets the prefix length.
	 *
	 * @return the prefix length
	 */
	@Override
	public int getPrefixLength() {
		return prefixLength;
	}

	/*(non-Javadoc)
	 * @see java.lang.Object#hashCode()
	 */
	@Override
	public int hashCode() {
		final int prime = 31;
		int result = 1;
		result = prime * result + Objects.hashCode(address);
		result = prime * result + prefixLength;
		return result;
	}

	/**
	 * Sets the prefix length.
	 *
	 * @param prefixLength the new prefix length
	 */
	public void setPrefixLength(int prefixLength) {
		this.prefixLength = prefixLength;
	}

	/*(non-Javadoc)
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return this.getPrefix();
	}

	private AddressUsage addressUsage = AddressUsage.PRIMARY;

	@Override
	public AddressUsage getAddressUsage() {
		return addressUsage;
	}

	@Override
	public void setAddressUsage(AddressUsage usage) {
		this.addressUsage = usage;
	}

	public boolean contains(Network6Address other) {
		if (prefixLength == 0) {
			return true;
		}
		if (prefixLength <= 64) {
			return (this.getAddress1() >>> (64 - this.prefixLength)) == (other
				.getAddress1() >>> (64 - this.prefixLength));
		}
		else {
			return (this.getAddress1() == other.getAddress1()) && (this.getAddress2() >>> (128 - this.prefixLength))
				== (other.getAddress2() >>> (128 - this.prefixLength));
		}
	}

	/**
	 * Checks if is multicast.
	 *
	 * @return true, if is multicast
	 */
	public boolean isMulticast() {
		return ((this.getAddress1() >>> 56) & 0xFF) == 0xFF;
	}

	/**
	 * Checks if is link local (fe80::/10).
	 *
	 * @return true, if is link local
	 */
	public boolean isLinkLocal() {
		return ((this.getAddress1() >>> 54) & 0x3FF) == 0x3FA;
	}

	@Override
	public boolean isLoopback() {
		return this.getAddress1() == 0 && this.getAddress2() == 1;
	}

	/**
	 * Checks if is undefined (::).
	 *
	 * @return true, if is undefined
	 */
	public boolean isUndefined() {
		return this.getAddress1() == 0 && this.getAddress2() == 0;
	}

	@Override
	public boolean isNormalUnicast() {
		return !this.isLoopback() && !this.isUndefined() && !this.isMulticast() && !this.isReserved();
	}

	/**
	 * Checks if is reserved: in ::/96 (the unspecified and loopback addresses, and the deprecated IPv4-compatible ones).
	 *
	 * @return true, if is reserved
	 */
	public boolean isReserved() {
		return this.getAddress1() == 0 && (this.getAddress2() >>> 32) == 0;
	}

	/**
	 * Checks if is global unicast (2000::/3).
	 *
	 * @return true, if is normal unicast
	 */
	public boolean isGlobalUnicast() {
		return ((this.getAddress1() >>> 61) & 0b111) == 0b001;
	}

}
