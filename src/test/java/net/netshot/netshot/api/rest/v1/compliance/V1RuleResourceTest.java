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
package net.netshot.netshot.api.rest.v1.compliance;

import static net.netshot.netshot.testing.api.v1.V1Json.array;
import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.time.Instant;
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
import net.netshot.netshot.feature.compliance.JavaScriptRule;
import net.netshot.netshot.feature.compliance.Policy;
import net.netshot.netshot.feature.compliance.PythonRule;
import net.netshot.netshot.feature.compliance.TextRule;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.platform.database.schema.Tables;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestCompliance;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;

/**
 * The compliance rules of the v1 API, over HTTP.
 */
@ApiTest
@V1Endpoints({
	"GET /compliance/rules",
	"GET /compliance/rules/{id}",
	"POST /compliance/rules",
	"PUT /compliance/rules/{id}",
	"PATCH /compliance/rules/{id}",
	"DELETE /compliance/rules/{id}",
	"GET /compliance/rules/{id}/exemptions",
	"PUT /compliance/rules/{id}/exemptions",
	"POST /compliance/rules/test"
})
@DisplayName("v1 compliance rules")
@ResourceLock("DB")
class V1RuleResourceTest {

	private V1Client admin;
	private V1Client reader;
	private Policy policy;
	private Policy other;
	private Device router1;
	private Device router2;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer server) throws Exception {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
		this.reader = new V1Client(server, UiUser.LEVEL_READONLY);
		TestWiring.get().core().transactions().run(dsl -> {
			dsl.deleteFrom(Tables.RULE).execute();
			dsl.deleteFrom(Tables.POLICY).execute();
		});
		TestDevices.deleteAll();
		Domain domain = TestDevices.addDomain("Paris", "Paris DC");
		this.router1 = TestDevices.addFakeCiscoIos(domain, 1);
		this.router2 = TestDevices.addFakeCiscoIos(domain, 2);
		this.policy = TestCompliance.policy("Security");
		this.other = TestCompliance.policy("Hygiene");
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

	@Test
	@DisplayName("List: brief view of the three kinds, filters, policy reference")
	void list() throws Exception {
		TestCompliance.rule(TextRule.builder("Text rule", this.policy.id()).field("runningConfig").text("telnet").build());
		TestCompliance.rule(JavaScriptRule.of("JS rule", this.policy.id()).toBuilder().enabled(true).build());
		TestCompliance.rule(PythonRule.of("Python rule", this.other.id()));

		JsonNode page = this.reader.get("/compliance/rules").json();
		Assertions.assertEquals(3, page.get("results").size());
		Assertions.assertEquals(List.of("Text rule", "JS rule", "Python rule"), values(page, "name"), "without sort: by ID");
		JsonNode js = page.get("results").get(1);
		Assertions.assertEquals(Set.of("id", "url", "display", "type", "name", "enabled"), keys(js));
		Assertions.assertEquals("JAVASCRIPT", textOf(js.get("type")));
		js = this.reader.get("/compliance/rules?fields=policy&type=JAVASCRIPT").json().get("results").get(0);
		Assertions.assertEquals(this.policy.id(), longOf(js.get("policy").get("id")));
		Assertions.assertEquals("Security", textOf(js.get("policy").get("name")));
		Assertions.assertEquals(Set.of("id", "url", "display", "name"), keys(js.get("policy")));

		Assertions.assertEquals(List.of("Text rule"), values(this.reader.get("/compliance/rules?type=TEXT").json(), "name"));
		Assertions.assertEquals(List.of("JS rule"), values(this.reader.get("/compliance/rules?enabled=true").json(), "name"));
		Assertions.assertEquals(List.of("Python rule"), values(this.reader.get("/compliance/rules?policy=" + this.other.id()).json(), "name"));
		Assertions.assertEquals(List.of("Text rule"), values(this.reader.get("/compliance/rules?q=telnet").json(), "name"));
		Assertions.assertEquals(List.of("Python rule"), values(this.reader.get("/compliance/rules?name__ic=PYTH").json(), "name"));
		Assertions.assertEquals(List.of("Text rule", "Python rule", "JS rule"), values(this.reader.get("/compliance/rules?sort=-name").json(), "name"));
		Assertions.assertEquals(400, this.reader.get("/compliance/rules?type=OTHER").status());

		JsonNode full = this.reader.get("/compliance/rules?view=full&type=TEXT").json().get("results").get(0);
		Assertions.assertEquals("runningConfig", textOf(full.get("field")));
		JsonNode expanded = this.reader.get("/compliance/rules?expand=policy&type=PYTHON").json().get("results").get(0);
		Assertions.assertTrue(expanded.get("policy").has("targetGroups"));
	}

	@Test
	@DisplayName("Create, read, replace, patch and delete rules of each kind")
	void lifecycle() throws Exception {
		Answer created = this.admin.post("/compliance/rules", object(
			"type", "TEXT",
			"name", "No telnet",
			"policy", this.policy.id(),
			"field", "runningConfig",
			"text", "transport input telnet",
			"invert", true,
			"driver", "CiscoIOS12"));
		Assertions.assertEquals(201, created.status(), created.toString());
		JsonNode rule = created.json();
		long id = longOf(rule.get("id"));
		Assertions.assertEquals("/api/v1/compliance/rules/" + id, created.header("Location"));
		Assertions.assertEquals("TEXT", textOf(rule.get("type")));
		Assertions.assertFalse(boolOf(rule.get("enabled")));
		Assertions.assertTrue(boolOf(rule.get("invert")));
		Assertions.assertEquals("CiscoIOS12", textOf(rule.get("driver").get("name")));
		Assertions.assertEquals("Cisco IOS and IOS-XE", textOf(rule.get("driver").get("description")));

		// GET -> PUT round trip (the policy and the driver are sent back as objects)
		JsonNode read = this.admin.get("/compliance/rules/" + id).json();
		((ObjectNode) read).put("enabled", true);
		((ObjectNode) read).put("text", "transport input ssh");
		Answer replaced = this.admin.put("/compliance/rules/" + id, read);
		Assertions.assertEquals(200, replaced.status(), replaced.toString());
		Assertions.assertTrue(boolOf(replaced.json().get("enabled")));
		Assertions.assertEquals("transport input ssh", textOf(replaced.json().get("text")));
		Assertions.assertEquals("CiscoIOS12", textOf(replaced.json().get("driver").get("name")));

		// PUT is a full replacement: the optional properties not given are cleared
		Answer cleared = this.admin.put("/compliance/rules/" + id, object("type", "TEXT", "name", "No telnet", "field", "x"));
		Assertions.assertEquals(200, cleared.status(), cleared.toString());
		Assertions.assertTrue(cleared.json().get("driver").isNull());
		Assertions.assertFalse(boolOf(cleared.json().get("enabled")));

		Answer patched = this.admin.patch("/compliance/rules/" + id, object("regExp", true, "text", "telnet.*"));
		Assertions.assertEquals(200, patched.status(), patched.toString());
		Assertions.assertTrue(boolOf(patched.json().get("regExp")));
		Assertions.assertEquals("x", textOf(patched.json().get("field")));

		// Script rules: the template is the default script
		Answer js = this.admin.post("/compliance/rules", object("type", "JAVASCRIPT", "name", "JS", "policy", this.policy.id()));
		Assertions.assertEquals(201, js.status(), js.toString());
		Assertions.assertTrue(textOf(js.json().get("script")).contains("function check(device)"));
		Answer py = this.admin.post("/compliance/rules", object(
			"type", "PYTHON",
			"name", "Py",
			"policy", this.policy.id(),
			"enabled", true,
			"script", "x"));
		Assertions.assertEquals(201, py.status(), py.toString());
		Assertions.assertTrue(boolOf(py.json().get("enabled")));
		Assertions.assertEquals("x", textOf(py.json().get("script")));

		// Errors
		long jsId = longOf(js.json().get("id"));
		Assertions.assertEquals(400, this.admin.patch("/compliance/rules/" + jsId, object("type", "PYTHON")).status());
		Assertions.assertEquals(400, this.admin.put("/compliance/rules/" + jsId, object("type", "PYTHON", "name", "JS")).status());
		Assertions.assertEquals(400, this.admin.patch("/compliance/rules/" + jsId, object("policy", this.other.id())).status());
		Assertions.assertEquals(400, this.admin.post("/compliance/rules", object("type", "JAVASCRIPT", "name", "No policy")).status());
		Assertions.assertEquals(400, this.admin.post("/compliance/rules",
			object("type", "JAVASCRIPT", "name", "X", "policy", TestServer.UNKNOWN_ID)).status());
		Assertions.assertEquals(400, this.admin.post("/compliance/rules", object("name", "No type", "policy", this.policy.id()))
			.status());
		Assertions.assertEquals(400, this.admin.post("/compliance/rules", object("type", "JAVASCRIPT", "policy", this.policy.id()))
			.status());
		Assertions.assertEquals(409, this.admin.post("/compliance/rules", object(
			"type", "JAVASCRIPT",
			"name", "JS",
			"policy", this.policy.id())).status());
		Assertions.assertEquals(404, this.reader.get("/compliance/rules/" + TestServer.UNKNOWN_ID).status());
		Assertions.assertEquals(404, this.admin.put("/compliance/rules/" + TestServer.UNKNOWN_ID, object("type", "PYTHON", "name", "X")).status());
		Assertions.assertEquals(404, this.admin.patch("/compliance/rules/" + TestServer.UNKNOWN_ID, object("name", "X")).status());
		Assertions.assertEquals(403, this.reader.post("/compliance/rules", object("type", "PYTHON", "name", "X", "policy", 1)).status());
		Assertions.assertEquals(403, this.reader.put("/compliance/rules/" + id, object("type", "TEXT", "name", "X")).status());
		Assertions.assertEquals(403, this.reader.delete("/compliance/rules/" + id).status());

		Assertions.assertEquals(204, this.admin.delete("/compliance/rules/" + id).status());
		Assertions.assertEquals(404, this.admin.delete("/compliance/rules/" + id).status());
		Assertions.assertEquals(404, this.admin.get("/compliance/rules/" + id).status());
	}

	@Test
	@DisplayName("Exemptions: list, filters, replace the whole set")
	void exemptions() throws Exception {
		JavaScriptRule rule = TestCompliance.rule(JavaScriptRule.of("JS rule", this.policy.id()));
		String path = "/compliance/rules/" + rule.id() + "/exemptions";
		Assertions.assertEquals(0, this.reader.get(path).json().get("results").size());

		Instant in2030 = Instant.parse("2030-01-01T00:00:00Z");
		Instant in2040 = Instant.parse("2040-01-01T00:00:00Z");
		Answer put = this.admin.put(path, object(
			"results", array(
				object("device", this.router1.id(), "expirationDate", in2030),
				object("device", this.router2.id(), "expirationDate", in2040))));
		Assertions.assertEquals(200, put.status(), put.toString());
		Assertions.assertEquals(2, put.json().get("results").size());
		// The whole set is answered, with the selection parameters only
		Assertions.assertTrue(put.json().get("next").isNull());
		Assertions.assertEquals(400, this.admin.put(path + "?limit=1", object("results", array())).status());
		Assertions.assertEquals(400, this.admin.put(path + "?fields=unknown", object("results", array())).status());
		Assertions.assertEquals(2, this.reader.get(path).json().get("results").size(), "Nothing is changed by a refused request");

		JsonNode page = this.reader.get(path + "?sort=-expirationDate").json();
		Assertions.assertEquals(this.router2.id(), longOf(page.get("results").get(0).get("device").get("id")));
		Assertions.assertEquals("router00002", textOf(page.get("results").get(0).get("device").get("name")));
		Assertions.assertEquals(Instant.parse("2040-01-01T00:00:00Z"), Instant.parse(textOf(page.get("results").get(0).get("expirationDate"))));
		Assertions.assertEquals(1, this.reader.get(path + "?device=" + this.router1.id()).json().get("results").size());
		Assertions.assertEquals(1, this.reader.get(path + "?limit=1").json().get("results").size());

		// The set given replaces the whole current one; the listed objects can be sent back
		JsonNode current = this.reader.get(path + "?device=" + this.router1.id()).json();
		Answer back = this.admin.put(path, current);
		Assertions.assertEquals(200, back.status(), back.toString());
		Assertions.assertEquals(this.router1.id(), longOf(back.json().get("results").get(0).get("device").get("id")));
		Assertions.assertEquals(1, back.json().get("results").size());
		Assertions.assertEquals("\"" + longOf(this.reader.get("/compliance/rules/" + rule.id()).json().get("revision")) + "\"",
			back.header("ETag"), "ETag of the rule");

		// A page isn't the whole set: sending it back would remove the other exemptions
		Assertions.assertEquals(400, this.admin.put(path, object("results", array(), "next", path + "?cursor=abc")).status());

		Answer unknown = this.admin.put(path, object(
			"results", array(object("device", TestServer.UNKNOWN_ID, "expirationDate", in2030))));
		Assertions.assertEquals(400, unknown.status(), unknown.toString());
		Assertions.assertEquals("results", textOf(unknown.json().get("errors").get(0).get("field")));
		Assertions.assertEquals(400, this.admin.put(path, object(
			"results", array(
				object("device", this.router1.id(), "expirationDate", in2030),
				object("device", this.router1.id(), "expirationDate", in2040)))).status());
		Assertions.assertEquals(400, this.admin.put(path, object("results", array(object("device", this.router1.id())))).status());
		Assertions.assertEquals(1, this.reader.get(path).json().get("results").size());
		Assertions.assertEquals(403, this.reader.put(path, object("results", array())).status());
		Assertions.assertEquals(404, this.admin.put("/compliance/rules/" + TestServer.UNKNOWN_ID + "/exemptions", object("results", array())).status());
		Assertions.assertEquals(404, this.reader.get("/compliance/rules/" + TestServer.UNKNOWN_ID + "/exemptions").status());

		Assertions.assertEquals(0, this.admin.put(path, object("results", array())).json().get("results").size());
	}

	@Test
	@DisplayName("Test a rule definition against a device")
	void testRule() throws Exception {
		ObjectNode conforming = object(
			"rule", object("type", "JAVASCRIPT", "name", "t", "script", "function check(device) { return CONFORMING; }"),
			"device", this.router1.id());
		Answer ok = this.admin.post("/compliance/rules/test", conforming);
		Assertions.assertEquals(200, ok.status(), ok.toString());
		Assertions.assertEquals("CONFORMING", textOf(ok.json().get("result")));

		Answer nok = this.admin.post("/compliance/rules/test", object(
			"rule", object("type", "JAVASCRIPT", "name", "t", "script", "function check(device) { return NONCONFORMING; }"),
			"device", this.router1.id()));
		Assertions.assertEquals(200, nok.status(), nok.toString());
		Assertions.assertEquals("NONCONFORMING", textOf(nok.json().get("result")));

		Answer text = this.admin.post("/compliance/rules/test", object(
			"rule", object("type", "TEXT", "name", "t", "field", "name", "text", "nothing-like-this"),
			"device", this.router1.id()));
		Assertions.assertEquals(200, text.status(), text.toString());
		Assertions.assertEquals("NONCONFORMING", textOf(text.json().get("result")));

		Assertions.assertEquals(404, this.admin.post("/compliance/rules/test",
			conforming.deepCopy().put("device", TestServer.UNKNOWN_ID)).status());
		Assertions.assertEquals(400, this.admin.post("/compliance/rules/test", object("device", this.router1.id())).status());
		Assertions.assertEquals(400, this.admin.post("/compliance/rules/test", object("rule", object("type", "NOPE", "name", "t"), "device", 1))
			.status());
		Assertions.assertEquals(403, this.reader.post("/compliance/rules/test", conforming).status());
		int stored = TestWiring.get().core().transactions().read(dsl -> dsl.fetchCount(Tables.RULE));
		Assertions.assertEquals(0, stored, "A tested rule isn't stored");
	}
}
