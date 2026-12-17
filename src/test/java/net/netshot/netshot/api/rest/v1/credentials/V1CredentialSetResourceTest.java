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
package net.netshot.netshot.api.rest.v1.credentials;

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
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community;
import net.netshot.netshot.feature.credentials.DeviceSshAccount;
import net.netshot.netshot.feature.credentials.DeviceSshKeyAccount;
import net.netshot.netshot.feature.credentials.DeviceSnmpv2cCommunity;
import net.netshot.netshot.platform.database.schema.Tables;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.platform.secret.VaultSecret;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;

/**
 * The credential sets of the v1 API, over HTTP: the secrets are write-only (never in a response, kept when left
 * out, cleared with null).
 */
@ApiTest
@DisplayName("v1 credential sets")
@ResourceLock("DB")
@V1Endpoints({"GET /credential-sets", "GET /credential-sets/{id}", "POST /credential-sets", "PUT /credential-sets/{id}",
	"PATCH /credential-sets/{id}", "DELETE /credential-sets/{id}"})
class V1CredentialSetResourceTest {

	private static final String PASSWORD = "Pa55-w0rd-SECRET";
	private static final String ENABLE = "3nable-SECRET";
	private static final String KEY = "-----BEGIN KEY-----PRIVATE-SECRET";
	private static final String COMMUNITY = "c0mmunity-SECRET";
	private static final String AUTH_KEY = "auth-key-SECRET";
	private static final String PRIV_KEY = "priv-key-SECRET";

	private static final List<String> SECRETS = List.of(PASSWORD, ENABLE, KEY, COMMUNITY, AUTH_KEY, PRIV_KEY, "vaulted-SECRET");

	private TestServer server;
	private V1Client admin;

	@BeforeEach
	void setUp(TestServer testServer) {
		this.server = testServer;
		this.admin = new V1Client(testServer, UiUser.LEVEL_ADMIN);
		TestWiring.get().core().transactions().run(dsl -> {
			dsl.deleteFrom(Tables.DEVICE).execute();
			dsl.deleteFrom(Tables.DEVICE_CREDENTIAL_SET).execute();
			dsl.deleteFrom(Tables.VAULT_INSTANCE).execute();
			dsl.deleteFrom(Tables.DOMAIN).execute();
		});
	}

	private static ObjectNode ssh(String name, Object... extra) {
		ObjectNode body = object("name", name, "type", "SSH", "username", "admin", "password", PASSWORD);
		body.setAll(object(extra));
		return body;
	}

	private long create(JsonNode body) throws Exception {
		Answer answer = this.admin.post("/credential-sets", body);
		Assertions.assertEquals(201, answer.status(), answer.toString());
		this.assertNoSecret(answer);
		return longOf(answer.json().get("id"));
	}

