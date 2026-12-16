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

import java.net.Inet6Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Network addresses")
class NetworkAddressTest {

	@Nested
	@DisplayName("IPv4 Address tests")
	class Network4AddressTest {

		@Test
		@DisplayName("String IPv4 address with length")
		void stringAddressWithLength() throws UnknownHostException {
			Network4Address address = new Network4Address("192.0.2.1", 24);

			Assertions.assertEquals(address.getPrefix(), "192.0.2.1/24", "The prefixes don't match");
			Assertions.assertEquals(address.getInetAddress(), InetAddress.getByName("192.0.2.1"),
				"The InetAddresses don't match");
			Assertions.assertEquals(address.getIp(), "192.0.2.1", "The IPs don't match");
			Assertions.assertEquals(address.getPrefixLength(), 24, "The prefix lengths don't match");
			Assertions.assertTrue(address.isNormalUnicast(), "The prefix is not unicast");
			Assertions.assertFalse(address.isBroadcast(), "The prefix is seen as broadcast");
			Assertions.assertFalse(address.isMulticast(), "The prefix is seen as multicast");
		}

		@Test
		@DisplayName("String IPv4 address with mask")
		void stringAddressWithMask() throws UnknownHostException {
			Network4Address address = new Network4Address("10.1.1.16", "255.255.255.128");

			Assertions.assertEquals(address.getPrefix(), "10.1.1.16/25", "The prefixes don't match");
			Assertions.assertEquals(address.getInetAddress(), InetAddress.getByName("10.1.1.16"),
				"The InetAddresses don't match");
			Assertions.assertEquals(address.getIp(), "10.1.1.16", "The IPs don't match");
			Assertions.assertEquals(address.getPrefixLength(), 25, "The prefix lengths don't match");
			Assertions.assertTrue(address.isNormalUnicast(), "The prefix is not normal unicast");
		}

		@Test
		@DisplayName("Int IPv4 address with prefix length")
		void intAddress() throws UnknownHostException {
			Network4Address address = new Network4Address(0x0A0A1010, 16);

			Assertions.assertEquals(address.getPrefix(), "10.10.16.16/16", "The prefixes don't match");
			Assertions.assertEquals(address.getInetAddress(), InetAddress.getByName("10.10.16.16"),
				"The InetAddresses don't match");
			Assertions.assertEquals(address.getIp(), "10.10.16.16", "The IPs don't match");
			Assertions.assertEquals(address.getPrefixLength(), 16, "The prefix lengths don't match");
			Assertions.assertTrue(address.isNormalUnicast(), "The prefix is not normal unicast");
		}

		@Test
		@DisplayName("Multicast IPv4 Address")
		void multicastAddress() throws UnknownHostException {
			Network4Address address = new Network4Address("239.0.0.16");

			Assertions.assertEquals(address.getPrefix(), "239.0.0.16/32", "The prefixes don't match");
			Assertions.assertTrue(address.isMulticast(), "The prefix is not multicast");
			Assertions.assertFalse(address.isBroadcast(), "The prefix is seen as broadcast");
			Assertions.assertFalse(address.isNormalUnicast(), "The prefix is seen as normal unicast");
		}

		@Test
		@DisplayName("Broadcast IPv4 Address")
		void broadcastAddress() throws UnknownHostException {
			Network4Address address = new Network4Address("255.255.255.255");

			Assertions.assertTrue(address.isBroadcast(), "The prefix is not broadcast");
			Assertions.assertFalse(address.isMulticast(), "The prefix is seen as multicast");
			Assertions.assertFalse(address.isNormalUnicast(), "The prefix is seen as unicast");
		}

		@Test
		@DisplayName("Directed broadcast IPv4 Address")
		void directedBroadcastAddress() throws UnknownHostException {
			Network4Address address = new Network4Address("192.168.0.255", 24);

			Assertions.assertEquals(address.getPrefix(), "192.168.0.255/24", "The prefixes don't match");
			Assertions.assertTrue(address.isDirectedBroadcast(), "The prefix is not directed broadcast");
			Assertions.assertFalse(address.isBroadcast(), "The prefix is seen as broadcast");
			Assertions.assertFalse(address.isMulticast(), "The prefix is seen as multicast");
			Assertions.assertFalse(address.isNormalUnicast(), "The prefix is seen as normal unicast");
		}

