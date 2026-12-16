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
package net.netshot.netshot.feature.access.collector;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.List;
import java.util.Properties;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.platform.net.Network6Address;
import net.netshot.netshot.testing.TestConfig;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.platform.net.Network4Address;
import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Collector address of a domain")
class CollectorTest {

	@AfterEach
	void resetConfig() {
		TestConfig.init(new Properties());
	}

	private static void overrides(String value) {
		Properties config = new Properties();
		config.setProperty("netshot.cluster.domainipoverride", value);
		TestConfig.init(config);
	}

	private static Domain domain(Network4Address address) {
		return Domain.builder().id(1).name("Domain").server4Address(address).build();
	}

	@Test
	@DisplayName("Without override, the domain server address is used")
	void noOverride() throws UnknownHostException {
		Assertions.assertEquals("10.0.0.1", Collector.getCollectorAddress(domain(new Network4Address("10.0.0.1")), Collector.Settings.from(TestConfig.store().current()), null).getIp());
	}

	@Test
	@DisplayName("The override of the domain server address is used")
	void override() throws UnknownHostException {
		overrides("10.0.0.9|192.168.0.9 10.0.0.1|192.168.0.1");
		Assertions.assertEquals("192.168.0.1", Collector.getCollectorAddress(domain(new Network4Address("10.0.0.1")), Collector.Settings.from(TestConfig.store().current()), null).getIp());
		Assertions.assertEquals("10.0.0.2", Collector.getCollectorAddress(domain(new Network4Address("10.0.0.2")), Collector.Settings.from(TestConfig.store().current()), null).getIp());
	}

	@Test
	@DisplayName("An override with a host name is ignored: the names aren't resolved")
	void overrideHostName() throws UnknownHostException {
		overrides("10.0.0.1|localhost 10.0.0.2|192.168.0.2");
		Assertions.assertEquals("10.0.0.1", address("10.0.0.1", null, null));
		Assertions.assertEquals("192.168.0.2", address("10.0.0.2", null, null));
	}

	@Test
	@DisplayName("An override by an address which isn't a unicast one is ignored")
	void overrideNotUnicast() throws UnknownHostException {
		overrides("10.0.0.1|224.0.0.1 10.0.0.2|0.0.0.0 10.0.0.3|ff02::1");
		for (String server : List.of("10.0.0.1", "10.0.0.2", "10.0.0.3")) {
			Assertions.assertEquals(server, address(server, null, null));
		}
	}

	@Test
	@DisplayName("The override applies whatever the prefix length of the domain address")
	void overrideIgnoresPrefixLength() throws UnknownHostException {
		overrides("10.0.0.1|192.168.0.1");
		// As a domain created before 0.24 was stored (prefix length 0)
		Assertions.assertEquals("192.168.0.1", Collector.getCollectorAddress(domain(new Network4Address("10.0.0.1", 0)), Collector.Settings.from(TestConfig.store().current()), null).getIp());
	}

	@Test
	@DisplayName("A domain without server address is refused")
	void noServerAddress() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> Collector.getCollectorAddress(domain(null), Collector.Settings.from(TestConfig.store().current()), null));
	}

	private static String address(String server4, String server6, String device) throws UnknownHostException {
		Domain domain = Domain.builder().id(1).name("Domain")
			.server4Address(server4 == null ? null : new Network4Address(server4))
			.server6Address(server6 == null ? null : new Network6Address(server6)).build();
		return Collector.getCollectorAddress(domain, Collector.Settings.from(TestConfig.store().current()),
			device == null ? null : InetAddress.getByName(device)).getCanonicalIp();
	}

	@Test
	@DisplayName("The address of the family the device is accessed with is used, otherwise the one of the other family")
	void family() throws UnknownHostException {
		Assertions.assertEquals("10.0.0.1", address("10.0.0.1", "2001:db8::1", "10.1.1.1"));
		Assertions.assertEquals("2001:db8::1", address("10.0.0.1", "2001:db8::1", "2001:db8:1::1"));
		Assertions.assertEquals("10.0.0.1", address("10.0.0.1", null, "2001:db8:1::1"));
		Assertions.assertEquals("2001:db8::1", address(null, "2001:db8::1", "10.1.1.1"));
		Assertions.assertEquals("10.0.0.1", address("10.0.0.1", "2001:db8::1", null));
	}

	@Test
	@DisplayName("The IPv6 addresses are overridden too, whatever their writing, before the family is chosen")
	void overrideIpv6() throws UnknownHostException {
		overrides("10.0.0.1|192.168.0.1 2001:DB8:0::1|fd00::1");
		Assertions.assertEquals("fd00::1", address("10.0.0.1", "2001:db8::1", "2001:db8:1::1"));
		Assertions.assertEquals("192.168.0.1", address("10.0.0.1", "2001:db8::1", "10.1.1.1"));
		// An IPv4 domain address, which this cluster member replaces by an IPv6 one
		overrides("10.0.0.1|fd00::1");
		Assertions.assertEquals("fd00::1", address("10.0.0.1", "2001:db8::1", "2001:db8:1::1"));
	}
}
