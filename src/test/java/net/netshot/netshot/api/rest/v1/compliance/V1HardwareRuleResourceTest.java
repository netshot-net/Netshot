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
import net.netshot.netshot.feature.inventory.group.StaticDeviceGroup;
import net.netshot.netshot.platform.database.schema.Tables;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;

/**
 * The hardware compliance rules of the v1 API, over HTTP.
 */
@ApiTest
@V1Endpoints({
	"GET /compliance/hardware-rules",
	"GET /compliance/hardware-rules/{id}",
	"POST /compliance/hardware-rules",
	"PUT /compliance/hardware-rules/{id}",
	"PATCH /compliance/hardware-rules/{id}",
	"DELETE /compliance/hardware-rules/{id}"
})
@DisplayName("v1 hardware rules")
@ResourceLock("DB")
class V1HardwareRuleResourceTest {

	private V1Client admin;
	private V1Client reader;
	private StaticDeviceGroup core;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer server) throws Exception {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
		this.reader = new V1Client(server, UiUser.LEVEL_READONLY);
		TestWiring.get().core().transactions().run(dsl -> dsl.deleteFrom(Tables.HARDWARE_RULE).execute());
		this.core = TestDevices.addStaticGroup("Core " + System.nanoTime());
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
	@DisplayName("List: brief view, filters, search, group reference")
	void list() throws Exception {
		Assertions.assertEquals(201, this.admin.post("/compliance/hardware-rules", object(
			"partNumber", "WS-C3750",
			"eosDate", "2030-01-01T00:00:00Z",
			"eolDate", "2035-01-01T00:00:00Z")).status());
		Assertions.assertEquals(201, this.admin.post("/compliance/hardware-rules", object(
			"partNumber", "N9K-.*",
			"partNumberRegExp", true,
			"driver", "CiscoIOS12",
			"targetGroup", this.core.id(),
			"eolDate", "2031-01-01T00:00:00Z")).status());

		JsonNode page = this.reader.get("/compliance/hardware-rules?sort=partNumber").json();
		Assertions.assertEquals(2, page.get("results").size());
		Assertions.assertEquals(List.of("N9K-.*", "WS-C3750"), values(page, "partNumber"));
		Assertions.assertEquals(Set.of("id", "url", "display", "partNumber", "eosDate", "eolDate", "targetGroup", "driver", "family",
			"familyRegExp", "partNumberRegExp"), keys(page.get("results").get(1)));
		Assertions.assertEquals(List.of("WS-C3750"), values(this.reader.get("/compliance/hardware-rules?q=3750").json(), "partNumber"));
		Assertions.assertEquals(List.of("N9K-.*"), values(this.reader.get("/compliance/hardware-rules?driver=CiscoIOS12").json(), "partNumber"));
		Assertions.assertEquals(List.of("N9K-.*"),
			values(this.reader.get("/compliance/hardware-rules?targetGroup=" + this.core.id()).json(), "partNumber"));
		Assertions.assertEquals(List.of("WS-C3750"),
			values(this.reader.get("/compliance/hardware-rules?eosDate__gt=2029-01-01T00:00:00Z").json(), "partNumber"));
		Assertions.assertEquals(List.of("N9K-.*"), values(this.reader.get("/compliance/hardware-rules?partNumberRegExp=true").json(), "partNumber"));
		Assertions.assertEquals(400, this.reader.get("/compliance/hardware-rules?eolDate=yesterday").status());

		JsonNode withGroup = this.reader.get("/compliance/hardware-rules?fields=partNumber,targetGroup&partNumberRegExp=true").json()
			.get("results").get(0);
		Assertions.assertEquals(this.core.id(), longOf(withGroup.get("targetGroup").get("id")));
	}

	@Test
	@DisplayName("Create, read, replace, patch and delete")
	void lifecycle() throws Exception {
		Answer created = this.admin.post("/compliance/hardware-rules", object(
			"partNumber", "WS-C3750",
			"eosDate", "2030-01-01T00:00:00Z",
			"targetGroup", this.core.id()));
		Assertions.assertEquals(201, created.status(), created.toString());
		long id = longOf(created.json().get("id"));
		Assertions.assertEquals("/api/v1/compliance/hardware-rules/" + id, created.header("Location"));
		Assertions.assertEquals(this.core.id(), longOf(created.json().get("targetGroup").get("id")));
		Assertions.assertTrue(created.json().get("eolDate").isNull());

		JsonNode read = this.admin.get("/compliance/hardware-rules/" + id).json();
		((ObjectNode) read).put("eolDate", "2036-01-01T00:00:00Z");
		Answer replaced = this.admin.put("/compliance/hardware-rules/" + id, read);
		Assertions.assertEquals(200, replaced.status(), replaced.toString());
		Assertions.assertTrue(textOf(replaced.json().get("eolDate")).startsWith("2036-01-01"));
		Assertions.assertEquals(this.core.id(), longOf(replaced.json().get("targetGroup").get("id")));

		Answer patched = this.admin.patch("/compliance/hardware-rules/" + id, object("targetGroup", null, "family", "Catalyst", "eosDate", null));
		Assertions.assertEquals(200, patched.status(), patched.toString());
		Assertions.assertTrue(patched.json().get("targetGroup").isNull());
		Assertions.assertTrue(patched.json().get("eosDate").isNull());
		Assertions.assertEquals("Catalyst", textOf(patched.json().get("family")));

		Assertions.assertEquals(400, this.admin.post("/compliance/hardware-rules", object("targetGroup", TestServer.UNKNOWN_ID)).status());
		Assertions.assertEquals(400, this.admin.post("/compliance/hardware-rules", object("driver", "NoSuchDriver")).status());
		Assertions.assertEquals(400, this.admin.post("/compliance/hardware-rules", object("eolDate", "soon")).status());
		Assertions.assertEquals(404, this.reader.get("/compliance/hardware-rules/" + TestServer.UNKNOWN_ID).status());
		Assertions.assertEquals(404, this.admin.put("/compliance/hardware-rules/" + TestServer.UNKNOWN_ID, object()).status());
		Assertions.assertEquals(404, this.admin.patch("/compliance/hardware-rules/" + TestServer.UNKNOWN_ID, object()).status());
		Assertions.assertEquals(403, this.reader.post("/compliance/hardware-rules", object()).status());
		Assertions.assertEquals(403, this.reader.put("/compliance/hardware-rules/" + id, object()).status());
		Assertions.assertEquals(403, this.reader.delete("/compliance/hardware-rules/" + id).status());

		Assertions.assertEquals(204, this.admin.delete("/compliance/hardware-rules/" + id).status());
		Assertions.assertEquals(404, this.admin.delete("/compliance/hardware-rules/" + id).status());
	}
}
