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
import static net.netshot.netshot.testing.api.v1.V1Json.boolOf;
import static net.netshot.netshot.testing.api.v1.V1Json.doubleOf;
import static net.netshot.netshot.testing.api.v1.V1Json.intOf;
import static net.netshot.netshot.testing.api.v1.V1Json.longOf;
import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.time.Instant;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.opentest4j.AssertionFailedError;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.netshot.netshot.testing.UnitTest;
import net.netshot.netshot.testing.api.v1.V1Xml;
import net.netshot.netshot.testing.api.v1.V1Yaml;

/**
 * Tests of the JSON, XML and YAML helpers of the v1 API tests ({@link net.netshot.netshot.testing.api.v1.V1Json},
 * {@link V1Xml}, {@link V1Yaml}): the documented forms they write and the mismatches they detect.
 */
@UnitTest
@DisplayName("v1 test helpers: JSON trees, XML and YAML")
class V1TestBodiesTest {

	private static final ObjectMapper JSON = new ObjectMapper();

	private static JsonNode parse(String json) throws Exception {
		return JSON.readTree(json);
	}

	@Test
	@DisplayName("A built tree equals the parsed JSON")
	void builtEqualsParsed() throws Exception {
		JsonNode built = object("name", "Paris", "id", 12L, "big", 5_000_000_000L, "ratio", 0.5, "on", true, "none", null,
			"date", Instant.parse("2030-01-01T00:00:00Z"), "list", array(1, "a", object()));
		Assertions.assertEquals(parse("""
			{"name": "Paris", "id": 12, "big": 5000000000, "ratio": 0.5, "on": true, "none": null,
			"date": "2030-01-01T00:00:00Z", "list": [1, "a", {}]}"""), built);
		Assertions.assertThrows(IllegalArgumentException.class, () -> object("odd"));
		Assertions.assertThrows(IllegalArgumentException.class, () -> object("a", 1, "a", 2));
		Assertions.assertThrows(IllegalArgumentException.class, () -> object(1, 1));
		Assertions.assertThrows(IllegalArgumentException.class, () -> object("a", new Object()));
	}

	@Test
	@DisplayName("The readers are strict: no conversion between types, no missing value")
	void strictReaders() throws Exception {
		JsonNode node = parse("""
			{"text": "5", "number": 5, "big": 5000000000, "decimal": 1.5, "flag": true, "nothing": null}""");
		Assertions.assertEquals("5", textOf(node.get("text")));
		Assertions.assertEquals(5, longOf(node.get("number")));
		Assertions.assertEquals(5, intOf(node.get("number")));
		Assertions.assertEquals(5_000_000_000L, longOf(node.get("big")));
		Assertions.assertEquals(1.5, doubleOf(node.get("decimal")));
		Assertions.assertTrue(boolOf(node.get("flag")));
		Assertions.assertThrows(AssertionFailedError.class, () -> textOf(node.get("number")));
		Assertions.assertThrows(AssertionFailedError.class, () -> longOf(node.get("text")));
		Assertions.assertThrows(AssertionFailedError.class, () -> longOf(node.get("decimal")));
		Assertions.assertThrows(AssertionFailedError.class, () -> intOf(node.get("big")));
		Assertions.assertThrows(AssertionFailedError.class, () -> boolOf(node.get("text")));
		Assertions.assertThrows(AssertionFailedError.class, () -> textOf(node.get("nothing")));
		Assertions.assertThrows(AssertionFailedError.class, () -> textOf(node.get("missing")));
		Assertions.assertThrows(AssertionFailedError.class, () -> textOf(node.path("missing")));
	}

