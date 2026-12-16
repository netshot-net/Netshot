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
package net.netshot.netshot.feature.domain;

import net.netshot.netshot.platform.net.InetAddresses;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestWiring;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.function.Executable;

import net.netshot.netshot.feature.credentials.DeviceSnmpv2cCommunity;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.platform.database.Page;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.testing.DatabaseTest;

/**
 * Tests of the domain use cases, against a real database.
 */
@DatabaseTest
@TestInstance(Lifecycle.PER_CLASS)
@DisplayName("Domain service")
class DomainServiceTest {

	private Transactions transactions;
	private DomainService service;
	private int counter;

	@BeforeAll
	void initDb() throws Exception {
		this.transactions = TestWiring.get().core().transactions();
		this.service = new DomainService(this.transactions, new DomainRepository());
	}

	private static NetshotException assertError(ErrorCode code, Executable executable) {
		NetshotException exception = Assertions.assertThrows(NetshotException.class, executable);
		Assertions.assertEquals(code, exception.getErrorCode(), exception.getMessage());
		return exception;
	}

	private String nextName() {
		return "Domain " + (this.counter++);
	}

	private static DomainDefinition definition(String name, String address) {
		return new DomainDefinition(name, "Some description", address, null);
	}

	@Test
	@DisplayName("create() stores the domain, trimming the name and the description")
	void create() throws Exception {
		String name = this.nextName();
		Domain created = this.service.create(new DomainDefinition("  " + name + " ", "  desc  ", "10.255.0.1", null));
		Assertions.assertTrue(created.id() > 0);
		Domain stored = this.transactions.read(dsl -> new DomainRepository().find(dsl, created.id()));
		Assertions.assertEquals(name, stored.name());
		Assertions.assertEquals("desc", stored.description());
		Assertions.assertEquals("10.255.0.1", stored.server4Address().getHostAddress());
		Assertions.assertNull(stored.server6Address());
	}

	@Test
	@DisplayName("create() refuses a blank or null name, before looking at the address; a null description is empty")
	void createBlankName() throws Exception {
		assertError(ErrorCode.NETSHOT_INVALID_DOMAIN_NAME, () -> this.service.create(new DomainDefinition("  ", "d", null, null)));
		assertError(ErrorCode.NETSHOT_INVALID_DOMAIN_NAME, () -> this.service.create(new DomainDefinition(null, "d", null, null)));
		Domain noDescription = this.service.create(new DomainDefinition(this.nextName(), null, "10.255.5.1", null));
		Assertions.assertEquals("", noDescription.description(), "a null description is stored as empty");
		assertError(ErrorCode.NETSHOT_INVALID_DOMAIN_NAME,
			() -> this.service.update(noDescription.id(), _ -> new DomainDefinition(null, null, "10.255.5.1", null), null));
	}

	@Test
	@DisplayName("create() refuses an address which isn't a normal unicast one")
	void createInvalidAddress() throws Exception {
		assertError(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, () -> this.service.create(definition(this.nextName(), "127.0.0.1")));
		assertError(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, () -> this.service.create(definition(this.nextName(), "224.0.0.1")));
	}

	@Test
	@DisplayName("create() and update() refuse a malformed or missing address, and change nothing")
	void malformedAddress() throws Exception {
		assertError(ErrorCode.NETSHOT_MALFORMED_IP_ADDRESS, () -> this.service.create(definition(this.nextName(), "not-an-ip")));
		assertError(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, () -> this.service.create(definition(this.nextName(), null)));
		Domain created = this.service.create(definition(this.nextName(), "10.255.4.1"));
		assertError(ErrorCode.NETSHOT_MALFORMED_IP_ADDRESS,
			() -> this.service.update(created.id(), _ -> definition(created.name(), "10.255.4.300"), null));
		assertError(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, () -> this.service.update(created.id(), _ -> definition(created.name(), null), null));
		Assertions.assertEquals("10.255.4.1", this.service.list(ListQuery.ALL).items().stream()
			.filter(d -> d.id() == created.id()).findFirst().orElseThrow().server4Address().getHostAddress());
	}

	@Test
	@DisplayName("create() refuses a name which is already used, and stores nothing")
	void createDuplicate() throws Exception {
		String name = this.nextName();
		this.service.create(definition(name, "10.255.1.1"));
		int before = this.service.list(ListQuery.ALL).items().size();
		assertError(ErrorCode.NETSHOT_DUPLICATE_DOMAIN, () -> this.service.create(definition(name, "10.255.1.2")));
		Assertions.assertEquals(before, this.service.list(ListQuery.ALL).items().size());
	}

	@Test
	@DisplayName("list() returns the domains by ID, and honours the page")
	void list() throws Exception {
		Domain first = this.service.create(definition(this.nextName(), "10.255.2.1"));
		Domain second = this.service.create(definition(this.nextName(), "10.255.2.2"));
		List<Domain> all = this.service.list(ListQuery.ALL).items();
		Assertions.assertTrue(all.size() >= 2);
		for (int i = 1; i < all.size(); i++) {
			Assertions.assertTrue(all.get(i - 1).id() < all.get(i).id());
		}
		Assertions.assertEquals(all.get(0).id(), this.service.list(new ListQuery(List.of(), null, List.of(), new Page(0, 1), false)).items().get(0).id());
		Assertions.assertEquals(1, this.service.list(new ListQuery(List.of(), null, List.of(), new Page(0, 1), false)).items().size());
		Assertions.assertEquals(all.size() - 1, this.service.list(new ListQuery(List.of(), null, List.of(), new Page(1, null), false)).items().size());
		Assertions.assertTrue(all.stream().anyMatch(d -> d.id() == first.id()));
		Assertions.assertTrue(all.stream().anyMatch(d -> d.id() == second.id()));
	}