		@Test
		@DisplayName("/32 IPv4 Address")
		void slash32Address() throws UnknownHostException {
			Network4Address address = new Network4Address("1.1.1.1", 32);

			Assertions.assertEquals(address.getPrefix(), "1.1.1.1/32", "The prefixes don't match");
			Assertions.assertTrue(address.isNormalUnicast(), "The prefix is not normal unicast");
			Assertions.assertFalse(address.isDirectedBroadcast(), "The prefix is seen as directed broadcast");
		}

		@Test
		@DisplayName("IPv4 Address comparison")
		void addressComparison() throws UnknownHostException {
			Network4Address address1 = new Network4Address("192.168.1.0", 24);
			Network4Address address2 = new Network4Address("192.168.1.0", 24);
			Network4Address address3 = new Network4Address("192.168.1.0", 25);
			Network4Address address4 = new Network4Address("192.168.1.129", 24);

			Assertions.assertEquals(address1, address2, "The IPs are not equal");
			Assertions.assertNotEquals(address1, address3, "The IPs are equal");
			Assertions.assertTrue(address1.contains(address2), "192.168.1.0/24 doesn't contain 192.168.1.0");
			Assertions.assertTrue(address1.contains(address4), "192.168.1.0/24 doesn't contain 192.168.1.129");
			Assertions.assertFalse(address3.contains(address4), "192.168.1.0/25 contains 192.168.1.129");
		}

		@Test
		@DisplayName("IPv4 subnet min/max")
		void ubnetMinMax() throws UnknownHostException {
			Network4Address address = new Network4Address("192.0.2.1", 24);

			Assertions.assertEquals(address.getPrefix(), "192.0.2.1/24", "The prefixes don't match");

			Network4Address min = new Network4Address(address.getSubnetMin(), address.getPrefixLength());
			Network4Address max = new Network4Address(address.getSubnetMax(), address.getPrefixLength());

			Assertions.assertEquals(min.getPrefix(), "192.0.2.0/24", "The min IPs don't match");
			Assertions.assertEquals(max.getPrefix(), "192.0.2.255/24", "The max IPs don't match");
		}

		@Test
		@DisplayName("IPv4 without mask length")
		void noMask() throws UnknownHostException {
			Network4Address address = new Network4Address("1.1.1.1");

			Assertions.assertTrue(address.isNormalUnicast(), "The prefix is not normal unicast");
		}
	}

	@Nested
	@DisplayName("IPv6 Address tests")
	class Network6AddressTest {

		@Test
		@DisplayName("String IPv6 address with length")
		void stringAddressWithLength() throws UnknownHostException {
			Network6Address address = new Network6Address("2016:1:2:3::16", 64);

			Assertions.assertEquals(address.getPrefix(), "2016:1:2:3:0:0:0:16/64", "The prefixes don't match");
			Assertions.assertEquals(address.getInetAddress(), InetAddress.getByName("2016:1:2:3::16"),
				"The InetAddresses don't match");
			Assertions.assertEquals(address.getIp(), "2016:1:2:3:0:0:0:16", "The IPs don't match");
			Assertions.assertEquals(address.getPrefixLength(), 64, "The prefix lengths don't match");
		}

		@Test
		@DisplayName("IPv6 Global Unicast")
		void globalUnicastAddress() throws UnknownHostException {
			Network6Address address = new Network6Address("2016:1:2:3::16", 64);

			Assertions.assertTrue(address.isGlobalUnicast(), "The address is not global unicast");
			Assertions.assertFalse(address.isMulticast(), "The address is multicast");
			Assertions.assertFalse(address.isLinkLocal(), "The address is link local");
		}

		@Test
		@DisplayName("IPv6 Multicast")
		void multicastAddress() throws UnknownHostException {
			Network6Address address = new Network6Address("ff01::1", 64);

			Assertions.assertTrue(address.isMulticast(), "The address is not multicast");
			Assertions.assertFalse(address.isGlobalUnicast(), "The address is global unicast");
			Assertions.assertFalse(address.isLinkLocal(), "The address is link local");
		}

		@Test
		@DisplayName("IPv6 Link Local")
		void linkLocalAddress() throws UnknownHostException {
			Network6Address address = new Network6Address("fe80::1", 128);

			Assertions.assertTrue(address.isLinkLocal(), "The address is not link local");
			Assertions.assertFalse(address.isMulticast(), "The address is multicast");
			Assertions.assertFalse(address.isGlobalUnicast(), "The address is global unicast");
		}