	@Test
	@DisplayName("XML written in the documented form: elements, repeated elements for the arrays, xsi:nil for null")
	void xmlWrite() {
		Assertions.assertEquals("<policy><name>A &amp; &lt;B&gt;</name><id>3</id><enabled>true</enabled>"
			+ "<description xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\" xsi:nil=\"true\"/>"
			+ "<targetGroups>1</targetGroups><targetGroups>2</targetGroups><single>7</single>"
			+ "<rule><type>TEXT</type></rule><exemptions><device>1</device></exemptions><exemptions><device>2</device></exemptions>"
			+ "</policy>",
			V1Xml.write("policy", object("name", "A & <B>", "id", 3, "enabled", true, "description", null,
				"targetGroups", array(1, 2), "single", array(7), "rule", object("type", "TEXT"),
				"exemptions", array(object("device", 1), object("device", 2)))));
		Assertions.assertThrows(IllegalArgumentException.class, () -> V1Xml.write("x", object("empty", array())));
		Assertions.assertThrows(IllegalArgumentException.class, () -> V1Xml.write("x", object("nested", array(array(1)))));
		Assertions.assertThrows(IllegalArgumentException.class, () -> V1Xml.write("x", array(1)));
	}

	@Test
	@DisplayName("XML matched against JSON: values, types, arrays of one item, nil, unexpected elements")
	void xmlMatch() throws Exception {
		JsonNode json = parse("""
			{"count": 1, "next": null, "results": [{"id": 3, "name": "A", "tags": ["x"], "enabled": false, "ratio": 0.5}]}""");
		String xsi = " xmlns:xsi=\"http://www.w3.org/2001/XMLSchema-instance\"";
		V1Xml.assertMatches(json, "<list><count>1</count><next" + xsi + " xsi:nil=\"true\"/><results><id>3</id><name>A</name>"
			+ "<tags>x</tags><enabled>false</enabled><ratio>0.50</ratio></results></list>", "list");
		String[] wrong = {
			"<other><count>1</count><next" + xsi + " xsi:nil=\"true\"/><results><id>3</id><name>A</name><tags>x</tags>"
				+ "<enabled>false</enabled><ratio>0.5</ratio></results></other>",
			"<list><count>2</count><next" + xsi + " xsi:nil=\"true\"/><results><id>3</id><name>A</name><tags>x</tags>"
				+ "<enabled>false</enabled><ratio>0.5</ratio></results></list>",
			"<list><count>1</count><next/><results><id>3</id><name>A</name><tags>x</tags>"
				+ "<enabled>false</enabled><ratio>0.5</ratio></results></list>",
			"<list><count>1</count><next" + xsi + " xsi:nil=\"true\"/><results><id>3</id><name>A</name>"
				+ "<enabled>false</enabled><ratio>0.5</ratio></results></list>",
			"<list><count>1</count><next" + xsi + " xsi:nil=\"true\"/><results><id>3</id><name>A</name><tags>x</tags><tags>y</tags>"
				+ "<enabled>false</enabled><ratio>0.5</ratio></results></list>",
			"<list><count>1</count><next" + xsi + " xsi:nil=\"true\"/><results><id>3</id><name>A</name><tags>x</tags>"
				+ "<enabled>false</enabled><ratio>0.5</ratio><extra>1</extra></results></list>",
			"not XML",
		};
		for (String xml : wrong) {
			Assertions.assertThrows(AssertionFailedError.class, () -> V1Xml.assertMatches(json, xml, "list"), xml);
		}
	}

	@Test
	@DisplayName("YAML read as a JSON tree, typed")
	void yaml() throws Exception {
		JsonNode json = parse("""
			{"count": 1, "next": null, "results": [{"id": 3, "name": "12", "enabled": false}]}""");
		V1Yaml.assertMatches(json, "count: 1\nnext: null\nresults:\n- id: 3\n  name: \"12\"\n  enabled: false\n");
		Assertions.assertThrows(AssertionFailedError.class,
			() -> V1Yaml.assertMatches(json, "count: 1\nnext: null\nresults:\n- id: 3\n  name: 12\n  enabled: false\n"));
		Assertions.assertThrows(AssertionFailedError.class, () -> V1Yaml.read("a: 1\na: 2\n"));
	}
}
