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

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Base64;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;

import jakarta.ws.rs.core.MultivaluedMap;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.FieldType;

/**
 * The cursor of a list page ({@code cursor} parameter): the position of the last item of the previous page (the
 * values of the fields of the complete order of the list, see {@link net.netshot.netshot.platform.query.ListQuery#after()}),
 * bound to the request it continues (its scope: the path and the parameters which select the items).
 *
 * <p>It is opaque to the clients (base64url of a small JSON document, which they must not parse nor build), and not
 * signed: its values are only compared to the items, as query parameters, and the filters (and the permissions) still
 * apply to every page. A cursor of another list, or of the same list with other filters, search or order, is refused.
 * The dates keep the precision of the database (microseconds), which the API representation doesn't have.</p>
 */
final class ListCursor {

	/** The version of the format. */
	private static final int VERSION = 1;

	/** The parameters which can change from a page to the next one (they don't select the items). */
	private static final Set<String> FREE_PARAMETERS;

	static {
		HashSet<String> free = new HashSet<>(Selection.PARAMETERS);
		free.addAll(Set.of(ListParams.CURSOR, ListParams.LIMIT, ListParams.COUNT, ListParams.EXPORT));
		FREE_PARAMETERS = Set.copyOf(free);
	}

	/** The JSON mapper (plain: the cursor isn't an API representation). */
	private static final JsonMapper MAPPER = JsonMapper.builder().build();

	private ListCursor() {
	}

	/**
	 * Computes the scope of a request: a digest of its path and of the parameters which select the items (all but
	 * the cursor, the limit, the count and the selection parameters), whatever their order.
	 *
	 * @param path the path of the request
	 * @param params the query parameters
	 * @return the scope
	 */
	static String scope(String path, MultivaluedMap<String, String> params) {
		StringBuilder text = new StringBuilder(path == null ? "" : path);
		Map<String, List<String>> sorted = new TreeMap<>();
		for (Map.Entry<String, List<String>> param : params.entrySet()) {
			if (!FREE_PARAMETERS.contains(param.getKey())) {
				List<String> values = new ArrayList<>(param.getValue());
				values.sort(null);
				sorted.put(param.getKey(), values);
			}
		}
		for (Map.Entry<String, List<String>> param : sorted.entrySet()) {
			for (String value : param.getValue()) {
				text.append('\n').append(param.getKey()).append('=').append(value);
			}
		}
		try {
			byte[] digest = MessageDigest.getInstance("SHA-256").digest(text.toString().getBytes(StandardCharsets.UTF_8));
			return Base64.getUrlEncoder().withoutPadding().encodeToString(Arrays.copyOf(digest, 12));
		}
		catch (NoSuchAlgorithmException e) {
			throw new IllegalStateException("No SHA-256 digest", e);
		}
	}

	/**
	 * Builds a cursor.
	 *
	 * @param scope the scope of the request ({@link #scope})
	 * @param position the position of the last item of the page
	 * @return the cursor
	 */
	static String encode(String scope, List<Object> position) {
		ObjectNode root = JsonNodeFactory.instance.objectNode();
		root.put("v", VERSION);
		root.put("s", scope);
		ArrayNode values = root.putArray("p");
		for (Object value : position) {
			switch (value) {
				case null -> values.addNull();
				case Instant instant -> values.add(instant.toString());
				case Boolean bool -> values.add(bool);
				case Number number -> values.add(number.longValue());
				case String text -> values.add(text);
				default -> throw new IllegalArgumentException("Unsupported position value " + value.getClass());
			}
		}
		try {
			return Base64.getUrlEncoder().withoutPadding().encodeToString(MAPPER.writeValueAsBytes(root));
		}
		catch (Exception e) {
			throw new IllegalStateException("Unable to write the cursor", e);
		}
	}

	/**
	 * Reads a cursor.
	 *
	 * @param cursor the cursor
	 * @param scope the scope of the request ({@link #scope}), which must be the one of the cursor
	 * @param types the types of the values of a position in the order of the request
	 * @return the position
	 * @throws NetshotException if the cursor is invalid, or doesn't continue this request
	 */
	static List<Object> decode(String cursor, String scope, List<FieldType> types) {
		JsonNode root;
		try {
			root = MAPPER.readTree(Base64.getUrlDecoder().decode(cursor.trim()));
		}
		catch (Exception e) {
			throw invalid();
		}
		if (root == null || !root.isObject() || root.path("v").asInt() != VERSION || !root.path("p").isArray()) {
			throw invalid();
		}
		if (!scope.equals(root.path("s").asText())) {
			throw NetshotException.invalidParameter(ListParams.CURSOR,
				"The cursor belongs to another list, or to other filters, search or order: only the limit and the selection "
				+ "parameters can change from a page to the next one");
		}
		JsonNode values = root.get("p");
		if (values.size() != types.size()) {
			throw invalid();
		}
		List<Object> position = new ArrayList<>(types.size());
		for (int i = 0; i < types.size(); i++) {
			position.add(value(values.get(i), types.get(i)));
		}
		return position;
	}

	private static Object value(JsonNode node, FieldType type) {
		if (node.isNull()) {
			return null;
		}
		Object value = switch (type) {
			case INTEGER, REFERENCE -> node.isIntegralNumber() ? node.asLong() : null;
			case STRING, ENUM -> node.isTextual() ? node.asText() : null;
			case BOOLEAN -> node.isBoolean() ? node.asBoolean() : null;
			case DATE, DAY -> {
				try {
					yield node.isTextual() ? Instant.parse(node.asText()) : null;
				}
				catch (DateTimeParseException e) {
					yield null;
				}
			}
			case INET -> null;
		};
		if (value == null) {
			throw invalid();
		}
		return value;
	}

	private static NetshotException invalid() {
		return NetshotException.invalidParameter(ListParams.CURSOR, "Invalid cursor: use the next link of the previous page");
	}
}
