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

import java.math.BigDecimal;
import java.math.BigInteger;
import java.time.Instant;
import java.util.function.Predicate;

import org.junit.jupiter.api.Assertions;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

/**
 * The JSON trees of the v1 API tests: request bodies are built with {@link #object(Object...)} and
 * {@link #array(Object...)} (never written as JSON text), and the values of the answers are read with
 * the strict readers ({@link #textOf(JsonNode)}, {@link #longOf(JsonNode)}...), which fail on a missing
 * value or a value of another JSON type, where the {@code asText()}, {@code asLong()}... of Jackson
 * convert (the number {@code 5} read as the text {@code "5"}, the text {@code "5"} as the number 5).
 */
public final class V1Json {

	private static final JsonNodeFactory NODES = JsonNodeFactory.instance;

	private V1Json() {
	}

	/**
	 * Builds a JSON object.
	 *
	 * @param keysAndValues the keys and values, alternately (key, value, key, value...); the values are converted by
	 *     {@link #node(Object)}
	 * @return the object, which can still be changed
	 */
	public static ObjectNode object(Object... keysAndValues) {
		if (keysAndValues.length % 2 != 0) {
			throw new IllegalArgumentException("Odd number of keys and values");
		}
		ObjectNode object = NODES.objectNode();
		for (int i = 0; i < keysAndValues.length; i += 2) {
			if (!(keysAndValues[i] instanceof String key)) {
				throw new IllegalArgumentException("Key #%d is not a string: %s".formatted(i / 2, keysAndValues[i]));
			}
			if (object.has(key)) {
				throw new IllegalArgumentException("Duplicate key " + key);
			}
			object.set(key, node(keysAndValues[i + 1]));
		}
		return object;
	}

	/**
	 * Builds a JSON array.
	 *
	 * @param values the values, converted by {@link #node(Object)}
	 * @return the array, which can still be changed
	 */
	public static ArrayNode array(Object... values) {
		ArrayNode array = NODES.arrayNode();
		for (Object value : values) {
			array.add(node(value));
		}
		return array;
	}

	/**
	 * Converts a Java value to a JSON node: null to null, a string to a string, a boolean to a boolean, an integer
	 * to a number (of the node type the parser gives to that value, so that the built trees equal the parsed ones),
	 * a decimal number to a number, an enum to its name, an instant to its ISO-8601 text, a JSON node to itself.
	 *
	 * @param value the value
	 * @return the node
	 */
	public static JsonNode node(Object value) {
		return switch (value) {
			case null -> NODES.nullNode();
			case JsonNode node -> node;
			case String text -> NODES.textNode(text);
			case Boolean bool -> NODES.booleanNode(bool);
			case Integer number -> NODES.numberNode(number);
			case Short number -> NODES.numberNode(number.intValue());
			case Byte number -> NODES.numberNode(number.intValue());
			case Long number -> number >= Integer.MIN_VALUE && number <= Integer.MAX_VALUE
				? NODES.numberNode(number.intValue()) : NODES.numberNode(number);
			case BigInteger number -> node(number.longValueExact());
			case Double number -> NODES.numberNode(number);
			case Float number -> NODES.numberNode(number.doubleValue());
			case BigDecimal number -> NODES.numberNode(number.doubleValue());
			case Enum<?> constant -> NODES.textNode(constant.name());
			case Instant instant -> NODES.textNode(instant.toString());
			default -> throw new IllegalArgumentException("No JSON form for " + value.getClass().getName() + ": " + value);
		};
	}

	/**
	 * Reads a text value.
	 *
	 * @param node the node (e.g. {@code answer.json().get("name")})
	 * @return the text
	 */
	public static String textOf(JsonNode node) {
		return expect(node, JsonNode::isTextual, "a string").textValue();
	}

	/**
	 * Reads an integer value.
	 *
	 * @param node the node (e.g. {@code answer.json().get("id")})
	 * @return the integer
	 */
	public static long longOf(JsonNode node) {
		return expect(node, n -> n.isIntegralNumber() && n.canConvertToLong(), "an integer").longValue();
	}

	/**
	 * Reads an integer value which fits an int.
	 *
	 * @param node the node (e.g. {@code answer.json().get("count")})
	 * @return the integer
	 */
	public static int intOf(JsonNode node) {
		return expect(node, n -> n.isIntegralNumber() && n.canConvertToInt(), "an int").intValue();
	}

	/**
	 * Reads a number, integer or decimal.
	 *
	 * @param node the node
	 * @return the number
	 */
	public static double doubleOf(JsonNode node) {
		return expect(node, JsonNode::isNumber, "a number").doubleValue();
	}

	/**
	 * Reads a boolean value.
	 *
	 * @param node the node (e.g. {@code answer.json().get("enabled")})
	 * @return the boolean
	 */
	public static boolean boolOf(JsonNode node) {
		return expect(node, JsonNode::isBoolean, "a boolean").booleanValue();
	}

	/**
	 * Reads the text form of a string, number or boolean value, for the generic code reading values of any type
	 * (e.g. the values of a column whatever its type).
	 *
	 * @param node the node
	 * @return the text form of the value
	 */
	public static String scalarText(JsonNode node) {
		return expect(node, n -> n.isTextual() || n.isNumber() || n.isBoolean(), "a string, number or boolean").asText();
	}

	private static JsonNode expect(JsonNode node, Predicate<JsonNode> type, String expected) {
		if (node == null || node.isMissingNode()) {
			return Assertions.fail("Expected %s, but the value is missing".formatted(expected));
		}
		if (!type.test(node)) {
			return Assertions.fail("Expected %s, got %s %s".formatted(expected, node.getNodeType(), node));
		}
		return node;
	}
}
