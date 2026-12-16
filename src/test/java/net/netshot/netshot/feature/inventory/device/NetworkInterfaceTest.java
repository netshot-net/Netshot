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

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.platform.net.InterfaceAddress;
import net.netshot.netshot.platform.net.InterfaceAddress.AddressUsage;
import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Network interfaces of the devices")
class NetworkInterfaceTest {

	private static List<String> collected(InterfaceAddress... addresses) {
		Set<InterfaceAddress> collected = new LinkedHashSet<>();
		for (InterfaceAddress address : addresses) {
			NetworkInterface.addIpAddress(collected, address);
		}
		return collected.stream().map(a -> a + " " + a.usage()).toList();
	}

	@Test
	@DisplayName("A host address in a subnet of the interface gets its prefix length, and is secondary in a secondary IPv4 subnet")
	void hostAddresses() {
		Assertions.assertEquals(
			List.of("10.0.0.1/24 PRIMARY", "10.0.1.1/25 SECONDARY", "10.0.0.2/24 HSRP", "10.0.1.2/25 SECONDARYHSRP", "10.0.1.3/25 SECONDARYVRRP",
				"10.0.2.1/32 VRRP", "2001:db8::1/64 SECONDARY", "2001:db8::2/64 VRRP"),
			collected(
				InterfaceAddress.of("10.0.0.1", 24), InterfaceAddress.of("10.0.1.1", 25).withUsage(AddressUsage.SECONDARY),
				InterfaceAddress.of("10.0.0.2", 32).withUsage(AddressUsage.HSRP), InterfaceAddress.of("10.0.1.2", 32).withUsage(AddressUsage.HSRP),
				InterfaceAddress.of("10.0.1.3", 32).withUsage(AddressUsage.VRRP), InterfaceAddress.of("10.0.2.1", 32).withUsage(AddressUsage.VRRP),
				InterfaceAddress.of("2001:db8::1", 64).withUsage(AddressUsage.SECONDARY), InterfaceAddress.of("2001:db8::2", 128).withUsage(AddressUsage.VRRP)));
	}

	@Test
	@DisplayName("An address is added once, whatever its usage")
	void duplicates() {
		Assertions.assertEquals(List.of("10.0.0.1/24 PRIMARY"), collected(InterfaceAddress.of("10.0.0.1", 24),
			InterfaceAddress.of("10.0.0.1", 24).withUsage(AddressUsage.VRRP), InterfaceAddress.of("10.0.0.1", 32).withUsage(AddressUsage.VRRP)));
	}
}
