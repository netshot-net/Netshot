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

import java.net.InetAddress;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("IPv4 and IPv6 subnets")
class SubnetTest {

	@Test
	@DisplayName("The address and the prefix length are checked")
	void validity() {
		Assertions.assertEquals("10.0.0.5/24", Subnet.of("10.0.0.5", 24).toString());
		Assertions.assertEquals("2001:db8::/118", Subnet.of("2001:DB8:0::", 118).toString());
		Assertions.assertThrows(IllegalArgumentException.class, () -> Subnet.of("10.0.0.0", 33));
		Assertions.assertThrows(IllegalArgumentException.class, () -> Subnet.of("2001:db8::", 129));
		Assertions.assertThrows(IllegalArgumentException.class, () -> Subnet.of("10.0.0.0", -1));
		Assertions.assertThrows(IllegalArgumentException.class, () -> Subnet.of("localhost", 24));
		Assertions.assertThrows(IllegalArgumentException.class, () -> new Subnet(null, 24));
	}

	private static void assertContains(boolean expected, String subnet, int length, String address) {
		Assertions.assertEquals(expected, Subnet.of(subnet, length).contains(InetAddresses.of(address)), "%s/%d, %s".formatted(subnet, length, address));
	}

	@Test
	@DisplayName("A subnet has the addresses of its family with the same prefix")
	void contains() {
		assertContains(true, "192.168.1.0", 24, "192.168.1.129");
		assertContains(false, "192.168.1.0", 25, "192.168.1.129");
		assertContains(true, "192.168.1.1", 32, "192.168.1.1");
		assertContains(false, "192.168.1.1", 32, "192.168.1.2");
		assertContains(true, "0.0.0.0", 0, "203.0.113.1");
		assertContains(true, "2001:db8::", 118, "2001:db8::3ff");
		assertContains(false, "2001:db8::", 118, "2001:db8::400");
		assertContains(true, "2001:db8::", 64, "2001:db8::ffff:0:0:1");
		assertContains(false, "2001:db8::", 64, "2001:db8:0:1::1");
		assertContains(true, "::", 0, "2001:db8::1");
		assertContains(false, "::", 0, "10.0.0.1");
		assertContains(false, "0.0.0.0", 0, "2001:db8::1");
	}

	private static List<String> list(String address, int length) {
		return Subnet.of(address, length).listAddresses().stream().map(InetAddresses::format).toList();
	}

	@Test
	@DisplayName("The addresses of a subnet: the network and broadcast ones are skipped in IPv4 only")
	void listAddresses() {
		Assertions.assertEquals(List.of("10.0.0.1", "10.0.0.2"), list("10.0.0.2", 30));
		Assertions.assertEquals(List.of("10.0.0.2", "10.0.0.3"), list("10.0.0.2", 31));
		Assertions.assertEquals(List.of("223.255.255.255"), list("223.255.255.255", 32));
		Assertions.assertEquals(List.of("2001:db8::1", "2001:db8::2", "2001:db8::3"), list("2001:db8::2", 126));
		Assertions.assertEquals(List.of("2001:db8::4", "2001:db8::5", "2001:db8::6", "2001:db8::7"), list("2001:db8::4", 126));
		Assertions.assertEquals(List.of("2001:db8::", "2001:db8::1"), list("2001:db8::", 127));
		Assertions.assertEquals(List.of("::1"), list("::1", 128));
		List<InetAddress> biggest = Subnet.of("2001:db8::ffff", 118).listAddresses();
		Assertions.assertEquals(1024, biggest.size());
		Assertions.assertEquals("2001:db8::fc00", InetAddresses.format(biggest.getFirst()));
		Assertions.assertEquals("2001:db8::ffff", InetAddresses.format(biggest.getLast()));
		Assertions.assertThrows(IllegalStateException.class, () -> list("2001:db8::", 64));
	}
}
