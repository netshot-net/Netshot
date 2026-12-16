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
@DisplayName("Reading, writing and kind of the IP addresses")
class InetAddressesTest {

	@Test
	@DisplayName("Only literal addresses are read: a host name isn't resolved, an empty text isn't the local host")
	void parse() {
		for (String text : List.of("::", "1::", "::1.2.3.4", "1:2:3:4:5:6:7:8", "1:2:3:4:5:6:7::", "::2:3:4:5:6:7:8", "1:2:3:4:5:6:1.2.3.4", "0.0.0.0")) {
			Assertions.assertEquals(InetAddress.ofLiteral(text), InetAddresses.of(text), text);
			Assertions.assertEquals(text.contains(":") ? 128 : 32, InetAddresses.bits(InetAddresses.of(text)), text);
		}
		for (String text : List.of("", " ", "localhost", "10", "10.1", "167837955", "1.2.3.4.", "::ffff:102:304", "fe80::1%1", "1.2.3", "1.2.3.256",
			"1:2:3:4:5:6:7", "1:2:3:4:5:6:7:8:9", "1::2::3", ":1", "1:", ":::", "12345::",
			"::ffff:1.2.3.4", "[::1]", "::1/64", "1:2:3:4:5:6:7:8::", "::1%", " ::1", "1:2:3:4:5:6:7:1.2.3.4", "1.2.3.4\n", "fe80::1%eth0")) {
			Assertions.assertNull(InetAddresses.parse(text), text);
			Assertions.assertThrows(IllegalArgumentException.class, () -> InetAddresses.of(text), text);
		}
		Assertions.assertNull(InetAddresses.parse(null));
		Assertions.assertThrows(IllegalArgumentException.class, () -> InetAddresses.of(null));
	}

	@Test
	@DisplayName("The addresses are written in their canonical form")
	void format() {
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
			Map.entry("64:ff9b::192.0.2.33", "64:ff9b::c000:221"));
		addresses.forEach((text, canonical) -> Assertions.assertEquals(canonical, InetAddresses.format(InetAddresses.of(text)), text));
		Assertions.assertNull(InetAddresses.format(null));
	}

	@Test
	@DisplayName("An IPv6 host is enclosed in brackets in a URI")
	void uriHost() {
		Assertions.assertEquals("[2001:db8::1]", InetAddresses.uriHost(InetAddresses.of("2001:db8:0::1")));
		Assertions.assertEquals("10.0.0.1", InetAddresses.uriHost(InetAddresses.of("10.0.0.1")));
	}

	@Test
	@DisplayName("The addresses a host can have on the network")
	void unicast() {
		for (String text : List.of("1.0.0.1", "10.0.0.1", "169.254.1.1", "192.168.0.255", "223.255.255.255", "2001:db8::", "fd00::1", "fec0::1", "64:ff9b::1")) {
			Assertions.assertTrue(InetAddresses.isUnicast(InetAddresses.of(text)), text);
			Assertions.assertTrue(InetAddresses.isConnectable(InetAddresses.of(text)), text);
		}
		for (String text : List.of("0.0.0.0", "0.1.2.3", "127.1.2.3", "224.0.0.1", "239.255.255.255", "240.0.0.1", "255.255.255.255",
			"::", "::1", "::2", "::10.0.0.1", "fe80::1", "febf::1", "ff02::1", "ff05::1:3")) {
			Assertions.assertFalse(InetAddresses.isUnicast(InetAddresses.of(text)), text);
			Assertions.assertEquals(text.equals("127.1.2.3") || text.equals("::1"), InetAddresses.isConnectable(InetAddresses.of(text)), text);
		}
	}
}
