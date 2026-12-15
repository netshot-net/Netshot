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

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.http.HttpHeaders;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * The OpenAPI document of the v1 API, as the snapshot of the web UI has it (kept current by
 * {@code V1OpenApiSnapshotTest}), to check that every answer of the tests has a status the document declares for
 * its operation, and that its JSON body matches the declared schema (required, unknown and null properties, types,
 * enumerations): the document then tells what the server does.
 */
final class V1Spec {

	/** The snapshot of the document. */
	private static final Path SNAPSHOT = Path.of("src/main/resources/webui/src/api/openapi.json");

	/** The statuses of the protocol, which no operation declares (unsupported method, format or body type). */
	private static final Set<Integer> PROTOCOL_STATUSES = Set.of(405, 406, 415);

	/**
	 * An operation of the document.
	 *
	 * @param method the HTTP method
	 * @param template the path of the operation
	 * @param pattern the pattern of the request paths of the operation
	 * @param parameters the number of path parameters (a literal path is preferred)
	 * @param responses the declared answers, by status
	 */
	private record Op(String method, String template, Pattern pattern, int parameters, JsonNode responses) {
	}

	/** The headers the document must declare when they are sent (the server can set the session cookie on any answer). */
	private static final List<String> CHECKED_HEADERS = List.of("ETag", "Location", "Link", "X-Total-Count", "Content-Disposition",
		"WWW-Authenticate", "X-OIDC-AuthorizationEndpoint", "X-OIDC-ClientID", "X-OIDC-EndSessionEndpoint");

	/** The headers always sent when declared (the others depend on the request). */
	private static final Set<String> ALWAYS_SENT = Set.of("ETag", "Location");

	/** The parameters choosing the properties to write: an answer isn't a complete representation then. */
	private static final Pattern SELECTION = Pattern.compile("(^|&)(view|fields|omit|expand)=");

	private static final ObjectMapper MAPPER = new ObjectMapper();

	/** The document, loaded with the operations. */
	private static volatile JsonNode document;

	/** The operations, loaded on first use. */
	private static volatile List<Op> operations;

	private V1Spec() {
	}

