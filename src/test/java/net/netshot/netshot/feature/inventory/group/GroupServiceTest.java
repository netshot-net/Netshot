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
package net.netshot.netshot.feature.inventory.group;

import static net.netshot.netshot.platform.database.schema.Tables.DEVICE_GROUP;
import static net.netshot.netshot.platform.database.schema.Tables.DEVICE_GROUP_CACHED_DEVICES;

import java.util.ArrayList;
import java.util.List;

import org.jooq.impl.DSL;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;
import org.junit.jupiter.api.function.Executable;

import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.platform.database.Page;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.testing.DatabaseTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestWiring;

/**
 * Tests of the device group use cases, against a real database.
 */
@DatabaseTest
@TestInstance(Lifecycle.PER_CLASS)
@DisplayName("Group service")
class GroupServiceTest {

	private static final String STATIC = "StaticDeviceGroup";
	private static final String DYNAMIC = "DynamicDeviceGroup";

	private Transactions transactions;
	private GroupService service;
	private long routerA;
	private long routerB;
	private long switchC;
	private int counter;

	@BeforeAll
	void initDb() throws Exception {
		this.transactions = TestWiring.get().core().transactions();
		this.service = new GroupService(this.transactions, new GroupRepository(), new DynamicGroups(TestWiring.get().core().transactions(),
			TestDrivers.registry(), TestWiring.get().core().repositories().group()));
		Domain domain = TestDevices.addDomain("Lab", "Test domain");
		this.routerA = this.createDevice(domain, "router-a", "10.30.0.1");
		this.routerB = this.createDevice(domain, "router-b", "10.30.0.2");
		this.switchC = this.createDevice(domain, "switch-c", "10.30.0.3");
	}

	private long createDevice(Domain domain, String name, String address) {
		return TestDevices.add(Device.create("CiscoIOS12", address, domain, "tester").toBuilder().name(name).build()).id();
	}

	private static NetshotException assertError(ErrorCode code, Executable executable) {
		NetshotException exception = Assertions.assertThrows(NetshotException.class, executable);
		Assertions.assertEquals(code, exception.getErrorCode(), exception.getMessage());
		return exception;
	}

	private String nextName() {
		return "Group " + (this.counter++);
	}

	private static GroupDefinition staticGroup(String name, Long... devices) {
		return new GroupDefinition(STATIC, name, List.of(devices), null, "", false);
	}

	private static GroupDefinition dynamicGroup(String name, String query) {
		return new GroupDefinition(DYNAMIC, name, List.of(), query, "", false);
	}

	private List<Long> members(long groupId) {
		return TestDevices.memberIds(groupId);
	}

	// ------------------------------------------------------------------
	// create
	// ------------------------------------------------------------------

	@Test
	@DisplayName("create() stores a static group with its devices in the given order")
	void createStatic() {
		String name = this.nextName();
		DeviceGroup created = this.service.create(new GroupDefinition(STATIC, " " + name + " ", List.of(this.routerB, this.routerA),
			"ignored", "Production/Core", true));
		StaticDeviceGroup group = Assertions.assertInstanceOf(StaticDeviceGroup.class, created);
		Assertions.assertEquals(name, group.name());
		Assertions.assertEquals("Production/Core", group.folder());
		Assertions.assertTrue(group.hiddenFromReports());
		Assertions.assertEquals(List.of(this.routerB, this.routerA), this.members(group.id()));
	}

	@Test
	@DisplayName("create() stores a dynamic group, normalizes its query and computes its members")
	void createDynamic() {
		DeviceGroup created = this.service.create(dynamicGroup(this.nextName(), "[Name] contains   \"router\""));
		DynamicDeviceGroup group = Assertions.assertInstanceOf(DynamicDeviceGroup.class, created);
		Assertions.assertEquals("[Name] contains \"router\"", group.query());
		Assertions.assertEquals(2, this.members(group.id()).size());
		Assertions.assertTrue(this.members(group.id()).containsAll(List.of(this.routerA, this.routerB)));
	}

	@Test
	@DisplayName("create() refuses a dynamic group without query, and stores nothing; an empty query selects all the devices")
	void createDynamicWithoutQuery() {
		String name = this.nextName();
		NetshotException e = assertError(ErrorCode.NETSHOT_INVALID_REQUEST_PARAMETER, () -> this.service.create(dynamicGroup(name, null)));
		Assertions.assertEquals("query", e.getTarget());
		Assertions.assertTrue(this.service.list(ListQuery.ALL).items().stream().noneMatch(g -> g.name().equals(name)));
		DeviceGroup all = this.service.create(dynamicGroup(this.nextName(), ""));
		Assertions.assertEquals("", ((DynamicDeviceGroup) all).query());
		Assertions.assertTrue(this.members(all.id()).containsAll(List.of(this.routerA, this.routerB, this.switchC)));
	}

