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

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.platform.net.InterfaceAddress.AddressUsage;
import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("IP addresses of the network interfaces")
class InterfaceAddressTest {

	@Test
	@DisplayName("An address has a prefix length of its family, and is a primary one by default")
	void validity() {
		InterfaceAddress address = InterfaceAddress.of("2001:DB8:0::1", 64);
		Assertions.assertEquals("2001:db8::1/64", address.toString());
		Assertions.assertEquals(AddressUsage.PRIMARY, address.usage());
		Assertions.assertFalse(address.isIpv4());
		Assertions.assertFalse(address.isHost());
		Assertions.assertTrue(InterfaceAddress.of("2001:db8::1", 128).isHost());
		Assertions.assertTrue(InterfaceAddress.of("10.0.0.1", 32).isHost());
		Assertions.assertEquals(AddressUsage.VRRP, address.withUsage(AddressUsage.VRRP).usage());
		Assertions.assertThrows(IllegalArgumentException.class, () -> InterfaceAddress.of("10.0.0.1", 33));
		Assertions.assertThrows(IllegalArgumentException.class, () -> InterfaceAddress.of("2001:db8::1", 129));
		Assertions.assertThrows(IllegalArgumentException.class, () -> InterfaceAddress.of("", 24));
	}

	@Test
	@DisplayName("The prefix length can be given as a mask, which must be a valid one")
	void mask() {
		Assertions.assertEquals("10.1.1.16/25", InterfaceAddress.of("10.1.1.16", "255.255.255.128").toString());
		Assertions.assertEquals(32, InterfaceAddress.of("10.1.1.16", "255.255.255.255").prefixLength());
		Assertions.assertEquals(8, InterfaceAddress.of("10.1.1.16", "255.0.0.0").prefixLength());
		Assertions.assertEquals(0, InterfaceAddress.of("10.1.1.16", "0.0.0.0").prefixLength());
		for (String mask : List.of("255.0.255.0", "0.0.0.255", "24", "", "ffff::")) {
			Assertions.assertThrows(IllegalArgumentException.class, () -> InterfaceAddress.of("10.1.1.16", mask), mask);
		}
	}
}
