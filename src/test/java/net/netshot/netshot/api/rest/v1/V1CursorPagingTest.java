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

import static net.netshot.netshot.testing.api.v1.V1Json.intOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import com.fasterxml.jackson.databind.JsonNode;

import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.platform.query.FieldSpec;
import net.netshot.netshot.platform.query.QuerySchema;
import net.netshot.netshot.testing.ContractTest;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Resources;
import net.netshot.netshot.testing.api.v1.V1Resources.Endpoint;
import net.netshot.netshot.testing.contract.ContractSeed;

/**
 * The cursor (keyset) pages of every v1 list, on the contract dataset ({@link ContractSeed}): in the default order and
 * in each sortable field, both ways, the pages of one item followed by their next link give the whole list, once and
 * in order, without empty last page (the empty values and the ties included, which the order of the database and the
 * position of a page must agree on).
 */
@ContractTest
@TestInstance(Lifecycle.PER_CLASS)
@DisplayName("v1 lists: cursor pages")
class V1CursorPagingTest {

	/** The size of the pages. */
	private static final int PAGE = 1;

	private V1Client admin;

	@BeforeAll
	void seed(TestServer server) throws Exception {
		new ContractSeed().seed();
		this.admin = new V1Client(server, User.LEVEL_ADMIN);
	}

	private JsonNode get(String path) throws Exception {
		Answer answer = this.admin.get(path);
		Assertions.assertEquals(200, answer.status(), path + " -> " + answer);
		return answer.json();
	}

	// The paths of a list: a list under an object (/devices/{id}/configs) is read under each object of the parent list
	private List<String> paths(Endpoint endpoint) throws Exception {
		String template = endpoint.template();
		if (!endpoint.hasPathParameters()) {
			return List.of(template);
		}
		String parent = template.substring(0, template.indexOf("/{"));
		List<String> paths = new ArrayList<>();
		for (JsonNode item : this.get(parent + "?limit=0&fields=id").get("results")) {
			paths.add(template.replaceFirst("\\{[^}]*\\}", Long.toString(longOf(item.get("id")))));
		}
		return paths;
	}

	// The sort parameters to check: the default order, each sortable field both ways, and two fields in opposite ways
	private static List<String> sorts(Endpoint endpoint) {
		QuerySchema schema = endpoint.method().getAnnotation(ListFilters.class).value().schema();
		List<String> sortable = schema.fields().values().stream().filter(FieldSpec::sortable).map(FieldSpec::name).toList();
		List<String> sorts = new ArrayList<>();
		sorts.add(null);
		for (String field : sortable) {
			sorts.add(field);
			sorts.add("-" + field);
		}
		if (sortable.size() >= 2) {
			sorts.add(sortable.get(1) + ",-" + sortable.get(0));
		}
		return sorts;
	}

	@TestFactory
	@DisplayName("Following the next links gives the whole list, in order")
	Stream<DynamicTest> pagesGiveTheWholeList() throws Exception {
		List<DynamicTest> tests = new ArrayList<>();
		for (Endpoint endpoint : V1Resources.endpoints()) {
			if (!endpoint.isList() || endpoint.isUnpaged()) {
				continue;
			}
			tests.add(DynamicTest.dynamicTest(endpoint.key(), () -> {
				int checked = 0;
				for (String path : this.paths(endpoint)) {
					for (String sort : sorts(endpoint)) {
						String query = sort == null ? "" : "sort=" + URLEncoder.encode(sort, StandardCharsets.UTF_8) + "&";
						JsonNode whole = this.get(path + "?" + query + "limit=0").get("results");
						List<JsonNode> paged = new ArrayList<>();
						int pages = 0;
						String next = path + "?" + query + "limit=" + PAGE;
						while (next != null) {
							JsonNode page = this.get(next);
							Assertions.assertEquals(PAGE, intOf(page.get("limit")), next);
							page.get("results").forEach(paged::add);
							pages++;
							Assertions.assertTrue(pages <= whole.size() + 1, next + ": no end");
							next = page.get("next").isNull() ? null : V1Client.path(textOf(page.get("next")));
							if (next != null) {
								Assertions.assertEquals(PAGE, page.get("results").size(), path + ": a page with a next one is full");
							}
						}
						List<JsonNode> expected = new ArrayList<>();
						whole.forEach(expected::add);
						Assertions.assertEquals(expected, paged, path + "?" + query);
						Assertions.assertEquals(Math.max(1, (whole.size() + PAGE - 1) / PAGE), pages, path + "?" + query + ": no empty last page");
						checked += whole.size() > PAGE ? 1 : 0;
					}
				}
				Assertions.assertTrue(checked > 0 || endpoint.hasPathParameters(), endpoint.key() + ": no list of more than one page in the dataset");
			}));
		}
		return tests.stream();
	}

	@Test
	@DisplayName("A cursor only continues its own list: same path, filters, search and order; limit and selection can change")
	void cursorScope() throws Exception {
		JsonNode first = this.get("/devices?sort=name&limit=1");
		String next = V1Client.path(textOf(first.get("next")));
		String cursor = next.replaceAll(".*[?&]cursor=([^&]*).*", "$1");
		Assertions.assertEquals(200, this.admin.get("/devices?sort=name&limit=5&cursor=" + cursor).status(), "limit can change");
		Assertions.assertEquals(200, this.admin.get("/devices?sort=name&fields=name&count=true&cursor=" + cursor).status(), "selection");
		for (String other : List.of("/devices?sort=-name", "/devices?sort=name&q=x", "/devices?sort=name&status=INPRODUCTION",
			"/domains?sort=name")) {
			Answer answer = this.admin.get(other + "&cursor=" + cursor);
			Assertions.assertEquals(400, answer.status(), other + " -> " + answer);
			Assertions.assertEquals(ListParams.CURSOR, textOf(answer.json().get("errors").get(0).get("field")), other);
		}
		for (String invalid : List.of("zzz", "e30", cursor.substring(0, cursor.length() - 4))) {
			Answer answer = this.admin.get("/devices?sort=name&cursor=" + invalid);
			Assertions.assertEquals(400, answer.status(), invalid + " -> " + answer);
		}
		Answer offset = this.admin.get("/devices?offset=10");
		Assertions.assertEquals(400, offset.status(), "no offset -> " + offset);
		Assertions.assertEquals("offset", textOf(offset.json().get("errors").get(0).get("field")));
	}
}