	@Test
	@DisplayName("update() changes the domain")
	void update() throws Exception {
		Domain created = this.service.create(definition(this.nextName(), "10.255.3.1"));
		String name = this.nextName();
		Domain updated = this.service.update(created.id(), _ -> new DomainDefinition(" " + name + " ", " new ", "10.255.3.9", null), null);
		Assertions.assertEquals(created.id(), updated.id());
		Domain stored = this.transactions.read(dsl -> new DomainRepository().find(dsl, created.id()));
		Assertions.assertEquals(name, stored.name());
		Assertions.assertEquals("new", stored.description());
		Assertions.assertEquals("10.255.3.9", stored.server4Address().getHostAddress());
	}

	@Test
	@DisplayName("update() refuses an unknown domain, then checks the name, then the address")
	void updateValidation() throws Exception {
		assertError(ErrorCode.NETSHOT_DOMAIN_NOT_FOUND, () -> this.service.update(99999999L, _ -> definition("", "0.0.0.0"), null));
		Domain created = this.service.create(definition(this.nextName(), "10.255.4.1"));
		assertError(ErrorCode.NETSHOT_INVALID_DOMAIN_NAME, () -> this.service.update(created.id(), _ -> definition("", "0.0.0.0"), null));
		assertError(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, () -> this.service.update(created.id(), _ -> definition("name", "0.0.0.0"), null));
	}

	@Test
	@DisplayName("update() refuses a name which is used by another domain, and leaves the domain unchanged")
	void updateDuplicate() throws Exception {
		String name = this.nextName();
		this.service.create(definition(name, "10.255.5.1"));
		Domain other = this.service.create(definition(this.nextName(), "10.255.5.2"));
		assertError(ErrorCode.NETSHOT_DUPLICATE_DOMAIN, () -> this.service.update(other.id(), _ -> definition(name, "10.255.5.3"), null));
		Domain stored = this.transactions.read(dsl -> new DomainRepository().find(dsl, other.id()));
		Assertions.assertNotEquals(name, stored.name());
		Assertions.assertEquals("10.255.5.2", stored.server4Address().getHostAddress());
	}

	@Test
	@DisplayName("delete() removes the domain, and reports an unknown one")
	void delete() throws Exception {
		Domain created = this.service.create(definition(this.nextName(), "10.255.6.1"));
		this.service.delete(created.id(), null);
		Assertions.assertNull(this.transactions.read(dsl -> new DomainRepository().find(dsl, created.id())));
		assertError(ErrorCode.NETSHOT_DOMAIN_NOT_FOUND, () -> this.service.delete(created.id(), null));
	}

	@Test
	@DisplayName("delete() refuses a domain used by a device or a credential set, and keeps it")
	void deleteInUse() throws Exception {
		Domain withDevice = this.service.create(definition(this.nextName(), "10.255.7.1"));
		TestDevices.add(Device.create("CiscoIOS12", "10.99.7.1", withDevice, "tester"));
		assertError(ErrorCode.NETSHOT_DOMAIN_IN_USE, () -> this.service.delete(withDevice.id(), null));
		Assertions.assertNotNull(this.transactions.read(dsl -> new DomainRepository().find(dsl, withDevice.id())));

		Domain withCredentials = this.service.create(definition(this.nextName(), "10.255.7.2"));
		TestDevices.addCredentialSet(DeviceSnmpv2cCommunity.builder().community(Secret.local("public")).name("Community of a domain")
			.mgmtDomain(withCredentials).build());
		assertError(ErrorCode.NETSHOT_DOMAIN_IN_USE, () -> this.service.delete(withCredentials.id(), null));
		Assertions.assertNotNull(this.transactions.read(dsl -> new DomainRepository().find(dsl, withCredentials.id())));
	}

	private static DomainDefinition definition6(String name, String address4, String address6) {
		return new DomainDefinition(name, "Some description", address4, address6);
	}

	@Test
	@DisplayName("A domain has an IPv4 address, an IPv6 one, or both: each can be set and removed, not both")
	void ipv6Address() {
		Domain created = this.service.create(definition6(this.nextName(), null, "2001:DB8:0:0::1"));
		Assertions.assertNull(created.server4Address());
		Assertions.assertEquals("2001:db8::1", InetAddresses.format(created.server6Address()));
		Domain both = this.service.update(created.id(), d -> definition6(d.name(), "10.255.8.1", "2001:db8::2"), null);
		Assertions.assertEquals("10.255.8.1", both.server4Address().getHostAddress());
		Assertions.assertEquals("2001:db8::2", InetAddresses.format(both.server6Address()));
		Domain v4 = this.service.update(created.id(), d -> definition6(d.name(), "10.255.8.1", null), null);
		Assertions.assertNull(v4.server6Address());
		assertError(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, () -> this.service.update(created.id(), d -> definition6(d.name(), null, null), null));
	}

	@Test
	@DisplayName("Invalid IPv6 addresses, and addresses of the other family, are refused")
	void invalidIpv6Address() {
		for (String address : List.of("::", "::1", "fe80::1", "ff02::1", "", " ")) {
			assertError(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, () -> this.service.create(definition6("X", "10.255.8.2", address)));
		}
		for (String address : List.of("2001:db8::zz", "fe80::1%eth0", "[2001:db8::1]", "netshot.example.net", "10.0.0.1", "::ffff:10.0.0.1")) {
			assertError(ErrorCode.NETSHOT_MALFORMED_IP_ADDRESS, () -> this.service.create(definition6("X", "10.255.8.2", address)));
		}
		assertError(ErrorCode.NETSHOT_MALFORMED_IP_ADDRESS, () -> this.service.create(definition6("X", "2001:db8::1", null)));
	}
}
