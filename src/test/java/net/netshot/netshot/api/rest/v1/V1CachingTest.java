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

import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.feature.compliance.Policy;
import net.netshot.netshot.feature.compliance.TextRule;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.inventory.compliance.CheckResult;
import net.netshot.netshot.feature.inventory.compliance.CheckResult.ResultOption;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.TestCompliance;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;

/**
 * The v1 answers are never cached, nor given as unchanged: the revision of an object (its ETag) doesn't follow the other
 * objects nor the computed values its representation has.
 */
@ApiTest
@DisplayName("v1 answers and caches")
@ResourceLock("DB")
class V1CachingTest {

	private V1Client admin;
	private Domain domain;
	private Device router;

	@BeforeAll
	static void loadDrivers() throws Exception {
		TestDrivers.reload();
	}

	@BeforeEach
	void setUp(TestServer server) throws Exception {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
		TestDevices.deleteAll();
		this.domain = TestDevices.addDomain("Paris" + System.nanoTime(), "Paris DC");
		this.router = TestDevices.addFakeCiscoIos(this.domain, 1);
	}

	@Test
	@DisplayName("No answer can be stored by a cache: object, list, export, document, change, error")
	void noStore() throws Exception {
		String path = "/devices/" + this.router.id();
		Answer[] answers = {
			this.admin.get(path),
			this.admin.get("/devices"),
			this.admin.get("/devices", "Accept", "text/csv"),
			this.admin.get("/openapi.json"),
			this.admin.patch(path, object("comments", "Changed")),
			this.admin.get("/devices/" + TestServer.UNKNOWN_ID),
			this.admin.get("/nothing"),
			this.admin.send("POST", "/domains", "{")};
		for (Answer answer : answers) {
			Assertions.assertEquals("no-store", answer.header("Cache-Control"), answer.toString());
		}
	}

	@Test
	@DisplayName("A value computed or read from another object is up to date, even if the revision is the one the client has")
	void upToDate() throws Exception {
		String path = "/devices/" + this.router.id() + "?fields=compliant&expand=mgmtDomain";
		Answer before = this.admin.get(path);
		Assertions.assertTrue(before.json().get("compliant").asBoolean());
		String etag = before.header("ETag");

		Policy policy = TestCompliance.policy("P" + System.nanoTime(), TestDevices.addStaticGroup("G" + System.nanoTime(), this.router).id());
		TextRule rule = TestCompliance.rule(TextRule.builder("No telnet", policy.id()).enabled(true).build());
		TestCompliance.checkResults(new CheckResult(rule.id(), this.router.id(), Instant.parse("2026-10-01T10:00:00Z"), "found",
			ResultOption.NONCONFORMING));
		Answer changed = this.admin.patch("/domains/" + this.domain.id(), object("description", "Changed", "server4Address", "10.9.9.9"));
		Assertions.assertEquals(200, changed.status(), changed.toString());

		Answer after = this.admin.get(path, "If-None-Match", etag);
		Assertions.assertEquals(200, after.status());
		Assertions.assertEquals(etag, after.header("ETag"));
		Assertions.assertFalse(after.json().get("compliant").asBoolean());
		Assertions.assertEquals("Changed", textOf(after.json().get("mgmtDomain").get("description")));
		Assertions.assertEquals(this.domain.id(), longOf(after.json().get("mgmtDomain").get("id")));
	}
}
