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
package net.netshot.netshot.api.rest.v1.apitoken;

import static net.netshot.netshot.testing.api.v1.V1Json.intOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.parallel.ResourceLock;

import com.fasterxml.jackson.databind.JsonNode;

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
	"GET /api-tokens",
	"GET /api-tokens/{id}",
	"POST /api-tokens",
	"DELETE /api-tokens/{id}",
	"GET /auth/me"
})
@DisplayName("v1 API tokens")
@ResourceLock("DB")
class V1ApiTokenResourceTest {

	private TestServer server;
	private V1Client admin;

	@BeforeEach
	void setUp(TestServer testServer) {
		this.server = testServer;
		this.admin = new V1Client(testServer, UiUser.LEVEL_ADMIN);
	}

	private static Set<String> names(JsonNode object) {
		Set<String> names = new TreeSet<>();
		object.fieldNames().forEachRemaining(names::add);
		return names;
	}

	/**
	 * Gets what the current user is for a request authenticated with a token value.
	 *
	 * @param value the token value
	 * @return the answer of GET /auth/me
	 */
	private Answer me(String value) throws Exception {
		return new V1Client(this.server, null).get("/auth/me", "X-Netshot-API-Token", value);
	}

	@Test
	@DisplayName("Create: 201, Location, and the token value in the answer only")
	void create() throws Exception {
		Answer answer = this.admin.post("/api-tokens", object("description", "CI robot", "level", 100));
		Assertions.assertEquals("no-store", answer.header("Cache-Control"), "The token value must not be cached");
		Assertions.assertEquals(201, answer.status(), answer.toString());
		JsonNode created = answer.json();
		long id = longOf(created.get("id"));
		Assertions.assertEquals("/api/v1/api-tokens/" + id, answer.header("Location"));
		Assertions.assertEquals(Set.of("id", "url", "display", "creationDate", "expirationDate", "description", "level", "role", "token"), names(created));
		Assertions.assertEquals("CI robot", textOf(created.get("display")));
		Assertions.assertEquals("read-write", textOf(created.get("role")));
		String value = textOf(created.get("token"));
		Assertions.assertTrue(value.matches("[A-Za-z0-9]{32}"), value);

		// The generated token works
		Answer me = this.me(value);
		Assertions.assertEquals(200, me.status(), me.toString());
		Assertions.assertEquals("API_TOKEN", textOf(me.json().get("kind")));
		Assertions.assertEquals(id, longOf(me.json().get("id")));
		Assertions.assertEquals(100, intOf(me.json().get("level")));
		Assertions.assertEquals("CI robot", textOf(me.json().get("display")));

		// ... but its value is never given again
		Answer get = this.admin.get("/api-tokens/" + id);
		Assertions.assertEquals(200, get.status(), get.toString());
		Assertions.assertEquals(Set.of("id", "url", "display", "creationDate", "expirationDate", "description", "level", "role"), names(get.json()));
		Assertions.assertFalse(get.body().contains(value));
		Answer list = this.admin.get("/api-tokens?view=full&limit=100");
		Assertions.assertFalse(list.body().contains(value));
		Assertions.assertFalse(list.body().toLowerCase().contains("hash"));
		Assertions.assertFalse(list.body().contains("token\""), list.body());
	}

	@Test
	@DisplayName("Create with a given value, invalid and duplicate values")
	void givenValue() throws Exception {
		String value = "AbCdEfGhIjKlMnOpQrStUvWxYz012345";
		Answer answer = this.admin.post("/api-tokens", object("level", 10, "token", value));
		Assertions.assertEquals(201, answer.status(), answer.toString());
		Assertions.assertEquals(value, textOf(answer.json().get("token")));
		Assertions.assertEquals("", textOf(answer.json().get("description")));
		Assertions.assertTrue(textOf(answer.json().get("display")).startsWith("API token "));
		Assertions.assertEquals(200, this.me(value).status());

		Answer duplicate = this.admin.post("/api-tokens", object("level", 10, "token", value));
		Assertions.assertEquals(409, duplicate.status(), duplicate.toString());
		Assertions.assertEquals("NETSHOT_DUPLICATE_API_TOKEN", textOf(duplicate.json().get("code")));

		Answer invalid = this.admin.post("/api-tokens", object("level", 10, "token", "short"));
		Assertions.assertEquals(400, invalid.status(), invalid.toString());
		Assertions.assertEquals("NETSHOT_INVALID_API_TOKEN_FORMAT", textOf(invalid.json().get("code")));
		Assertions.assertEquals(400, this.admin.post("/api-tokens", object("description", "no level")).status());
		Assertions.assertEquals(400, this.admin.post("/api-tokens", object("level", 10, "color", "red")).status());
	}

