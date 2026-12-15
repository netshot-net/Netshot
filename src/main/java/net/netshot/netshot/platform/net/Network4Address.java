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
import java.net.UnknownHostException;
import java.nio.ByteBuffer;
import java.util.Objects;
import java.util.regex.Pattern;

/**
 * An IPv4 address.
 */
public final class Network4Address extends NetworkAddress {

	/** Strict dotted quad (each octet 0-255). */
	public static final String REGEX = "(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)";

	private static final Pattern PATTERN = Pattern.compile(REGEX);

	/**
	 * Reads a literal IPv4 address (dotted quad), without any name resolution.
	 *
	 * @param text the text
	 * @return the address, or null if the text isn't a literal IPv4 address
	 */
	static Inet4Address parseLiteral(String text) {
		return text != null && PATTERN.matcher(text).matches() ? Inet4Address.ofLiteral(text) : null;
	}

	/**
	 * Dotted mask to prefix length.
	 * 
	 * @param mask
	 *          the mask
	 * @return the int
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public static int dottedMaskToPrefixLength(String mask)
		throws UnknownHostException {
		int n = ipToInt(mask);
		n = ~n;
		return (int) Math.round(32 - (Math.log(n + 1) / Math.log(2)));
	}

	/**
	 * Inet address to int.
	 * 
	 * @param address
	 *          the address
	 * @return the int
	 */
	public static int inetAddressToInt(Inet4Address address) {
		byte[] buffer = address.getAddress();
		return ByteBuffer.wrap(buffer).getInt();
	}

	/**
	 * Int to inet address.
	 * 
	 * @param address
	 *          the address
	 * @return the inet address
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public static InetAddress intToInetAddress(int address)
		throws UnknownHostException {
		ByteBuffer buffer = ByteBuffer.allocate(4);
		buffer.putInt(address);
		return InetAddress.getByAddress(buffer.array());
	}

	/**
	 * Int to ip.
	 * 
	 * @param address
	 *          the address
	 * @return the string
	 */
	public static String intToIP(int address) {
		int b1 = address & 0xFF;
		int b2 = (address >> 8) & 0xFF;
		int b3 = (address >> 16) & 0xFF;
		int b4 = (address >> 24) & 0xFF;
		return String.format("%d.%d.%d.%d", b4, b3, b2, b1);
	}

	/**
	 * Reads a literal IPv4 address (dotted quad), without any name resolution.
	 * 
	 * @param address
	 *          the address
	 * @return the int
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public static int ipToInt(String address) throws UnknownHostException {
		Inet4Address inetAddress = parseLiteral(address);
		if (inetAddress == null) {
			throw new UnknownHostException("Unable to parse the IPv4 address '%s'".formatted(address));
		}
		return Network4Address.inetAddressToInt(inetAddress);
	}

	/**
	 * Prefix length to dotted mask.
	 * 
	 * @param length
	 *          the length
	 * @return the string
	 */
	public static String prefixLengthToDottedMask(int length) {
		return Network4Address.intToIP(Network4Address
			.prefixLengthToIntAddress(length));
	}

	/**
	 * Prefix length to int address.
	 * 
	 * @param length
	 *          the length
	 * @return the int
	 */
	public static int prefixLengthToIntAddress(int length) {
		return 0xFFFFFFFF << (32 - length);
	}


	/** The address, stored as a native PostgreSQL "inet" column. */
	private InetAddress address;

	/** The prefix length. */
	private int prefixLength;


	/**
	 * Instantiates a new network4 address.
	 */
	public Network4Address() {
	}

	/**
	 * Builds an address from the columns it is stored in.
	 *
	 * @param address the address (inet column), or null
	 * @param prefixLength the prefix length, or null for a host address
	 * @param usage the name of the usage, or null for the default one
	 * @return the address, or null if there is no address
	 */
	public static Network4Address fromColumns(InetAddress address, Integer prefixLength, String usage) {
		if (address == null) {
			return null;
		}
		try {
			Network4Address result = new Network4Address((Inet4Address) address, prefixLength == null ? 32 : prefixLength);
			if (usage != null) {
				result.setAddressUsage(AddressUsage.valueOf(usage));
			}
			return result;
		}
		catch (UnknownHostException | ClassCastException e) {
			throw new IllegalStateException("Invalid stored address " + address, e);
		}
	}

	/**
	 * Instantiates a new network4 address.
	 *
	 * @param address
	 *          the address
	 * @param prefixLength
	 *          the prefix length
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public Network4Address(Inet4Address address, int prefixLength)
		throws UnknownHostException {
		this.address = address;
		if (prefixLength < 0 || prefixLength > 32) {
			throw new UnknownHostException("Invalid prefix length");
		}
		this.prefixLength = prefixLength;
	}

	/**
	 * Instantiates a new network4 address.
	 *
	 * @param address
	 *          the address
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public Network4Address(String address) throws UnknownHostException {
		this(address, 32);
	}

	/**
	 * Instantiates a new network4 address.
	 *
	 * @param address
	 *          the address
	 * @param prefixLength
	 *          the prefix length
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public Network4Address(int address, int prefixLength)
		throws UnknownHostException {
		this.address = Network4Address.intToInetAddress(address);
		if (prefixLength < 0 || prefixLength > 32) {
			throw new UnknownHostException("Invalid prefix length");
		}
		this.prefixLength = prefixLength;
	}

	/**
	 * Instantiates a new network4 address.
	 *
	 * @param address
	 *          the address
	 * @param prefixLength
	 *          the prefix length
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public Network4Address(String address, int prefixLength)
		throws UnknownHostException {
		this.address = Network4Address.intToInetAddress(Network4Address.ipToInt(address));
		if (prefixLength < 0 || prefixLength > 32) {
			throw new UnknownHostException("Invalid prefix length");
		}
		this.prefixLength = prefixLength;
	}

	/**
	 * Instantiates a new network4 address.
	 *
	 * @param address
	 *          the address
	 * @param mask
	 *          the mask
	 * @throws UnknownHostException
	 *           the unknown host exception
	 */
	public Network4Address(String address, String mask)
		throws UnknownHostException {
		this.address = Network4Address.intToInetAddress(Network4Address.ipToInt(address));
		this.prefixLength = Network4Address.dottedMaskToPrefixLength(mask);
	}

