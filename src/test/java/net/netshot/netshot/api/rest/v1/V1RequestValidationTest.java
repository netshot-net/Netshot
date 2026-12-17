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

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.feature.diagnostic.DiagnosticDefinition;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;

/**
 * Checks that the v1 API refuses the invalid request bodies, with a 400 naming the property: the nulls the document
 * doesn't allow, what a strict reading refuses, the values which could never work.
 */
@ApiTest
@DisplayName("v1 request validation")
@ResourceLock("DB")
class V1RequestValidationTest {

	private static final String JSON = "application/json";
	private static final String YAML = "application/yaml";

	private V1Client admin;
	private long policy;
	private long rule;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer server) throws Exception {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
		this.policy = this.create("/compliance/policies", "{\"name\": \"P-%d\"}".formatted(System.nanoTime()));
		this.rule = this.create("/compliance/rules", "{\"type\": \"TEXT\", \"name\": \"R\", \"policy\": %d}".formatted(this.policy));
	}

	private long create(String path, String body) throws Exception {
		Answer answer = this.admin.send("POST", path, body, "Content-Type", JSON);
		Assertions.assertEquals(201, answer.status(), answer.toString());
		return longOf(answer.json().get("id"));
	}

	private void refused(String field, String method, String path, String body, String type) throws Exception {
		Answer answer = this.admin.send(method, path, body, "Content-Type", type);
		Assertions.assertEquals(400, answer.status(), body + ": " + answer);
		if (field != null) {
			Assertions.assertEquals(field, textOf(answer.json().get("errors").get(0).get("field")), answer.toString());
		}
	}

	private void refused(String field, String method, String path, String body) throws Exception {
		this.refused(field, method, path, body, JSON);
	}

	@Test
	@DisplayName("Null for a required property, in a list, or as the body")
	void nulls() throws Exception {
		String rulePath = "/compliance/rules/" + this.rule;
		this.refused("name", "PATCH", rulePath, "{\"name\": null}");
		this.refused("name", "PUT", rulePath, "{\"type\": \"TEXT\", \"name\": null}");
		this.refused("rule.name", "POST", "/compliance/rules/test", "{\"device\": 1, \"rule\": {\"type\": \"TEXT\", \"name\": null}}");
		this.refused("name", "POST", "/compliance/policies", "{\"name\": null}");
		this.refused("name", "POST", "/compliance/policies", "name: null", YAML);
		this.refused("targetGroups[0]", "POST", "/compliance/policies", "{\"name\": \"Q\", \"targetGroups\": [null]}");
		this.refused("results", "PUT", rulePath + "/exemptions", "{\"results\": null}");
		this.refused("results[0]", "PUT", rulePath + "/exemptions", "{\"results\": [null]}");
		this.refused("results[0].expirationDate", "PUT", rulePath + "/exemptions", "{\"results\": [{\"device\": 1, \"expirationDate\": null}]}");
		this.refused("results[0].expirationDate", "PUT", rulePath + "/exemptions", "{\"results\": [{\"device\": 1, \"expirationDate\": \"\"}]}");
		this.refused("level", "POST", "/users", "{\"username\": \"u\", \"local\": false, \"level\": null}");
		this.refused("local", "POST", "/users", "{\"username\": \"u\", \"local\": null, \"level\": 10}");
		this.refused("level", "POST", "/api-tokens", "{\"description\": \"d\", \"level\": null}");
		this.refused("level", "POST", "/compliance/software-rules", "{\"level\": null}");
		this.refused("secretInputs.a", "POST", "/devices/1/run-script", "{\"script\": \"x\", \"driver\": \"CiscoIOS12\", \"secretInputs\": {\"a\": null}}");
		this.refused(null, "POST", "/domains", "null");
		this.refused(null, "POST", "/domains", "null", YAML);
		this.refused(null, "PATCH", rulePath, "null");
		// The optional properties can be null
		Answer cleared = this.admin.patch(rulePath, object("field", null, "driver", null, "enabled", null));
		Assertions.assertEquals(200, cleared.status(), cleared.toString());
	}

	@Test
	@DisplayName("Strict reading: property given twice, text after the body, decimals, enumeration by number")
	void strictReading() throws Exception {
		String domain = "{\"name\": \"D\", \"server4Address\": \"10.0.0.1\"";
		this.refused(null, "POST", "/domains", domain + ", \"name\": \"E\"}");
		this.refused(null, "POST", "/domains", "name: D\nserver4Address: 10.0.0.1\nname: E\n", YAML);
		this.refused(null, "POST", "/domains", domain + "} {}");
		this.refused(null, "PATCH", "/compliance/rules/" + this.rule, "{\"text\": \"a\", \"text\": \"b\"}");
		this.refused("level", "POST", "/users", "{\"username\": \"u\", \"local\": false, \"level\": 10.7}");
		this.refused("level", "POST", "/compliance/software-rules", "{\"level\": 0}");
	}

	@Test
	@DisplayName("Software and hardware rules: level, regular expressions")
	void deviceRules() throws Exception {
		this.refused("level", "POST", "/compliance/software-rules", "{\"level\": \"UNKNOWN\"}");
		for (String property : new String[] {"family", "softwareVersion", "partNumber"}) {
			this.refused(property, "POST", "/compliance/software-rules",
				"{\"level\": \"GOLD\", \"%1$s\": \"(\", \"%1$sRegExp\": true}".formatted(property));
		}
		for (String property : new String[] {"family", "partNumber"}) {
			this.refused(property, "POST", "/compliance/hardware-rules", "{\"%1$s\": \"(\", \"%1$sRegExp\": true}".formatted(property));
		}
		// Not a regular expression
		this.create("/compliance/hardware-rules", "{\"partNumber\": \"(\"}");
	}

	@Test
	@DisplayName("Diagnostics: driver, pattern, properties of another type")
	void diagnostics() throws Exception {
		String simple = "{\"name\": \"D-%d\", \"type\": \"SIMPLE\", \"resultType\": \"TEXT\", \"cliMode\": \"enable\", \"command\": \"show\""
			.formatted(System.nanoTime());
		this.refused("driver", "POST", "/diagnostics", simple + "}");
		this.refused("driver", "POST", "/diagnostics", simple + ", \"driver\": \"\"}");
		this.refused("driver", "POST", "/diagnostics", simple + ", \"driver\": \"NoSuchDriver\"}");
		this.refused("driver", "POST", "/diagnostics", simple + ", \"driver\": {\"name\": \"NoSuchDriver\"}}");
		// Neither the name of a driver nor an object with a name
		for (String driver : new String[] {"12", "true", "[]", "{}", "{\"name\": null}", "{\"name\": 12}", "{\"description\": \"x\"}"}) {
			this.refused("driver", "POST", "/diagnostics", simple + ", \"driver\": %s}".formatted(driver));
		}
		this.refused("modifierPattern", "POST", "/diagnostics", simple + ", \"driver\": \"CiscoIOS12\", \"modifierPattern\": \"(\"}");
		this.refused("script", "POST", "/diagnostics", simple + ", \"driver\": \"CiscoIOS12\", \"script\": \"x\"}");
		for (String property : new String[] {"driver", "cliMode", "command", "modifierPattern", "modifierReplacement"}) {
			this.refused(property, "POST", "/diagnostics",
				"{\"name\": \"X\", \"type\": \"JAVASCRIPT\", \"resultType\": \"TEXT\", \"script\": \"x\", \"%s\": \"x\"}".formatted(property));
		}
		String path = "/diagnostics/" + this.create("/diagnostics", simple + ", \"driver\": \"CiscoIOS12\"}");
		this.refused("driver", "PATCH", path, "{\"driver\": null}");
		this.refused("driver", "PATCH", path, "{\"driver\": \"NoSuchDriver\"}");
	}

	@Test
	@DisplayName("Diagnostic without driver (legacy API): can be changed, or given a driver, which it then needs")
	void driverlessDiagnostic() throws Exception {
		for (String driver : new String[] {null, ""}) {
			long id = TestWiring.get().diagnostic().diagnosticService().create(new DiagnosticDefinition("SimpleDiagnostic",
				"D-%d".formatted(System.nanoTime()), -1, true, "TEXT", null, driver, "enable", "show", null, null)).id();
			String path = "/diagnostics/" + id;
			Answer disabled = this.admin.patch(path, object("enabled", false));
			Assertions.assertEquals(200, disabled.status(), disabled.toString());
			Assertions.assertFalse(disabled.json().get("enabled").asBoolean());
			this.refused("driver", "PATCH", path, "{\"driver\": \"NoSuchDriver\"}");
			Assertions.assertEquals(200, this.admin.patch(path, object("driver", "CiscoIOS12")).status());
			this.refused("driver", "PATCH", path, "{\"driver\": null}");
		}
	}

	@Test
	@DisplayName("Text rule: unknown driver")
	void textRuleDriver() throws Exception {
		this.refused("driver", "PATCH", "/compliance/rules/" + this.rule, "{\"driver\": \"NoSuchDriver\"}");
		this.refused("driver", "POST", "/compliance/rules",
			"{\"type\": \"TEXT\", \"name\": \"S\", \"policy\": %d, \"driver\": \"NoSuchDriver\"}".formatted(this.policy));
	}

	@Test
	@DisplayName("Groups: properties of the other type")
	void groups() throws Exception {
		this.refused("query", "POST", "/groups", "{\"name\": \"S\", \"type\": \"STATIC\", \"query\": \"\"}");
		Answer answer = this.admin.post("/groups", object("name", "Y", "type", "DYNAMIC", "query", "", "devices", array()));
		Assertions.assertEquals(400, answer.status(), answer.toString());
		Assertions.assertEquals("devices", textOf(answer.json().get("errors").get(0).get("field")));
	}

	/**
	 * A creation, whose body has a text property of a given length.
	 *
	 * @param path the path of the creation
	 * @param property the property
	 * @param maxLength the maximum length of the property
	 * @param body the format of the body
	 */
	private record Limit(String path, String property, int maxLength, String body) {
	}

	@Test
	@DisplayName("Texts and secrets: accepted up to what the database stores, refused beyond")
	void lengths() throws Exception {
		String secrets = "{\"type\": \"%s\", \"name\": \"C-%%2$d\", \"username\": \"u\", %s}";
		String vault = "{\"name\": \"V-%%2$d\", \"type\": \"HASHICORP_KV2\", \"baseUrl\": \"http://vault/\", \"authMethod\": \"APPROLE\", %s}";
		Limit[] limits = {
			new Limit("/domains", "name", 255, "{\"name\": \"%1$s\", \"server4Address\": \"10.0.0.1\"}"),
			new Limit("/domains", "description", 255, "{\"name\": \"D-%2$d\", \"description\": \"%1$s\", \"server4Address\": \"10.0.0.1\"}"),
			new Limit("/compliance/policies", "name", 255, "{\"name\": \"%1$s\"}"),
			new Limit("/groups", "name", 255, "{\"name\": \"%1$s\", \"type\": \"STATIC\"}"),
			new Limit("/groups", "folder", 1000, "{\"name\": \"G-%2$d\", \"folder\": \"%1$s\", \"type\": \"STATIC\"}"),
			new Limit("/api-tokens", "description", 255, "{\"description\": \"%1$s\", \"level\": 10}"),
			new Limit("/users", "username", 255, "{\"username\": \"%1$s\", \"local\": false, \"level\": 10}"),
			new Limit("/hooks", "name", 255, "{\"type\": \"WEB\", \"name\": \"%1$s\", \"action\": \"POST_JSON\", \"targetUrl\": \"http://h/\"}"),
			new Limit("/compliance/hardware-rules", "partNumber", 255, "{\"partNumber\": \"%1$s\"}"),
			new Limit("/compliance/software-rules", "family", 255, "{\"level\": \"GOLD\", \"family\": \"%1$s\"}"),
			new Limit("/compliance/rules", "context", 10000,
				"{\"type\": \"TEXT\", \"name\": \"R-%2$d\", \"policy\": " + this.policy + ", \"context\": \"%1$s\"}"),
			new Limit("/diagnostics", "command", 255, "{\"name\": \"D-%2$d\", \"type\": \"SIMPLE\", \"resultType\": \"TEXT\", "
				+ "\"driver\": \"CiscoIOS12\", \"cliMode\": \"enable\", \"command\": \"%1$s\"}"),
			new Limit("/credential-sets", "password", 159, secrets.formatted("SSH", "\"password\": \"%1$s\"")),
			new Limit("/credential-sets", "superPassword", 159, secrets.formatted("SSH", "\"password\": \"p\", \"superPassword\": \"%1$s\"")),
			new Limit("/credential-sets", "privateKey", 3711, secrets.formatted("SSH_KEY", "\"privateKey\": \"%1$s\"")),
			new Limit("/vault-instances", "appRoleSecretId", 719,
				vault.formatted("\"appRoleId\": \"r\", \"appRoleSecretId\": \"%1$s\"")),
			new Limit("/vault-instances", "appRoleId", 255,
				vault.formatted("\"appRoleId\": \"%1$s\", \"appRoleSecretId\": \"s\""))};
		for (Limit limit : limits) {
			this.refused(limit.property(), "POST", limit.path(), limit.body().formatted("x".repeat(limit.maxLength() + 1), System.nanoTime()));
			this.create(limit.path(), limit.body().formatted("x".repeat(limit.maxLength()), System.nanoTime()));
		}
		// The size of a secret is the one of its encoded text (two bytes by character here)
		this.refused("password", "POST", "/credential-sets",
			secrets.formatted("SSH", "\"password\": \"%1$s\"").formatted("\u00e9".repeat(80), System.nanoTime()));
		this.refused("name", "PATCH", "/compliance/rules/" + this.rule, "{\"name\": \"%s\"}".formatted("x".repeat(256)));
		this.refused("name", "POST", "/compliance/policies", "name: %s".formatted("x".repeat(256)), YAML);
		this.refused("triggers[0].item", "POST", "/hooks", "{\"type\": \"WEB\", \"name\": \"H\", \"action\": \"POST_JSON\", "
			+ "\"targetUrl\": \"http://h/\", \"triggers\": [{\"type\": \"POST_TASK\", \"item\": \"%s\"}]}".formatted("x".repeat(256)));
	}

	@Test
	@DisplayName("Messages: what is expected, without the Java types")
	void messages() throws Exception {
		String[][] cases = {
			{"/compliance/hardware-rules", "{\"familyRegExp\": \"maybe\"}", "true or false is expected"},
			{"/compliance/rules/test", "{\"device\": \"x\", \"rule\": {\"type\": \"TEXT\", \"name\": \"R\"}}", "an ID, or an object with an ID, is expected"},
			{"/compliance/rules", "{\"type\": \"NONE\", \"name\": \"R\"}", "Unknown type 'NONE'"},
			{"/compliance/rules", "{\"name\": \"R\"}", "Missing property 'type'"},
			{"/compliance/software-rules", "{\"level\": \"BEST\"}", "one of GOLD, SILVER, BRONZE, UNKNOWN is expected"},
			{"/compliance/policies", "{\"name\": \"P\", \"targetGroups\": 3}", "a list is expected"},
			{"/compliance/policies", "{\"name\": {\"a\": 1}}", "a text is expected"},
			{"/compliance/policies", "[]", "an object is expected"},
			{"/compliance/policies", "{\"name\": \"P\"} {}", "nothing is expected after the object"},
			{"/users", "{\"username\": \"u\", \"local\": false, \"level\": \"high\"}", "an integer is expected"},
			{"/domains", "{\"name\": ", "Invalid request body"},
			{"/domains", "{\"name\": \"%s\", \"server4Address\": \"10.0.0.1\"}".formatted("x".repeat(256)), "at most 255 characters"}};
		for (String[] c : cases) {
			Answer answer = this.admin.send("POST", c[0], c[1]);
			Assertions.assertEquals(400, answer.status(), answer.toString());
			Assertions.assertTrue(textOf(answer.json().get("detail")).contains(c[2]), c[1] + ": " + answer);
			Assertions.assertFalse(answer.body().matches("(?s).*(`|java\\.|netshot\\.netshot|jackson).*"), answer.toString());
		}
		Answer date = this.admin.send("PUT", "/compliance/rules/" + this.rule + "/exemptions",
			"{\"results\": [{\"device\": 1, \"expirationDate\": \"2030-01-01\"}]}");
		Assertions.assertEquals("Invalid value '2030-01-01': an ISO-8601 date and time with an offset (such as 2026-10-30T09:12:44Z) is expected",
			textOf(date.json().get("detail")));
	}

	@Test
	@DisplayName("Adding a device, actions: a property which would have no effect is refused")
	void uselessProperties() throws Exception {
		String device = "{\"mgmtAddress\": \"10.98.7.6\", \"mgmtDomain\": 1, \"driver\": \"CiscoIOS12\", ";
		this.refused("status", "POST", "/devices", device + "\"status\": \"DISABLED\"}");
		this.refused("name", "POST", "/devices", device + "\"name\": \"router\"}");
		for (String action : new String[] {"snapshot", "check-compliance", "run-diagnostics", "run-script"}) {
			this.refused("parameters", "POST", "/devices/1/" + action, "{\"parameters\": {\"runDiagnostics\": false}}");
			this.refused("stopOnFailure", "POST", "/devices/1/" + action, "{\"stopOnFailure\": true}");
		}
	}
}