	private static List<Op> operations() {
		List<Op> current = operations;
		if (current == null) {
			try {
				document = MAPPER.readTree(Files.readString(SNAPSHOT));
				List<Op> loaded = new ArrayList<>();
				for (Map.Entry<String, JsonNode> path : document.get("paths").properties()) {
					for (Map.Entry<String, JsonNode> method : path.getValue().properties()) {
						loaded.add(new Op(method.getKey().toUpperCase(), path.getKey(), V1EndpointsExtension.pattern(path.getKey()),
							path.getKey().split("\\{", -1).length - 1, method.getValue().get("responses")));
					}
				}
				loaded.sort(Comparator.comparingInt(Op::parameters));
				current = List.copyOf(loaded);
				operations = current;
			}
			catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
		return current;
	}

	/**
	 * Checks that the document declares an answer for the operation of the request: its status, and its JSON body.
	 *
	 * @param method the HTTP method of the request
	 * @param path the path of the request, under {@code /api/v1}, without the query
	 * @param query the raw query of the request (null if none)
	 * @param status the status of the answer
	 * @param headers the headers of the answer
	 * @param body the body of the answer (null if not a text)
	 * @throws AssertionError if the document doesn't declare the answer
	 */
	static void check(String method, String path, String query, int status, HttpHeaders headers, String body) {
		String contentType = headers.firstValue("Content-Type").orElse("");
		if (PROTOCOL_STATUSES.contains(status)) {
			return;
		}
		for (Op op : operations()) {
			if (!op.method().equals(method) || !op.pattern().matcher(path).matches()) {
				continue;
			}
			JsonNode response = resolve(op.responses().get(Integer.toString(status)));
			if (response == null) {
				throw new AssertionError("The OpenAPI document doesn't declare the status " + status + " of " + method + " " + path
					+ " (operation " + op.method() + " " + op.template() + ")");
			}
			checkHeaders(method + " " + path + " (" + status + ")", response.path("headers"), headers);
			String type = contentType.split(";")[0].trim();
			if (body == null || body.isEmpty() || !type.endsWith("json")) {
				return;
			}
			JsonNode schema = response.path("content").path(type).get("schema");
			if (schema == null) {
				throw new AssertionError("The OpenAPI document doesn't declare the " + type + " body of the status " + status + " of "
					+ method + " " + op.template());
			}
			List<String> errors = new ArrayList<>();
			try {
				validate(schema, MAPPER.readTree(body), "", query == null || !SELECTION.matcher(query).find(), errors);
			}
			catch (IOException e) {
				throw new UncheckedIOException(e);
			}
			if (!errors.isEmpty()) {
				throw new AssertionError("The answer of " + method + " " + path + " (" + status + ") doesn't match the OpenAPI document: "
					+ errors);
			}
			return;
		}
	}

	// The headers of an answer are the declared ones (the ones of any HTTP answer apart), ETag and Location always being there
	private static void checkHeaders(String request, JsonNode declared, HttpHeaders headers) {
		for (String header : CHECKED_HEADERS) {
			boolean found = headers.firstValue(header).isPresent();
			if (found && !declared.has(header)) {
				throw new AssertionError("The OpenAPI document doesn't declare the header " + header + " of " + request);
			}
			if (!found && declared.has(header) && ALWAYS_SENT.contains(header)) {
				throw new AssertionError("The answer of " + request + " doesn't have the header " + header + " of the OpenAPI document");
			}
		}
	}

	// The full schema of an object declared by its brief one: the selection (expand, view) can write any property
	private static JsonNode full(JsonNode declared) {
		String ref = declared.path("$ref").asText("");
		if (ref.endsWith("Brief")) {
			JsonNode schema = document.at(ref.substring(1, ref.length() - "Brief".length()));
			return schema.isMissingNode() ? declared : schema;
		}
		return declared;
	}

	private static JsonNode resolve(JsonNode node) {
		return node != null && node.has("$ref") ? resolve(document.at(node.get("$ref").textValue().substring(1))) : node;
	}

	/**
	 * Checks a value against a schema.
	 *
	 * @param declared the schema (or a reference to it)
	 * @param value the value
	 * @param path the path of the value in the body
	 * @param complete whether the objects must have their required properties, and no other than the declared ones
	 * @param errors the errors found, completed
	 */
	private static void validate(JsonNode declared, JsonNode value, String path, boolean complete, List<String> errors) {
		JsonNode schema = resolve(complete ? declared : full(declared));
		if (value.isNull()) {
			// (a schema without any constraint is any value)
			if (!schema.path("nullable").booleanValue() && (schema.has("type") || schema.has("allOf") || schema.has("oneOf"))) {
				errors.add(path + " is null");
			}
			return;
		}
		if (schema.has("allOf")) {
			schema.get("allOf").forEach(part -> validate(part, value, path, complete, errors));
		}
		if (schema.has("discriminator")) {
			String type = value.path(schema.at("/discriminator/propertyName").textValue()).asText(null);
			String target = type == null ? null : schema.at("/discriminator/mapping").path(type).textValue();
			if (target != null) {
				validate(document.at(target.substring(1)), value, path, complete, errors);
			}
			else if (type != null || complete) {
				errors.add(path + " has an unknown type " + type);
			}
			// (the base only declares the type: the subtypes are complete)
			return;
		}
		if (schema.has("oneOf")) {
			List<String> attempts = new ArrayList<>();
			for (JsonNode option : schema.get("oneOf")) {
				List<String> attempt = new ArrayList<>();
				validate(option, value, path, complete, attempt);
				if (attempt.isEmpty()) {
					return;
				}
				attempts.addAll(attempt);
			}
			errors.addAll(attempts);
		}
		if (schema.has("enum")) {
			boolean found = false;
			for (JsonNode allowed : schema.get("enum")) {
				found |= allowed.equals(value);
			}
			if (!found) {
				errors.add(path + " has an undeclared value " + value);
			}
		}
		boolean typed = switch (schema.path("type").asText("")) {
			case "object" -> value.isObject();
			case "array" -> value.isArray();
			case "string" -> value.isTextual();
			case "integer" -> value.isIntegralNumber();
			case "number" -> value.isNumber();
			case "boolean" -> value.isBoolean();
			default -> true;
		};
		if (!typed) {
			errors.add(path + " is not of the type " + schema.get("type"));
			return;
		}
		if (schema.has("items")) {
			for (int i = 0; i < value.size(); i++) {
				validate(schema.get("items"), value.get(i), path + "/" + i, complete, errors);
			}
		}
		if (value.isObject() && (schema.has("properties") || schema.has("additionalProperties"))) {
			validateProperties(schema, value, path, complete, errors);
		}
	}

	private static void validateProperties(JsonNode schema, JsonNode value, String path, boolean complete, List<String> errors) {
		JsonNode properties = schema.path("properties");
		if (complete) {
			schema.path("required").forEach(name -> {
				if (!value.has(name.textValue())) {
					errors.add(path + "/" + name.textValue() + " is missing");
				}
			});
		}
		for (Map.Entry<String, JsonNode> property : value.properties()) {
			String name = path + "/" + property.getKey();
			if (properties.has(property.getKey())) {
				validate(properties.get(property.getKey()), property.getValue(), name, complete, errors);
			}
			else if (schema.path("additionalProperties").isObject()) {
				validate(schema.get("additionalProperties"), property.getValue(), name, complete, errors);
			}
			else if (complete && !schema.path("additionalProperties").booleanValue()) {
				errors.add(name + " isn't declared");
			}
		}
	}
}
