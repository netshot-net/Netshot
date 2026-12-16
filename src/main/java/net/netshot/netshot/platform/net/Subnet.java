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
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.ArrayList;
import java.util.List;

/**
 * An IPv4 or IPv6 subnet.
 *
 * @param address an address of the subnet (not necessarily the first one)
 * @param prefixLength the prefix length
 */
public record Subnet(InetAddress address, int prefixLength) {

	/** The most host bits of a subnet {@link #listAddresses} lists. */
	private static final int MAX_LISTED_BITS = 16;

	/**
	 * Checks the prefix length.
	 */
	public Subnet {
		if (address == null || prefixLength < 0 || prefixLength > InetAddresses.bits(address)) {
			throw new IllegalArgumentException("Invalid subnet %s/%d".formatted(InetAddresses.format(address), prefixLength));
		}
	}

	/**
	 * Gets a subnet from a literal address.
	 *
	 * @param address the address
	 * @param prefixLength the prefix length
	 * @return the subnet
	 * @throws IllegalArgumentException if the address isn't a literal one, or the prefix length is invalid
	 */
	public static Subnet of(String address, int prefixLength) {
		return new Subnet(InetAddresses.of(address), prefixLength);
	}

	/**
	 * Checks whether an address is in this subnet.
	 *
	 * @param other the address
	 * @return true if the subnet has this address
	 */
	public boolean contains(InetAddress other) {
		byte[] own = this.address.getAddress();
		byte[] others = other.getAddress();
		if (own.length != others.length) {
			return false;
		}
		int hostBits = own.length * 8 - this.prefixLength;
		return new BigInteger(1, own).shiftRight(hostBits).equals(new BigInteger(1, others).shiftRight(hostBits));
	}

	/**
	 * Lists the addresses which can be given to the hosts of this subnet: all of them, except the network and the
	 * broadcast addresses of an IPv4 subnet, and the subnet-router anycast address of an IPv6 /64 (null interface ID:
	 * any router of the link answers). To be used on small subnets only.
	 *
	 * @return the addresses, in order
	 */
	public List<InetAddress> listAddresses() {
		byte[] first = this.address.getAddress();
		int hostBits = first.length * 8 - this.prefixLength;
		if (hostBits > MAX_LISTED_BITS) {
			throw new IllegalStateException("The subnet %s is too big to list its addresses".formatted(this));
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
	 * Gets the canonical text of the subnet ({@code address/length}).
	 */
	@Override
	public String toString() {
		return InetAddresses.format(this.address) + "/" + this.prefixLength;
	}
}
