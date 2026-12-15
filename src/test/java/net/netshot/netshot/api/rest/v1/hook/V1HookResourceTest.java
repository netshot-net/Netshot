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
package net.netshot.netshot.api.rest.v1.hook;

import static net.netshot.netshot.testing.api.v1.V1Json.array;
import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.platform.database.schema.Tables;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;

@ApiTest
@V1Endpoints({
	"GET /hooks",
	"GET /hooks/{id}",
	"POST /hooks",
	"PUT /hooks/{id}",
	"PATCH /hooks/{id}",
	"DELETE /hooks/{id}"
})
@DisplayName("v1 hooks")
@ResourceLock("DB")
class V1HookResourceTest {

	private TestServer server;
	private V1Client admin;

	@BeforeEach
	void setUp(TestServer testServer) {
		this.server = testServer;
		this.admin = new V1Client(testServer, UiUser.LEVEL_ADMIN);
		TestWiring.get().core().transactions().run(dsl -> {
			dsl.deleteFrom(Tables.HOOK_TRIGGER).execute();
			dsl.deleteFrom(Tables.HOOK).execute();
		});
	}

	private static ObjectNode webHook(String name, String targetUrl) {
		return object(
			"type", "WEB",
			"name", name,
			"action", "POST_JSON",
			"targetUrl", targetUrl,
			"triggers", array(
				object("type", "POST_TASK", "item", "TAKE_SNAPSHOT"),
				object("type", "POST_TASK", "item", "RUN_DEVICE_SCRIPT")));
	}

	private long create(JsonNode body) throws Exception {
		Answer answer = this.admin.post("/hooks", body);
		Assertions.assertEquals(201, answer.status(), answer.toString());
		return longOf(answer.json().get("id"));
	}

	private static Set<String> names(JsonNode object) {
		Set<String> names = new TreeSet<>();
		object.fieldNames().forEachRemaining(names::add);
		return names;
	}

	private static List<String> items(JsonNode hook) {
		List<String> items = new java.util.ArrayList<>();
		hook.get("triggers").forEach(t -> items.add(textOf(t.get("item"))));
		return items;
	}

	@Test
	@DisplayName("Create: 201, Location, full representation with defaults")
	void create() throws Exception {
		Answer answer = this.admin.post("/hooks", webHook("Notify", "https://example.com/hook"));
		Assertions.assertEquals(201, answer.status(), answer.toString());
		JsonNode hook = answer.json();
		long id = longOf(hook.get("id"));
		Assertions.assertEquals("/api/v1/hooks/" + id, answer.header("Location"));
		Assertions.assertEquals("\"" + longOf(hook.get("revision")) + "\"", answer.header("ETag"));
		Assertions.assertEquals(Set.of("id", "url", "display", "revision", "changeDate", "type", "name", "enabled", "triggers", "action", "targetUrl",
			"httpsCaTrustMode", "httpsCustomCaCertificate"), names(hook));
		Assertions.assertEquals("/api/v1/hooks/" + id, textOf(hook.get("url")));
		Assertions.assertEquals("Notify", textOf(hook.get("display")));
		Assertions.assertEquals("WEB", textOf(hook.get("type")));
		Assertions.assertTrue(boolOf(hook.get("enabled")));
		Assertions.assertEquals("POST_JSON", textOf(hook.get("action")));
		Assertions.assertEquals("https://example.com/hook", textOf(hook.get("targetUrl")));
		Assertions.assertEquals("SYSTEM_TRUSTSTORE", textOf(hook.get("httpsCaTrustMode")));
		Assertions.assertEquals(List.of("RUN_DEVICE_SCRIPT", "TAKE_SNAPSHOT"), items(hook));
	}