	@Test
	@DisplayName("List: the tokens in the brief view, filters and sort")
	void list() throws Exception {
		Answer all = this.admin.get("/api-tokens");
		Assertions.assertEquals(200, all.status(), all.toString());
		JsonNode page = all.json();
		Assertions.assertEquals(TestServer.API_TOKENS.size(), page.get("results").size());
		Assertions.assertEquals(Set.of("id", "url", "display", "expirationDate", "description", "level"), names(page.get("results").get(0)));

		Assertions.assertEquals(1, this.admin.get("/api-tokens?level=1000").json().get("results").size());
		Assertions.assertEquals(2, this.admin.get("/api-tokens?level__gte=500").json().get("results").size());
		Assertions.assertEquals(TestServer.API_TOKENS.size(), this.admin.get("/api-tokens?q=test").json().get("results").size());
		Assertions.assertEquals(1000, intOf(this.admin.get("/api-tokens?sort=-level&limit=1").json().get("results").get(0).get("level")));
		Assertions.assertEquals(400, this.admin.get("/api-tokens?hashedToken=x").status());
	}

	@Test
	@DisplayName("Expiration: 401 from the expiration date, the token remains listed")
	void expiration() throws Exception {
		Instant expirationDate = Instant.now().plus(1, ChronoUnit.DAYS).truncatedTo(ChronoUnit.MILLIS);
		Answer created = this.admin.post("/api-tokens", object("description", "expiring", "level", 10, "expirationDate", expirationDate.toString()));
		Assertions.assertEquals(201, created.status(), created.toString());
		Assertions.assertEquals(expirationDate, Instant.parse(textOf(created.json().get("expirationDate"))));
		long id = longOf(created.json().get("id"));
		String value = textOf(created.json().get("token"));
		Assertions.assertEquals(200, this.me(value).status());
		Assertions.assertTrue(this.admin.post("/api-tokens", object("level", 10)).json().get("expirationDate").isNull(), "Never by default");

		TestWiring.get().core().transactions().run(dsl -> dsl.update(Tables.API_TOKEN)
			.set(Tables.API_TOKEN.EXPIRATION_DATE, Instant.now().minusSeconds(1)).where(Tables.API_TOKEN.ID.eq(id)).execute());
		Answer expired = this.me(value);
		Assertions.assertEquals(401, expired.status(), expired.toString());
		Assertions.assertFalse(expired.body().contains("expire"), "The reason is only in the audit log: " + expired);
		JsonNode past = this.admin.get("/api-tokens?expirationDate__lt=" + Instant.now()).json().get("results");
		Assertions.assertEquals(1, past.size());
		Assertions.assertEquals(id, longOf(past.get(0).get("id")));
		Assertions.assertEquals(id, longOf(this.admin.get("/api-tokens?sort=expirationDate&limit=1").json().get("results").get(0).get("id")));

		Answer refused = this.admin.post("/api-tokens", object("level", 10, "expirationDate", "2020-01-01T00:00:00Z"));
		Assertions.assertEquals(400, refused.status(), refused.toString());
		Assertions.assertTrue(refused.body().contains("expirationDate"), refused.toString());
	}

	@Test
	@DisplayName("Delete: 204, the token stops working, then 404")
	void delete() throws Exception {
		Answer created = this.admin.post("/api-tokens", object("description", "temporary", "level", 10));
		long id = longOf(created.json().get("id"));
		String value = textOf(created.json().get("token"));
		Assertions.assertEquals(200, this.me(value).status());

		Assertions.assertEquals(204, this.admin.delete("/api-tokens/" + id).status());
		Assertions.assertEquals(401, this.me(value).status());
		Assertions.assertEquals(404, this.admin.get("/api-tokens/" + id).status());
		Answer again = this.admin.delete("/api-tokens/" + id);
		Assertions.assertEquals(404, again.status(), again.toString());
		Assertions.assertEquals("NETSHOT_API_TOKEN_NOT_FOUND", textOf(again.json().get("code")));
		Assertions.assertEquals(404, this.admin.get("/api-tokens/" + TestServer.UNKNOWN_ID).status());
	}

	@Test
	@DisplayName("Only admins manage the API tokens")
	void permissions() throws Exception {
		V1Client other = new V1Client(this.server, UiUser.LEVEL_EXECUTEREADWRITE);
		Assertions.assertEquals(403, other.get("/api-tokens").status());
		Assertions.assertEquals(403, other.post("/api-tokens", object("level", 10)).status());
		Assertions.assertEquals(403, other.delete("/api-tokens/1").status());
		Assertions.assertEquals(401, new V1Client(this.server, null).get("/api-tokens").status());
	}
}