	@Test
	@DisplayName("create() checks the name first, then the type")
	void createValidation() {
		assertError(ErrorCode.NETSHOT_INVALID_GROUP_NAME, () -> this.service.create(new GroupDefinition("Nope", "  ", List.of(), null, "", false)));
		assertError(ErrorCode.NETSHOT_INVALID_GROUP_NAME, () -> this.service.create(new GroupDefinition("Nope", null, List.of(), null, "", false)));
		assertError(ErrorCode.NETSHOT_INVALID_GROUP, () -> this.service.create(new GroupDefinition("Nope", this.nextName(), List.of(), null, "", false)));
		assertError(ErrorCode.NETSHOT_INVALID_GROUP, () -> this.service.create(new GroupDefinition(null, this.nextName(), List.of(), null, "", false)));
	}

	@Test
	@DisplayName("create() refuses an unknown device and an invalid query, and stores nothing")
	void createInvalidContent() {
		int before = this.service.list(ListQuery.ALL).items().size();
		assertError(ErrorCode.NETSHOT_INVALID_DEVICE, () -> this.service.create(staticGroup(this.nextName(), this.routerA, 99999999L)));
		assertError(ErrorCode.NETSHOT_INVALID_DYNAMICGROUP_QUERY, () -> this.service.create(dynamicGroup(this.nextName(), "[Nope] ???")));
		Assertions.assertEquals(before, this.service.list(ListQuery.ALL).items().size());
	}

	@Test
	@DisplayName("create() refuses a name which is already used")
	void createDuplicate() {
		String name = this.nextName();
		this.service.create(staticGroup(name));
		assertError(ErrorCode.NETSHOT_DUPLICATE_GROUP, () -> this.service.create(dynamicGroup(name, "")));
	}

	// ------------------------------------------------------------------
	// read
	// ------------------------------------------------------------------

	@Test
	@DisplayName("get() returns the group, whatever its kind, and reports an unknown one")
	void get() {
		DeviceGroup fixed = this.service.create(staticGroup(this.nextName()));
		DeviceGroup dynamic = this.service.create(dynamicGroup(this.nextName(), "[Name] contains \"a\""));
		Assertions.assertInstanceOf(StaticDeviceGroup.class, this.service.get(fixed.id()));
		Assertions.assertInstanceOf(DynamicDeviceGroup.class, this.service.get(dynamic.id()));
		assertError(ErrorCode.NETSHOT_GROUP_NOT_FOUND, () -> this.service.get(99999999L));
	}

	@Test
	@DisplayName("list() returns the groups, and honours the page")
	void list() {
		this.service.create(staticGroup(this.nextName()));
		this.service.create(dynamicGroup(this.nextName(), ""));
		List<DeviceGroup> all = this.service.list(ListQuery.ALL).items();
		Assertions.assertTrue(all.size() >= 2);
		Assertions.assertTrue(all.stream().anyMatch(g -> g instanceof StaticDeviceGroup));
		Assertions.assertTrue(all.stream().anyMatch(g -> g instanceof DynamicDeviceGroup));
		Assertions.assertEquals(1, this.service.list(new ListQuery(List.of(), null, List.of(), new Page(0, 1), false)).items().size());
	}

	// ------------------------------------------------------------------
	// update
	// ------------------------------------------------------------------

	@Test
	@DisplayName("update() replaces the devices of a static group, in the given order")
	void updateStatic() {
		DeviceGroup created = this.service.create(staticGroup(this.nextName(), this.routerA, this.routerB));
		String name = this.nextName();
		DeviceGroup updated = this.service.update(created.id(),
			_ -> new GroupDefinition(null, " " + name + " ", List.of(this.switchC, this.routerB), "ignored", "Lab", true), null);
		Assertions.assertEquals(name, updated.name());
		Assertions.assertEquals("Lab", updated.folder());
		Assertions.assertTrue(updated.hiddenFromReports());
		Assertions.assertEquals(List.of(this.switchC, this.routerB), this.members(created.id()));
	}

