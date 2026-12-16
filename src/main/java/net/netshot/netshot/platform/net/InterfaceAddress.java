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
import java.net.InetAddress;
import java.nio.ByteBuffer;

/**
 * An IPv4 or IPv6 address of a network interface of a device. ({@link java.net.InterfaceAddress} is only for the
 * interfaces of the local host.)
 *
 * @param address the address
 * @param prefixLength the prefix length
 * @param usage what the address is used for (null gives {@link AddressUsage#PRIMARY})
 */
public record InterfaceAddress(InetAddress address, int prefixLength, AddressUsage usage) {

	/** What an address is used for. */
	public enum AddressUsage {
		PRIMARY,
		SECONDARY,
		VRRP,
		HSRP,
		SECONDARYVRRP,
		SECONDARYHSRP
	}

	/**
	 * Checks the prefix length.
	 */
	public InterfaceAddress {
		if (address == null || prefixLength < 0 || prefixLength > InetAddresses.bits(address)) {
			throw new IllegalArgumentException("Invalid interface address %s/%d".formatted(InetAddresses.format(address), prefixLength));
		}
		usage = usage == null ? AddressUsage.PRIMARY : usage;
	}

	/**
	 * Gets a primary address from a literal one.
	 *
	 * @param address the address
	 * @param prefixLength the prefix length
	 * @return the interface address
	 * @throws IllegalArgumentException if the address isn't a literal one, or the prefix length is invalid
	 */
	public static InterfaceAddress of(String address, int prefixLength) {
		return new InterfaceAddress(InetAddresses.of(address), prefixLength, AddressUsage.PRIMARY);
	}

	/**
	 * Gets a primary IPv4 address from a literal one and a mask.
	 *
	 * @param address the address
	 * @param mask the mask, as a dotted quad (255.255.255.0)
	 * @return the interface address
	 * @throws IllegalArgumentException if the address isn't a literal one, or the mask is invalid
	 */
	public static InterfaceAddress of(String address, String mask) {
		if (!(InetAddresses.parse(mask) instanceof Inet4Address ip4Mask)) {
			throw new IllegalArgumentException("Invalid mask '%s'".formatted(mask));
		}
		int hostMask = ~ByteBuffer.wrap(ip4Mask.getAddress()).getInt();
		if ((hostMask & hostMask + 1) != 0) {
			throw new IllegalArgumentException("Invalid mask '%s'".formatted(mask));
		}
		return of(address, Integer.numberOfLeadingZeros(hostMask));
	}

	/**
	 * Checks whether the address is an IPv4 one.
	 *
	 * @return true for an IPv4 address, false for an IPv6 one
	 */
	public boolean isIpv4() {
		return this.address instanceof Inet4Address;
	}

	/**
	 * Checks whether the address is given as the one of a single host (/32 or /128), without its subnet.
	 *
	 * @return true for a host address
	 */
	public boolean isHost() {
		return this.prefixLength == InetAddresses.bits(this.address);
	}

	/**
	 * Gets the subnet the address is in.
	 *
	 * @return the subnet
	 */
	public Subnet subnet() {
		return new Subnet(this.address, this.prefixLength);
	}

	/**
	 * Gets the same address with another usage.
	 *
	 * @param newUsage the usage
	 * @return the address
	 */
	public InterfaceAddress withUsage(AddressUsage newUsage) {
		return new InterfaceAddress(this.address, this.prefixLength, newUsage);
	}

	/**
	 * Gets the canonical text of the address, with its prefix length.
	 */
	@Override
	public String toString() {
		return InetAddresses.format(this.address) + "/" + this.prefixLength;
	}
}