	private void assertNoSecret(Answer answer) {
		for (String secret : SECRETS) {
			Assertions.assertFalse(answer.body().contains(secret), "Secret in the response: " + answer.body());
		}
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

	private long createVault(String name) throws Exception {
		Answer answer = this.admin.post("/vault-instances", object("name", name, "type", "HASHICORP_KV2",
			"baseUrl", "http://127.0.0.1:1", "authMethod", "APPROLE", "appRoleId", "role", "appRoleSecretId", "vaulted-SECRET"));
		Assertions.assertEquals(201, answer.status(), answer.toString());
		return longOf(answer.json().get("id"));
	}

	@Test
	@DisplayName("Create an SSH credential set: 201, flags, no secret in the response")
	void createSsh() throws Exception {
		long domainId = TestDevices.addDomain("Paris", "Paris DC").id();
		Answer answer = this.admin.post("/credential-sets", ssh("Main", "superPassword", ENABLE, "mgmtDomain", domainId));
		Assertions.assertEquals(201, answer.status(), answer.toString());
		this.assertNoSecret(answer);
		JsonNode cs = answer.json();
		long id = longOf(cs.get("id"));
		Assertions.assertEquals("/api/v1/credential-sets/" + id, answer.header("Location"));
		Assertions.assertEquals("\"0\"", answer.header("ETag"));
		Assertions.assertEquals("SSH", textOf(cs.get("type")));
		Assertions.assertEquals("admin", textOf(cs.get("username")));
		Assertions.assertTrue(boolOf(cs.get("hasPassword")));
		Assertions.assertTrue(boolOf(cs.get("hasSuperPassword")));
		Assertions.assertTrue(cs.get("hasPrivateKey").isNull());
		Assertions.assertTrue(cs.get("passwordVault").isNull());
		Assertions.assertEquals(domainId, longOf(cs.get("mgmtDomain").get("id")));
		Assertions.assertFalse(boolOf(cs.get("deviceSpecific")));
		Assertions.assertFalse(cs.has("password"));
		Assertions.assertFalse(cs.has("superPassword"));
		DeviceSshAccount stored = (DeviceSshAccount) TestDevices.findCredentialSet(id);
		Assertions.assertEquals(Secret.local(PASSWORD), stored.password());
		Assertions.assertEquals(Secret.local(ENABLE), stored.superPassword());

		// The domain can also be given as an object, as read
		Answer asObject = this.admin.post("/credential-sets", ssh("Other", "mgmtDomain", object("id", domainId, "name", "x")));
		Assertions.assertEquals(201, asObject.status(), asObject.toString());
		Assertions.assertEquals(domainId, longOf(asObject.json().get("mgmtDomain").get("id")));
		Assertions.assertFalse(boolOf(asObject.json().get("hasSuperPassword")));

		// A read representation can be sent back (read-only properties and has* flags ignored), but misses the secrets
		Answer back = this.admin.post("/credential-sets", ((ObjectNode) answer.json()).put("name", "Copy"));
		Assertions.assertEquals(400, back.status(), back.toString());
		Assertions.assertEquals("password", textOf(back.json().get("errors").get(0).get("field")));
	}

	@Test
	@DisplayName("Create: the secrets each type needs are required, the others are refused")
	void createValidation() throws Exception {
		List<Map.Entry<String, ObjectNode>> invalid = List.of(
			Map.entry("password", object("name", "A", "type", "SSH", "username", "u")),
			Map.entry("username", object("name", "A", "type", "SSH", "password", "p")),
			Map.entry("password", object("name", "A", "type", "TELNET", "username", "u")),
			Map.entry("password", object("name", "A", "type", "HTTP", "username", "u")),
			Map.entry("privateKey", object("name", "A", "type", "SSH_KEY", "username", "u")),
			Map.entry("community", object("name", "A", "type", "SNMP_V2C")),
			Map.entry("community", object("name", "A", "type", "SNMP_V1")),
			Map.entry("authKey", object("name", "A", "type", "SNMP_V3", "username", "u", "authType", "SHA")),
			Map.entry("privKey", object("name", "A", "type", "SNMP_V3", "username", "u", "authType", "SHA", "authKey", "k", "privType", "AES128")),
			Map.entry("privType", object("name", "A", "type", "SNMP_V3", "username", "u", "privType", "AES128", "privKey", "k")),
			Map.entry("password", object("name", "A", "type", "SNMP_V2C", "community", "c", "password", "p")),
			Map.entry("authType", object("name", "A", "type", "SSH", "username", "u", "password", "p", "authType", "SHA")),
			Map.entry("type", object("name", "A", "type", "FOO")),
			Map.entry("mgmtDomain", object("name", "A", "type", "SSH", "username", "u", "password", "p", "mgmtDomain", 987654)),
			Map.entry("mgmtDomain", object("name", "A", "type", "SSH", "username", "u", "password", "p", "mgmtDomain", "abc")),
			Map.entry("password", object(
				"name", "A",
				"type", "SSH",
				"username", "u",
				"password", "p",
				"passwordVault", object("vaultInstance", 1, "path", "a/b"))),
			Map.entry("passwordVault", object(
				"name", "A",
				"type", "SSH",
				"username", "u",
				"passwordVault", object("vaultInstance", 987654, "path", "a/b"))),
			Map.entry("name", object("type", "SSH", "username", "u", "password", "p")),
			Map.entry("color", object("name", "A", "type", "SSH", "username", "u", "password", "p", "color", "red")));
		for (Map.Entry<String, ObjectNode> test : invalid) {
			Answer answer = this.admin.post("/credential-sets", test.getValue());
			Assertions.assertEquals(400, answer.status(), test + " -> " + answer);
			Assertions.assertEquals(test.getKey(), textOf(answer.json().get("errors").get(0).get("field")), test + " -> " + answer);
		}
		Assertions.assertEquals(0, this.admin.get("/credential-sets").json().get("results").size());

		// Every type can be created
		for (ObjectNode body : List.of(
			object("name", "T", "type", "TELNET", "username", "u", "password", PASSWORD),
			object("name", "H", "type", "HTTP", "username", "u", "password", PASSWORD),
			object("name", "K", "type", "SSH_KEY", "username", "u", "privateKey", KEY),
			object("name", "S1", "type", "SNMP_V1", "community", COMMUNITY),
			object("name", "S2", "type", "SNMP_V2C", "community", COMMUNITY),
			object(
				"name", "S3",
				"type", "SNMP_V3",
				"username", "u",
				"authType", "SHA",
				"authKey", AUTH_KEY,
				"privType", "AES128",
				"privKey", PRIV_KEY),
			object("name", "S3none", "type", "SNMP_V3", "username", "u"))) {
			this.create(body);
		}
		Answer duplicate = this.admin.post("/credential-sets", ssh("T"));
		Assertions.assertEquals(409, duplicate.status(), duplicate.toString());
		Assertions.assertEquals("NETSHOT_DUPLICATE_CREDENTIALS", textOf(duplicate.json().get("code")));
	}

	@Test
	@DisplayName("List: brief view, filters, search, sort, device specific")
	void list() throws Exception {
		long domainId = TestDevices.addDomain("Paris", null).id();
		long ssh1 = this.create(ssh("Alpha SSH", "mgmtDomain", domainId));
		this.create(ssh("Beta SSH"));
		this.create(object("name", "Gamma SNMP", "type", "SNMP_V2C", "community", COMMUNITY));
		TestDevices.addCredentialSet(DeviceSshAccount.builder().name("DEVICESPECIFIC-1").deviceSpecific(true)
			.username(Secret.local("specific-user")).password(Secret.local("x")).build());

		Answer all = this.admin.get("/credential-sets");
		Assertions.assertEquals(200, all.status(), all.toString());
		this.assertNoSecret(all);
		Assertions.assertEquals(List.of("Alpha SSH", "Beta SSH", "Gamma SNMP"), values(all.json(), "name"));
		Assertions.assertEquals(Set.of("id", "url", "display", "name", "type"), names(all.json().get("results").get(0)));
		Assertions.assertEquals(3, all.json().get("results").size());

		Assertions.assertEquals(List.of("DEVICESPECIFIC-1"), values(this.admin.get("/credential-sets?deviceSpecific=true").json(), "name"));
		Assertions.assertEquals(3, this.admin.get("/credential-sets?deviceSpecific=false").json().get("results").size());
		Assertions.assertEquals(List.of("Alpha SSH", "Beta SSH"), values(this.admin.get("/credential-sets?type=SSH").json(), "name"));
		Assertions.assertEquals(List.of("Gamma SNMP"), values(this.admin.get("/credential-sets?type=SNMP_V2C").json(), "name"));
		Assertions.assertEquals(List.of("Gamma SNMP"), values(this.admin.get("/credential-sets?type__n=SSH").json(), "name"));
		Assertions.assertEquals(List.of("Alpha SSH"), values(this.admin.get("/credential-sets?mgmtDomain=" + domainId).json(), "name"));
		Assertions.assertEquals(List.of("Beta SSH", "Gamma SNMP"),
			values(this.admin.get("/credential-sets?mgmtDomain__empty=true").json(), "name"));
		Assertions.assertEquals(List.of("Alpha SSH", "Beta SSH"), values(this.admin.get("/credential-sets?name__ic=ssh").json(), "name"));
		Assertions.assertEquals(List.of("Beta SSH"), values(this.admin.get("/credential-sets?q=beta").json(), "name"));
		Assertions.assertEquals(List.of("Gamma SNMP", "Beta SSH", "Alpha SSH"), values(this.admin.get("/credential-sets?sort=-name").json(), "name"));
		Assertions.assertEquals(List.of("SNMP_V2C", "SSH", "SSH"), values(this.admin.get("/credential-sets?sort=type").json(), "type"));
		for (String query : List.of("type=FOO", "password=x", "sort=password", "deviceSpecific__ic=x", "mgmtDomain=abc")) {
			Assertions.assertEquals(400, this.admin.get("/credential-sets?" + query).status(), query);
		}

		JsonNode full = this.admin.get("/credential-sets?view=full&name=Alpha%20SSH").json().get("results").get(0);
		Assertions.assertEquals(Set.of("id", "url", "display", "revision", "changeDate", "name", "type", "mgmtDomain", "deviceSpecific",
			"username", "usernameVault", "hasPassword", "passwordVault", "hasSuperPassword", "superPasswordVault", "hasPrivateKey",
			"privateKeyVault", "hasCommunity", "communityVault", "authType", "hasAuthKey", "authKeyVault", "privType", "hasPrivKey",
			"privKeyVault"), names(full));
		Assertions.assertEquals(Set.of("id", "url", "display", "name", "description"), names(full.get("mgmtDomain")));

		Answer get = this.admin.get("/credential-sets/" + ssh1);
		Assertions.assertEquals(200, get.status());
		Assertions.assertEquals("\"0\"", get.header("ETag"));
		this.assertNoSecret(get);
		Answer missing = this.admin.get("/credential-sets/" + TestServer.UNKNOWN_ID);
		Assertions.assertEquals(404, missing.status());
		Assertions.assertEquals("NETSHOT_CREDENTIALS_NOT_FOUND", textOf(missing.json().get("code")));
	}

	@Test
	@DisplayName("PUT without the secrets keeps them, null clears the optional ones")
	void replace() throws Exception {
		long id = this.create(object(
			"name", "Main",
			"type", "SSH_KEY",
			"username", "admin",
			"privateKey", KEY,
			"password", PASSWORD,
			"superPassword", ENABLE));

		Answer renamed = this.admin.put("/credential-sets/" + id, object("name", "Renamed", "type", "SSH_KEY"), "If-Match", "\"0\"");
		Assertions.assertEquals(200, renamed.status(), renamed.toString());
		this.assertNoSecret(renamed);
		Assertions.assertEquals("Renamed", textOf(renamed.json().get("name")));
		Assertions.assertEquals(1, intOf(renamed.json().get("revision")));
		Assertions.assertEquals("\"1\"", renamed.header("ETag"));
		DeviceSshKeyAccount stored = (DeviceSshKeyAccount) TestDevices.findCredentialSet(id);
		Assertions.assertEquals(Secret.local("admin"), stored.username());
		Assertions.assertEquals(Secret.local(KEY), stored.privateKey());
		Assertions.assertEquals(Secret.local(PASSWORD), stored.password());
		Assertions.assertEquals(Secret.local(ENABLE), stored.superPassword());

		// A new value replaces the stored one
		Assertions.assertEquals(200, this.admin.put("/credential-sets/" + id,
			object("name", "Renamed", "type", "SSH_KEY", "superPassword", "new-enable")).status());
		Assertions.assertEquals(Secret.local("new-enable"), ((DeviceSshKeyAccount) TestDevices.findCredentialSet(id)).superPassword());

		// null clears the optional secrets
		Answer cleared = this.admin.put("/credential-sets/" + id,
			object("name", "Renamed", "type", "SSH_KEY", "superPassword", null, "password", null));
		Assertions.assertEquals(200, cleared.status(), cleared.toString());
		Assertions.assertFalse(boolOf(cleared.json().get("hasSuperPassword")));
		Assertions.assertFalse(boolOf(cleared.json().get("hasPassword")));
		Assertions.assertTrue(boolOf(cleared.json().get("hasPrivateKey")));
		stored = (DeviceSshKeyAccount) TestDevices.findCredentialSet(id);
		Assertions.assertNull(stored.superPassword());
		Assertions.assertNull(stored.password());
		Assertions.assertEquals(Secret.local(KEY), stored.privateKey());

		// ... but not the required ones
		Answer required = this.admin.put("/credential-sets/" + id, object("name", "Renamed", "type", "SSH_KEY", "privateKey", null));
		Assertions.assertEquals(400, required.status(), required.toString());
		Assertions.assertEquals("privateKey", textOf(required.json().get("errors").get(0).get("field")));
		Assertions.assertEquals(Secret.local(KEY), ((DeviceSshKeyAccount) TestDevices.findCredentialSet(id)).privateKey());

		// The type can't change, nor the type be unknown
		Answer type = this.admin.put("/credential-sets/" + id, ssh("Renamed"));
		Assertions.assertEquals(400, type.status(), type.toString());
		Assertions.assertEquals("NETSHOT_INVALID_CREDENTIALS_TYPE", textOf(type.json().get("code")));
		Assertions.assertEquals(404, this.admin.put("/credential-sets/" + TestServer.UNKNOWN_ID, ssh("X")).status());

		// If-Match
		Answer stale = this.admin.put("/credential-sets/" + id, object("name", "Late", "type", "SSH_KEY"), "If-Match", "\"0\"");
		Assertions.assertEquals(412, stale.status(), stale.toString());
		Assertions.assertEquals("NETSHOT_VERSION_MISMATCH", textOf(stale.json().get("code")));
		Assertions.assertEquals("Renamed", TestDevices.findCredentialSet(id).name());
	}

	@Test
	@DisplayName("SNMPv3: dropping a protocol drops its key")
	void snmpV3() throws Exception {
		long id = this.create(object(
			"name", "S3",
			"type", "SNMP_V3",
			"username", "u",
			"authType", "SHA",
			"authKey", AUTH_KEY,
			"privType", "AES128",
			"privKey", PRIV_KEY));
		Answer answer = this.admin.get("/credential-sets/" + id);
		Assertions.assertEquals("SHA", textOf(answer.json().get("authType")));
		Assertions.assertTrue(boolOf(answer.json().get("hasAuthKey")));
		Assertions.assertTrue(boolOf(answer.json().get("hasPrivKey")));
		Assertions.assertTrue(answer.json().get("hasCommunity").isNull());

		Answer patched = this.admin.patch("/credential-sets/" + id, object("privType", "NONE"));
		Assertions.assertEquals(200, patched.status(), patched.toString());
		Assertions.assertFalse(boolOf(patched.json().get("hasPrivKey")));
		Assertions.assertTrue(boolOf(patched.json().get("hasAuthKey")));
		DeviceSnmpv3Community stored = (DeviceSnmpv3Community) TestDevices.findCredentialSet(id);
		Assertions.assertEquals(Secret.local(AUTH_KEY), stored.authKey());
		Assertions.assertNull(stored.privKey());

		Answer bad = this.admin.patch("/credential-sets/" + id, object("authType", "NONE", "privType", "AES128", "privKey", "k"));
		Assertions.assertEquals(400, bad.status(), bad.toString());
	}

	@Test
	@DisplayName("PATCH merges, keeps the secrets, and replaces a Vault location by a value")
	void patch() throws Exception {
		long domainId = TestDevices.addDomain("Paris", null).id();
		long id = this.create(ssh("Main", "superPassword", ENABLE, "mgmtDomain", domainId));

		Answer renamed = this.admin.patch("/credential-sets/" + id, object("name", "Patched", "username", "root"));
		Assertions.assertEquals(200, renamed.status(), renamed.toString());
		this.assertNoSecret(renamed);
		Assertions.assertEquals("Patched", textOf(renamed.json().get("name")));
		Assertions.assertEquals("root", textOf(renamed.json().get("username")));
		Assertions.assertEquals(domainId, longOf(renamed.json().get("mgmtDomain").get("id")));
		DeviceSshAccount stored = (DeviceSshAccount) TestDevices.findCredentialSet(id);
		Assertions.assertEquals(Secret.local(PASSWORD), stored.password());
		Assertions.assertEquals(Secret.local(ENABLE), stored.superPassword());

		// The domain: another one, then none
		long otherDomain = TestDevices.addDomain("Lyon", null).id();
		Assertions.assertEquals(otherDomain, longOf(this.admin.patch("/credential-sets/" + id, object("mgmtDomain", object("id", otherDomain)))
			.json().get("mgmtDomain").get("id")));
		Assertions.assertTrue(this.admin.patch("/credential-sets/" + id, object("mgmtDomain", null)).json().get("mgmtDomain").isNull());

		// A secret set to null is cleared (optional only)
		Answer cleared = this.admin.patch("/credential-sets/" + id, object("superPassword", null));
		Assertions.assertEquals(200, cleared.status(), cleared.toString());
		Assertions.assertFalse(boolOf(cleared.json().get("hasSuperPassword")));
		Assertions.assertNull(((DeviceSshAccount) TestDevices.findCredentialSet(id)).superPassword());
		Assertions.assertEquals(400, this.admin.patch("/credential-sets/" + id, object("password", null)).status());
		Assertions.assertEquals(Secret.local(PASSWORD), ((DeviceSshAccount) TestDevices.findCredentialSet(id)).password());

		// Vault locations
		long vaultId = this.createVault("Vault");
		Answer vaulted = this.admin.patch("/credential-sets/" + id,
			object("passwordVault", object("vaultInstance", vaultId, "path", "app/creds/password")));
		Assertions.assertEquals(200, vaulted.status(), vaulted.toString());
		Assertions.assertTrue(boolOf(vaulted.json().get("hasPassword")));
		Assertions.assertEquals(vaultId, longOf(vaulted.json().get("passwordVault").get("vaultInstance").get("id")));
		Assertions.assertEquals("Vault", textOf(vaulted.json().get("passwordVault").get("vaultInstance").get("name")));
		Assertions.assertEquals("app/creds/password", textOf(vaulted.json().get("passwordVault").get("path")));
		stored = (DeviceSshAccount) TestDevices.findCredentialSet(id);
		Assertions.assertInstanceOf(VaultSecret.class, stored.password(), "the local value is dropped");
		Assertions.assertEquals(vaultId, Secret.vaultInstanceId(stored.password()));

		// A path which could designate another secret is refused
		for (String path : List.of("app/../admin/password", "app/%2e%2e/admin/password", "app//creds/password", "app/creds?x/password", "password")) {
			Answer unsafe = this.admin.patch("/credential-sets/" + id,
				object("passwordVault", object("vaultInstance", vaultId, "path", path)));
			Assertions.assertEquals(400, unsafe.status(), path + " -> " + unsafe);
			Assertions.assertEquals("passwordVault", textOf(unsafe.json().get("errors").get(0).get("field")), path + " -> " + unsafe);
		}
		Assertions.assertEquals("app/creds/password", Secret.vaultPath(((DeviceSshAccount) TestDevices.findCredentialSet(id)).password()));

		// Unrelated changes keep the Vault location; a value replaces it
		Assertions.assertEquals(200, this.admin.patch("/credential-sets/" + id, object("name", "Still vaulted")).status());
		Assertions.assertEquals(vaultId, Secret.vaultInstanceId(((DeviceSshAccount) TestDevices.findCredentialSet(id)).password()));
		Assertions.assertEquals(200, this.admin.put("/credential-sets/" + id,
			object("name", "Still vaulted", "type", "SSH", "passwordVault", object("vaultInstance", object("id", vaultId), "path", "a/b")))
			.status());
		Assertions.assertEquals("a/b", Secret.vaultPath(((DeviceSshAccount) TestDevices.findCredentialSet(id)).password()));
		Answer local = this.admin.patch("/credential-sets/" + id, object("password", PASSWORD));
		Assertions.assertEquals(200, local.status(), local.toString());
		Assertions.assertTrue(local.json().get("passwordVault").isNull());
		stored = (DeviceSshAccount) TestDevices.findCredentialSet(id);
		Assertions.assertEquals(Secret.local(PASSWORD), stored.password());
		Assertions.assertNull(Secret.vaultInstanceId(stored.password()));

		// The Vault instance is referenced: it can't be deleted
		Assertions.assertEquals(200, this.admin.patch("/credential-sets/" + id,
			object("usernameVault", object("vaultInstance", vaultId, "path", "app/creds/username"))).status());
		Answer inUse = this.admin.delete("/vault-instances/" + vaultId);
		Assertions.assertEquals(409, inUse.status(), inUse.toString());
		Assertions.assertEquals("NETSHOT_VAULT_INSTANCE_IN_USE", textOf(inUse.json().get("code")));

		// If-Match, bad patches
		Assertions.assertEquals(412, this.admin.patch("/credential-sets/" + id, object("name", "X"), "If-Match", "\"0\"").status());
		Assertions.assertEquals(400, this.admin.patch("/credential-sets/" + id, object("color", "red")).status());
		Assertions.assertEquals(400, this.admin.patch("/credential-sets/" + id, object("type", "TELNET")).status());
		Assertions.assertEquals(400, this.admin.patch("/credential-sets/" + id, object(
			"password", "x",
			"passwordVault", object("vaultInstance", vaultId, "path", "a"))).status());
		Assertions.assertEquals(404, this.admin.patch("/credential-sets/" + TestServer.UNKNOWN_ID, object("name", "X")).status());
	}

	@Test
	@DisplayName("A user who can't see a Vault instance only gets its name from a credential set")
	void hiddenVaultInstance() throws Exception {
		long vaultId = this.createVault("Hidden");
		long id = this.create(object("name", "Vaulted", "type", "SSH", "username", "a",
			"passwordVault", object("vaultInstance", vaultId, "path", "app/a")));
		V1Client reader = new V1Client(this.server, UiUser.LEVEL_EXECUTEREADWRITE);
		String expanded = "/credential-sets/%d?expand=passwordVault.vaultInstance".formatted(id);
		for (String path : List.of("/credential-sets/" + id, expanded)) {
			Answer hidden = reader.get(path);
			JsonNode instance = hidden.json().get("passwordVault").get("vaultInstance");
			Assertions.assertEquals("Hidden", textOf(instance.get("name")), hidden.toString());
			Assertions.assertEquals(vaultId, longOf(instance.get("id")));
			Assertions.assertFalse(hidden.body().contains("127.0.0.1"), hidden.toString());
			Assertions.assertFalse(hidden.body().contains("approle"), hidden.toString());
		}
		Assertions.assertEquals(Set.of("id", "url", "display", "name", "type"),
			names(this.admin.get("/credential-sets/" + id).json().get("passwordVault").get("vaultInstance")));
		JsonNode instance = reader.get(expanded).json().get("passwordVault").get("vaultInstance");
		Assertions.assertTrue(instance.get("baseUrl").isNull(), instance.toString());
		Assertions.assertTrue(instance.get("authMethod").isNull(), instance.toString());
		Assertions.assertEquals("http://127.0.0.1:1",
			textOf(this.admin.get(expanded).json().get("passwordVault").get("vaultInstance").get("baseUrl")));
		Assertions.assertEquals(200, this.admin.patch("/vault-instances/" + vaultId, object("nonAdminUse", true)).status());
		Assertions.assertEquals("http://127.0.0.1:1", textOf(reader.get(expanded).json()
			.get("passwordVault").get("vaultInstance").get("baseUrl")));
	}

	@Test
	@DisplayName("DELETE: 204, If-Match, 404, device-specific refused")
	void delete() throws Exception {
		long id = this.create(ssh("Main"));
		Assertions.assertEquals(412, this.admin.delete("/credential-sets/" + id, "If-Match", "\"3\"").status());
		Assertions.assertEquals(204, this.admin.delete("/credential-sets/" + id, "If-Match", "\"0\"").status());
		Answer again = this.admin.delete("/credential-sets/" + id);
		Assertions.assertEquals(404, again.status());
		Assertions.assertEquals("NETSHOT_CREDENTIALS_NOT_FOUND", textOf(again.json().get("code")));

		long specific = TestDevices.addCredentialSet(DeviceSshAccount.builder().name("DEVICESPECIFIC-2").deviceSpecific(true)
			.username(Secret.local("u")).password(Secret.local(PASSWORD)).build()).id();
		Answer read = this.admin.get("/credential-sets/" + specific);
		Assertions.assertEquals(200, read.status(), read.toString());
		Assertions.assertTrue(boolOf(read.json().get("deviceSpecific")));
		Assertions.assertTrue(read.json().get("url").isNull());
		this.assertNoSecret(read);
		Assertions.assertEquals(409, this.admin.delete("/credential-sets/" + specific).status());
		Assertions.assertEquals(409, this.admin.put("/credential-sets/" + specific, ssh("X")).status());
		Assertions.assertNotNull(TestDevices.findCredentialSet(specific));
	}

	@Test
	@DisplayName("Selection of fields never gives a secret")
	void selection() throws Exception {
		DeviceSnmpv2cCommunity community = (DeviceSnmpv2cCommunity) TestDevices.addCredentialSet(DeviceSnmpv2cCommunity.builder()
			.name("Existing").community(Secret.local(COMMUNITY)).build());
		Answer answer = this.admin.get("/credential-sets/" + community.id() + "?fields=name,hasCommunity");
		Assertions.assertEquals(Set.of("id", "name", "hasCommunity"), names(answer.json()));
		this.assertNoSecret(answer);
		Assertions.assertEquals(400, this.admin.get("/credential-sets/" + community.id() + "?fields=community").status());
	}

	@Test
	@DisplayName("Authentication and permissions")
	void permissions() throws Exception {
		long id = this.create(ssh("Main"));
		Assertions.assertEquals(401, new V1Client(this.server, null).get("/credential-sets").status());
		V1Client readOnly = new V1Client(this.server, UiUser.LEVEL_READONLY);
		Assertions.assertEquals(200, readOnly.get("/credential-sets").status());
		Assertions.assertEquals(200, readOnly.get("/credential-sets/" + id).status());
		Assertions.assertEquals(403, readOnly.post("/credential-sets", ssh("Other")).status());
		Assertions.assertEquals(403, readOnly.put("/credential-sets/" + id, ssh("Other")).status());
		Assertions.assertEquals(403, readOnly.patch("/credential-sets/" + id, object("name", "Other")).status());
		Assertions.assertEquals(403, readOnly.delete("/credential-sets/" + id).status());
		V1Client operator = new V1Client(this.server, UiUser.LEVEL_EXECUTEREADWRITE);
		Assertions.assertEquals(403, operator.post("/credential-sets", ssh("Other")).status());
	}
}
