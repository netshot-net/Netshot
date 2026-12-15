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

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.regex.Pattern;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.responses.ApiResponse;
import net.netshot.netshot.testing.UnitTest;

/**
 * Checks the OpenAPI document of the v1 API against the rules a clean document follows, which the generated clients
 * (and the web UI types) rely on.
 */
@UnitTest
@DisplayName("v1 OpenAPI document lint")
class V1OpenApiLintTest {

	/** Schema names too generic to tell what they hold once in a generated client (prefix them with their owner). */
	private static final Set<String> GENERIC_NAMES = Set.of("Access", "Attribute", "Binary", "BinaryFile", "Brief", "Delta", "Item",
		"Line", "LineWithPosition", "Location", "LongText", "Module", "Numeric", "Option", "Protocol", "Request", "Result",
		"SecretInputReference", "Status", "Text", "Type", "Value");

	/** The operations open without authentication: any other one is a security change to review. */
	private static final Set<String> PUBLIC_OPERATIONS = Set.of("POST /auth/session", "DELETE /auth/session", "GET /health",
		"GET /system/cluster/master");

	/** An operation ID made unique by swagger (a duplicate method name). */
	private static final Pattern DEDUPLICATED_ID = Pattern.compile(".*_\\d+$");

	/** The wording of a default value, meaningless in a patch. */
	private static final Pattern DEFAULT_WORDING = Pattern.compile("if absent|by default");

	/** The representations which can have no path (a script which isn't saved, a device-specific credential set...). */
	private static final Set<String> NULLABLE_URLS = Set.of("CredentialSet", "CredentialSetBrief", "CurrentUser", "Script", "ScriptBrief");

	/** The texts of the requests without maximum length: a closed list of values, stored as such (scripts, certificates...), hashed, or not stored. */
	private static final Set<String> UNLIMITED_TEXTS = Set.of("type", "script", "text", "sshTrustedHostKeys", "httpsCustomCaCertificate", "next",
		"token", "server4Address", "server6Address", "UserRequest.password", "UserPatch.password");

	/** The requests of which nothing is stored as given. */
	private static final Set<String> NOT_STORED = Set.of("SessionRequest", "PasswordChangeRequest");

	private static OpenAPI openApi;

	@BeforeAll
	static void build() {
		openApi = V1OpenApiSnapshotTest.document();
	}

	private static void forEachOperation(BiConsumer<String, Operation> consumer) {
		for (Map.Entry<String, PathItem> path : openApi.getPaths().entrySet()) {
			for (Map.Entry<PathItem.HttpMethod, Operation> operation : path.getValue().readOperationsMap().entrySet()) {
				consumer.accept(operation.getKey() + " " + path.getKey(), operation.getValue());
			}
		}
	}

	@Test
	@DisplayName("Operations: a summary and a description, a unique and plain ID, explicit status codes")
	void operations() {
		List<String> errors = new ArrayList<>();
		Set<String> ids = new HashSet<>();
		forEachOperation((name, operation) -> {
			if (operation.getSummary() == null || operation.getSummary().isBlank()) {
				errors.add(name + ": no summary");
			}
			if (operation.getDescription() == null || operation.getDescription().isBlank()) {
				errors.add(name + ": no description");
			}
			else if (!operation.getDescription().contains("Required permission level: ") && !operation.getDescription().endsWith("No authentication is needed.")) {
				errors.add(name + ": the permission level isn't described");
			}
			String id = operation.getOperationId();
			if (id == null || DEDUPLICATED_ID.matcher(id).matches() || !ids.add(id)) {
				errors.add(name + ": operation ID " + id + " missing, duplicate or deduplicated (rename the method)");
			}
			if (operation.getResponses() == null || operation.getResponses().containsKey("default")) {
				errors.add(name + ": a default response instead of explicit status codes");
			}
			else if (operation.getResponses().keySet().stream().noneMatch(code -> code.startsWith("2"))) {
				errors.add(name + ": no success status");
			}
		});
		Assertions.assertEquals(List.of(), errors);
	}

	@Test
	@DisplayName("Filters: each lookup of a field comes with its exact filter")
	void filters() {
		List<String> errors = new ArrayList<>();
		forEachOperation((name, operation) -> {
			Set<String> query = new HashSet<>();
			if (operation.getParameters() != null) {
				operation.getParameters().stream().filter(p -> "query".equals(p.getIn())).forEach(p -> query.add(p.getName()));
			}
			query.stream().filter(p -> p.endsWith("__n") && !query.contains(p.substring(0, p.length() - "__n".length())))
				.forEach(p -> errors.add(name + ": " + p + " without the exact filter"));
		});
		Assertions.assertEquals(List.of(), errors);
	}