	@Test
	@DisplayName("Invalid hooks are refused with problem details")
	void invalid() throws Exception {
		Answer noType = this.admin.post("/hooks", object("name", "A", "action", "POST_JSON", "targetUrl", "https://example.com/"));
		Assertions.assertEquals(400, noType.status(), noType.toString());
		Assertions.assertEquals(400, this.admin.post("/hooks", object("type", "EMAIL", "name", "A")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks", object("type", "WEB", "action", "POST_JSON", "targetUrl", "https://e.com/")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks", object("type", "WEB", "name", "A", "targetUrl", "https://e.com/")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks", object("type", "WEB", "name", "A", "action", "POST_JSON")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks", webHook("A", "ftp://example.com/")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks", webHook("A", "not a url")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks", webHook("  ", "https://example.com/")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks", object(
			"type", "WEB",
			"name", "A",
			"action", "SING",
			"targetUrl", "https://e.com/")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks",
			object(
				"type", "WEB",
				"name", "A",
				"action", "POST_JSON",
				"targetUrl", "https://e.com/",
				"triggers", array(object("item", "x")))).status());
		Assertions.assertEquals(400, this.admin.post("/hooks",
			object("type", "WEB", "name", "A", "action", "POST_JSON", "targetUrl", "https://e.com/", "httpsCaTrustMode", "CUSTOM_CA")).status());
		Assertions.assertEquals(400, this.admin.post("/hooks",
			object("type", "WEB", "name", "A", "action", "POST_JSON", "targetUrl", "https://e.com/", "color", "red")).status());

		this.create(webHook("Dup", "https://example.com/"));
		Answer duplicate = this.admin.post("/hooks", webHook("Dup", "https://example.com/other"));
		Assertions.assertEquals(409, duplicate.status(), duplicate.toString());
		Assertions.assertEquals("urn:netshot:error:duplicate-hook", textOf(duplicate.json().get("type")));