	@Test
	@DisplayName("update() changes the query of a dynamic group and refreshes its members")
	void updateDynamic() {
		DeviceGroup created = this.service.create(dynamicGroup(this.nextName(), "[Name] contains \"router\""));
		DeviceGroup updated = this.service.update(created.id(), _ -> dynamicGroup(created.name(), "[Name] contains  \"switch\""), null);
		Assertions.assertEquals("[Name] contains \"switch\"", ((DynamicDeviceGroup) updated).query());
		Assertions.assertEquals(List.of(this.switchC), this.members(created.id()));
	}

	@Test
	@DisplayName("update() keeps the devices of a static group when none are given, and refuses a change of kind")
	void updateKeepsKind() {
		DeviceGroup created = this.service.create(staticGroup(this.nextName(), this.routerA));
		String name = this.nextName();
		this.service.update(created.id(), _ -> new GroupDefinition(STATIC, name, null, null, "", false), null);
		Assertions.assertEquals(List.of(this.routerA), this.members(created.id()));
		assertError(ErrorCode.NETSHOT_INVALID_GROUP,
			() -> this.service.update(created.id(), _ -> dynamicGroup(name, "[Name] contains \"switch\""), null));
		Assertions.assertInstanceOf(StaticDeviceGroup.class, this.service.get(created.id()));
	}

	@Test
	@DisplayName("update() refuses a dynamic group without query, and leaves the group unchanged")
	void updateWithoutQuery() {
		DeviceGroup created = this.service.create(dynamicGroup(this.nextName(), "[Name] contains \"switch\""));
		NetshotException e = assertError(ErrorCode.NETSHOT_INVALID_REQUEST_PARAMETER,
			() -> this.service.update(created.id(), _ -> dynamicGroup(created.name(), null), null));
		Assertions.assertEquals("query", e.getTarget());
		Assertions.assertEquals("[Name] contains \"switch\"", ((DynamicDeviceGroup) this.service.get(created.id())).query());
	}

	@Test
	@DisplayName("update() reports an unknown group, then checks the content, then the name")
	void updateValidation() {
		assertError(ErrorCode.NETSHOT_GROUP_NOT_FOUND, () -> this.service.update(99999999L, _ -> staticGroup("x"), null));
		DeviceGroup fixed = this.service.create(staticGroup(this.nextName()));
		// The devices are checked before the name
		assertError(ErrorCode.NETSHOT_INVALID_DEVICE, () -> this.service.update(fixed.id(), _ -> staticGroup(" ", 99999999L), null));
		assertError(ErrorCode.NETSHOT_INVALID_GROUP_NAME, () -> this.service.update(fixed.id(), _ -> staticGroup(" "), null));
		assertError(ErrorCode.NETSHOT_INVALID_GROUP_NAME, () -> this.service.update(fixed.id(), _ -> staticGroup(null), null));
		DeviceGroup dynamic = this.service.create(dynamicGroup(this.nextName(), "[Name] contains \"router\""));
		// The query is checked before the name, and a failure leaves the group unchanged
		assertError(ErrorCode.NETSHOT_INVALID_DYNAMICGROUP_QUERY,
			() -> this.service.update(dynamic.id(), _ -> dynamicGroup(" ", "[Nope] ???"), null));
		assertError(ErrorCode.NETSHOT_INVALID_GROUP_NAME,
			() -> this.service.update(dynamic.id(), _ -> dynamicGroup(" ", "[Name] contains \"switch\""), null));
		Assertions.assertEquals("[Name] contains \"router\"", ((DynamicDeviceGroup) this.service.get(dynamic.id())).query());
		Assertions.assertEquals(2, this.members(dynamic.id()).size());
	}

	@Test
	@DisplayName("update() refuses a name which is used by another group")
	void updateDuplicate() {
		String name = this.nextName();
		this.service.create(staticGroup(name));
		DeviceGroup other = this.service.create(staticGroup(this.nextName()));
		assertError(ErrorCode.NETSHOT_DUPLICATE_GROUP, () -> this.service.update(other.id(), _ -> staticGroup(name), null));
		Assertions.assertNotEquals(name, this.service.get(other.id()).name());
	}

	// ------------------------------------------------------------------
	// delete
	// ------------------------------------------------------------------