	@Test
	@DisplayName("Security: only the known public operations, a 401 answer for the others")
	void security() {
		Assertions.assertNotNull(openApi.getSecurity(), "a global security requirement");
		Set<String> publicOperations = new HashSet<>();
		List<String> errors = new ArrayList<>();
		forEachOperation((name, operation) -> {
			boolean isPublic = operation.getSecurity() != null && operation.getSecurity().isEmpty();
			if (isPublic) {
				publicOperations.add(name);
			}
			else if (!operation.getResponses().containsKey("401")) {
				errors.add(name + ": authenticated, but no 401 answer");
			}
		});
		Assertions.assertEquals(List.of(), errors);
		Assertions.assertEquals(PUBLIC_OPERATIONS, publicOperations);
	}

	@Test
	@DisplayName("Answers: a schema per content, no content on 204")
	void answers() {
		List<String> errors = new ArrayList<>();
		forEachOperation((name, operation) -> {
			for (Map.Entry<String, ApiResponse> response : operation.getResponses().entrySet()) {
				ApiResponse answer = response.getValue();
				if (answer.get$ref() != null) {
					continue;
				}
				if (answer.getDescription() == null || answer.getDescription().isBlank()) {
					errors.add(name + " " + response.getKey() + ": no description");
				}
				if (("204".equals(response.getKey()) || "304".equals(response.getKey())) && answer.getContent() != null) {
					errors.add(name + " " + response.getKey() + ": content in an empty answer");
				}
				if (answer.getContent() != null) {
					answer.getContent().forEach((type, media) -> {
						if (media.getSchema() == null) {
							errors.add(name + " " + response.getKey() + " " + type + ": no schema");
						}
						else if ("application/octet-stream".equals(type) && !"binary".equals(media.getSchema().getFormat())) {
							errors.add(name + " " + response.getKey() + " " + type + ": bytes declared as a text");
						}
						if ("*/*".equals(type)) {
							errors.add(name + " " + response.getKey() + ": undefined media type");
						}
					});
				}
			}
			if (operation.getRequestBody() != null && operation.getRequestBody().getRequired() == null) {
				errors.add(name + ": request body neither required nor optional");
			}
		});
		Assertions.assertEquals(List.of(), errors);
	}

	@Test
	@DisplayName("Schemas: all used, described properties and values, no generic name nor Jackson type")
	@SuppressWarnings({"rawtypes", "unchecked"})
	void schemas() {
		List<String> errors = new ArrayList<>();
		String references = Json.pretty(openApi);
		for (Map.Entry<String, Schema> schema : openApi.getComponents().getSchemas().entrySet()) {
			String name = schema.getKey();
			if (name.startsWith("Json") || name.startsWith("ObjectNode")) {
				errors.add(name + ": a Jackson type");
			}
			if (GENERIC_NAMES.contains(name)) {
				errors.add(name + ": a generic name");
			}
			if (schema.getValue().getDescription() == null && !name.startsWith("ListResponse")) {
				errors.add(name + ": no description");
			}
			// (the references which can be expanded are names of properties, described there)
			if (schema.getValue().getEnum() != null && !name.endsWith("Expand")) {
				for (Object value : schema.getValue().getEnum()) {
					if (!String.valueOf(schema.getValue().getDescription()).contains("`" + value + "`")) {
						errors.add(name + ": the value " + value + " isn't described (V1OpenApiEnums)");
					}
				}
			}
			// (the full view of the items of a list only, which the list types by their brief view)
			if (!references.contains("\"#/components/schemas/" + name + "\"") && !openApi.getComponents().getSchemas().containsKey(name + "Brief")) {
				errors.add(name + ": used nowhere");
			}
			Map<String, Schema> properties = schema.getValue().getProperties();
			if (properties == null) {
				continue;
			}
			properties.forEach((property, value) -> {
				boolean described = value.getDescription() != null && !value.getDescription().isBlank();
				if (!described) {
					errors.add(name + "." + property + ": no description");
				}
				else if (name.endsWith("Patch") && DEFAULT_WORDING.matcher(value.getDescription()).find()) {
					errors.add(name + "." + property + ": tells a default value (an absent property is unchanged; use defaultValue in the request)");
				}
				if (Set.of("url", "results").contains(property) && !NULLABLE_URLS.contains(name) && Boolean.TRUE.equals(value.getNullable())) {
					errors.add(name + "." + property + ": never null, declared nullable (@Nonnull)");
				}
				if ((name.endsWith("Request") || name.endsWith("Patch")) && !NOT_STORED.contains(name) && "string".equals(value.getType())
					&& value.getEnum() == null && !Set.of("date", "date-time").contains(String.valueOf(value.getFormat())) && value.getMaxLength() == null
					&& !UNLIMITED_TEXTS.contains(property) && !UNLIMITED_TEXTS.contains(name + "." + property)) {
					errors.add(name + "." + property + ": no maximum length (@Schema(maxLength), TextLimits)");
				}
				if (name.endsWith("Patch") && value.getDefault() != null) {
					errors.add(name + "." + property + ": a default value in a patch");
				}
			});
		}
		Assertions.assertEquals(List.of(), errors);
	}
}
