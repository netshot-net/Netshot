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
package net.netshot.netshot.api.rest.v1;

import static net.netshot.netshot.testing.api.v1.V1Json.array;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;

/**
 * Checks that the v1 request bodies are accepted in XML as well as in JSON: what gets stored from an XML
 * request must be what gets stored from the equivalent JSON request, for a simple object, a polymorphic one
 * (credential set), a list of IDs (target groups of a policy) and null. The XML bodies are written by
 * {@link net.netshot.netshot.testing.api.v1.V1Xml}, in the documented XML form; the root element of the XML
 * request is not significant.
 */
@ApiTest
@DisplayName("v1 request bodies in XML")
class V1XmlRequestTest {

	private V1Client admin;

	@BeforeEach
	void setUp(TestServer server) {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
	}

	/**
	 * Checks that an answer is a success.
	 *
	 * @param answer the answer
	 * @return the answer, as JSON
	 */
	private static JsonNode success(Answer answer) {
		Assertions.assertTrue(answer.status() >= 200 && answer.status() < 300, answer.toString());
		return answer.json();
	}

	private JsonNode json(String method, String path, JsonNode body) throws Exception {
		return success(this.admin.send(method, path, body));
	}

	private JsonNode xml(String method, String path, String rootName, JsonNode body) throws Exception {
		return success(this.admin.sendXml(method, path, rootName, body));
	}

	/**
	 * Copy of an object without the properties which differ between two creations.
	 *
	 * @param node the object
	 * @return the normalized copy
	 */
	private static JsonNode normalized(JsonNode node) {
		ObjectNode copy = node.deepCopy();
		copy.remove("id");
		copy.remove("url");
		copy.remove("name");
		copy.remove("display");
		copy.remove("changeDate");
		return copy;
	}

	private static Set<Long> groupIds(JsonNode policy) {
		Set<Long> ids = new HashSet<>();
		for (JsonNode group : policy.get("targetGroups")) {
			ids.add(longOf(group.get("id")));
		}
		return ids;
	}

	@Test
	@DisplayName("Simple object")
	void simpleRequest() throws Exception {
		JsonNode fromJson = this.json("POST", "/domains",
			object("name", "Json DC", "description", "A data center", "server4Address", "10.254.1.1"));
		JsonNode fromXml = this.xml("POST", "/domains", "domain",
			object("name", "Xml DC", "description", "A data center", "server4Address", "10.254.1.1"));
		Assertions.assertEquals("Xml DC", textOf(fromXml.get("name")));
		Assertions.assertNotEquals(longOf(fromJson.get("id")), longOf(fromXml.get("id")));
		Assertions.assertEquals(normalized(fromJson), normalized(fromXml));

		// PUT, with another root element: the root element is not significant
		long id = longOf(fromXml.get("id"));
		this.xml("PUT", "/domains/" + id, "anything", object("name", "Xml DC 2", "description", "Renamed", "server4Address", "10.254.1.9"));
		JsonNode updated = this.admin.get("/domains/" + id).json();
		Assertions.assertEquals("Xml DC 2", textOf(updated.get("name")));
		Assertions.assertEquals("Renamed", textOf(updated.get("description")));
		Assertions.assertEquals("10.254.1.9", textOf(updated.get("server4Address")));
	}

	@Test
	@DisplayName("Polymorphic object")
	void polymorphicRequest() throws Exception {
		JsonNode fromJson = this.json("POST", "/credential-sets",
			object("type", "SSH", "name", "Json SSH", "username", "user", "password", "pass", "superPassword", "super"));
		JsonNode fromXml = this.xml("POST", "/credential-sets", "credentialSet",
			object("type", "SSH", "name", "Xml SSH", "username", "user", "password", "pass", "superPassword", "super"));
		Assertions.assertEquals("SSH", textOf(fromXml.get("type")));
		Assertions.assertEquals("user", textOf(fromXml.get("username")));
		Assertions.assertEquals(normalized(fromJson), normalized(fromXml));
	}

	@Test
	@DisplayName("List of IDs")
	void listRequest() throws Exception {
		long id1 = longOf(this.xml("POST", "/groups", "group",
			object("name", "Xml group 1", "type", "DYNAMIC", "query", "[Name] CONTAINS \"a\"")).get("id"));
		long id2 = longOf(this.json("POST", "/groups",
			object("name", "Json group 2", "type", "DYNAMIC", "query", "[Name] CONTAINS \"b\"")).get("id"));
		JsonNode fromJson = this.json("POST", "/compliance/policies", object("name", "Json policy", "targetGroups", array(id1, id2)));
		JsonNode fromXml = this.xml("POST", "/compliance/policies", "policy", object("name", "Xml policy", "targetGroups", array(id1, id2)));
		Assertions.assertEquals(Set.of(id1, id2), groupIds(fromXml));
		Assertions.assertEquals(groupIds(fromJson), groupIds(fromXml));

		// A list of one item is one element
		JsonNode single = this.xml("POST", "/compliance/policies", "policy", object("name", "Xml single", "targetGroups", array(id1)));
		Assertions.assertEquals(Set.of(id1), groupIds(single));
	}

	@Test
	@DisplayName("Null as xsi:nil")
	void nilRequest() throws Exception {
		JsonNode created = this.xml("POST", "/domains", "domain", object("name", "Nil DC", "description", null, "server4Address", "10.254.1.3"));
		Assertions.assertEquals(created, this.admin.get("/domains/" + longOf(created.get("id"))).json());
		Assertions.assertEquals("", textOf(created.get("description")));
	}
}