	@Test
	@DisplayName("delete() removes the group and its memberships, but not the devices; an unknown group is reported")
	void delete() {
		DeviceGroup fixed = this.service.create(staticGroup(this.nextName(), this.routerA, this.routerB));
		DeviceGroup dynamic = this.service.create(dynamicGroup(this.nextName(), "[Name] contains \"router\""));
		this.service.delete(fixed.id(), null);
		this.service.delete(dynamic.id(), null);
		assertError(ErrorCode.NETSHOT_GROUP_NOT_FOUND, () -> this.service.delete(fixed.id(), null));
		assertError(ErrorCode.NETSHOT_GROUP_NOT_FOUND, () -> this.service.delete(99999999L, null));
		assertError(ErrorCode.NETSHOT_GROUP_NOT_FOUND, () -> this.service.get(fixed.id()));
		long memberships = TestDevices.memberIds(fixed.id()).size() + TestDevices.memberIds(dynamic.id()).size();
		Assertions.assertEquals(0L, memberships);
		Assertions.assertNotNull(TestDevices.find(this.routerA));
		Assertions.assertNotNull(TestDevices.find(this.routerB));
	}

	// ------------------------------------------------------------------
	// refresh of the groups of one device
	// ------------------------------------------------------------------

	@Test
	@DisplayName("Refreshing the groups of one device keeps its static memberships and recomputes the dynamic ones (#413)")
	void refreshGroupsOfOneDeviceKeepsStaticMemberships() {
		DeviceGroup fixed = this.service.create(staticGroup(this.nextName(), this.routerA, this.routerB));
		DeviceGroup matching = this.service.create(dynamicGroup(this.nextName(), "[Name] is \"router-a\""));
		DeviceGroup notMatching = this.service.create(dynamicGroup(this.nextName(), "[Name] is \"router-b\""));
		// Stale membership, which the refresh must remove
		TestDevices.addMembers(notMatching, TestDevices.find(this.routerA));
		new DynamicGroups(TestWiring.get().core().transactions(), TestDrivers.registry(), TestWiring.get().core().repositories().group()).refreshAllGroupsOfOneDevice(this.routerA);
		Assertions.assertEquals(List.of(this.routerA, this.routerB), this.members(fixed.id()));
		Assertions.assertEquals(List.of(this.routerA), this.members(matching.id()));
		Assertions.assertEquals(List.of(this.routerB), this.members(notMatching.id()));
	}

	@Test
	@DisplayName("Refreshing the groups of one device writes only its differences")
	void refreshGroupsOfOneDeviceWritesDifferences() {
		DeviceGroup routers = this.service.create(dynamicGroup(this.nextName(), "[Name] contains \"router\""));
		DeviceGroup onlyA = this.service.create(dynamicGroup(this.nextName(), "[Name] is \"router-a\""));
		// The missing membership of the device, and a stale one of another device (left as is)
		this.transactions.run(dsl -> dsl.deleteFrom(DEVICE_GROUP_CACHED_DEVICES)
			.where(DEVICE_GROUP_CACHED_DEVICES.OWNER_GROUPS.eq(routers.id()))
			.and(DEVICE_GROUP_CACHED_DEVICES.CACHED_DEVICES.eq(this.routerA)).execute());
		TestDevices.addMembers(routers, TestDevices.find(this.switchC));
		List<String> routersBefore = this.rowVersions(routers.id());
		List<String> onlyABefore = this.rowVersions(onlyA.id());

		dynamicGroups().refreshAllGroupsOfOneDevice(this.routerA);

		Assertions.assertEquals(List.of(this.routerA, this.routerB, this.switchC), this.members(routers.id()));
		Assertions.assertEquals(routersBefore, this.rowVersions(routers.id()).subList(1, 3), "the rows of the other devices are not rewritten");
		Assertions.assertEquals(onlyABefore, this.rowVersions(onlyA.id()), "the rows which don't change are not rewritten");
	}

	@Test
	@DisplayName("Refreshing the groups of one device keeps its membership of a group whose query doesn't parse")
	void refreshGroupsOfOneDeviceKeepsInvalidGroup() {
		DeviceGroup group = this.service.create(dynamicGroup(this.nextName(), "[Name] is \"router-b\""));
		this.transactions.run(dsl -> dsl.update(DEVICE_GROUP).set(DEVICE_GROUP.QUERY, "[Name] is").where(DEVICE_GROUP.ID.eq(group.id())).execute());

		dynamicGroups().refreshAllGroupsOfOneDevice(this.routerB);

		Assertions.assertEquals(List.of(this.routerB), this.members(group.id()));
	}

	@Test
	@DisplayName("A dynamic group without query has all the devices")
	void refreshGroupWithoutQuery() {
		DeviceGroup group = this.service.create(dynamicGroup(this.nextName(), "[Name] is \"router-b\""));
		this.transactions.run(dsl -> dsl.update(DEVICE_GROUP).setNull(DEVICE_GROUP.QUERY).where(DEVICE_GROUP.ID.eq(group.id())).execute());

		dynamicGroups().refreshAllGroupsOfOneDevice(this.routerA);
		Assertions.assertEquals(List.of(this.routerA, this.routerB), this.members(group.id()));

		dynamicGroups().refreshAllGroups();
		Assertions.assertEquals(List.of(this.routerA, this.routerB, this.switchC), this.members(group.id()));
	}

