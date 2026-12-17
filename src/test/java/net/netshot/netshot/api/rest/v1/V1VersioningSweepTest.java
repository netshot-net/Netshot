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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Function;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.parallel.ResourceLock;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;

import jakarta.ws.rs.core.MediaType;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.api.rest.v1.auth.AuthMapper;
import net.netshot.netshot.api.rest.v1.compliance.HardwareRuleMapper;
import net.netshot.netshot.api.rest.v1.compliance.HardwareRuleRequest;
import net.netshot.netshot.api.rest.v1.compliance.PolicyMapper;
import net.netshot.netshot.api.rest.v1.compliance.PolicyRequest;
import net.netshot.netshot.api.rest.v1.compliance.RuleMapper;
import net.netshot.netshot.api.rest.v1.compliance.RuleRequest;
import net.netshot.netshot.api.rest.v1.credentials.CredentialSetMapper;
import net.netshot.netshot.api.rest.v1.credentials.CredentialSetRequest;
import net.netshot.netshot.api.rest.v1.device.DeviceInventoryMapper;
import net.netshot.netshot.api.rest.v1.device.DeviceMapper;
import net.netshot.netshot.api.rest.v1.device.DeviceRequest;
import net.netshot.netshot.api.rest.v1.device.DriverRefs;
import net.netshot.netshot.api.rest.v1.diagnostic.DiagnosticMapper;
import net.netshot.netshot.api.rest.v1.diagnostic.DiagnosticRequest;
import net.netshot.netshot.api.rest.v1.domain.DomainMapper;
import net.netshot.netshot.api.rest.v1.domain.DomainRequest;
import net.netshot.netshot.api.rest.v1.group.GroupMapper;
import net.netshot.netshot.api.rest.v1.group.GroupRequest;
import net.netshot.netshot.api.rest.v1.hook.HookMapper;
import net.netshot.netshot.api.rest.v1.hook.HookRequest;
import net.netshot.netshot.api.rest.v1.script.ScriptMapper;
import net.netshot.netshot.api.rest.v1.script.ScriptRequest;
import net.netshot.netshot.api.rest.v1.user.UserMapper;
import net.netshot.netshot.api.rest.v1.user.UserRequest;
import net.netshot.netshot.api.rest.v1.vault.VaultInstanceMapper;
import net.netshot.netshot.api.rest.v1.vault.VaultInstanceRequest;
import net.netshot.netshot.boot.Wiring;
import net.netshot.netshot.feature.compliance.RankedSoftwareRule;
import net.netshot.netshot.feature.compliance.Rule;
import net.netshot.netshot.feature.compliance.RuleService;
import net.netshot.netshot.feature.compliance.SoftwareRuleService.Replacement;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.driver.DriverRegistry;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Resources.Endpoint;
import net.netshot.netshot.testing.api.v1.V1Resources;

/**
 * Checks the versions of the v1 API on every object which can be changed, found by scanning the resources (an
 * object with a {@code PUT}, {@code PATCH} or {@code DELETE} on {@code /{id}} needs a sample here): the version is
 * the ETag, a stale {@code If-Match} is refused with a 412, a {@code PATCH} without {@code If-Match} applies to the
 * latest version, and a {@code DELETE} takes {@code If-Match}.
 */
@ApiTest
@DisplayName("v1 versions of the objects")
@ResourceLock("DB")
class V1VersioningSweepTest {

	/** The objects which can be deleted but not changed, and have no version (why). */
	private static final Map<String, String> UNVERSIONED = Map.of(
		"/api-tokens/{id}", "An API token can't change: it only has the date it was created");

	/** Creates an object for the test, and gives its path. */
	@FunctionalInterface
	private interface Sample {
		String create(V1Client admin) throws Exception;
	}

