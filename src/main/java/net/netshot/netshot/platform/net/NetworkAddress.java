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

import java.math.BigInteger;
import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

/**
 * An IP address - abstract, can be either IPv4 or IPv6. It is read from literal addresses only: a host name is never
 * resolved here, see {@link InetAddress#getByName} where a name is accepted.
 */
public abstract class NetworkAddress {

	/** The most host bits of a subnet {@link #listAddresses} lists. */
	private static final int MAX_LISTED_BITS = 16;

	/**
	 * Gets the inet address.
	 *
	 * @return the inet address
	 */
	public abstract InetAddress getInetAddress();

	/**
	 * Gets the network address.
	 *
	 * @param inetAddress the inet address
	 * @param prefixLength the prefix length
	 * @return the network address, or null for a null address
	 * @throws UnknownHostException if the prefix length is invalid
	 */
	public static NetworkAddress getNetworkAddress(InetAddress inetAddress, int prefixLength) throws UnknownHostException {
		if (inetAddress instanceof Inet4Address ip4Address) {
			return new Network4Address(ip4Address, prefixLength);
		}
		else if (inetAddress instanceof Inet6Address ip6Address) {
			return new Network6Address(ip6Address, prefixLength);
		}
		return null;
	}

	/**
	 * Gets the network address of a host (full prefix length).
	 *
	 * @param inetAddress the inet address
	 * @return the network address, or null for a null address
	 */
	public static NetworkAddress getNetworkAddress(InetAddress inetAddress) {
		if (inetAddress == null) {
			return null;
		}
		try {
			return getNetworkAddress(inetAddress, inetAddress.getAddress().length * 8);
		}
		catch (UnknownHostException e) {
			throw new IllegalStateException("Invalid host address " + inetAddress, e);
		}
	}

	/**
	 * Gets the network address from a literal IP address, see {@link #parse}: a host name is never resolved.
	 *
	 * @param address the address
	 * @param prefixLength the prefix length
	 * @return the network address
	 * @throws UnknownHostException if the address isn't a literal one, or the prefix length is invalid
	 */
	public static NetworkAddress getNetworkAddress(String address, int prefixLength) throws UnknownHostException {
		return getNetworkAddress(getNetworkAddress(address).getInetAddress(), prefixLength);
	}

	/**
	 * Gets the network address of a host from a literal IP address, see {@link #parse}: a host name is never resolved.
	 *
	 * @param address the address
	 * @return the network address
	 * @throws UnknownHostException if the address isn't a literal one
	 */
	public static NetworkAddress getNetworkAddress(String address) throws UnknownHostException {
		NetworkAddress result = parse(address);
		if (result == null) {
			throw new UnknownHostException("Invalid IP address '%s'".formatted(address));
		}
		return result;
	}

	/**
	 * Reads the literal IP address of a host: a dotted quad, or an IPv6 address without zone (an IPv4-mapped one isn't
	 * accepted). There is never any name resolution.
	 *
	 * @param text the text
	 * @return the address, or null if the text isn't a literal address
	 */
	public static NetworkAddress parse(String text) {
		NetworkAddress address = parseScoped(text);
		return address == null || address.getZone() != null ? null : address;
	}

	/**
	 * Reads the literal IP address of a host, as {@link #parse}, but accepts an IPv6 address with a zone, the network
	 * interface to reach it through ({@code fe80::1%eth0}). To be used for the addresses to connect to only.
	 *
	 * @param text the text
	 * @return the address (with its zone, if any), or null if the text isn't a literal address
	 */
	public static NetworkAddress parseScoped(String text) {
		if (text == null) {
			return null;
		}
		Inet4Address ip4Address = Network4Address.parseLiteral(text);
		return ip4Address == null ? Network6Address.parseHost(text) : getNetworkAddress(ip4Address);
	}

	/**
	 * Writes an IP address in its canonical text form (compressed for IPv6, RFC 5952), without its zone.
	 *
	 * @param inetAddress the address
	 * @return the text, or null for a null address
	 */
	public static String format(InetAddress inetAddress) {
		return inetAddress == null ? null : getNetworkAddress(inetAddress).getCanonicalIp();
	}

