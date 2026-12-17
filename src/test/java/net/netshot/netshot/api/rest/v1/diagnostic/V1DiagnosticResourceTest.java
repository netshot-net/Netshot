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
package net.netshot.netshot.api.rest.v1.diagnostic;

import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.doubleOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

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
import net.netshot.netshot.feature.inventory.diagnostic.DiagnosticBinaryResult;
import net.netshot.netshot.feature.inventory.diagnostic.DiagnosticNumericResult;
import net.netshot.netshot.feature.inventory.diagnostic.DiagnosticTextResult;
import net.netshot.netshot.feature.inventory.group.StaticDeviceGroup;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;
import net.netshot.netshot.testing.fake.FakeDeviceFactory;

/**
 * The diagnostics and the diagnostic results of the devices of the v1 API, over HTTP.
 */
@ApiTest
@V1Endpoints({
	"GET /diagnostics",
	"GET /diagnostics/{id}",
	"POST /diagnostics",
	"PUT /diagnostics/{id}",
	"PATCH /diagnostics/{id}",
	"DELETE /diagnostics/{id}",
	"GET /devices/{id}/diagnostic-results",
})
@DisplayName("v1 diagnostics")
@ResourceLock("DB")
class V1DiagnosticResourceTest {

	private V1Client admin;
	private V1Client reader;
	private StaticDeviceGroup core;
	private Device router1;
	private TestServer server;
	private Domain domain;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer testServer) throws Exception {
		this.server = testServer;
		this.admin = new V1Client(testServer, UiUser.LEVEL_ADMIN);
		this.reader = new V1Client(testServer, UiUser.LEVEL_READONLY);
		TestDevices.deleteAll();
		JsonNode page = this.admin.get("/diagnostics?limit=1000").json();
		for (JsonNode item : page.get("results")) {
			Assertions.assertEquals(204, this.admin.delete("/diagnostics/" + longOf(item.get("id"))).status());
		}
		this.domain = TestDevices.addDomain("Paris", "Paris DC");
		this.router1 = TestDevices.add(FakeDeviceFactory.getFakeCiscoIosDevice(this.domain, null, 1));
		this.core = TestDevices.addStaticGroup("Core", this.router1);
	}

	private static List<String> values(JsonNode page, String property) {
		List<String> values = new ArrayList<>();
		page.get("results").forEach(item -> values.add(textOf(item.get(property))));
		return values;
	}

	private static Set<String> keys(JsonNode object) {
		Set<String> keys = new TreeSet<>();
		object.fieldNames().forEachRemaining(keys::add);
		return keys;
	}

	private long create(JsonNode body) throws Exception {
		Answer answer = this.admin.post("/diagnostics", body);
		Assertions.assertEquals(201, answer.status(), answer.toString());
		return longOf(answer.json().get("id"));
	}

	private long createSimple(String name) throws Exception {
		return this.create(object(
			"name", name,
			"type", "SIMPLE",
			"resultType", "TEXT",
			"cliMode", "enable",
			"command", "show version",
			"driver", "CiscoIOS12",
			"enabled", true,
			"targetGroup", this.core.id()));
	}

	@Test
	@DisplayName("List: brief view, filters, sort, search, 403 for no token")
	void list() throws Exception {
		this.createSimple("Version");
		this.create(object(
			"name", "Counter",
			"type", "JAVASCRIPT",
			"resultType", "NUMERIC",
			"script", "function diagnose(cli, device, diagnosticResult) {}"));
		this.create(object(
			"name", "Flag",
			"type", "PYTHON",
			"resultType", "BINARY",
			"script", "def diagnose(cli, device, diagnostic_result): pass",
			"enabled", true));
		JsonNode page = this.reader.get("/diagnostics").json();
		Assertions.assertEquals(3, page.get("results").size());
		Assertions.assertEquals(List.of("Version", "Counter", "Flag"), values(page, "name"), "without sort: by ID");
		Assertions.assertEquals(Set.of("id", "url", "display", "name", "type", "resultType", "enabled"), keys(page.get("results").get(0)));
		Assertions.assertEquals(List.of("Version", "Flag", "Counter"), values(this.reader.get("/diagnostics?sort=-name").json(), "name"));
		Assertions.assertEquals(List.of("Counter"), values(this.reader.get("/diagnostics?type=JAVASCRIPT").json(), "name"));
		Assertions.assertEquals(List.of("Counter"), values(this.reader.get("/diagnostics?resultType=NUMERIC").json(), "name"));
		Assertions.assertEquals(List.of("Version", "Flag"), values(this.reader.get("/diagnostics?enabled=true").json(), "name"));
		Assertions.assertEquals(List.of("Version"), values(this.reader.get("/diagnostics?targetGroup=" + this.core.id()).json(), "name"));
		Assertions.assertEquals(List.of("Version"), values(this.reader.get("/diagnostics?name__ic=VERS").json(), "name"));
		Assertions.assertEquals(List.of("Flag"), values(this.reader.get("/diagnostics?q=fla").json(), "name"));
		Assertions.assertEquals(400, this.reader.get("/diagnostics?type=OTHER").status());

		// The group reference is in the full view, brief unless expanded
		JsonNode full = this.reader.get("/diagnostics?view=full&name=Version").json().get("results").get(0);
		Assertions.assertEquals(this.core.id(), longOf(full.get("targetGroup").get("id")));
		Assertions.assertFalse(full.get("targetGroup").has("hiddenFromReports"));
		JsonNode expanded = this.reader.get("/diagnostics?view=full&name=Version&expand=targetGroup").json().get("results").get(0);
		Assertions.assertTrue(expanded.get("targetGroup").has("hiddenFromReports"));

		V1Client anonymous = new V1Client(this.server, null);
		Assertions.assertEquals(401, anonymous.get("/diagnostics").status());
	}

	@Test
	@DisplayName("Create, read, replace, patch and delete; types, validations, 404, 403")
	void lifecycle() throws Exception {
		Answer created = this.admin.post("/diagnostics", object(
			"name", "Version",
			"type", "SIMPLE",
			"resultType", "TEXT",
			"cliMode", "enable",
			"command", "show version",
			"driver", "CiscoIOS12",
			"modifierPattern", "(\\d+)",
			"targetGroup", this.core.id()));
		Assertions.assertEquals(201, created.status(), created.toString());
		JsonNode diagnostic = created.json();
		long id = longOf(diagnostic.get("id"));
		Assertions.assertEquals("/api/v1/diagnostics/" + id, created.header("Location"));
		Assertions.assertEquals("SIMPLE", textOf(diagnostic.get("type")));
		Assertions.assertFalse(boolOf(diagnostic.get("enabled")));
		Assertions.assertEquals("Cisco IOS and IOS-XE", textOf(diagnostic.get("driver").get("description")));
		Assertions.assertEquals("", textOf(diagnostic.get("modifierReplacement")));
		Assertions.assertEquals(this.core.id(), longOf(diagnostic.get("targetGroup").get("id")));

		// GET -> PUT round trip
		JsonNode read = this.reader.get("/diagnostics/" + id).json();
		Assertions.assertEquals(diagnostic, read);
		((ObjectNode) read).put("command", "show clock").put("enabled", true);
		Answer replaced = this.admin.put("/diagnostics/" + id, read);
		Assertions.assertEquals(200, replaced.status(), replaced.toString());
		Assertions.assertEquals("show clock", textOf(replaced.json().get("command")));
		Assertions.assertEquals("CiscoIOS12", textOf(replaced.json().get("driver").get("name")));
		Assertions.assertEquals(this.core.id(), longOf(replaced.json().get("targetGroup").get("id")));

		// PUT: absent optional properties go back to their default (here, no target group)
		Answer defaults = this.admin.put("/diagnostics/" + id, object(
			"name", "Version",
			"type", "SIMPLE",
			"resultType", "TEXT",
			"driver", "CiscoIOS12",
			"cliMode", "enable",
			"command", "show clock"));
		Assertions.assertEquals(200, defaults.status(), defaults.toString());
		Assertions.assertTrue(defaults.json().get("targetGroup").isNull() || !defaults.json().has("targetGroup"));
		Assertions.assertFalse(boolOf(defaults.json().get("enabled")));

		// PATCH: the group by ID or object, cleared with null
		Answer patched = this.admin.patch("/diagnostics/" + id, object("targetGroup", this.core.id(), "enabled", true));
		Assertions.assertEquals(200, patched.status(), patched.toString());
		Assertions.assertEquals(this.core.id(), longOf(patched.json().get("targetGroup").get("id")));
		Assertions.assertTrue(boolOf(patched.json().get("enabled")));
		Assertions.assertEquals("show clock", textOf(patched.json().get("command")));
		Assertions.assertEquals(200, this.admin.patch("/diagnostics/" + id, object("targetGroup", object("id", this.core.id()))).status());
		Answer cleared = this.admin.patch("/diagnostics/" + id, object("targetGroup", null));
		Assertions.assertEquals(200, cleared.status(), cleared.toString());
		Assertions.assertTrue(cleared.json().get("targetGroup") == null || cleared.json().get("targetGroup").isNull());

		// Invalid requests
		Assertions.assertEquals(400, this.admin.patch("/diagnostics/" + id, object("type", "JAVASCRIPT")).status(), "the type can't change");
		Assertions.assertEquals(400, this.admin.patch("/diagnostics/" + id, object("resultType", "DATE")).status());
		Assertions.assertEquals(400, this.admin.patch("/diagnostics/" + id, object("targetGroup", TestServer.UNKNOWN_ID)).status());
		Assertions.assertEquals(400, this.admin.patch("/diagnostics/" + id, object("targetGroup", "x")).status());
		Assertions.assertEquals(400, this.admin.patch("/diagnostics/" + id, object("command", " ")).status());
		Assertions.assertEquals(400, this.admin.patch("/diagnostics/" + id, object("name", "a\"b")).status());
		Assertions.assertEquals(409, this.admin.post("/diagnostics", object(
			"name", "Version",
			"type", "PYTHON",
			"resultType", "TEXT",
			"script", "x")).status());
		Assertions.assertEquals(400, this.admin.post("/diagnostics", object("name", "X", "resultType", "TEXT")).status());
		Assertions.assertEquals(400, this.admin.post("/diagnostics", object("name", "X", "type", "OTHER", "resultType", "TEXT")).status());
		Assertions.assertEquals(400, this.admin.post("/diagnostics", object("name", "X", "type", "PYTHON", "resultType", "TEXT")).status(),
			"a script is required");
		Assertions.assertEquals(403, this.reader.post("/diagnostics", object(
			"name", "Y",
			"type", "PYTHON",
			"resultType", "TEXT",
			"script", "x")).status());
		Assertions.assertEquals(403, this.reader.put("/diagnostics/" + id, read).status());
		Assertions.assertEquals(403, this.reader.patch("/diagnostics/" + id, object()).status());
		Assertions.assertEquals(403, this.reader.delete("/diagnostics/" + id).status());

		// 404
		long unknown = TestServer.UNKNOWN_ID;
		Assertions.assertEquals(404, this.reader.get("/diagnostics/" + unknown).status());
		Assertions.assertEquals(404, this.admin.put("/diagnostics/" + unknown, read).status());
		Assertions.assertEquals(404, this.admin.patch("/diagnostics/" + unknown, object()).status());
		Assertions.assertEquals(404, this.admin.delete("/diagnostics/" + unknown).status());

		Assertions.assertEquals(204, this.admin.delete("/diagnostics/" + id).status());
		Assertions.assertEquals(404, this.admin.get("/diagnostics/" + id).status());
	}

	@Test
	@DisplayName("Diagnostic results of a device: typed values, diagnostic reference, filters, 404")
	void results() throws Exception {
		long version = this.createSimple("Version");
		long count = this.create(object(
			"name", "Counter",
			"type", "JAVASCRIPT",
			"resultType", "NUMERIC",
			"script", "function diagnose(cli, device, diagnosticResult) {}"));
		long flag = this.create(object(
			"name", "Flag",
			"type", "PYTHON",
			"resultType", "BINARY",
			"script", "def diagnose(cli, device, diagnostic_result): pass"));
		Device device = TestDevices.add(FakeDeviceFactory.getFakeCiscoIosDevice(this.domain, null, 2), null,
			DiagnosticTextResult.of(version, "Version", "15.2"), DiagnosticNumericResult.of(count, "Counter", 42.0),
			DiagnosticBinaryResult.of(flag, "Flag", true));

		JsonNode page = this.reader.get("/devices/" + device.id() + "/diagnostic-results?sort=diagnosticName").json();
		Assertions.assertEquals(3, page.get("results").size());
		Assertions.assertEquals(List.of("Counter", "Flag", "Version"), values(page, "display"));
		JsonNode counter = page.get("results").get(0);
		Assertions.assertEquals("NUMERIC", textOf(counter.get("type")));
		Assertions.assertEquals(42.0, doubleOf(counter.get("value")));
		Assertions.assertEquals(count, longOf(counter.get("diagnostic").get("id")));
		Assertions.assertEquals("Counter", textOf(counter.get("diagnostic").get("name")));
		Assertions.assertTrue(textOf(counter.get("creationDate")).endsWith("Z"));
		Assertions.assertTrue(counter.has("lastCheckDate"));
		Assertions.assertTrue(boolOf(page.get("results").get(1).get("value")));
		Assertions.assertEquals("15.2", textOf(page.get("results").get(2).get("value")));
		Assertions.assertFalse(counter.get("diagnostic").has("command"), "the diagnostic is brief");

		JsonNode expanded = this.reader.get("/devices/" + device.id() + "/diagnostic-results?expand=diagnostic&type=TEXT").json();
		Assertions.assertEquals(1, expanded.get("results").size());
		JsonNode diagnostic = expanded.get("results").get(0).get("diagnostic");
		Assertions.assertEquals("show version", textOf(diagnostic.get("command")));
		Assertions.assertEquals(this.core.id(), longOf(diagnostic.get("targetGroup").get("id")));

		Assertions.assertEquals(List.of("Flag"), values(this.reader.get("/devices/" + device.id() + "/diagnostic-results?diagnostic=" + flag).json(),
			"display"));
		Assertions.assertEquals(List.of("Version", "Flag", "Counter"), values(
			this.reader.get("/devices/" + device.id() + "/diagnostic-results?sort=-diagnosticName").json(), "display"));
		Assertions.assertEquals(List.of("Counter"), values(
			this.reader.get("/devices/" + device.id() + "/diagnostic-results?type=NUMERIC&lastCheckDate__gt=2000-01-01").json(), "display"));
		Assertions.assertEquals(400, this.reader.get("/devices/" + device.id() + "/diagnostic-results?type=OTHER").status());

		// Another device has no result of this one
		Assertions.assertEquals(0, this.reader.get("/devices/" + this.router1.id() + "/diagnostic-results").json().get("results").size());
		Assertions.assertEquals(404, this.reader.get("/devices/" + TestServer.UNKNOWN_ID + "/diagnostic-results").status());

		// Deleting a diagnostic deletes its results
		Assertions.assertEquals(204, this.admin.delete("/diagnostics/" + count).status());
		Assertions.assertEquals(2, this.reader.get("/devices/" + device.id() + "/diagnostic-results").json().get("results").size());
	}
}
