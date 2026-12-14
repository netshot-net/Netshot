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
package net.netshot.netshot.api.rest.v1.vault;

import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.intOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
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
import net.netshot.netshot.feature.vault.HashicorpVaultKv2Instance;
import net.netshot.netshot.platform.database.schema.Tables;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;

/**
 * The Vault instances of the v1 API, over HTTP: the secrets are write-only (never in a response, kept when left
 * out, cleared with null), and the connection tests answer 200 with their outcome.
 */
@ApiTest
@DisplayName("v1 Vault instances")
@ResourceLock("DB")
@V1Endpoints({"GET /vault-instances", "GET /vault-instances/{id}", "POST /vault-instances", "PUT /vault-instances/{id}",
	"PATCH /vault-instances/{id}", "DELETE /vault-instances/{id}", "POST /vault-instances/{id}/test", "POST /vault-instances/test"})
class V1VaultInstanceResourceTest {

	private static final String SECRET_ID = "app-role-SECRET-id";
	private static final String CLIENT_SECRET = "jwt-client-SECRET";

	private TestServer server;
	private V1Client admin;

	@BeforeEach
	void setUp(TestServer testServer) {
		this.server = testServer;
		this.admin = new V1Client(testServer, UiUser.LEVEL_ADMIN);
		TestWiring.get().core().transactions().run(dsl -> {
			dsl.deleteFrom(Tables.DEVICE_CREDENTIAL_SET).execute();
			dsl.deleteFrom(Tables.VAULT_INSTANCE).execute();
		});
	}

	private static ObjectNode appRole(String name, Object... extra) {
		ObjectNode body = object("name", name, "type", "HASHICORP_KV2", "baseUrl", "http://127.0.0.1:1", "authMethod", "APPROLE",
			"appRoleId", "role", "appRoleSecretId", SECRET_ID);
		body.setAll(object(extra));
		return body;
	}

	private long create(JsonNode body) throws Exception {
		Answer answer = this.admin.post("/vault-instances", body);
		Assertions.assertEquals(201, answer.status(), answer.toString());
		this.assertNoSecret(answer);
		return longOf(answer.json().get("id"));
	}

	private void assertNoSecret(Answer answer) {
		Assertions.assertFalse(answer.body().contains(SECRET_ID), "Secret in the response: " + answer.body());
		Assertions.assertFalse(answer.body().contains(CLIENT_SECRET), "Secret in the response: " + answer.body());
	}

	private static HashicorpVaultKv2Instance stored(long id) {
		return (HashicorpVaultKv2Instance) TestWiring.get().core().transactions().read(dsl -> TestWiring.get().core().repositories().vaultInstance().find(dsl, id));
	}

	private static Set<String> names(JsonNode object) {
		Set<String> names = new TreeSet<>();
		object.fieldNames().forEachRemaining(names::add);
		return names;
	}

	private static List<String> values(JsonNode list, String property) {
		List<String> values = new ArrayList<>();
		list.get("results").forEach(item -> values.add(textOf(item.get(property))));
		return values;
	}

	@Test
	@DisplayName("Create: 201, defaults, flags, no secret in the response")
	void create() throws Exception {
		Answer answer = this.admin.post("/vault-instances", appRole("Vault 1", "namespace", "team"));
		Assertions.assertEquals(201, answer.status(), answer.toString());
		this.assertNoSecret(answer);
		JsonNode vault = answer.json();
		long id = longOf(vault.get("id"));
		Assertions.assertEquals("/api/v1/vault-instances/" + id, answer.header("Location"));
		Assertions.assertEquals("\"0\"", answer.header("ETag"));
		Assertions.assertEquals("HASHICORP_KV2", textOf(vault.get("type")));
		Assertions.assertEquals("SYSTEM_TRUSTSTORE", textOf(vault.get("httpsCaTrustMode")));
		Assertions.assertEquals("secret", textOf(vault.get("kvMountPath")));
		Assertions.assertEquals("approle", textOf(vault.get("appRoleMountPath")));
		Assertions.assertEquals("team", textOf(vault.get("namespace")));
		Assertions.assertTrue(boolOf(vault.get("hasAppRoleSecretId")));
		Assertions.assertFalse(boolOf(vault.get("hasJwtClientSecret")));
		Assertions.assertFalse(vault.has("appRoleSecretId"));
		Assertions.assertFalse(vault.has("jwtClientSecret"));
		Assertions.assertEquals(Secret.local(SECRET_ID), stored(id).appRoleSecretId());

		Answer duplicate = this.admin.post("/vault-instances", appRole("Vault 1"));
		Assertions.assertEquals(409, duplicate.status(), duplicate.toString());
		Assertions.assertEquals("NETSHOT_DUPLICATE_VAULT_INSTANCE", textOf(duplicate.json().get("code")));
	}

