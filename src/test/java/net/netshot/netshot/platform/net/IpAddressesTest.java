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
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Reading and writing of the IP addresses")
class IpAddressesTest {

	@Test
	@DisplayName("Literal addresses are written in their canonical form, with their zone; other texts are left as they are")
	void canonical() {
		Map<String, String> addresses = Map.ofEntries(
			Map.entry("10.0.0.1", "10.0.0.1"),
			Map.entry("2001:DB8:0:0:0:0:0:1", "2001:db8::1"),
			Map.entry("2001:db8:0:0:1:0:0:1", "2001:db8::1:0:0:1"),
			Map.entry("2001:db8:0:1:1:1:1:1", "2001:db8:0:1:1:1:1:1"),
			Map.entry("1:0:0:2:0:0:0:3", "1:0:0:2::3"),
			Map.entry("0:0:0:0:0:0:0:0", "::"),
			Map.entry("::0001", "::1"),
			Map.entry("1:2:3:4:5:6:0:0", "1:2:3:4:5:6::"),
			Map.entry("2001:db8::10.0.0.1", "2001:db8::a00:1"),
			Map.entry("64:ff9b::192.0.2.33", "64:ff9b::c000:221"),
			Map.entry("FE80::1%eth0.10", "fe80::1%eth0.10"),
			Map.entry("Router1.example.net", "Router1.example.net"));
		addresses.forEach((text, canonical) -> Assertions.assertEquals(canonical, IpAddresses.canonical(text), text));
	}

	@Test
	@DisplayName("Only literal addresses are read")
	void parse() {
		for (String text : List.of("", "::", "1::", "::1.2.3.4", "1:2:3:4:5:6:7:8", "1:2:3:4:5:6:7::", "::2:3:4:5:6:7:8", "1:2:3:4:5:6:1.2.3.4", "0.0.0.0")) {
			Assertions.assertEquals(text.isEmpty(), IpAddresses.parse(text) == null, text);
		}
		for (String text : List.of("localhost", "1.2.3", "1.2.3.256", "1:2:3:4:5:6:7", "1:2:3:4:5:6:7:8:9", "1::2::3", ":1", "1:", ":::", "12345::",
			"::ffff:1.2.3.4", "[::1]", "::1/64", "1:2:3:4:5:6:7:8::", "::1%", " ::1", "1:2:3:4:5:6:7:1.2.3.4")) {
			Assertions.assertNull(IpAddresses.parse(text), text);
		}
		Assertions.assertNull(IpAddresses.parse(null));
		Assertions.assertEquals("eth0", IpAddresses.zone("fe80::1%eth0"));
		Assertions.assertNull(IpAddresses.zone("fe80::1"));
	}

	@Test
	@DisplayName("An IPv6 host is enclosed in brackets in a URI, without its zone")
	void uriHost() {
		Assertions.assertEquals("[2001:db8::1]", IpAddresses.uriHost("2001:db8:0::1"));
		Assertions.assertEquals("[fe80::1]", IpAddresses.uriHost("fe80::1%eth0"));
		Assertions.assertEquals("10.0.0.1", IpAddresses.uriHost("10.0.0.1"));
		Assertions.assertEquals("router1", IpAddresses.uriHost("router1"));
	}

	@Test
	@DisplayName("The kind of the IPv6 addresses")
	void kinds() throws Exception {
		Assertions.assertTrue(new Network6Address("2001:db8::1").isNormalUnicast());
		Assertions.assertTrue(new Network6Address("fe80::1").isNormalUnicast());
		Assertions.assertTrue(new Network6Address("fe80::1").isLinkLocal());
		Assertions.assertTrue(new Network6Address("febf::1").isLinkLocal());
		Assertions.assertFalse(new Network6Address("fec0::1").isLinkLocal());
		Assertions.assertFalse(new Network6Address("::").isNormalUnicast());
		Assertions.assertFalse(new Network6Address("::1").isNormalUnicast());
		Assertions.assertFalse(new Network6Address("ff02::1").isNormalUnicast());
		Assertions.assertTrue(new Network6Address("::", 0).contains(new Network6Address("2001:db8::1")));
		Assertions.assertTrue(new Network6Address("2001:db8::", 118).contains(new Network6Address("2001:db8::3ff")));
		Assertions.assertFalse(new Network6Address("2001:db8::", 118).contains(new Network6Address("2001:db8::400")));
	}

	private static List<String> list(String address, int length) throws Exception {
		return NetworkAddress.getNetworkAddress(address, length).listAddresses().stream().map(IpAddresses::format).toList();
	}

	@Test
	@DisplayName("The addresses of a subnet: the network and broadcast ones are skipped in IPv4 only")
	void listAddresses() throws Exception {
		Assertions.assertEquals(List.of("10.0.0.1", "10.0.0.2"), list("10.0.0.2", 30));
		Assertions.assertEquals(List.of("10.0.0.2", "10.0.0.3"), list("10.0.0.2", 31));
		Assertions.assertEquals(List.of("223.255.255.255"), list("223.255.255.255", 32));
		Assertions.assertEquals(List.of("2001:db8::", "2001:db8::1", "2001:db8::2", "2001:db8::3"), list("2001:db8::2", 126));
		Assertions.assertEquals(List.of("::1"), list("::1", 128));
		List<InetAddress> biggest = NetworkAddress.getNetworkAddress("2001:db8::ffff", 118).listAddresses();
		Assertions.assertEquals(1024, biggest.size());
		Assertions.assertEquals("2001:db8::fc00", IpAddresses.format(biggest.getFirst()));
		Assertions.assertEquals("2001:db8::ffff", IpAddresses.format(biggest.getLast()));
		Assertions.assertThrows(IllegalStateException.class, () -> list("2001:db8::", 64));
	}
}