	/*
	 * (non-Javadoc)
	 * 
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
		if (!(obj instanceof Network4Address)) {
			return false;
		}
		Network4Address other = (Network4Address) obj;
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

	/*
	 * (non-Javadoc)
	 *
	 * @see net.netshot.netshot.platform.net.NetworkAddress#getInetAddress()
	 */
	@Override
	public InetAddress getInetAddress() {
		return this.address;
	}

	/**
	 * Gets the int address.
	 *
	 * @return the int address
	 */
	public int getIntAddress() {
		return this.address == null ? 0 : Network4Address.inetAddressToInt((Inet4Address) this.address);
	}

	/*
	 * (non-Javadoc)
	 *
	 * @see net.netshot.netshot.platform.net.NetworkAddress#getIP()
	 */
	@Override
	public String getIp() {
		return intToIP(this.getIntAddress());
	}

	@Override
	public String getCanonicalIp() {
		return this.getIp();
	}

	/**
	 * Gets the prefix.
	 *
	 * @return the prefix
	 */
	@Override
	public String getPrefix() {
		return intToIP(this.getIntAddress()) + "/" + prefixLength;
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

	/*
	 * (non-Javadoc)
	 * 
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
	 * Checks if is broadcast (255.255.255.255).
	 *
	 * @return true, if is broadcast
	 */
	public boolean isBroadcast() {
		return this.getIntAddress() == 0xFFFFFFFF;
	}

	/**
	 * Checks if is a directed broadcast address.
	 *
	 * @return true, if directed broadcast
	 */
	public boolean isDirectedBroadcast() {
		if (this.prefixLength > 30 || this.prefixLength == 0) {
			return false;
		}
		return (this.getIntAddress() | Network4Address.prefixLengthToIntAddress(this.getPrefixLength())) == 0xFFFFFFFF;
	}

	/**
	 * Checks if is loopback.
	 *
	 * @return true, if is loopback
	 */
	@Override
	public boolean isLoopback() {
		return ((this.getIntAddress() >>> 24) & 255) == 127;
	}

	/**
	 * Checks if is multicast.
	 *
	 * @return true, if is multicast
	 */
	public boolean isMulticast() {
		return ((this.getIntAddress() >>> 28) & 0b1111) == 0b1110;
	}

	/**
	 * Checks if is normal unicast.
	 * 
	 * @return true, if is normal unicast
	 */
	@Override
	public boolean isNormalUnicast() {
		return !this.isBroadcast() && !this.isLoopback() && !this.isMulticast() && !this
			.isUndefined() && !this.isDirectedBroadcast() && !this.isReserved();
	}

	/**
	 * Checks if is reserved: in 0.0.0.0/8 ("this network") or 240.0.0.0/4 (never allocated).
	 *
	 * @return true, if is reserved
	 */
	public boolean isReserved() {
		return (this.getIntAddress() >>> 24) == 0 || (this.getIntAddress() >>> 28) == 0b1111;
	}

	/**
	 * Checks if is undefined.
	 * 
	 * @return true, if is undefined
	 */
	public boolean isUndefined() {
		return this.address == null || this.getIntAddress() == 0;
	}

	/**
	 * Sets the address.
	 *
	 * @param address
	 *          the new address
	 */
	public void setAddress(InetAddress address) {
		this.address = address;
	}

	/**
	 * Sets the address from its 32-bit integer representation.
	 *
	 * @param intAddress
	 *          the new address
	 */
	public void setIntAddress(int intAddress) {
		try {
			this.address = Network4Address.intToInetAddress(intAddress);
		}
		catch (UnknownHostException e) {
		}
	}

	/**
	 * Sets the prefix length.
	 * 
	 * @param prefixLength
	 *          the new prefix length
	 */
	public void setPrefixLength(int prefixLength) {
		this.prefixLength = prefixLength;
	}

	/**
	 * Gets the subnet min.
	 * 
	 * @return the subnet min
	 */
	public int getSubnetMin() {
		return this.getIntAddress()
			& Network4Address.prefixLengthToIntAddress(this.getPrefixLength());
	}

	/**
	 * Gets the subnet max.
	 * 
	 * @return the subnet max
	 */
	public int getSubnetMax() {
		return this.getSubnetMin()
			| ~Network4Address.prefixLengthToIntAddress(this.getPrefixLength());
	}

	/**
	 * Determines whether a subnet contains another IP or not.
	 * 
	 * @param otherAddress
	 *          the IP to check
	 * @return true if the IP is contained within the current subnet
	 */
	public boolean contains(Network4Address otherAddress) {
		return (this.getIntAddress() >>> (32 - this.prefixLength)) == (otherAddress
			.getIntAddress() >>> (32 - this.prefixLength));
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

}