	@Test
	@DisplayName("Create: the properties the authentication method needs are required")
	void createValidation() throws Exception {
		List<Map.Entry<String, ObjectNode>> invalid = List.of(
			Map.entry("appRoleSecretId", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "APPROLE",
				"appRoleId", "r")),
			Map.entry("appRoleId", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "APPROLE",
				"appRoleSecretId", "s")),
			Map.entry("jwtClientSecret", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "JWT",
				"jwtIdpTokenEndpoint", "http://i",
				"jwtClientId", "c",
				"jwtVaultRole", "r")),
			Map.entry("jwtIdpTokenEndpoint", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "JWT",
				"jwtClientId", "c",
				"jwtClientSecret", "s",
				"jwtVaultRole", "r")),
			Map.entry("baseUrl", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "ftp://v",
				"authMethod", "APPROLE",
				"appRoleId", "r",
				"appRoleSecretId", "s")),
			Map.entry("httpsCustomCaCertificate", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "APPROLE",
				"appRoleId", "r",
				"appRoleSecretId", "s",
				"httpsCaTrustMode", "CUSTOM_CA")),
			Map.entry("type", object("name", "A", "type", "OTHER", "baseUrl", "http://v", "authMethod", "APPROLE")),
			Map.entry("authMethod", object("name", "A", "type", "HASHICORP_KV2", "baseUrl", "http://v")),
			Map.entry("baseUrl", object("name", "A", "type", "HASHICORP_KV2", "authMethod", "APPROLE")),
			Map.entry("name", object("type", "HASHICORP_KV2", "baseUrl", "http://v", "authMethod", "APPROLE")),
			Map.entry("color", object("name", "A", "type", "HASHICORP_KV2", "baseUrl", "http://v", "authMethod", "APPROLE", "color", 1)),
			Map.entry("authMethod", object("name", "A", "type", "HASHICORP_KV2", "baseUrl", "http://v", "authMethod", "NONE")),
			Map.entry("kvMountPath", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "APPROLE",
				"appRoleId", "r",
				"appRoleSecretId", "s",
				"kvMountPath", "secret/../sys")),
			Map.entry("appRoleMountPath", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "APPROLE",
				"appRoleId", "r",
				"appRoleSecretId", "s",
				"appRoleMountPath", "approle?x")),
			Map.entry("jwtMountPath", object(
				"name", "A",
				"type", "HASHICORP_KV2",
				"baseUrl", "http://v",
				"authMethod", "JWT",
				"jwtIdpTokenEndpoint", "http://i",
				"jwtClientId", "c",
				"jwtClientSecret", "s",
				"jwtVaultRole", "r",
				"jwtMountPath", "")));
		for (Map.Entry<String, ObjectNode> test : invalid) {
			Answer answer = this.admin.post("/vault-instances", test.getValue());
			Assertions.assertEquals(400, answer.status(), test + " -> " + answer);
			Assertions.assertEquals(test.getKey(), textOf(answer.json().get("errors").get(0).get("field")), test + " -> " + answer);
		}
		Assertions.assertEquals(0, this.admin.get("/vault-instances").json().get("results").size());

		Answer jwt = this.admin.post("/vault-instances", object(
			"name", "JWT",
			"type", "HASHICORP_KV2",
			"baseUrl", "https://vault:8200",
			"authMethod", "JWT",
			"jwtIdpTokenEndpoint", "https://idp/token",
			"jwtClientId", "c",
			"jwtClientSecret", CLIENT_SECRET,
			"jwtVaultRole", "r",
			"jwtScope", "vault"));
		Assertions.assertEquals(201, jwt.status(), jwt.toString());
		this.assertNoSecret(jwt);
		Assertions.assertTrue(boolOf(jwt.json().get("hasJwtClientSecret")));
		Assertions.assertFalse(boolOf(jwt.json().get("hasAppRoleSecretId")));
	}

	@Test
	@DisplayName("List: brief view, filters, search, sort; get and ETag")
	void list() throws Exception {
		long first = this.create(appRole("Alpha"));
		this.create(appRole("Beta", "namespace", "ns"));
		this.create(object(
			"name", "Gamma",
			"type", "HASHICORP_KV2",
			"baseUrl", "https://other:8200",
			"authMethod", "JWT",
			"jwtIdpTokenEndpoint", "https://idp",
			"jwtClientId", "c",
			"jwtClientSecret", CLIENT_SECRET,
			"jwtVaultRole", "r"));

		Answer all = this.admin.get("/vault-instances");
		Assertions.assertEquals(200, all.status(), all.toString());
		this.assertNoSecret(all);
		Assertions.assertEquals(List.of("Alpha", "Beta", "Gamma"), values(all.json(), "name"));
		Assertions.assertEquals(Set.of("id", "url", "display", "name", "type", "baseUrl", "authMethod", "httpsCaTrustMode", "nonAdminUse"),
			names(all.json().get("results").get(0)));
		Assertions.assertEquals(3, all.json().get("results").size());
		Assertions.assertEquals(List.of("Gamma"), values(this.admin.get("/vault-instances?authMethod=JWT").json(), "name"));
		Assertions.assertEquals(List.of("Alpha", "Beta", "Gamma"), values(this.admin.get("/vault-instances?type=HASHICORP_KV2").json(), "name"));
		Assertions.assertEquals(List.of("Beta"), values(this.admin.get("/vault-instances?namespace=ns").json(), "name"));
		Assertions.assertEquals(List.of("Gamma"), values(this.admin.get("/vault-instances?baseUrl__ic=other").json(), "name"));
		Assertions.assertEquals(List.of("Beta"), values(this.admin.get("/vault-instances?q=bet").json(), "name"));
		Assertions.assertEquals(List.of("Gamma", "Beta", "Alpha"), values(this.admin.get("/vault-instances?sort=-name").json(), "name"));
		for (String query : List.of("type=FOO", "authMethod=NONE", "appRoleSecretId=x", "sort=appRoleId")) {
			Assertions.assertEquals(400, this.admin.get("/vault-instances?" + query).status(), query);
		}

		Answer get = this.admin.get("/vault-instances/" + first);
		Assertions.assertEquals(200, get.status());
		this.assertNoSecret(get);
		Assertions.assertEquals("\"0\"", get.header("ETag"));
		Assertions.assertEquals(304, this.admin.get("/vault-instances/" + first, "If-None-Match", "\"0\"").status());
		Assertions.assertEquals(Set.of("id", "url", "display", "revision", "changeDate", "name", "type", "baseUrl", "namespace",
			"httpsCaTrustMode", "httpsCustomCaCertificate", "kvMountPath", "authMethod", "appRoleMountPath", "appRoleId",
			"hasAppRoleSecretId", "jwtMountPath", "jwtIdpTokenEndpoint", "jwtClientId", "hasJwtClientSecret", "jwtVaultRole",
			"jwtScope", "nonAdminUse"), names(get.json()));
		Answer missing = this.admin.get("/vault-instances/" + TestServer.UNKNOWN_ID);
		Assertions.assertEquals(404, missing.status());
		Assertions.assertEquals("NETSHOT_VAULT_INSTANCE_NOT_FOUND", textOf(missing.json().get("code")));
	}

	@Test
	@DisplayName("Non-admin use: off by default, set by an administrator; the other users only see the instances allowing it")
	void nonAdminUse() throws Exception {
		long hidden = this.create(appRole("Hidden"));
		long visible = this.create(appRole("Visible", "nonAdminUse", true));
		Assertions.assertFalse(stored(hidden).nonAdminUse());
		Assertions.assertTrue(stored(visible).nonAdminUse());
		Assertions.assertEquals(List.of("Visible"), values(this.admin.get("/vault-instances?nonAdminUse=true").json(), "name"));
		Assertions.assertEquals(List.of("Hidden", "Visible"), values(this.admin.get("/vault-instances").json(), "name"));
		Assertions.assertEquals(200, this.admin.get("/vault-instances/" + hidden).status());

		for (int level : List.of(UiUser.LEVEL_READONLY, UiUser.LEVEL_READWRITE, UiUser.LEVEL_EXECUTEREADWRITE)) {
			V1Client user = new V1Client(this.server, level);
			Answer list = user.get("/vault-instances?count=true");
			Assertions.assertEquals(200, list.status(), list.toString());
			Assertions.assertEquals(List.of("Visible"), values(list.json(), "name"), "level " + level);
			Assertions.assertEquals(1, intOf(list.json().get("count")), "level " + level);
			Assertions.assertEquals(List.of(), values(user.get("/vault-instances?nonAdminUse=false").json(), "name"), "level " + level);
			Assertions.assertEquals(200, user.get("/vault-instances/" + visible).status(), "level " + level);
			Answer get = user.get("/vault-instances/" + hidden);
			Assertions.assertEquals(404, get.status(), "level " + level);
			Assertions.assertEquals("NETSHOT_VAULT_INSTANCE_NOT_FOUND", textOf(get.json().get("code")));
		}

		// PATCH keeps the setting, PUT without it turns it off
		Assertions.assertEquals(200, this.admin.patch("/vault-instances/" + visible, object("namespace", "ns")).status());
		Assertions.assertTrue(stored(visible).nonAdminUse());
		Assertions.assertEquals(200, this.admin.patch("/vault-instances/" + hidden, object("nonAdminUse", true)).status());
		Assertions.assertTrue(stored(hidden).nonAdminUse());
		Assertions.assertEquals(200, this.admin.put("/vault-instances/" + visible, appRole("Visible")).status());
		Assertions.assertFalse(stored(visible).nonAdminUse());
	}

	@Test
	@DisplayName("PUT without the secrets keeps them, null clears them (refused if needed)")
	void replace() throws Exception {
		long id = this.create(appRole("Main"));
		ObjectNode withoutSecret = object(
			"name", "Renamed",
			"type", "HASHICORP_KV2",
			"baseUrl", "http://127.0.0.1:1",
			"authMethod", "APPROLE",
			"appRoleId", "role2");
		Answer replaced = this.admin.put("/vault-instances/" + id, withoutSecret, "If-Match", "\"0\"");
		Assertions.assertEquals(200, replaced.status(), replaced.toString());
		this.assertNoSecret(replaced);
		Assertions.assertEquals("Renamed", textOf(replaced.json().get("name")));
		Assertions.assertEquals(1, intOf(replaced.json().get("revision")));
		Assertions.assertEquals("\"1\"", replaced.header("ETag"));
		Assertions.assertEquals("role2", stored(id).appRoleId());
		Assertions.assertEquals(Secret.local(SECRET_ID), stored(id).appRoleSecretId());

		// A new value replaces the stored one
		Assertions.assertEquals(200, this.admin.put("/vault-instances/" + id, withoutSecret.deepCopy().put("appRoleSecretId", "new-id")).status());
		Assertions.assertEquals(Secret.local("new-id"), stored(id).appRoleSecretId());

		// null clears, which APPROLE refuses
		Answer cleared = this.admin.put("/vault-instances/" + id, withoutSecret.deepCopy().putNull("appRoleSecretId"));
		Assertions.assertEquals(400, cleared.status(), cleared.toString());
		Assertions.assertEquals("appRoleSecretId", textOf(cleared.json().get("errors").get(0).get("field")));
		Assertions.assertEquals(Secret.local("new-id"), stored(id).appRoleSecretId());

		// Switching to JWT: the AppRole secret is cleared with null, the JWT ones are required
		ObjectNode jwt = object(
			"name", "Renamed",
			"type", "HASHICORP_KV2",
			"baseUrl", "http://127.0.0.1:1",
			"authMethod", "JWT",
			"appRoleSecretId", null,
			"jwtIdpTokenEndpoint", "http://idp",
			"jwtClientId", "c",
			"jwtVaultRole", "r");
		Assertions.assertEquals(400, this.admin.put("/vault-instances/" + id, jwt).status());
		Answer switched = this.admin.put("/vault-instances/" + id, jwt.deepCopy().put("jwtClientSecret", CLIENT_SECRET));
		Assertions.assertEquals(200, switched.status(), switched.toString());
		this.assertNoSecret(switched);
		Assertions.assertTrue(boolOf(switched.json().get("hasJwtClientSecret")));
		Assertions.assertFalse(boolOf(switched.json().get("hasAppRoleSecretId")));
		Assertions.assertNull(stored(id).appRoleSecretId());
		Assertions.assertEquals(Secret.local(CLIENT_SECRET), stored(id).jwtClientSecret());

		Answer stale = this.admin.put("/vault-instances/" + id, withoutSecret, "If-Match", "\"0\"");
		Assertions.assertEquals(412, stale.status(), stale.toString());
		Assertions.assertEquals("NETSHOT_VERSION_MISMATCH", textOf(stale.json().get("code")));
		Assertions.assertEquals(404, this.admin.put("/vault-instances/" + TestServer.UNKNOWN_ID, withoutSecret).status());
	}

	@Test
	@DisplayName("PATCH merges the given properties and keeps the secrets")
	void patch() throws Exception {
		long id = this.create(appRole("Main"));
		Answer patched = this.admin.patch("/vault-instances/" + id, object("namespace", "ns", "kvMountPath", "kv"));
		Assertions.assertEquals(200, patched.status(), patched.toString());
		this.assertNoSecret(patched);
		Assertions.assertEquals("ns", textOf(patched.json().get("namespace")));
		Assertions.assertEquals("kv", textOf(patched.json().get("kvMountPath")));
		Assertions.assertEquals("role", textOf(patched.json().get("appRoleId")));
		Assertions.assertEquals(Secret.local(SECRET_ID), stored(id).appRoleSecretId());

		Answer secret = this.admin.patch("/vault-instances/" + id, object("appRoleSecretId", "patched-id"));
		Assertions.assertEquals(200, secret.status(), secret.toString());
		Assertions.assertEquals(Secret.local("patched-id"), stored(id).appRoleSecretId());
		Assertions.assertEquals(400, this.admin.patch("/vault-instances/" + id, object("appRoleSecretId", null)).status());
		Assertions.assertEquals(Secret.local("patched-id"), stored(id).appRoleSecretId());
		Assertions.assertEquals(200, this.admin.patch("/vault-instances/" + id, object("namespace", null)).status());
		Assertions.assertNull(stored(id).namespace());

		Assertions.assertEquals(412, this.admin.patch("/vault-instances/" + id, object("name", "X"), "If-Match", "\"0\"").status());
		Assertions.assertEquals(400, this.admin.patch("/vault-instances/" + id, object("color", "red")).status());
		Assertions.assertEquals(400, this.admin.patch("/vault-instances/" + id, object("type", "OTHER")).status());
		Assertions.assertEquals(404, this.admin.patch("/vault-instances/" + TestServer.UNKNOWN_ID, object("name", "X")).status());
	}

	@Test
	@DisplayName("DELETE: 204, If-Match, 404")
	void delete() throws Exception {
		long id = this.create(appRole("Main"));
		Assertions.assertEquals(412, this.admin.delete("/vault-instances/" + id, "If-Match", "\"4\"").status());
		Assertions.assertEquals(204, this.admin.delete("/vault-instances/" + id, "If-Match", "\"0\"").status());
		Answer again = this.admin.delete("/vault-instances/" + id);
		Assertions.assertEquals(404, again.status());
		Assertions.assertEquals("NETSHOT_VAULT_INSTANCE_NOT_FOUND", textOf(again.json().get("code")));
	}

	@Test
	@DisplayName("Connection tests answer 200 with the outcome")
	void tests() throws Exception {
		long id = this.create(appRole("Main"));
		// Nothing listens on the port: the login fails, which is an outcome
		Answer saved = this.admin.post("/vault-instances/" + id + "/test", null);
		Assertions.assertEquals(200, saved.status(), saved.toString());
		Assertions.assertFalse(boolOf(saved.json().get("success")));
		Assertions.assertFalse(textOf(saved.json().get("message")).isBlank());
		this.assertNoSecret(saved);

		Answer unsaved = this.admin.post("/vault-instances/test", appRole("Not saved"));
		Assertions.assertEquals(200, unsaved.status(), unsaved.toString());
		Assertions.assertFalse(boolOf(unsaved.json().get("success")));
		this.assertNoSecret(unsaved);
		Assertions.assertEquals(1, this.admin.get("/vault-instances").json().get("results").size());

		// An invalid request is an error, a missing instance is a 404
		Assertions.assertEquals(400, this.admin.post("/vault-instances/test", object("name", "x")).status());
		Assertions.assertEquals(400, this.admin.post("/vault-instances/test", object(
			"name", "x",
			"type", "HASHICORP_KV2",
			"baseUrl", "http://v",
			"authMethod", "APPROLE",
			"appRoleId", "r")).status());
		Assertions.assertEquals(404, this.admin.post("/vault-instances/" + TestServer.UNKNOWN_ID + "/test", null).status());
	}

	@Test
	@DisplayName("Authentication and permissions")
	void permissions() throws Exception {
		long id = this.create(appRole("Main", "nonAdminUse", true));
		Assertions.assertEquals(401, new V1Client(this.server, null).get("/vault-instances").status());
		V1Client readOnly = new V1Client(this.server, UiUser.LEVEL_READONLY);
		Assertions.assertEquals(200, readOnly.get("/vault-instances").status());
		Assertions.assertEquals(200, readOnly.get("/vault-instances/" + id).status());
		Assertions.assertEquals(403, readOnly.post("/vault-instances", appRole("Other")).status());
		Assertions.assertEquals(403, readOnly.put("/vault-instances/" + id, appRole("Other")).status());
		Assertions.assertEquals(403, readOnly.patch("/vault-instances/" + id, object("name", "Other")).status());
		Assertions.assertEquals(403, readOnly.delete("/vault-instances/" + id).status());
		Assertions.assertEquals(403, readOnly.post("/vault-instances/" + id + "/test", null).status());
		Assertions.assertEquals(403, readOnly.post("/vault-instances/test", appRole("Other")).status());
	}
}
