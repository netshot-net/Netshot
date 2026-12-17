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
package net.netshot.netshot.api.rest.v1.device;

import static net.netshot.netshot.testing.api.v1.V1Json.array;
import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.intOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.util.List;
import java.util.Set;

import org.apache.sshd.common.config.keys.KeyUtils;
import org.apache.sshd.common.config.keys.PublicKeyEntry;
import org.apache.sshd.common.keyprovider.KeyPairProvider;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.feature.credentials.DeviceSnmpv2cCommunity;
import net.netshot.netshot.feature.credentials.DeviceSshAccount;
import net.netshot.netshot.feature.credentials.DeviceTelnetAccount;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.feature.inventory.device.DeviceAccess;
import net.netshot.netshot.feature.inventory.device.DeviceAccess.SshHostKeyVerification;
import net.netshot.netshot.feature.task.Task;
import net.netshot.netshot.feature.task.type.DiscoverDeviceTypeTask;
import net.netshot.netshot.feature.task.type.TakeSnapshotTask;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.platform.secret.VaultSecret;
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
 * The writes on the devices of the v1 API, over HTTP: adding a device, replacing and patching it, deleting it.
 */
@ApiTest
@V1Endpoints({
	"POST /devices",
	"PUT /devices/{id}",
	"PATCH /devices/{id}",
	"GET /devices/{id}",
	"DELETE /devices/{id}"
})
@DisplayName("v1 device writes")
@ResourceLock("DB")
class V1DeviceWriteResourceTest {