		@Test
		@DisplayName("IPv6 Other")
		void otherAddress() throws UnknownHostException {
			Network6Address address1 = new Network6Address("4001:1:2::", 64);
			Network6Address address2 = new Network6Address("600:1:2::", 64);
			Network6Address address3 = new Network6Address("fc01:1:2::", 64);

			Assertions.assertFalse(address1.isLinkLocal(), "The address 1 is link local");
			Assertions.assertFalse(address1.isMulticast(), "The address 1 is multicast");
			Assertions.assertFalse(address1.isGlobalUnicast(), "The address 1 is global unicast");
			Assertions.assertFalse(address2.isLinkLocal(), "The address 2 is link local");
			Assertions.assertFalse(address2.isMulticast(), "The address 2 is multicast");
			Assertions.assertFalse(address2.isGlobalUnicast(), "The address 2 is global unicast");
			Assertions.assertFalse(address3.isLinkLocal(), "The address 3 is link local");
			Assertions.assertFalse(address3.isMulticast(), "The address 3 is multicast");
			Assertions.assertFalse(address3.isGlobalUnicast(), "The address 3 is global unicast");
		}

		@Test
		@DisplayName("IPv6 Address comparison")
		void addressComparison() throws UnknownHostException {
			Network6Address address1 = new Network6Address("2016:1:2:3::", 64);
			Network6Address address2 = new Network6Address("2016:1:2:3::", 64);
			Network6Address address3 = new Network6Address("2016:1:2:3::", 96);
			Network6Address address4 = new Network6Address("2016:1:2:3:ffff:0:0:16", 64);
			Network6Address address5 = new Network6Address("2016:1:2:3:ffff::", 96);

			Assertions.assertEquals(address1, address2, "The IPs are not equal");
			Assertions.assertNotEquals(address1, address3, "The IPs are equal");
			Assertions.assertTrue(address1.contains(address2), "2016:1:2:3::/64 doesn't contain 2016:1:2:3::");
			Assertions.assertTrue(address1.contains(address4), "2016:1:2:3::/64 doesn't contain 2016:1:2:3::ffff:0:0:16");
			Assertions.assertFalse(address3.contains(address4), "2016:1:2:3::/96 contains 2016:1:2:3::ffff:0:0:16");
			Assertions.assertTrue(address5.contains(address4), "2016:1:2:3:ffff::/96 doesn't contain 2016:1:2:3::ffff:0:0:16");
		}

	}

