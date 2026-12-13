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
package net.netshot.netshot.testing.api.v1;

import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.SafeConstructor;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * The YAML of the v1 API tests, read with SnakeYAML directly, not with the YAML module of Jackson which the
 * server uses: a YAML answer is read as a JSON tree, to compare with the JSON answer to the same request.
 */
public final class V1Yaml {

	private V1Yaml() {
	}

	/**
	 * Reads a YAML text as a JSON tree.
	 *
	 * @param yaml the YAML text (one document)
	 * @return the tree
	 */
	public static JsonNode read(String yaml) {
		LoaderOptions options = new LoaderOptions();
		options.setAllowDuplicateKeys(false);
		Object document;
		try {
			document = new Yaml(new SafeConstructor(options)).load(yaml);
		}
		catch (RuntimeException e) {
			return Assertions.fail("Invalid YAML: " + yaml, e);
		}
		return toNode(document);
	}

	/**
	 * Checks that a YAML answer holds the same data as the JSON answer to the same request.
	 *
	 * @param json the JSON answer
	 * @param yaml the YAML answer
	 */
	public static void assertMatches(JsonNode json, String yaml) {
		Assertions.assertEquals(json, read(yaml), "YAML different from the JSON: " + yaml);
	}

	private static JsonNode toNode(Object value) {
		if (value instanceof Map<?, ?> map) {
			ObjectNode object = V1Json.object();
			map.forEach((key, item) -> {
				if (!(key instanceof String name)) {
					throw new IllegalArgumentException("Not a string key: " + key);
				}
				object.set(name, toNode(item));
			});
			return object;
		}
		if (value instanceof List<?> list) {
			ArrayNode array = V1Json.array();
			list.forEach(item -> array.add(toNode(item)));
			return array;
		}
		return V1Json.node(value);
	}
}