	/**
	 * Lists the addresses which can be given to the hosts of this subnet: all of them, except the network and the
	 * broadcast addresses of an IPv4 subnet, and the subnet-router anycast address of an IPv6 /64 (null interface ID:
	 * any router of the link answers). To be used on small subnets only.
	 *
	 * @return the addresses, in order
	 */
	public List<InetAddress> listAddresses() {
		byte[] first = this.getInetAddress().getAddress();
		int hostBits = first.length * 8 - this.getPrefixLength();
		if (hostBits > MAX_LISTED_BITS) {
			throw new IllegalStateException("The subnet %s is too big to list its addresses".formatted(this.getPrefix()));
		}
		int count = 1 << hostBits;
		// Not an overflow: the host bits are cleared first
		BigInteger base = new BigInteger(1, first).shiftRight(hostBits).shiftLeft(hostBits);
		boolean v4 = first.length == 4;
		boolean skipFirst = count > 2 && (v4 || base.longValue() == 0);
		boolean skipLast = count > 2 && v4;
		List<InetAddress> addresses = new ArrayList<>(count);
		for (int i = skipFirst ? 1 : 0; i < (skipLast ? count - 1 : count); i++) {
			byte[] value = base.add(BigInteger.valueOf(i)).toByteArray();
			byte[] bytes = new byte[first.length];
			int length = Math.min(value.length, bytes.length);
			System.arraycopy(value, value.length - length, bytes, bytes.length - length, length);
			try {
				addresses.add(InetAddress.getByAddress(bytes));
			}
			catch (UnknownHostException e) {
				throw new IllegalStateException("Invalid address length", e);
			}
		}
		return addresses;
	}

	/**
	 * Gets the ip.
	 *
	 * @return the ip
	 */
	public abstract String getIp();

	/**
	 * Gets the address in its canonical text form (compressed for IPv6, RFC 5952), without its zone.
	 *
	 * @return the address
	 */
	public abstract String getCanonicalIp();

	/**
	 * Gets the zone of the address: the network interface to reach it through.
	 *
	 * @return the zone (name or index of the interface), or null if there is none
	 */
	public String getZone() {
		return null;
	}

	/**
	 * Gets the address in its canonical text form, with its zone if it has one.
	 *
	 * @return the address
	 */
	public String getScopedIp() {
		return this.getZone() == null ? this.getCanonicalIp() : this.getCanonicalIp() + "%" + this.getZone();
	}

	/**
	 * Gets the address as the host of a URI (or before a port): an IPv6 address is enclosed in brackets, without its
	 * zone, which only means something to the local host.
	 *
	 * @return the host
	 */
	public String getUriHost() {
		return this.getCanonicalIp();
	}

	/**
	 * Gets the address in its canonical text form, with its prefix length.
	 *
	 * @return the prefix
	 */
	public String getCanonicalPrefix() {
		return this.getCanonicalIp() + "/" + this.getPrefixLength();
	}

	/**
	 * Checks whether the address is a loopback one.
	 *
	 * @return true for a loopback address
	 */
	public abstract boolean isLoopback();

	/**
	 * Checks whether the address is a unicast one, which a host can have on the network (not a loopback, unspecified,
	 * multicast, broadcast or reserved address).
	 *
	 * @return true for a normal unicast address
	 */
	public abstract boolean isNormalUnicast();

	/**
	 * Checks whether a connection can be opened to the address: a unicast one, or a loopback one (a local tunnel).
	 *
	 * @return true if a connection can be opened to the address
	 */
	public boolean isConnectable() {
		return this.isNormalUnicast() || this.isLoopback();
	}

	public abstract int getPrefixLength();

	public abstract String getPrefix();

	/*
	 * (non-Javadoc)
	 * 
	 * @see java.lang.Object#toString()
	 */
	@Override
	public String toString() {
		return getPrefix();
	}


	public enum AddressUsage {
		PRIMARY,
		SECONDARY,
		VRRP,
		HSRP,
		SECONDARYVRRP,
		SECONDARYHSRP
	}

	public abstract AddressUsage getAddressUsage();

	public abstract void setAddressUsage(AddressUsage usage);


}
