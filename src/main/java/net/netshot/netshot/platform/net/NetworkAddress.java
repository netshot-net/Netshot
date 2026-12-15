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
 * An IP address - abstract, can be either IPv4 or IPv6.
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
	 * @return the network address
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
	 * Gets the network address.
	 *
	 * @param inetAddress the inet address
	 * @return the network address
	 */
	public static NetworkAddress getNetworkAddress(InetAddress inetAddress) throws UnknownHostException {
		if (inetAddress instanceof Inet4Address ip4Address) {
			return new Network4Address(ip4Address, 32);
		}
		else if (inetAddress instanceof Inet6Address ip6Address) {
			return new Network6Address(ip6Address, 128);
		}
		return null;
	}

	/**
	 * Gets the network address.
	 *
	 * @param address the address
	 * @param prefixLength the prefix length
	 * @return the network address
	 * @throws UnknownHostException the unknown host exception
	 */
	public static NetworkAddress getNetworkAddress(String address, int prefixLength) throws UnknownHostException {
		InetAddress inetAddress = InetAddress.getByName(address);
		if (inetAddress instanceof Inet4Address) {
			return new Network4Address((Inet4Address) inetAddress, prefixLength);
		}
		else {
			return new Network6Address((Inet6Address) inetAddress, prefixLength);
		}
	}

	/**
	 * Gets the network address.
	 *
	 * @param address the address
	 * @return the network address
	 * @throws UnknownHostException the unknown host exception
	 */
	public static NetworkAddress getNetworkAddress(String address) throws UnknownHostException {
		NetworkAddress na = getNetworkAddress(address, 0);
		if (na instanceof Network4Address n4a) {
			n4a.setPrefixLength(32);
		}
		else if (na instanceof Network6Address n6a) {
			n6a.setPrefixLength(128);
		}
		return na;
	}

	/**
	 * Lists the addresses which can be given to the hosts of this subnet: all of them, except the network and the
	 * broadcast addresses of an IPv4 subnet. To be used on small subnets only.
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
		boolean trimmed = first.length == 4 && count > 2;
		// Not an overflow: the host bits are cleared first
		BigInteger base = new BigInteger(1, first).shiftRight(hostBits).shiftLeft(hostBits);
		List<InetAddress> addresses = new ArrayList<>(count);
		for (int i = trimmed ? 1 : 0; i < (trimmed ? count - 1 : count); i++) {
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
	 * Gets a host address (full prefix length).
	 *
	 * @param inetAddress the address
	 * @return the network address, or null for a null address
	 */
	public static NetworkAddress hostAddress(InetAddress inetAddress) {
		try {
			return getNetworkAddress(inetAddress);
		}
		catch (UnknownHostException e) {
			throw new IllegalStateException("Invalid host address " + inetAddress, e);
		}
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
	public String getCanonicalIp() {
		return IpAddresses.format(this.getInetAddress());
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
	 * multicast or broadcast address).
	 *
	 * @return true for a normal unicast address
	 */
	public abstract boolean isNormalUnicast();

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
