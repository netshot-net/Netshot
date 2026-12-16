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
package net.netshot.netshot.feature.inventory.device;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import lombok.Builder;
import net.netshot.netshot.platform.net.InterfaceAddress.AddressUsage;
import net.netshot.netshot.platform.net.InterfaceAddress;
import net.netshot.netshot.platform.net.PhysicalAddress;

/**
 * A network interface is attached to a device, has a physical
 * address, and one or several IP addresses.
 *
 * @param id the ID (0 for an interface which isn't stored yet)
 * @param interfaceName the name of the interface
 * @param ipAddresses the IP addresses
 * @param physicalAddress the MAC address
 * @param vrfInstance the VRF the interface belongs to
 * @param virtualDevice the virtual device the interface belongs to
 * @param description the description
 * @param enabled whether the interface is enabled
 * @param level3 whether the interface is a level 3 one
 */
@Builder(toBuilder = true)
public record NetworkInterface(
	long id,
	String interfaceName,
	Set<InterfaceAddress> ipAddresses,
	PhysicalAddress physicalAddress,
	String vrfInstance,
	String virtualDevice,
	String description,
	boolean enabled,
	boolean level3) {

	/**
	 * Instantiates an interface, the missing values being empty.
	 */
	public NetworkInterface {
		interfaceName = interfaceName == null ? "" : interfaceName;
		vrfInstance = vrfInstance == null ? "" : vrfInstance;
		virtualDevice = virtualDevice == null ? "" : virtualDevice;
		ipAddresses = ipAddresses == null ? Set.of() : Collections.unmodifiableSet(new LinkedHashSet<>(ipAddresses));
		physicalAddress = physicalAddress == null ? PhysicalAddress.NONE : physicalAddress;
	}

	/**
	 * Gets the IPv4 addresses of the interface.
	 *
	 * @return the IPv4 addresses
	 */
	public List<InterfaceAddress> ip4Addresses() {
		return this.ipAddresses.stream().filter(InterfaceAddress::isIpv4).toList();
	}

	/**
	 * Gets the IPv6 addresses of the interface.
	 *
	 * @return the IPv6 addresses
	 */
	public List<InterfaceAddress> ip6Addresses() {
		return this.ipAddresses.stream().filter(address -> !address.isIpv4()).toList();
	}

	/**
	 * Gets the MAC address, as text.
	 *
	 * @return the MAC address
	 */
	public String getMacAddress() {
		return this.physicalAddress.toString();
	}

	/**
	 * Adds an IP address to the addresses being collected for an interface. A host address
	 * (/32 or /128) within the subnet of an address already there gets the prefix length of it
	 * (and a VRRP or HSRP address in a secondary IPv4 subnet becomes a secondary one). An address
	 * which is already there isn't added again, even with another usage.
	 *
	 * @param addresses the addresses collected so far
	 * @param address the address to add
	 */
	public static void addIpAddress(Set<InterfaceAddress> addresses, InterfaceAddress address) {
		InterfaceAddress added = !address.isHost() ? address : addresses.stream()
			.filter(other -> other.subnet().contains(address.address())).findFirst()
			.map(other -> new InterfaceAddress(address.address(), other.prefixLength(), usageIn(other, address)))
			.orElse(address);
		if (addresses.stream().noneMatch(other -> other.subnet().equals(added.subnet()))) {
			addresses.add(added);
		}
	}

	private static AddressUsage usageIn(InterfaceAddress subnetAddress, InterfaceAddress address) {
		if (address.isIpv4() && subnetAddress.usage() == AddressUsage.SECONDARY) {
			return switch (address.usage()) {
				case HSRP -> AddressUsage.SECONDARYHSRP;
				case VRRP -> AddressUsage.SECONDARYVRRP;
				default -> address.usage();
			};
		}
		return address.usage();
	}
}
