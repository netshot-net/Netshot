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
package net.netshot.netshot.api.rest.v1.task;

import static net.netshot.netshot.testing.api.v1.V1Json.array;
import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.feature.inventory.group.StaticDeviceGroup;
import net.netshot.netshot.feature.task.Task;
import net.netshot.netshot.feature.task.type.CheckComplianceTask;
import net.netshot.netshot.feature.task.type.CheckGroupComplianceTask;
import net.netshot.netshot.feature.task.type.PurgeDatabaseTask;
import net.netshot.netshot.feature.task.type.RunDeviceGroupScriptTask;
import net.netshot.netshot.feature.task.type.RunGroupDiagnosticsTask;
import net.netshot.netshot.feature.task.type.ScanSubnetsTask;
import net.netshot.netshot.feature.task.type.TakeGroupSnapshotTask;
import net.netshot.netshot.feature.task.type.TakeSnapshotTask;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestTasks;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;
import net.netshot.netshot.testing.fake.FakeDeviceFactory;

/**
 * The generic creation of tasks of the v1 API, over HTTP.
 */
@ApiTest
@V1Endpoints({
	"POST /tasks"
})
@DisplayName("v1 task creation")
@ResourceLock("DB")
class V1TaskCreationResourceTest {

	private V1Client admin;
	private Domain domain;
	private Device router1;
	private Device router2;
	private StaticDeviceGroup core;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer server) throws Exception {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
		TestDevices.deleteAll();
		TestWiring.get().core().transactions().run(dsl -> dsl.execute("truncate table task cascade"));
		this.domain = TestDevices.addDomain("Paris-" + System.nanoTime(), "Paris DC");
		this.router1 = TestDevices.add(FakeDeviceFactory.getFakeCiscoIosDevice(this.domain, null, 1));
		this.router2 = TestDevices.add(FakeDeviceFactory.getFakeCiscoIosDevice(this.domain, null, 2));
		this.core = TestDevices.addStaticGroup("Core-" + System.nanoTime(), this.router1, this.router2);
	}

	// Tasks which would do real work (scanning, purging) are scheduled in the future
	private static ObjectNode later(Object... keysAndValues) {
		ObjectNode task = object(keysAndValues);
		task.put("scheduleType", "AT");
		task.put("scheduleReference", Instant.now().plus(1, ChronoUnit.DAYS).toString());
		return task;
	}

	private Task accepted(Answer answer, String type) throws Exception {
		Assertions.assertEquals(202, answer.status(), answer.toString());
		JsonNode task = answer.json();
		Assertions.assertEquals("/api/v1/tasks/" + longOf(task.get("id")), answer.header("Location"));
		Assertions.assertEquals(type, textOf(task.get("type")));
		Task stored = TestTasks.find(longOf(task.get("id")));
		Assertions.assertNotNull(stored);
		return stored;
	}

	@Test
	@DisplayName("A task on a device: the device is a reference (ID or object)")
	void deviceTask() throws Exception {
		Answer answer = this.admin.post("/tasks", object(
			"type", "TakeSnapshotTask",
			"device", this.router1.id(),
			"parameters", object("dontRunDiagnostics", true),
			"comments", "Generic",
			"priority", 7));
		Task task = this.accepted(answer, "TakeSnapshotTask");
		Assertions.assertEquals(this.router1.id(), ((TakeSnapshotTask) task.spec()).deviceId());
		Assertions.assertTrue(((TakeSnapshotTask) task.spec()).dontRunDiagnostics());
		Assertions.assertFalse(((TakeSnapshotTask) task.spec()).dontCheckCompliance());
		Assertions.assertEquals(7, task.priority());
		Assertions.assertEquals("Generic", task.comments());
		Assertions.assertEquals(this.router1.id(), longOf(answer.json().get("device").get("id")));
		Assertions.assertTrue(boolOf(answer.json().get("parameters").get("dontRunDiagnostics")));

		Task asObject = this.accepted(this.admin.post("/tasks", object(
			"type", "CheckComplianceTask",
			"device", object("id", this.router2.id(), "name", "ignored"))), "CheckComplianceTask");
		Assertions.assertEquals(this.router2.id(), ((CheckComplianceTask) asObject.spec()).deviceId());
	}

	@Test
	@DisplayName("A task on a group, or on a list of devices")
	void groupTasks() throws Exception {
		Answer answer = this.admin.post("/tasks", object(
			"type", "TakeGroupSnapshotTask",
			"group", this.core.id(),
			"scheduleMode", "SEQUENTIAL",
			"stopOnFailure", true,
			"parameters", object("limitToOutofdateDeviceHours", 12, "dontCheckCompliance", true)));
		Task task = this.accepted(answer, "TakeGroupSnapshotTask");
		TakeGroupSnapshotTask spec = (TakeGroupSnapshotTask) task.spec();
		Assertions.assertEquals(this.core.id(), spec.deviceGroupId());
		Assertions.assertEquals(12, spec.limitToOutofdateDeviceHours());
		Assertions.assertTrue(spec.dontCheckCompliance());
		Assertions.assertEquals(Task.ScheduleMode.SEQUENTIAL, task.scheduleMode());
		Assertions.assertTrue(task.stopOnFailure());
		Assertions.assertEquals(this.core.id(), longOf(answer.json().get("group").get("id")));

		Task list = this.accepted(this.admin.post("/tasks", object(
			"type", "RunGroupDiagnosticsTask",
			"deviceList", array(this.router2.id(), object("id", this.router1.id())),
			"parameters", object("dontCheckCompliance", true))), "RunGroupDiagnosticsTask");
		Assertions.assertTrue(((RunGroupDiagnosticsTask) list.spec()).dontCheckCompliance());
		Assertions.assertEquals(List.of(this.router2.id(), this.router1.id()), TestTasks.deviceListMembers(list.id()).stream().map(m -> m[1]).toList());

		this.accepted(this.admin.post("/tasks", object("type", "CheckGroupComplianceTask", "group", this.core.id())),
			"CheckGroupComplianceTask");
		Assertions.assertInstanceOf(CheckGroupComplianceTask.class, TestTasks.all().get(TestTasks.all().size() - 1).spec());

		Task script = this.accepted(this.admin.post("/tasks", object(
			"type", "RunDeviceGroupScriptTask",
			"group", this.core.id(),
			"parameters", object(
				"script", "function run(cli, device) { cli.command('show clock'); }",
				"deviceDriver", "CiscoIOS12",
				"runSnapshot", true))), "RunDeviceGroupScriptTask");
		Assertions.assertTrue(((RunDeviceGroupScriptTask) script.spec()).runSnapshot());
	}

	@Test
	@DisplayName("Global tasks: scanning subnets and purging the database")
	void globalTasks() throws Exception {
		Task scan = this.accepted(this.admin.post("/tasks", later(
			"type", "ScanSubnetsTask",
			"parameters", object("domainId", this.domain.id(), "subnets", array("10.0.0.0/30", "10.0.1.0/30")))), "ScanSubnetsTask");
		Assertions.assertEquals(this.domain.id(), ((ScanSubnetsTask) scan.spec()).domainId());
		Assertions.assertEquals(2, ((ScanSubnetsTask) scan.spec()).subnets().size());
		Task purge = this.accepted(this.admin.post("/tasks", later(
			"type", "PurgeDatabaseTask",
			"parameters", object("days", 30, "configDays", 60, "configKeepDays", 10, "removeOrphanFiles", true))), "PurgeDatabaseTask");
		PurgeDatabaseTask spec = (PurgeDatabaseTask) purge.spec();
		Assertions.assertEquals(30, spec.days());
		Assertions.assertEquals(60, spec.configDays());
		Assertions.assertTrue(spec.removeOrphanFiles());
		Assertions.assertEquals(400, this.admin.post("/tasks", object("type", "PurgeDatabaseTask", "parameters", object("days", 1))).status());
		Assertions.assertEquals(400, this.admin.post("/tasks", object(
			"type", "ScanSubnetsTask",
			"parameters", object("domainId", this.domain.id(), "subnets", array("nothing")))).status());
	}

	@Test
	@DisplayName("Schedule: a date in the future, a date in the past")
	void schedule() throws Exception {
		Instant date = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.SECONDS);
		Task task = this.accepted(this.admin.post("/tasks", object(
			"type", "CheckComplianceTask",
			"device", this.router1.id(),
			"scheduleType", "AT",
			"scheduleReference", date)), "CheckComplianceTask");
		Assertions.assertEquals(Task.ScheduleType.AT, task.scheduleType());
		Assertions.assertEquals(date, task.scheduleReference());
		Answer past = this.admin.post("/tasks", object(
			"type", "CheckComplianceTask",
			"device", this.router1.id(),
			"scheduleType", "AT",
			"scheduleReference", Instant.now().minus(1, ChronoUnit.DAYS)));
		Assertions.assertEquals(400, past.status(), past.toString());
		Assertions.assertEquals("NETSHOT_INVALID_TASK", textOf(past.json().get("code")));
	}

	@Test
	@DisplayName("Validation: type, target, parameters")
	void validation() throws Exception {
		Map<String, ObjectNode> bodies = Map.ofEntries(
			Map.entry("no type", object("device", this.router1.id())),
			Map.entry("unknown type", object("type", "NothingTask", "device", this.router1.id())),
			Map.entry("not creatable", object("type", "DiscoverDeviceTypeTask")),
			Map.entry("no device", object("type", "TakeSnapshotTask")),
			Map.entry("unknown device", object("type", "TakeSnapshotTask", "device", TestServer.UNKNOWN_ID)),
			Map.entry("no group", object("type", "TakeGroupSnapshotTask")),
			Map.entry("unknown group", object("type", "TakeGroupSnapshotTask", "group", TestServer.UNKNOWN_ID)),
			Map.entry("group and list", object("type", "TakeGroupSnapshotTask", "group", this.core.id(), "deviceList", array(this.router1.id()))),
			Map.entry("unknown parameter", object("type", "TakeSnapshotTask", "device", this.router1.id(), "parameters", object("automatic", true))),
			Map.entry("wrong parameter type", object(
				"type", "TakeSnapshotTask",
				"device", this.router1.id(),
				"parameters", object("dontRunDiagnostics", "yes"))),
			Map.entry("bad integer", object("type", "PurgeDatabaseTask", "parameters", object("days", "many"))),
			Map.entry("bad priority", object("type", "CheckComplianceTask", "device", this.router1.id(), "priority", 0)),
			Map.entry("bad mode", object("type", "CheckComplianceTask", "device", this.router1.id(), "scheduleMode", "RANDOM")),
			Map.entry("script without driver", object(
				"type", "RunDeviceScriptTask",
				"device", this.router1.id(),
				"parameters", object("script", "x"))),
			Map.entry("unknown property", object("type", "CheckComplianceTask", "device", this.router1.id(), "colour", 1)));
		for (Map.Entry<String, ObjectNode> body : bodies.entrySet()) {
			Answer answer = this.admin.post("/tasks", body.getValue());
			Assertions.assertEquals(400, answer.status(), body.getKey() + " -> " + answer);
		}
		Assertions.assertEquals(0, TestTasks.all().size());
	}

	@Test
	@DisplayName("Permissions: operator creates tasks, scripts, scans and purges need higher roles")
	void permissions(TestServer server) throws Exception {
		V1Client reader = new V1Client(server, UiUser.LEVEL_READONLY);
		V1Client operator = new V1Client(server, UiUser.LEVEL_OPERATOR);
		V1Client readWrite = new V1Client(server, UiUser.LEVEL_READWRITE);
		V1Client executor = new V1Client(server, UiUser.LEVEL_EXECUTEREADWRITE);
		ObjectNode snapshot = object("type", "TakeSnapshotTask", "device", this.router1.id());
		ObjectNode script = object(
			"type", "RunDeviceScriptTask",
			"device", this.router1.id(),
			"parameters", object("script", "function run(cli, device) {}", "deviceDriver", "CiscoIOS12"));
		ObjectNode scan = later("type", "ScanSubnetsTask", "parameters", object("domainId", this.domain.id(), "subnets", array("10.0.0.0/30")));
		ObjectNode purge = later("type", "PurgeDatabaseTask", "parameters", object("days", 30));
		Assertions.assertEquals(403, reader.post("/tasks", snapshot).status());
		Assertions.assertEquals(202, operator.post("/tasks", snapshot).status());
		Assertions.assertEquals(403, operator.post("/tasks", script).status());
		Assertions.assertEquals(403, operator.post("/tasks", scan).status());
		Assertions.assertEquals(202, readWrite.post("/tasks", scan).status());
		Assertions.assertEquals(403, readWrite.post("/tasks", script).status());
		Assertions.assertEquals(202, executor.post("/tasks", script).status());
		Assertions.assertEquals(403, executor.post("/tasks", purge).status());
		Assertions.assertEquals(202, this.admin.post("/tasks", purge).status());
		Assertions.assertEquals(401, new V1Client(server, null).post("/tasks", snapshot).status());
	}
}