	private V1Client admin;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer server) {
		this.admin = new V1Client(server, User.LEVEL_ADMIN);
	}

	private static String created(Answer answer) {
		Assertions.assertEquals(201, answer.status(), answer.toString());
		return answer.header("Location").replaceFirst("^.*/api/v1", "");
	}

	private static String unique(String name) {
		return name + "-" + System.nanoTime();
	}

	// The samples, by path template of the objects
	private static Map<String, Sample> samples() {
		Map<String, Sample> samples = new LinkedHashMap<>();
		samples.put("/devices/{id}", _ -> {
			Domain domain = TestDevices.addDomain(unique("Versions"), "Versions");
			return "/devices/" + TestDevices.addFakeCiscoIos(domain, (int) (System.nanoTime() % 200)).id();
		});
		samples.put("/groups/{id}", admin -> created(admin.post("/groups", object("name", unique("Group"), "type", "STATIC"))));
		samples.put("/domains/{id}", admin -> created(admin.post("/domains", object(
			"name", unique("Domain"),
			"description", "Versions",
			"server4Address", "10.254.0.1"))));
		samples.put("/credential-sets/{id}", admin -> created(admin.post("/credential-sets", object(
			"name", unique("Credentials"),
			"type", "SSH",
			"username", "admin",
			"password", "secret"))));
		samples.put("/vault-instances/{id}", admin -> created(admin.post("/vault-instances", object(
			"name", unique("Vault"),
			"type", "HASHICORP_KV2",
			"baseUrl", "http://127.0.0.1:1",
			"authMethod", "APPROLE",
			"appRoleId", "role",
			"appRoleSecretId", "secret"))));
		samples.put("/diagnostics/{id}", admin -> created(admin.post("/diagnostics", object(
			"name", unique("Diagnostic"),
			"type", "SIMPLE",
			"resultType", "TEXT",
			"cliMode", "enable",
			"command", "show version",
			"driver", "CiscoIOS12"))));
		samples.put("/scripts/{id}", admin -> created(admin.post("/scripts", object(
			"name", unique("Script"),
			"driver", "CiscoIOS12",
			"script", "function run(cli, device) {\n  cli.command('show clock');\n}"))));
		samples.put("/hooks/{id}", admin -> created(admin.post("/hooks", object(
			"type", "WEB",
			"name", unique("Hook"),
			"action", "POST_JSON",
			"targetUrl", "https://example.com/hook"))));
		samples.put("/users/{id}", admin -> created(admin.post("/users", object(
			"username", unique("user"),
			"local", true,
			"level", 10,
			"password", "Versionpassword1"))));
		samples.put("/compliance/policies/{id}", admin -> created(admin.post("/compliance/policies", object("name", unique("Policy")))));
		samples.put("/compliance/rules/{id}", admin -> {
			String policy = created(admin.post("/compliance/policies", object("name", unique("Policy"))));
			return created(admin.post("/compliance/rules", object(
				"type", "JAVASCRIPT",
				"name", unique("Rule"),
				"policy", Long.parseLong(policy.replaceFirst("^.*/", "")))));
		});
		samples.put("/compliance/software-rules/{id}", admin -> created(admin.post("/compliance/software-rules", object(
			"level", "GOLD",
			"softwareVersion", "15.2"))));
		samples.put("/compliance/hardware-rules/{id}", admin -> created(admin.post("/compliance/hardware-rules", object(
			"partNumber", "WS-C3750",
			"eolDate", "2035-01-01"))));
		return samples;
	}

	@Test
	@DisplayName("Every object which can be changed or deleted has a sample")
	void everyObjectHasASample() throws Exception {
		Set<String> found = new TreeSet<>();
		for (Endpoint endpoint : V1Resources.endpoints()) {
			if (Set.of("PUT", "PATCH", "DELETE").contains(endpoint.httpMethod()) && endpoint.template().endsWith("/{id}")
				&& !UNVERSIONED.containsKey(endpoint.template())) {
				found.add(endpoint.template());
			}
		}
		Assertions.assertEquals(found, new TreeSet<>(samples().keySet()), "Objects with a PUT, PATCH or DELETE on /{id} "
			+ "(a new one must get a sample here, or be added to UNVERSIONED on purpose)");
	}

	private static String etag(long version) {
		return "\"" + version + "\"";
	}

	private static void assertMismatch(Answer answer, String context) {
		// 412 is only a version mismatch in v1
		Assertions.assertEquals(412, answer.status(), context + " -> " + answer);
	}

	@TestFactory
	@DisplayName("The version is the ETag; If-Match is checked by PATCH and DELETE")
	Stream<DynamicTest> versions() {
		return samples().entrySet().stream().map(sample -> DynamicTest.dynamicTest(sample.getKey(), () -> {
			String path = sample.getValue().create(this.admin);
			Answer got = this.admin.get(path);
			Assertions.assertEquals(200, got.status(), got.toString());
			long version = longOf(got.json().get("revision"));
			Assertions.assertEquals(etag(version), got.header("ETag"), "ETag of " + path);
			Assertions.assertTrue(got.json().hasNonNull("changeDate"), "changeDate of " + path);

			assertMismatch(this.admin.patch(path, object(), "If-Match", etag(version + 1000)), "PATCH with a stale If-Match");
			Answer patched = this.admin.patch(path, object());
			Assertions.assertEquals(200, patched.status(), patched.toString());
			JsonNode object = patched.json();
			Assertions.assertEquals(etag(longOf(object.get("revision"))), patched.header("ETag"), "ETag of the PATCH answer");
			Answer patchedAgain = this.admin.patch(path, object(), "If-Match", patched.header("ETag"));
			Assertions.assertEquals(200, patchedAgain.status(), "PATCH with the current If-Match -> " + patchedAgain);

			assertMismatch(this.admin.delete(path, "If-Match", etag(version + 1000)), "DELETE with a stale If-Match");
			Answer deleted = this.admin.delete(path, "If-Match", this.admin.get(path).header("ETag"));
			Assertions.assertEquals(204, deleted.status(), deleted.toString());
			Assertions.assertEquals(404, this.admin.get(path).status());
		}));
	}

	/** Changes an object (of ID given) through its service, with a change (from the current object) to wrap. */
	@FunctionalInterface
	private interface Change {
		void run(Wiring wiring, long id, Function<Function<Object, Object>, Function<Object, Object>> wrap);
	}

	// An empty merge patch, as a change of the service (the object is saved as it is)
	@SuppressWarnings("unchecked")
	private static <T, R, D> Function<T, D> unchanged(Function<Function<Object, Object>, Function<Object, Object>> wrap,
		Class<R> requestType, Function<T, R> toRequest, Function<R, D> toDefinition) {
		Function<T, D> change = MergePatch.of(JsonNodeFactory.instance.objectNode(), MediaType.APPLICATION_JSON_TYPE, requestType,
			toRequest, toDefinition);
		return (Function<T, D>) (Function<?, ?>) wrap.apply((Function<Object, Object>) (Function<?, ?>) change);
	}

	@SuppressWarnings("unchecked")
	private static <T> Function<T, T> same(Function<Function<Object, Object>, Function<Object, Object>> wrap) {
		return (Function<T, T>) (Function<?, ?>) wrap.apply(Function.identity());
	}

	// The tables of the objects, and how their services change them
	private static Map<String, String> tables() {
		Map<String, String> tables = new LinkedHashMap<>();
		tables.put("/devices/{id}", "device");
		tables.put("/groups/{id}", "device_group");
		tables.put("/domains/{id}", "domain");
		tables.put("/credential-sets/{id}", "device_credential_set");
		tables.put("/vault-instances/{id}", "vault_instance");
		tables.put("/diagnostics/{id}", "diagnostic");
		tables.put("/scripts/{id}", "device_js_script");
		tables.put("/hooks/{id}", "hook");
		tables.put("/users/{id}", "user");
		tables.put("/compliance/policies/{id}", "policy");
		tables.put("/compliance/rules/{id}", "rule");
		tables.put("/compliance/software-rules/{id}", "software_rule");
		tables.put("/compliance/hardware-rules/{id}", "hardware_rule");
		return tables;
	}

	private static Map<String, Change> changes() {
		V1Links links = new V1Links("/api");
		DomainMapper domainMapper = new DomainMapper(links);
		GroupMapper groupMapper = new GroupMapper(links);
		CredentialSetMapper credentialSetMapper = new CredentialSetMapper(links, domainMapper);
		DeviceInventoryMapper deviceInventoryMapper = new DeviceInventoryMapper();
		// (No driver is loaded: the requests only have their names)
		DriverRefs driverRefs = new DriverRefs(new DriverRegistry(null), deviceInventoryMapper);
		DeviceMapper deviceMapper = new DeviceMapper(links, credentialSetMapper, domainMapper, groupMapper, deviceInventoryMapper, driverRefs);
		VaultInstanceMapper vaultInstanceMapper = new VaultInstanceMapper(links);
		DiagnosticMapper diagnosticMapper = new DiagnosticMapper(links, driverRefs);
		ScriptMapper scriptMapper = new ScriptMapper(links, driverRefs);
		HookMapper hookMapper = new HookMapper(links);
		UserMapper userMapper = new UserMapper(links, new AuthMapper(links));
		PolicyMapper policyMapper = new PolicyMapper(links);
		RuleMapper ruleMapper = new RuleMapper(links, driverRefs);
		HardwareRuleMapper hardwareRuleMapper = new HardwareRuleMapper(links, driverRefs);
		Map<String, Change> changes = new LinkedHashMap<>();
		changes.put("/devices/{id}", (w, id, wrap) -> w.inventory().deviceService().update(id,
			unchanged(wrap, DeviceRequest.class, deviceMapper::toRequest, deviceMapper::toChange), null));
		changes.put("/groups/{id}", (w, id, wrap) -> w.inventory().groupService().update(id,
			unchanged(wrap, GroupRequest.class, groupMapper::toRequest, groupMapper::toDefinition), null));
		changes.put("/domains/{id}", (w, id, wrap) -> w.inventory().domainService().update(id,
			unchanged(wrap, DomainRequest.class, domainMapper::toRequest, domainMapper::toDefinition), null));
		changes.put("/credential-sets/{id}", (w, id, wrap) -> w.credentials().credentialSetService().update(id,
			unchanged(wrap, CredentialSetRequest.class, credentialSetMapper::toRequest, credentialSetMapper::toDefinition), null));
		changes.put("/vault-instances/{id}", (w, id, wrap) -> w.credentials().vaultInstanceService().update(id,
			unchanged(wrap, VaultInstanceRequest.class, vaultInstanceMapper::toRequest, vaultInstanceMapper::toChange), null));
		changes.put("/diagnostics/{id}", (w, id, wrap) -> w.diagnostic().diagnosticService().update(id,
			unchanged(wrap, DiagnosticRequest.class, diagnosticMapper::toRequest, diagnosticMapper::toDefinition), null));
		changes.put("/scripts/{id}", (w, id, wrap) -> w.userScript().scriptService().update(id,
			unchanged(wrap, ScriptRequest.class, scriptMapper::toRequest, r -> scriptMapper.toDefinition(r, null)), null));
		changes.put("/hooks/{id}", (w, id, wrap) -> w.api().hookService().update(id,
			unchanged(wrap, HookRequest.class, hookMapper::toRequest, hookMapper::toHook), null));
		changes.put("/users/{id}", (w, id, wrap) -> w.aaa().userService().update(id, "nobody",
			unchanged(wrap, UserRequest.class, userMapper::toRequest, userMapper::toDefinition), null));
		changes.put("/compliance/policies/{id}", (w, id, wrap) -> w.compliance().policyService().update(id,
			unchanged(wrap, PolicyRequest.class, policyMapper::toRequest, policyMapper::toDefinition), null));
		changes.put("/compliance/rules/{id}", (w, id, wrap) -> {
			Function<Rule, Rule> same = unchanged(wrap, RuleRequest.class, ruleMapper::toRequest, ruleMapper::toRule);
			w.compliance().ruleService().update(id, same.andThen(RuleService.Replacement::of), null);
		});
		changes.put("/compliance/software-rules/{id}", (w, id, wrap) -> {
			Function<RankedSoftwareRule, RankedSoftwareRule> same = same(wrap);
			w.compliance().softwareRuleService().update(id, same.andThen(r -> new Replacement(r.rule(), null)), null);
		});
		changes.put("/compliance/hardware-rules/{id}", (w, id, wrap) -> w.compliance().hardwareRuleService().update(id,
			unchanged(wrap, HardwareRuleRequest.class, hardwareRuleMapper::toRequest, hardwareRuleMapper::toRule), null));
		return changes;
	}

	@Test
	@DisplayName("Every object has a table and a change for the lock test")
	void everyObjectHasAChange() {
		Assertions.assertEquals(samples().keySet(), tables().keySet());
		Assertions.assertEquals(samples().keySet(), changes().keySet());
	}

	@TestFactory
	@DisplayName("A change locks the object: a concurrent change of it waits for the end of the change")
	Stream<DynamicTest> locks() {
		return changes().entrySet().stream().map(entry -> DynamicTest.dynamicTest(entry.getKey(), () -> {
			String path = samples().get(entry.getKey()).create(this.admin);
			long id = Long.parseLong(path.replaceFirst("^.*/", ""));
			String table = tables().get(entry.getKey());
			long before = longOf(this.admin.get(path).json().get("revision"));
			AtomicReference<Thread> concurrent = new AtomicReference<>();
			entry.getValue().run(TestWiring.get(), id, change -> current -> {
				// Another transaction tries to change the object while it is being changed
				Thread thread = new Thread(() -> TestWiring.get().core().transactions().run(dsl ->
					dsl.execute("update \"%s\" set version = version + 1 where id = %d".formatted(table, id))));
				thread.start();
				try {
					thread.join(500);
				}
				catch (InterruptedException e) {
					Thread.currentThread().interrupt();
				}
				Assertions.assertTrue(thread.isAlive(), "The concurrent change waits for the lock");
				concurrent.set(thread);
				return change.apply(current);
			});
			concurrent.get().join(10000);
			Assertions.assertFalse(concurrent.get().isAlive(), "The concurrent change runs once the change is done");
			long after = longOf(this.admin.get(path).json().get("revision"));
			Assertions.assertTrue(after > before, "Both changes are kept (version %d, then %d)".formatted(before, after));
			Assertions.assertEquals(204, this.admin.delete(path).status());
		}));
	}

	@Test
	@DisplayName("The exemptions of a rule change its version, and take its If-Match")
	void exemptions() throws Exception {
		String rule = samples().get("/compliance/rules/{id}").create(this.admin);
		Domain domain = TestDevices.addDomain(unique("Exemptions"), "Exemptions");
		long deviceId = TestDevices.addFakeCiscoIos(domain, 201).id();
		ObjectNode body = object("results", array(object("device", deviceId, "expirationDate", "2030-01-01T00:00:00Z")));
		long version = longOf(this.admin.get(rule).json().get("revision"));
		assertMismatch(this.admin.put(rule + "/exemptions", body, "If-Match", etag(version + 1000)), "stale If-Match");
		Answer replaced = this.admin.put(rule + "/exemptions", body, "If-Match", etag(version));
		Assertions.assertEquals(200, replaced.status(), replaced.toString());
		Assertions.assertEquals(version + 1, longOf(this.admin.get(rule).json().get("revision")), "version after the exemptions");
		Assertions.assertEquals(etag(version + 1), replaced.header("ETag"), "ETag of the answer");
		Assertions.assertEquals(204, this.admin.delete("/devices/" + deviceId).status());
		Assertions.assertEquals(204, this.admin.delete(rule).status());
	}
}