	@Test
	@DisplayName("Literal addresses are written in their canonical form, with their zone; other texts aren't addresses")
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
			Map.entry("FE80::1%eth0.10", "fe80::1%eth0.10"));
		addresses.forEach((text, canonical) -> Assertions.assertEquals(canonical, NetworkAddress.parseScoped(text).getScopedIp(), text));
	}

	@Test
	@DisplayName("Only literal addresses are read: a host name isn't resolved, an empty text isn't the local host")
	void parse() throws UnknownHostException {
		for (String text : List.of("::", "1::", "::1.2.3.4", "1:2:3:4:5:6:7:8", "1:2:3:4:5:6:7::", "::2:3:4:5:6:7:8", "1:2:3:4:5:6:1.2.3.4", "0.0.0.0")) {
			NetworkAddress address = NetworkAddress.getNetworkAddress(text);
			Assertions.assertEquals(InetAddress.ofLiteral(text), address.getInetAddress(), text);
			Assertions.assertEquals(text.contains(":") ? 128 : 32, address.getPrefixLength(), text);
		}
		for (String text : List.of("", " ", "localhost", "10", "1.2.3", "1.2.3.256", "1:2:3:4:5:6:7", "1:2:3:4:5:6:7:8:9", "1::2::3", ":1", "1:", ":::", "12345::",
			"::ffff:1.2.3.4", "[::1]", "::1/64", "1:2:3:4:5:6:7:8::", "::1%", " ::1", "1:2:3:4:5:6:7:1.2.3.4")) {
			Assertions.assertNull(NetworkAddress.parseScoped(text), text);
			Assertions.assertNull(NetworkAddress.parse(text), text);
			Assertions.assertThrows(UnknownHostException.class, () -> NetworkAddress.getNetworkAddress(text), text);
			Assertions.assertThrows(UnknownHostException.class, () -> NetworkAddress.getNetworkAddress(text, 24), text);
			Assertions.assertThrows(UnknownHostException.class, () -> new Network4Address(text, 24), text);
			Assertions.assertThrows(UnknownHostException.class, () -> new Network6Address(text, 64), text);
		}
		Assertions.assertNull(NetworkAddress.parse(null));
		Assertions.assertThrows(UnknownHostException.class, () -> NetworkAddress.getNetworkAddress((String) null));
	}

	@Test
	@DisplayName("The addresses a host can have on the network")
	void unicast() throws UnknownHostException {
		for (String text : List.of("1.0.0.1", "10.0.0.1", "169.254.1.1", "192.168.0.255", "223.255.255.255", "2001:db8::", "fd00::1", "fe80::1", "64:ff9b::1")) {
			Assertions.assertTrue(NetworkAddress.getNetworkAddress(text).isNormalUnicast(), text);
		}
		for (String text : List.of("0.0.0.0", "0.1.2.3", "127.1.2.3", "224.0.0.1", "239.255.255.255", "240.0.0.1", "255.255.255.255",
			"::", "::1", "::2", "::10.0.0.1", "ff02::1", "ff05::1:3")) {
			NetworkAddress address = NetworkAddress.getNetworkAddress(text);
			Assertions.assertFalse(address.isNormalUnicast(), text);
			Assertions.assertEquals(text.equals("127.1.2.3") || text.equals("::1"), address.isConnectable(), text);
		}
	}

	@Test
	@DisplayName("A zone is accepted in an address to connect to only, and doesn't count in the comparison")
	void zone() throws UnknownHostException {
		NetworkAddress scoped = NetworkAddress.parseScoped("fe80::1%eth0");
		Assertions.assertEquals("eth0", scoped.getZone());
		Assertions.assertEquals("fe80::1", scoped.getCanonicalIp());
		Assertions.assertEquals(new Network6Address("fe80::1"), scoped);
		Assertions.assertNull(NetworkAddress.parse("fe80::1%eth0"));
		Assertions.assertThrows(UnknownHostException.class, () -> new Network6Address("fe80::1%eth0"));
		Assertions.assertNull(NetworkAddress.parseScoped("fe80::1").getZone());
		Assertions.assertNull(NetworkAddress.parseScoped("10.0.0.1").getZone());
		// From the address of a received packet
		NetworkAddress received = NetworkAddress.getNetworkAddress(Inet6Address.getByAddress(null, scoped.getInetAddress().getAddress(), 2));
		Assertions.assertEquals("fe80::1%2", received.getScopedIp());
	}

	@Test
	@DisplayName("An IPv6 host is enclosed in brackets in a URI, without its zone")
	void uriHost() {
		Assertions.assertEquals("[2001:db8::1]", NetworkAddress.parseScoped("2001:db8:0::1").getUriHost());
		Assertions.assertEquals("[fe80::1]", NetworkAddress.parseScoped("fe80::1%eth0").getUriHost());
		Assertions.assertEquals("10.0.0.1", NetworkAddress.parseScoped("10.0.0.1").getUriHost());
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
		return NetworkAddress.getNetworkAddress(address, length).listAddresses().stream().map(NetworkAddress::format).toList();
	}

	@Test
	@DisplayName("The addresses of a subnet: the network and broadcast ones are skipped in IPv4 only")
	void listAddresses() throws Exception {
		Assertions.assertEquals(List.of("10.0.0.1", "10.0.0.2"), list("10.0.0.2", 30));
		Assertions.assertEquals(List.of("10.0.0.2", "10.0.0.3"), list("10.0.0.2", 31));
		Assertions.assertEquals(List.of("223.255.255.255"), list("223.255.255.255", 32));
		Assertions.assertEquals(List.of("2001:db8::1", "2001:db8::2", "2001:db8::3"), list("2001:db8::2", 126));
		Assertions.assertEquals(List.of("2001:db8::4", "2001:db8::5", "2001:db8::6", "2001:db8::7"), list("2001:db8::4", 126));
		Assertions.assertEquals(List.of("2001:db8::", "2001:db8::1"), list("2001:db8::", 127));
		Assertions.assertEquals(List.of("::1"), list("::1", 128));
		List<InetAddress> biggest = NetworkAddress.getNetworkAddress("2001:db8::ffff", 118).listAddresses();
		Assertions.assertEquals(1024, biggest.size());
		Assertions.assertEquals("2001:db8::fc00", NetworkAddress.format(biggest.getFirst()));
		Assertions.assertEquals("2001:db8::ffff", NetworkAddress.format(biggest.getLast()));
		Assertions.assertThrows(IllegalStateException.class, () -> list("2001:db8::", 64));
	}
}