	// ------------------------------------------------------------------
	// refresh of all the groups
	// ------------------------------------------------------------------

	/**
	 * Gets the transaction ID which wrote each membership row of a group (changes when the row is rewritten).
	 *
	 * @param groupId the group ID
	 * @return the transaction IDs, by device ID
	 */
	private List<String> rowVersions(long groupId) {
		return this.transactions.read(dsl -> dsl.select(DSL.field("xmin::text", String.class)).from(DEVICE_GROUP_CACHED_DEVICES)
			.where(DEVICE_GROUP_CACHED_DEVICES.OWNER_GROUPS.eq(groupId))
			.orderBy(DEVICE_GROUP_CACHED_DEVICES.CACHED_DEVICES).fetch(0, String.class));
	}

	private static DynamicGroups dynamicGroups() {
		return new DynamicGroups(TestWiring.get().core().transactions(), TestDrivers.registry(), TestWiring.get().core().repositories().group());
	}

	@Test
	@DisplayName("Refreshing all the groups writes only the differences, and keeps the static memberships")
	void refreshAllGroupsWritesDifferences() {
		DeviceGroup fixed = this.service.create(staticGroup(this.nextName(), this.routerA, this.routerB));
		DeviceGroup unchanged = this.service.create(dynamicGroup(this.nextName(), "[Name] contains \"router\""));
		DeviceGroup stale = this.service.create(dynamicGroup(this.nextName(), "[Name] is \"router-a\""));
		// A membership to remove, and a missing one
		TestDevices.addMembers(stale, TestDevices.find(this.switchC));
		this.transactions.run(dsl -> dsl.deleteFrom(DEVICE_GROUP_CACHED_DEVICES)
			.where(DEVICE_GROUP_CACHED_DEVICES.OWNER_GROUPS.eq(stale.id()))
			.and(DEVICE_GROUP_CACHED_DEVICES.CACHED_DEVICES.eq(this.routerA)).execute());
		List<String> before = this.rowVersions(unchanged.id());

		dynamicGroups().refreshAllGroups();

		Assertions.assertEquals(List.of(this.routerA, this.routerB), this.members(fixed.id()));
		Assertions.assertEquals(List.of(this.routerA, this.routerB), this.members(unchanged.id()));
		Assertions.assertEquals(before, this.rowVersions(unchanged.id()), "the rows which don't change are not rewritten");
		Assertions.assertEquals(List.of(this.routerA), this.members(stale.id()));
	}

	@Test
	@DisplayName("Refreshing all the groups keeps the members of a group whose query doesn't parse")
	void refreshAllGroupsKeepsInvalidGroup() {
		DeviceGroup group = this.service.create(dynamicGroup(this.nextName(), "[Name] is \"router-b\""));
		this.transactions.run(dsl -> dsl.update(DEVICE_GROUP).set(DEVICE_GROUP.QUERY, "[Name] is").where(DEVICE_GROUP.ID.eq(group.id())).execute());

		dynamicGroups().refreshAllGroups();

		Assertions.assertEquals(List.of(this.routerB), this.members(group.id()));
	}

	@Test
	@DisplayName("Refreshing all the groups handles more groups than one statement does")
	void refreshAllGroupsInBatches() {
		List<DeviceGroup> groups = new ArrayList<>();
		for (int i = 0; i < DynamicGroups.BATCH_SIZE + 2; i++) {
			String query = i % 2 == 0 ? "[Name] is \"switch-c\"" : "[Name] startswith \"router\"";
			groups.add(this.service.create(dynamicGroup(this.nextName(), query)));
		}
		List<Long> ids = groups.stream().map(DeviceGroup::id).toList();
		this.transactions.run(dsl -> dsl.deleteFrom(DEVICE_GROUP_CACHED_DEVICES).where(DEVICE_GROUP_CACHED_DEVICES.OWNER_GROUPS.in(ids)).execute());

		dynamicGroups().refreshAllGroups();

		for (int i = 0; i < groups.size(); i++) {
			List<Long> expected = i % 2 == 0 ? List.of(this.switchC) : List.of(this.routerA, this.routerB);
			Assertions.assertEquals(expected, this.members(groups.get(i).id()), "members of group " + i);
		}
	}
}