		// A representation read can be sent back
		Answer roundTrip = this.admin.post("/hooks",
			object(
			"id", 5,
			"url", "x",
			"display", "x",
			"type", "WEB",
			"name", "Round",
			"enabled", false,
			"action", "POST_XML",
			"targetUrl", "https://example.com/r",
			"triggers", array()));
		Assertions.assertEquals(201, roundTrip.status(), roundTrip.toString());
		Assertions.assertFalse(boolOf(roundTrip.json().get("enabled")));
	}

	@Test
	@DisplayName("List: envelope, brief view, filters and sort")
	void list() throws Exception {
		this.create(webHook("Zulu", "https://example.com/z"));
		this.create(webHook("Alpha", "https://example.com/a"));
		this.create(object("type", "WEB", "name", "Off", "enabled", false, "action", "POST_XML", "targetUrl", "https://example.com/o"));

		Answer all = this.admin.get("/hooks");
		Assertions.assertEquals(200, all.status(), all.toString());
		JsonNode page = all.json();
		Assertions.assertEquals(3, page.get("results").size());
		Assertions.assertEquals("Zulu", textOf(page.get("results").get(0).get("name")), "without sort: by ID");
		Assertions.assertEquals(Set.of("id", "url", "display", "type", "name", "enabled", "targetUrl", "httpsCaTrustMode"), names(page.get("results").get(0)));

		Assertions.assertEquals(1, this.admin.get("/hooks?enabled=false").json().get("results").size());
		Assertions.assertEquals(3, this.admin.get("/hooks?type=WEB").json().get("results").size());
		Assertions.assertEquals(400, this.admin.get("/hooks?type=MAIL").status());
		Assertions.assertEquals(1, this.admin.get("/hooks?targetUrl=https://example.com/o").json().get("results").size());
		Assertions.assertEquals(1, this.admin.get("/hooks?q=zul").json().get("results").size());
		Assertions.assertEquals("Zulu", textOf(this.admin.get("/hooks?sort=-name&limit=1").json().get("results").get(0).get("name")));
		Assertions.assertEquals(2, this.admin.get("/hooks?view=full").json().get("results").get(0).get("triggers").size());
		Assertions.assertEquals(400, this.admin.get("/hooks?color=red").status());
	}

	@Test
	@DisplayName("Get: 404 for an unknown hook")
	void get() throws Exception {
		long id = this.create(webHook("One", "https://example.com/1"));
		Assertions.assertEquals(200, this.admin.get("/hooks/" + id).status());
		Answer unknown = this.admin.get("/hooks/" + TestServer.UNKNOWN_ID);
		Assertions.assertEquals(404, unknown.status(), unknown.toString());
		Assertions.assertEquals("NETSHOT_HOOK_NOT_FOUND", textOf(unknown.json().get("code")));
	}

	@Test
	@DisplayName("Replace: absent optional properties take their defaults")
	void replace() throws Exception {
		long id = this.create(webHook("Before", "https://example.com/before"));
		Answer replaced = this.admin.put("/hooks/" + id,
			object("type", "WEB", "name", "After", "enabled", false, "action", "POST_XML", "targetUrl", "http://example.com/after"));
		Assertions.assertEquals(200, replaced.status(), replaced.toString());
		JsonNode hook = replaced.json();
		Assertions.assertEquals(id, longOf(hook.get("id")));
		Assertions.assertEquals("After", textOf(hook.get("name")));
		Assertions.assertFalse(boolOf(hook.get("enabled")));
		Assertions.assertEquals(0, hook.get("triggers").size(), "Absent triggers are replaced by none");
		Assertions.assertEquals("POST_XML", textOf(hook.get("action")));
		Assertions.assertEquals(200, this.admin.get("/hooks/" + id).status());

		Assertions.assertEquals(404, this.admin.put("/hooks/" + TestServer.UNKNOWN_ID, webHook("X", "https://example.com/")).status());
		Assertions.assertEquals(400, this.admin.put("/hooks/" + id, object("type", "WEB", "name", "After")).status());
	}

	@Test
	@DisplayName("Update with a merge patch")
	void patch() throws Exception {
		long id = this.create(webHook("Patched", "https://example.com/p"));
		Answer enabled = this.admin.patch("/hooks/" + id, object("enabled", false));
		Assertions.assertEquals(200, enabled.status(), enabled.toString());
		Assertions.assertFalse(boolOf(enabled.json().get("enabled")));
		Assertions.assertEquals("Patched", textOf(enabled.json().get("name")));
		Assertions.assertEquals(2, enabled.json().get("triggers").size());

		Answer triggers = this.admin.patch("/hooks/" + id, object("triggers", array(object("type", "POST_TASK", "item", "CHECK_COMPLIANCE"))));
		Assertions.assertEquals(200, triggers.status(), triggers.toString());
		Assertions.assertEquals(List.of("CHECK_COMPLIANCE"), items(triggers.json()));

		Answer url = this.admin.patch("/hooks/" + id, object("targetUrl", "ftp://example.com/"));
		Assertions.assertEquals(400, url.status(), url.toString());
		Assertions.assertEquals("https://example.com/p", textOf(this.admin.get("/hooks/" + id).json().get("targetUrl")));

		Assertions.assertEquals(404, this.admin.patch("/hooks/" + TestServer.UNKNOWN_ID, object("enabled", true)).status());
	}

	@Test
	@DisplayName("Delete: 204, then 404")
	void delete() throws Exception {
		long id = this.create(webHook("Gone", "https://example.com/g"));
		Assertions.assertEquals(204, this.admin.delete("/hooks/" + id).status());
		Assertions.assertEquals(404, this.admin.get("/hooks/" + id).status());
		Assertions.assertEquals(404, this.admin.delete("/hooks/" + id).status());
	}

	@Test
	@DisplayName("Only admins manage the hooks")
	void permissions() throws Exception {
		V1Client other = new V1Client(this.server, UiUser.LEVEL_EXECUTEREADWRITE);
		Assertions.assertEquals(403, other.get("/hooks").status());
		Assertions.assertEquals(403, other.post("/hooks", webHook("X", "https://example.com/")).status());
		Assertions.assertEquals(401, new V1Client(this.server, null).get("/hooks").status());
	}
}