	private V1Client admin;
	private Domain paris;
	private Domain lyon;
	private Device router1;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer server) throws Exception {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
		TestDevices.deleteAll();
		TestWiring.get().core().transactions().run(dsl -> dsl.execute("truncate table task cascade"));
		this.paris = TestDevices.addDomain("Paris-" + System.nanoTime(), "Paris DC");
		this.lyon = TestDevices.addDomain("Lyon-" + System.nanoTime(), "Lyon DC");
		this.router1 = TestDevices.add(FakeDeviceFactory.getFakeCiscoIosDevice(this.paris, null, 1));
	}

	private ObjectNode creation(Object... extra) {
		ObjectNode body = object("mgmtAddress", "10.99.0.1", "mgmtDomain", this.paris.id(), "driver", "CiscoIOS12");
		body.setAll(object(extra));
		return body;
	}

	private Device storedDevice(Answer accepted) {
		return TestDevices.find(longOf(accepted.json().get("device").get("id")));
	}

	@Test
	@DisplayName("Add with a driver: 202, Location, task, device stored with its accesses and specific credentials")
	void addWithDriver() throws Exception {
		Answer answer = this.admin.post("/devices", this.creation("comments", "New device", "tags", array("lab", "edge"), "accesses", array(
			object("accessName", "ssh", "port", 2222, "specificCredentialSet", object("type", "SSH", "username", "u", "password", "p")))));
		Assertions.assertEquals(202, answer.status(), answer.toString());
		JsonNode task = answer.json();
		Assertions.assertEquals("/api/v1/tasks/" + longOf(task.get("id")), answer.header("Location"));
		Assertions.assertEquals("TAKE_SNAPSHOT", textOf(task.get("type")));
		Device device = this.storedDevice(answer);
		Assertions.assertEquals("10.99.0.1", device.mgmtAddress());
		Assertions.assertEquals("New device", device.comments());
		Assertions.assertEquals(Set.of("edge", "lab"), device.tags());
		Assertions.assertEquals(this.paris.id(), device.mgmtDomain().id());
		DeviceAccess ssh = device.getDeviceAccess("ssh");
		Assertions.assertEquals(2222, ssh.port());
		DeviceSshAccount specific = (DeviceSshAccount) ssh.specificCredentialSet();
		Assertions.assertTrue(specific.deviceSpecific());
		Assertions.assertEquals(Secret.local("u"), specific.username());
		Assertions.assertEquals(Secret.local("p"), specific.password());
		// The task is stored, and the secrets are never returned
		Assertions.assertNotNull(TestTasks.find(longOf(task.get("id"))));
		Answer got = this.admin.get("/devices/" + device.id());
		Assertions.assertFalse(got.body().contains("\"p\""), got.body());
		Assertions.assertTrue(boolOf(got.json().get("accesses").get(0).get("specificCredentialSet").get("hasPassword")));
	}

	@Test
	@DisplayName("The Vault instances the credentials of the accesses read from are references with their name")
	void vaultReferences(TestServer server) throws Exception {
		String vaultName = "Vault-" + System.nanoTime();
		Answer vault = this.admin.post("/vault-instances", object(
			"name", vaultName,
			"type", "HASHICORP_KV2",
			"baseUrl", "http://127.0.0.1:1",
			"authMethod", "APPROLE",
			"appRoleId", "role",
			"appRoleSecretId", "s"));
		Assertions.assertEquals(201, vault.status(), vault.toString());
		long vaultId = longOf(vault.json().get("id"));
		Answer global = this.admin.post("/credential-sets", object(
			"name", "Global-" + System.nanoTime(),
			"type", "TELNET",
			"username", "g",
			"passwordVault", object("vaultInstance", vaultId, "path", "app/global")));
		Assertions.assertEquals(201, global.status(), global.toString());
		ObjectNode accesses = object(
			"accesses", array(
				object(
					"accessName", "ssh",
					"specificCredentialSet", object(
						"type", "SSH",
						"username", "u",
						"passwordVault", object("vaultInstance", vaultId, "path", "app/s"))),
				object("accessName", "telnet", "globalCredentialSet", longOf(global.json().get("id")))));
		// The instance doesn't allow the non-admin use (default): it can't be used in the specific credentials, even by an administrator
		Answer refused = this.admin.patch("/devices/" + this.router1.id(), accesses);
		Assertions.assertEquals(400, refused.status(), refused.toString());
		Assertions.assertTrue(refused.toString().contains("device-specific credentials"), refused.toString());
		Assertions.assertEquals(200, this.admin.patch("/vault-instances/" + vaultId, object("nonAdminUse", true)).status());
		Answer patched = this.admin.patch("/devices/" + this.router1.id(), accesses);
		Assertions.assertEquals(200, patched.status(), patched.toString());

		JsonNode read = this.admin.get("/devices/" + this.router1.id()).json();
		JsonNode instance = read.get("accesses").get(0).get("specificCredentialSet").get("passwordVault").get("vaultInstance");
		Assertions.assertEquals(vaultId, longOf(instance.get("id")));
		// The stored references are device-level ones for the specific credentials, global ones for the global credential set
		VaultSecret specific = (VaultSecret) ((DeviceSshAccount) TestDevices.findCredentialSet(
			longOf(read.get("accesses").get(0).get("specificCredentialSet").get("id")))).password();
		Assertions.assertTrue(specific.deviceLevel());
		Assertions.assertFalse(((VaultSecret) ((DeviceTelnetAccount) TestDevices.findCredentialSet(longOf(global.json().get("id"))))
			.password()).deviceLevel());
		Assertions.assertEquals(vaultName, textOf(instance.get("display")), instance.toString());
		JsonNode listed = this.admin.get("/devices?fields=accesses&expand=accesses.globalCredentialSet&id=" + this.router1.id()).json()
			.get("results").get(0);
		Assertions.assertEquals(vaultName, textOf(listed.get("accesses").get(0).get("specificCredentialSet").get("passwordVault")
			.get("vaultInstance").get("display")), listed.toString());
		Assertions.assertEquals(vaultName, textOf(listed.get("accesses").get(1).get("globalCredentialSet").get("passwordVault")
			.get("vaultInstance").get("display")), listed.toString());
		// Once the instance doesn't allow the non-admin use anymore, the other users only get its name
		Assertions.assertEquals(200, this.admin.patch("/vault-instances/" + vaultId, object("nonAdminUse", false)).status());
		Answer hidden = new V1Client(server, UiUser.LEVEL_READONLY).get("/devices/%d?expand=accesses.globalCredentialSet".formatted(this.router1.id()));
		Assertions.assertTrue(hidden.body().contains(vaultName), hidden.toString());
		Assertions.assertFalse(hidden.body().contains("http://127.0.0.1:1"), hidden.toString());
		Task task = TestTasks.add(TakeSnapshotTask.of(this.router1, "Vault", "alice", false, false, false), Task.Status.SUCCESS);
		JsonNode expanded = this.admin.get("/tasks/%d?expand=device&fields=device".formatted(task.id())).json();
		Assertions.assertEquals(vaultName, textOf(expanded.get("device").get("accesses").get(0).get("specificCredentialSet").get("passwordVault")
			.get("vaultInstance").get("display")), expanded.toString());
	}

	@Test
	@DisplayName("Add with driver options and a global credential set")
	void addWithOptionsAndGlobalCredentials() throws Exception {
		DeviceSshAccount global = (DeviceSshAccount) TestDevices.addCredentialSet(DeviceSshAccount.builder().name("Global-" + System.nanoTime())
			.username(Secret.local("g")).password(Secret.local("gp")).build());
		Answer answer = this.admin.post("/devices", object(
			"mgmtAddress", "10.99.0.2",
			"mgmtDomain", this.paris.id(),
			"driver", object("name", "CheckpointGaia"),
			"options", object("fullBackup", false),
			"accesses", array(object("accessName", "ssh", "globalCredentialSet", global.id()))));
		Assertions.assertEquals(202, answer.status(), answer.toString());
		Device device = this.storedDevice(answer);
		Assertions.assertEquals(Boolean.FALSE, device.options().get("fullBackup"));
		Assertions.assertEquals(global.id(), device.getDeviceAccess("ssh").globalCredentialSet().id());
		Answer badOption = this.admin.post("/devices", object(
			"mgmtAddress", "10.99.0.3",
			"mgmtDomain", this.paris.id(),
			"driver", "CheckpointGaia",
			"options", object("nothing", 1)));
		Assertions.assertEquals(400, badOption.status(), badOption.toString());
		Assertions.assertEquals(400, this.admin.post("/devices", object(
			"mgmtAddress", "10.99.0.3",
			"mgmtDomain", this.paris.id(),
			"driver", "CiscoIOS12",
			"accesses", array(object("accessName", "ssh", "globalCredentialSet", TestServer.UNKNOWN_ID)))).status());
	}

	@Test
	@DisplayName("Add without a driver: a discovery task, which needs an SNMP community")
	void addWithAutoDiscovery() throws Exception {
		ObjectNode body = object("mgmtAddress", "10.99.0.4", "mgmtDomain", this.paris.id(), "comments", "Found", "tags", array("auto"));
		Answer noCommunity = this.admin.post("/devices", body);
		Assertions.assertEquals(400, noCommunity.status(), noCommunity.toString());
		Assertions.assertEquals("NETSHOT_INVALID_CREDENTIALS", textOf(noCommunity.json().get("code")));
		TestDevices.addCredentialSet(DeviceSnmpv2cCommunity.builder().name("Public-" + System.nanoTime()).community(Secret.local("public")).build());
		Answer answer = this.admin.post("/devices", body);
		Assertions.assertEquals(202, answer.status(), answer.toString());
		JsonNode task = answer.json();
		Assertions.assertEquals("DISCOVER_DEVICE_TYPE", textOf(task.get("type")));
		Assertions.assertEquals("/api/v1/tasks/" + longOf(task.get("id")), answer.header("Location"));
		Assertions.assertEquals("10.99.0.4", textOf(task.get("parameters").get("deviceAddress")));
		Task stored = TestTasks.find(longOf(task.get("id")));
		DiscoverDeviceTypeTask spec = (DiscoverDeviceTypeTask) stored.spec();
		Assertions.assertEquals(this.paris.id(), spec.domainId());
		Assertions.assertEquals(List.of("auto"), spec.deviceTags());
		// Neither accesses nor options without a driver
		Assertions.assertEquals(400, this.admin.post("/devices", object(
			"mgmtAddress", "10.99.0.5",
			"mgmtDomain", this.paris.id(),
			"accesses", array(object("accessName", "ssh")))).status());
		Assertions.assertEquals(400, this.admin.post("/devices", object(
			"mgmtAddress", "10.99.0.5",
			"mgmtDomain", this.paris.id(),
			"options", object("fullBackup", true))).status());
	}

	@Test
	@DisplayName("Add: validation errors")
	void addValidation() throws Exception {
		Answer unknownDomain = this.admin.post("/devices", object(
			"mgmtAddress", "10.99.0.1",
			"mgmtDomain", TestServer.UNKNOWN_ID,
			"driver", "CiscoIOS12"));
		Assertions.assertEquals(400, unknownDomain.status(), unknownDomain.toString());
		Assertions.assertEquals("NETSHOT_INVALID_DOMAIN", textOf(unknownDomain.json().get("code")));
		Answer badAddress = this.admin.post("/devices", object(
			"mgmtAddress", "not an address!",
			"mgmtDomain", this.paris.id(),
			"driver", "CiscoIOS12"));
		Assertions.assertEquals(400, badAddress.status(), badAddress.toString());
		Assertions.assertEquals("NETSHOT_MALFORMED_IP_ADDRESS", textOf(badAddress.json().get("code")));
		Assertions.assertEquals(400, this.admin.post("/devices", object(
			"mgmtAddress", "224.0.0.1",
			"mgmtDomain", this.paris.id(),
			"driver", "CiscoIOS12")).status());
		Assertions.assertEquals(400, this.admin.post("/devices", object("mgmtDomain", this.paris.id(), "driver", "CiscoIOS12")).status());
		Assertions.assertEquals(400, this.admin.post("/devices", object("mgmtAddress", "10.99.0.1", "driver", "CiscoIOS12")).status());
		Assertions.assertEquals(400, this.admin.post("/devices", object(
			"mgmtAddress", "10.99.0.1",
			"mgmtDomain", null,
			"driver", "CiscoIOS12")).status());
		Answer unknownDriver = this.admin.post("/devices", object("mgmtAddress", "10.99.0.1", "mgmtDomain", this.paris.id(), "driver", "Nothing"));
		Assertions.assertEquals(400, unknownDriver.status(), unknownDriver.toString());
		Assertions.assertEquals(400, this.admin.post("/devices", this.creation("tags", array(""))).status());
		Assertions.assertEquals(400, this.admin.post("/devices", this.creation("colour", "red")).status());
		// Credentials which are missing, unknown, incompatible with the access, or twice
		Answer incomplete = this.admin.post("/devices", this.creation("accesses", array(
			object("accessName", "ssh", "specificCredentialSet", object("type", "SSH", "username", "u")))));
		Assertions.assertEquals(400, incomplete.status(), incomplete.toString());
		Assertions.assertEquals("password", textOf(incomplete.json().get("errors").get(0).get("field")));
		Assertions.assertEquals(400, this.admin.post("/devices", this.creation("accesses", array(
			object("accessName", "ssh", "specificCredentialSet", object("type", "SNMP_V2C", "community", "c"))))).status());
		Assertions.assertEquals(400, this.admin.post("/devices", this.creation("accesses", array(
			object("accessName", "nothing", "specificCredentialSet", object("type", "SSH", "username", "u", "password", "p"))))).status());
		Assertions.assertEquals(400, this.admin.post("/devices", this.creation("accesses", array(
			object("accessName", "ssh"),
			object("accessName", "ssh")))).status());
		Assertions.assertEquals(400, this.admin.post("/devices", this.creation("accesses", array(
			object("accessName", "ssh", "port", 70000)))).status());
		Assertions.assertEquals(0, TestTasks.all().size());
		Assertions.assertEquals(1, TestDevices.count());
	}

	@Test
	@DisplayName("Add: a duplicate address is a conflict")
	void addDuplicate() throws Exception {
		Answer duplicate = this.admin.post("/devices", object(
			"mgmtAddress", this.router1.mgmtAddress(),
			"mgmtDomain", this.paris.id(),
			"driver", "CiscoIOS12"));
		Assertions.assertEquals(409, duplicate.status(), duplicate.toString());
		Assertions.assertEquals("NETSHOT_DUPLICATE_DEVICE", textOf(duplicate.json().get("code")));
	}

	@Test
	@DisplayName("Permissions: adding, replacing, patching and deleting need the read-write level")
	void permissions(TestServer server) throws Exception {
		V1Client operator = new V1Client(server, UiUser.LEVEL_OPERATOR);
		V1Client readWrite = new V1Client(server, UiUser.LEVEL_READWRITE);
		String path = "/devices/" + this.router1.id();
		Assertions.assertEquals(403, operator.post("/devices", this.creation()).status());
		Assertions.assertEquals(403, operator.put(path, object()).status());
		Assertions.assertEquals(403, operator.patch(path, object()).status());
		Assertions.assertEquals(403, operator.delete(path).status());
		Assertions.assertEquals(202, readWrite.post("/devices", this.creation()).status());
		Assertions.assertEquals(200, readWrite.patch(path, object("comments", "rw")).status());
		Assertions.assertEquals(401, new V1Client(server, null).post("/devices", this.creation()).status());
	}

	@Test
	@DisplayName("PUT: a device read, modified and sent back is replaced, keeping its secrets")
	void putRoundTrip() throws Exception {
		String path = "/devices/" + this.router1.id();
		Answer got = this.admin.get(path);
		JsonNode device = got.json();
		((ObjectNode) device).put("comments", "Edited").put("status", "DISABLED");
		((ObjectNode) device).putArray("tags").add("one").add("two");
		((ObjectNode) device.get("accesses").get(0)).put("port", 2200);
		Answer put = this.admin.put(path, device, "If-Match", got.header("ETag"));
		Assertions.assertEquals(200, put.status(), put.toString());
		Assertions.assertEquals("Edited", textOf(put.json().get("comments")));
		Assertions.assertEquals("DISABLED", textOf(put.json().get("status")));
		Assertions.assertEquals(2200, intOf(put.json().get("accesses").get(0).get("port")));
		Assertions.assertNotEquals(got.header("ETag"), put.header("ETag"));
		Device stored = TestDevices.find(this.router1.id());
		Assertions.assertEquals(Set.of("one", "two"), stored.tags());
		DeviceSshAccount specific = (DeviceSshAccount) stored.getDeviceAccess("ssh").specificCredentialSet();
		Assertions.assertEquals(Secret.local("user"), specific.username());
		Assertions.assertEquals(Secret.local("pass"), specific.password());
		Assertions.assertEquals(Secret.local("pass"), specific.superPassword());
		Assertions.assertEquals(((DeviceSshAccount) this.router1.getDeviceAccess("ssh").specificCredentialSet()).id(), specific.id());
		// Read only data is kept
		Assertions.assertEquals("router00001", stored.name());
		Assertions.assertEquals(3, stored.attributes().size());
		Assertions.assertEquals(2, stored.networkInterfaces().size());
	}

	@Test
	@DisplayName("PUT: secrets are replaced or cleared, the access can change credentials")
	void putCredentials() throws Exception {
		String path = "/devices/" + this.router1.id();
		ObjectNode base = object("mgmtAddress", "172.16.0.1", "mgmtDomain", this.paris.id());
		Answer changed = this.admin.put(path, base.deepCopy().set("accesses", array(
			object(
				"accessName", "ssh",
				"specificCredentialSet", object("type", "SSH", "username", "other", "password", "newpass", "superPassword", null)))));
		Assertions.assertEquals(200, changed.status(), changed.toString());
		DeviceSshAccount specific = (DeviceSshAccount) TestDevices.find(this.router1.id()).getDeviceAccess("ssh").specificCredentialSet();
		Assertions.assertEquals(Secret.local("other"), specific.username());
		Assertions.assertEquals(Secret.local("newpass"), specific.password());
		Assertions.assertNull(specific.superPassword());
		// Another type of credentials gives another credential set, the old one is removed
		Answer telnet = this.admin.put(path, base.deepCopy().set("accesses",
			array(object("accessName", "telnet", "specificCredentialSet", object("type", "TELNET", "username", "t", "password", "tp")))));
		Assertions.assertEquals(200, telnet.status(), telnet.toString());
		Device stored = TestDevices.find(this.router1.id());
		Assertions.assertNull(stored.getDeviceAccess("ssh"));
		Assertions.assertEquals(Secret.local("tp"), ((DeviceTelnetAccount) stored.getDeviceAccess("telnet")
			.specificCredentialSet()).password());
		Assertions.assertNull(TestDevices.findCredentialSet(specific.id()));
		// A PUT without accesses removes them
		Assertions.assertEquals(200, this.admin.put(path, base.deepCopy().set("accesses", array())).status());
		Assertions.assertEquals(0, TestDevices.find(this.router1.id()).accesses().size());
	}

	@Test
	@DisplayName("Comments: up to 4096 characters, longer ones are refused (400) on POST, PUT and PATCH")
	void commentsLength() throws Exception {
		String tooLong = "x".repeat(4097);
		Answer added = this.admin.post("/devices", this.creation("comments", tooLong));
		Assertions.assertEquals(400, added.status(), added.toString());
		Assertions.assertEquals("NETSHOT_INVALID_REQUEST_PARAMETER", textOf(added.json().get("code")));
		String path = "/devices/" + this.router1.id();
		Answer put = this.admin.put(path, object("mgmtAddress", this.router1.mgmtAddress(), "mgmtDomain", this.paris.id(), "comments", tooLong));
		Assertions.assertEquals(400, put.status(), put.toString());
		Answer patched = this.admin.patch(path, object("comments", tooLong));
		Assertions.assertEquals(400, patched.status(), patched.toString());
		Assertions.assertEquals("NETSHOT_INVALID_REQUEST_PARAMETER", textOf(patched.json().get("code")));
		Assertions.assertEquals(200, this.admin.patch(path, object("comments", "y".repeat(4096))).status());
		Assertions.assertEquals(4096, TestDevices.find(this.router1.id()).comments().length());
	}

	@Test
	@DisplayName("PUT: validation errors, 404")
	void putValidation() throws Exception {
		String path = "/devices/" + this.router1.id();
		Assertions.assertEquals(400, this.admin.put(path, object("mgmtDomain", this.paris.id())).status());
		Assertions.assertEquals(400, this.admin.put(path, object("mgmtAddress", "10.0.0.1", "mgmtDomain", TestServer.UNKNOWN_ID)).status());
		Assertions.assertEquals(400, this.admin.put(path, object("mgmtAddress", "bad address", "mgmtDomain", this.paris.id())).status());
		Assertions.assertEquals(400, this.admin.put(path, object(
			"mgmtAddress", "10.0.0.1",
			"mgmtDomain", this.paris.id(),
			"options", object("x", 1))).status());
		Assertions.assertEquals(400, this.admin.put(path, object(
			"mgmtAddress", "10.0.0.1",
			"mgmtDomain", this.paris.id(),
			"status", "BROKEN")).status());
		Answer missing = this.admin.put("/devices/" + TestServer.UNKNOWN_ID, object("mgmtAddress", "10.0.0.1", "mgmtDomain", this.paris.id()));
		Assertions.assertEquals(404, missing.status(), missing.toString());
		Assertions.assertEquals("NETSHOT_DEVICE_NOT_FOUND", textOf(missing.json().get("code")));
		Device other = TestDevices.add(FakeDeviceFactory.getFakeCiscoIosDevice(this.paris, null, 2));
		Answer duplicate = this.admin.put(path, object("mgmtAddress", other.mgmtAddress(), "mgmtDomain", this.paris.id()));
		Assertions.assertEquals(409, duplicate.status(), duplicate.toString());
	}

	@Test
	@DisplayName("SSH host keys: trust any by default; known keys set (normalized), cleared and refused when invalid")
	void sshHostKeys() throws Exception {
		String key = PublicKeyEntry.toString(KeyUtils.generateKeyPair(KeyPairProvider.ECDSA_SHA2_NISTP256, 256).getPublic());
		Answer added = this.admin.post("/devices", this.creation("accesses", array(object("accessName", "ssh"))));
		Assertions.assertEquals(202, added.status(), added.toString());
		long id = this.storedDevice(added).id();
		String path = "/devices/" + id;
		JsonNode ssh = this.admin.get(path).json().get("accesses").get(0);
		Assertions.assertEquals("TRUST_ANY", textOf(ssh.get("sshHostKeyVerification")), ssh.toString());
		Assertions.assertTrue(ssh.path("sshTrustedHostKeys").isNull() || ssh.path("sshTrustedHostKeys").isMissingNode(), ssh.toString());
		Assertions.assertEquals("SYSTEM_TRUSTSTORE", textOf(ssh.get("httpsCaTrustMode")), ssh.toString());

		Answer set = this.admin.patch(path, object(
			"accesses", array(
				object(
					"accessName", "ssh",
					"sshHostKeyVerification", "TRUST_KNOWN",
					"sshTrustedHostKeys", "# Router 1\nrouter1.example.net " + key + " root@router1"))));
		Assertions.assertEquals(200, set.status(), set.toString());
		JsonNode known = set.json().get("accesses").get(0);
		Assertions.assertEquals("TRUST_KNOWN", textOf(known.get("sshHostKeyVerification")));
		Assertions.assertEquals(key, textOf(known.get("sshTrustedHostKeys")));
		Assertions.assertFalse(known.path("sshTrustedHostKeysSince").isNull(), known.toString());
		Assertions.assertEquals(key, TestDevices.find(id).getDeviceAccess("ssh").sshTrustedHostKeys());

		Answer invalid = this.admin.patch(path, object(
			"accesses", array(object("accessName", "ssh", "sshHostKeyVerification", "TRUST_KNOWN", "sshTrustedHostKeys", "ssh-rsa AAAA"))));
		Assertions.assertEquals(400, invalid.status(), invalid.toString());
		Assertions.assertEquals(key, TestDevices.find(id).getDeviceAccess("ssh").sshTrustedHostKeys(), "Changed by a refused request");

		Answer cleared = this.admin.patch(path, object(
			"accesses", array(object("accessName", "ssh", "sshHostKeyVerification", "TRUST_KNOWN", "sshTrustedHostKeys", null))));
		Assertions.assertEquals(200, cleared.status(), cleared.toString());
		DeviceAccess stored = TestDevices.find(id).getDeviceAccess("ssh");
		Assertions.assertEquals(SshHostKeyVerification.TRUST_KNOWN, stored.sshHostKeyVerification());
		Assertions.assertNull(stored.sshTrustedHostKeys());
		Assertions.assertNull(stored.sshTrustedHostKeysSince());

		Answer any = this.admin.patch(path, object("accesses", array(object("accessName", "ssh", "sshHostKeyVerification", "TRUST_ANY"))));
		Assertions.assertEquals(200, any.status(), any.toString());
		Assertions.assertEquals(SshHostKeyVerification.TRUST_ANY, TestDevices.find(id).getDeviceAccess("ssh").sshHostKeyVerification());
	}

	@Test
	@DisplayName("PATCH merges, keeps the secrets and the other properties")
	void patch() throws Exception {
		String path = "/devices/" + this.router1.id();
		Answer patched = this.admin.patch(path, object("comments", "Patched", "mgmtDomain", this.lyon.id()));
		Assertions.assertEquals(200, patched.status(), patched.toString());
		Assertions.assertEquals("Patched", textOf(patched.json().get("comments")));
		Assertions.assertEquals(this.lyon.id(), longOf(patched.json().get("mgmtDomain").get("id")));
		Assertions.assertEquals("172.16.0.1", textOf(patched.json().get("mgmtAddress")));
		Device stored = TestDevices.find(this.router1.id());
		Assertions.assertEquals(this.lyon.id(), stored.mgmtDomain().id());
		Assertions.assertEquals(Secret.local("pass"), ((DeviceSshAccount) stored.getDeviceAccess("ssh").specificCredentialSet()).password());
		Assertions.assertEquals(Set.of(), stored.tags());
		// A list is replaced as a whole, a secret not given is kept
		Answer accesses = this.admin.patch(path, object(
			"accesses", array(object("accessName", "ssh", "port", 2022, "specificCredentialSet", object("type", "SSH", "username", "patched")))));
		Assertions.assertEquals(200, accesses.status(), accesses.toString());
		DeviceAccess ssh = TestDevices.find(this.router1.id()).getDeviceAccess("ssh");
		Assertions.assertEquals(2022, ssh.port());
		Assertions.assertEquals(Secret.local("patched"), ((DeviceSshAccount) ssh.specificCredentialSet()).username());
		Assertions.assertEquals(Secret.local("pass"), ((DeviceSshAccount) ssh.specificCredentialSet()).password());
		Assertions.assertEquals(400, this.admin.patch(path, object("mgmtAddress", null)).status());
		Assertions.assertEquals(400, this.admin.patch(path, array()).status());
		Assertions.assertEquals(404, this.admin.patch("/devices/" + TestServer.UNKNOWN_ID, object()).status());
	}

	@Test
	@DisplayName("If-Match is honoured by PUT, PATCH and DELETE (412)")
	void ifMatch() throws Exception {
		String path = "/devices/" + this.router1.id();
		Answer got = this.admin.get(path);
		String etag = got.header("ETag");
		ObjectNode body = object("mgmtAddress", "172.16.0.1", "mgmtDomain", this.paris.id());
		Assertions.assertEquals(200, this.admin.put(path, body.deepCopy().put("comments", "first"), "If-Match", etag).status());
		Answer stalePut = this.admin.put(path, body.deepCopy().put("comments", "second"), "If-Match", etag);
		Assertions.assertEquals(412, stalePut.status(), stalePut.toString());
		Assertions.assertEquals("NETSHOT_VERSION_MISMATCH", textOf(stalePut.json().get("code")));
		Assertions.assertEquals(412, this.admin.patch(path, object("comments", "second"), "If-Match", etag).status());
		Assertions.assertEquals(412, this.admin.delete(path, "If-Match", etag).status());
		Assertions.assertEquals("first", TestDevices.find(this.router1.id()).comments());
		Assertions.assertEquals(400, this.admin.put(path, body.deepCopy().put("comments", "third"), "If-Match", "W/\"1\"").status());
		String current = this.admin.get(path).header("ETag");
		Assertions.assertEquals(200, this.admin.patch(path, object("comments", "third"), "If-Match", current).status());
		String latest = this.admin.get(path).header("ETag");
		Assertions.assertEquals(204, this.admin.delete(path, "If-Match", latest).status());
		Assertions.assertEquals(404, this.admin.delete(path, "If-Match", latest).status());
	}
}
