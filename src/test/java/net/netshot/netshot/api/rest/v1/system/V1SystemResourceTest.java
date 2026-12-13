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
package net.netshot.netshot.api.rest.v1.system;

import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.intOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;
import org.w3c.dom.Element;

import com.fasterxml.jackson.databind.JsonNode;

import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;
import net.netshot.netshot.testing.api.v1.V1Xml;
import net.netshot.netshot.platform.runtime.BuildInfo;

@ApiTest
@V1Endpoints({
	"GET /system/info",
	"GET /system/cluster/members",
	"GET /system/cluster/master",
	"GET /system/services",
	"GET /health"
})
@DisplayName("v1 system")
@ResourceLock("DB")
class V1SystemResourceTest {

	/** A valid XML element name (ASCII subset). */
	private static final Pattern XML_NAME = Pattern.compile("[A-Za-z_][A-Za-z0-9._-]*");

	private TestServer server;
	private V1Client admin;
	private V1Client anonymous;

	@BeforeEach
	void setUp(TestServer testServer) {
		this.server = testServer;
		this.admin = new V1Client(testServer, UiUser.LEVEL_ADMIN);
		this.anonymous = new V1Client(testServer, null);
	}

	/**
	 * Checks that the names of a stats map (nested maps included) can be written as XML elements.
	 * @param stats the stats map
	 * @param service the name of the service, for the message
	 */
	private static void assertXmlNames(JsonNode stats, String service) {
		stats.properties().forEach(e -> {
			Assertions.assertTrue(XML_NAME.matcher(e.getKey()).matches(), service + ": '" + e.getKey() + "' is not a valid XML element name");
			if (e.getValue().isObject()) {
				assertXmlNames(e.getValue(), service);
			}
		});
	}

	private static Set<String> names(JsonNode object) {
		Set<String> names = new TreeSet<>();
		object.fieldNames().forEachRemaining(names::add);
		return names;
	}

	@Test
	@DisplayName("Server information")
	void info() throws Exception {
		Answer answer = this.admin.get("/system/info");
		Assertions.assertEquals(200, answer.status(), answer.toString());
		JsonNode info = answer.json();
		Assertions.assertEquals(Set.of("version", "serverTime", "sessionMaxIdleTime"), names(info));
		Assertions.assertEquals(BuildInfo.VERSION, textOf(info.get("version")));
		Assertions.assertTrue(textOf(info.get("serverTime")).endsWith("Z"));
		Assertions.assertTrue(intOf(info.get("sessionMaxIdleTime")) > 0);
		Assertions.assertEquals(200, new V1Client(this.server, UiUser.LEVEL_READONLY).get("/system/info").status());
		Assertions.assertEquals(401, this.anonymous.get("/system/info").status());
		Assertions.assertEquals(1, this.admin.get("/system/info?fields=version").json().size());
	}

	@Test
	@DisplayName("Cluster members: an empty list without clustering, admin only")
	void clusterMembers() throws Exception {
		Answer answer = this.admin.get("/system/cluster/members");
		Assertions.assertEquals(200, answer.status(), answer.toString());
		Assertions.assertEquals(0, longOf(answer.json().get("count")));
		Assertions.assertEquals(0, answer.json().get("results").size());
		Assertions.assertEquals(403, new V1Client(this.server, UiUser.LEVEL_EXECUTEREADWRITE).get("/system/cluster/members").status());
		Assertions.assertEquals(401, this.anonymous.get("/system/cluster/members").status());
	}

	@Test
	@DisplayName("Cluster mastership: reachable without authentication, 200 without clustering")
	void clusterMaster() throws Exception {
		Answer answer = this.anonymous.get("/system/cluster/master");
		Assertions.assertEquals(200, answer.status(), answer.toString());
		JsonNode master = answer.json();
		Assertions.assertEquals(Set.of("clusterEnabled", "master", "currentMasterId"), names(master));
		Assertions.assertFalse(boolOf(master.get("clusterEnabled")));
		Assertions.assertTrue(boolOf(master.get("master")));
		Assertions.assertTrue(master.get("currentMasterId").isNull());
	}

	@Test
	@DisplayName("Services: the state, health and statistics of the services of the server, admin only")
	void services() throws Exception {
		Answer answer = this.admin.get("/system/services");
		Assertions.assertEquals(200, answer.status(), answer.toString());
		JsonNode page = answer.json();
		Assertions.assertEquals(TestWiring.get().services().status().size(), longOf(page.get("count")));
		// The tests start the database access, the task manager and the REST server only
		JsonNode database = page.get("results").get(0);
		Assertions.assertEquals(Set.of("display", "name", "state", "healthy", "error", "stats"), names(database));
		Assertions.assertEquals("database", textOf(database.get("name")));
		Assertions.assertEquals("Database", textOf(database.get("display")));
		Assertions.assertEquals("RUNNING", textOf(database.get("state")));
		Assertions.assertTrue(boolOf(database.get("healthy")));
		Assertions.assertTrue(database.get("error").isNull());
		Assertions.assertTrue(database.get("stats").isObject());
		JsonNode syslog = null;
		for (JsonNode service : page.get("results")) {
			if ("syslog-server".equals(textOf(service.get("name")))) {
				syslog = service;
			}
		}
		Assertions.assertNotNull(syslog);
		Assertions.assertEquals("NEW", textOf(syslog.get("state")));
		Assertions.assertFalse(boolOf(syslog.get("healthy")));

		for (JsonNode service : page.get("results")) {
			assertXmlNames(service.get("stats"), textOf(service.get("name")));
		}
		JsonNode rest = page.get("results").get(page.get("results").size() - 1);
		Assertions.assertEquals("rest-server", textOf(rest.get("name")));
		Assertions.assertTrue(rest.get("stats").has("status2xx"), rest.toString());

		// The counters change between two requests: only the shape of the XML form is compared
		Answer xml = this.admin.get("/system/services", "Accept", "application/xml");
		Assertions.assertEquals(200, xml.status(), xml.toString());
		Element root = V1Xml.parse(xml.body()).getDocumentElement();
		Assertions.assertEquals(page.get("results").size(), root.getElementsByTagName("results").getLength());
		Assertions.assertEquals(1, root.getElementsByTagName("status2xx").getLength(), xml.body());

		Assertions.assertEquals(403, new V1Client(this.server, UiUser.LEVEL_EXECUTEREADWRITE).get("/system/services").status());
		Assertions.assertEquals(401, this.anonymous.get("/system/services").status());
	}

	@Test
	@DisplayName("Health: 503 DOWN without authentication when a service is not started, nothing else in the answer")
	void healthDown() throws Exception {
		// Some services of the server are not started by the tests
		Answer answer = this.anonymous.get("/health");
		Assertions.assertEquals(503, answer.status(), answer.toString());
		Assertions.assertEquals(Set.of("status"), names(answer.json()));
		Assertions.assertEquals("DOWN", textOf(answer.json().get("status")));
		Assertions.assertFalse(answer.body().contains(BuildInfo.VERSION));
		Assertions.assertFalse(answer.body().contains("Syslog"));
		// Credentials are not needed, and invalid ones don't matter
		Assertions.assertEquals(503, this.anonymous.get("/health", "X-Netshot-API-Token", "00000000000000000000000000000000").status());
		Assertions.assertEquals(503, this.admin.get("/health").status());
	}
}
