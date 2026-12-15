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

import java.lang.annotation.Annotation;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.headers.Header;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import jakarta.annotation.Nullable;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import net.netshot.netshot.api.rest.v1.export.ExportFilter;
import net.netshot.netshot.api.rest.v1.export.ExportFormat;
import net.netshot.netshot.feature.aaa.user.User;

/**
 * Completes the operations of the v1 OpenAPI document with what the code tells about their answers, rather than
 * the single {@code default} answer the annotations give:
 * <ul>
 * <li>the success status ({@link V1Success}; {@code 204} for a method without answer, {@code 200} otherwise), with
 * its headers ({@code Location} of a {@code 201} or {@code 202}, {@code ETag} of a versioned object, but for the task
 * of a {@code 202}), and the other
 * statuses with the same representation ({@link V1OtherStatuses#alternates()});</li>
 * <li>the CSV and Excel formats of the lists ({@code GET}), with their headers;</li>
 * <li>the conditional requests: {@code If-None-Match} and {@code 304} for the reads of a versioned object,
 * {@code If-Match} and {@code 412} for its changes;</li>
 * <li>the other headers of the answer ({@link V1Headers});</li>
 * <li>the permission level needed, at the end of the description ({@link RolesAllowed});</li>
 * <li>the errors (problem details): {@code 400} for any operation, {@code 401} unless public, {@code 403} beyond the
 * read-only level, {@code 404} for a path with a parameter, {@code 409} for a change, {@code 412} with
 * {@code If-Match}, and the others the method declares ({@link V1OtherStatuses#errors()});</li>
 * <li>no authentication for the public operations ({@link PermitAll});</li>
 * <li>a request body is required unless its parameter is {@link Nullable}.</li>
 * </ul>
 */
final class V1OpenApiResponses {

	/** The name of the schema of the errors. */
	static final String PROBLEM_SCHEMA = "Problem";

	/** The property holding the revision (ETag) of a versioned object. */
	static final String VERSION_PROPERTY = "revision";

	private static final String SCHEMAS = "#/components/schemas/";
	private static final String RESPONSES = "#/components/responses/";
	private static final String HEADERS = "#/components/headers/";
	private static final String PARAMETERS = "#/components/parameters/";

	private static final String LOCATION = "Location";
	private static final String ETAG = "ETag";
	private static final String LINK = "Link";
	private static final String IF_MATCH = "IfMatch";
	private static final String IF_NONE_MATCH = "IfNoneMatch";

	/** The error answers, by status: the name of the shared response and its description. */
	private static final Map<Integer, String[]> ERRORS = Map.of(
		400, new String[] {"BadRequest", "Invalid request: syntax, parameter, property or validation"},
		401, new String[] {"Unauthorized", "Authentication required, or failed"},
		403, new String[] {"Forbidden", "Insufficient permission"},
		404, new String[] {"NotFound", "Unknown object"},
		409, new String[] {"Conflict", "Conflict: duplicate, object in use, or change which can't apply in the current state"},
		412, new String[] {"PreconditionFailed", "The object was changed meanwhile: it isn't at the revision given by If-Match anymore"});

	/** The headers of a 401, telling how to authenticate. */
	private static final List<String> AUTHENTICATION_HEADERS = List.of(HttpHeaders.WWW_AUTHENTICATE, "X-OIDC-AuthorizationEndpoint",
		"X-OIDC-ClientID");

	/** The media types of the errors. */
	private static final List<String> PROBLEM_TYPES = List.of(V1Mappers.APPLICATION_PROBLEM_JSON, V1Mappers.APPLICATION_PROBLEM_XML,
		V1Mappers.APPLICATION_YAML);

	/** The methods changing an object, which can be conditioned by If-Match. */
	private static final Set<String> CONDITIONAL_CHANGES = Set.of("PUT", "PATCH", "DELETE");

	private V1OpenApiResponses() {
	}

	/**
	 * An operation of the document, with the resource method it comes from.
	 *
	 * @param path the path of the operation
	 * @param httpMethod the HTTP method
	 * @param method the resource method
	 * @param operation the operation
	 */
	record Endpoint(String path, String httpMethod, Method method, Operation operation) {
	}

	/**
	 * Completes the operations of a document, and adds the shared components they refer to.
	 *
	 * @param openApi the document (with its schemas)
	 * @param endpoints the operations
	 */
	static void complete(OpenAPI openApi, List<Endpoint> endpoints) {
		addComponents(openApi.getComponents());
		// The schemas of the answers, read before any operation is changed
		Map<String, String> schemaByOperation = new LinkedHashMap<>();
		for (Endpoint endpoint : endpoints) {
			schemaByOperation.put(endpoint.httpMethod() + " " + endpoint.path(), schemaName(defaultContent(endpoint.operation())));
		}
		for (Endpoint endpoint : endpoints) {
			complete(openApi, schemaByOperation, endpoint);
		}
	}

	@SuppressWarnings("rawtypes")
	private static void complete(OpenAPI openApi, Map<String, String> schemaByOperation, Endpoint endpoint) {
		Map<String, Schema> schemas = openApi.getComponents().getSchemas();
		Operation operation = endpoint.operation();
		Method method = endpoint.method();
		V1OtherStatuses other = method.getAnnotation(V1OtherStatuses.class);
		boolean isPublic = method.isAnnotationPresent(PermitAll.class);
		Content content = defaultContent(operation);
		boolean versioned = isVersioned(schemas, schemaByOperation.get(endpoint.httpMethod() + " " + endpoint.path()));
		boolean list = "GET".equals(endpoint.httpMethod()) && method.getReturnType() == ListResponse.class;

		Map<Integer, ApiResponse> responses = new TreeMap<>();
		int success = successStatus(method);
		ApiResponse ok = new ApiResponse().description(describe(success));
		if (success != 204 && content != null) {
			ok.setContent(content);
		}
		if (success == 201 || success == 202) {
			ok.addHeaderObject(LOCATION, new Header().$ref(HEADERS + LOCATION));
		}
		if (versioned && (success == 201 || (success == 200 && (!"POST".equals(endpoint.httpMethod()) || endpoint.path().contains("{"))))) {
			// (the answer to a POST on no object, such as a validation, is about an object which isn't stored)
			ok.addHeaderObject(ETAG, new Header().$ref(HEADERS + ETAG));
		}
		if (list && content != null) {
			Schema<?> file = new StringSchema().format("binary");
			content.addMediaType(ExportFormat.TEXT_CSV, new MediaType().schema(file));
			content.addMediaType(ExportFormat.APPLICATION_XLSX, new MediaType().schema(file));
			if (!method.isAnnotationPresent(Unpaged.class)) {
				ok.addHeaderObject(LINK, new Header().$ref(HEADERS + LINK));
			}
			ok.addHeaderObject(ExportFilter.TOTAL_COUNT, new Header().$ref(HEADERS + ExportFilter.TOTAL_COUNT));
			ok.addHeaderObject(HttpHeaders.CONTENT_DISPOSITION, new Header().$ref(HEADERS + HttpHeaders.CONTENT_DISPOSITION));
		}
		V1Headers headers = method.getAnnotation(V1Headers.class);
		if (headers != null) {
			for (String header : headers.value()) {
				ok.addHeaderObject(header, new Header().$ref(HEADERS + header));
			}
		}
		responses.put(success, ok);
		if (other != null) {
			for (int alternate : other.alternates()) {
				ApiResponse response = new ApiResponse().description(describe(alternate)).content(content);
				responses.put(alternate, response);
			}
		}
		if (versioned && "GET".equals(endpoint.httpMethod())) {
			addParameter(operation, IF_NONE_MATCH);
			responses.put(304, new ApiResponse().description("Not modified: the object is still at the revision given by If-None-Match")
				.addHeaderObject(ETAG, new Header().$ref(HEADERS + ETAG)));
		}

		List<Integer> errors = new ArrayList<>();
		errors.add(400);
		if (!isPublic) {
			errors.add(401);
			if (!readOnlyLevel(method)) {
				errors.add(403);
			}
		}
		if (endpoint.path().contains("{")) {
			errors.add(404);
		}
		if (!"GET".equals(endpoint.httpMethod()) && !isPublic) {
			errors.add(409);
		}
		if (CONDITIONAL_CHANGES.contains(endpoint.httpMethod()) && isConditional(schemas, schemaByOperation, endpoint.path())) {
			addParameter(operation, IF_MATCH);
			errors.add(412);
			if (!versioned && success == 200) {
				// A part of a versioned object (the exemptions of a rule): the answer gives the new revision of the object
				ok.addHeaderObject(ETAG, new Header().$ref(HEADERS + ETAG));
			}
		}
		if (other != null) {
			Arrays.stream(other.errors()).forEach(errors::add);
		}
		for (int error : errors) {
			responses.putIfAbsent(error, new ApiResponse().$ref(RESPONSES + ERRORS.get(error)[0]));
		}

		ApiResponses apiResponses = new ApiResponses();
		responses.forEach((status, response) -> apiResponses.addApiResponse(Integer.toString(status), response));
		operation.setResponses(apiResponses);
		operation.setDescription(operation.getDescription() + " " + requiredLevel(method, isPublic));
		if (isPublic) {
			operation.setSecurity(new ArrayList<>());
		}
		if (operation.getRequestBody() != null) {
			operation.getRequestBody().setRequired(!hasNullableBody(method));
		}
	}

	/**
	 * Gets the content of the answer the annotations describe (the {@code default} one), without the wildcard
	 * type of an empty answer.
	 *
	 * @param operation the operation
	 * @return the content, or null if there is none
	 */
	private static Content defaultContent(Operation operation) {
		if (operation.getResponses() == null || operation.getResponses().get("default") == null) {
			return null;
		}
		Content content = operation.getResponses().get("default").getContent();
		if (content == null) {
			return null;
		}
		content.remove("*/*");
		// A raw answer (a Response, of the declared media types): text, or bytes
		// (swagger shares one media type object between all the types: each one gets its own)
		content.replaceAll((type, media) -> media.getSchema() != null ? media
			: new MediaType().schema(type.startsWith("text/") ? new StringSchema() : new StringSchema().format("binary")));
		return content.isEmpty() ? null : content;
	}

	/**
	 * Gets the name of the schema of an answer (its JSON form).
	 *
	 * @param content the content of the answer (null if none)
	 * @return the name, or null if the answer isn't a schema of the document
	 */
	private static String schemaName(Content content) {
		if (content == null || content.get(jakarta.ws.rs.core.MediaType.APPLICATION_JSON) == null
			|| content.get(jakarta.ws.rs.core.MediaType.APPLICATION_JSON).getSchema() == null) {
			return null;
		}
		String ref = content.get(jakarta.ws.rs.core.MediaType.APPLICATION_JSON).getSchema().get$ref();
		return ref != null && ref.startsWith(SCHEMAS) ? ref.substring(SCHEMAS.length()) : null;
	}

	/**
	 * Tells whether a schema is a versioned object (with a version, which is its ETag), or the union of versioned
	 * objects.
	 *
	 * @param schemas the schemas of the document
	 * @param name the name of the schema (null: none)
	 * @return true if versioned
	 */
	@SuppressWarnings("rawtypes")
	private static boolean isVersioned(Map<String, Schema> schemas, String name) {
		Schema schema = name == null ? null : schemas.get(name);
		if (schema == null) {
			return false;
		}
		if (schema.getOneOf() != null) {
			for (Object part : schema.getOneOf()) {
				String ref = ((Schema) part).get$ref();
				if (ref != null && ref.startsWith(SCHEMAS) && isVersioned(schemas, ref.substring(SCHEMAS.length()))) {
					return true;
				}
			}
			return false;
		}
		return schema.getProperties() != null && schema.getProperties().containsKey(VERSION_PROPERTY);
	}

	/**
	 * Tells whether a change is conditioned by the version of an object: the object read at the path, or at the
	 * nearest parent path ending with a parameter (the rule of the exemptions of a rule), is versioned.
	 *
	 * @param schemas the schemas of the document
	 * @param schemaByOperation the schemas of the answers, by operation
	 * @param path the path of the change
	 * @return true if conditioned (If-Match)
	 */
	@SuppressWarnings("rawtypes")
	private static boolean isConditional(Map<String, Schema> schemas, Map<String, String> schemaByOperation, String path) {
		String current = path;
		while (!current.isEmpty()) {
			if (current.endsWith("}")) {
				return isVersioned(schemas, schemaByOperation.get("GET " + current));
			}
			current = current.substring(0, current.lastIndexOf('/'));
		}
		return false;
	}

	private static int successStatus(Method method) {
		V1Success success = method.getAnnotation(V1Success.class);
		if (success != null) {
			return success.value();
		}
		return method.getReturnType() == void.class ? 204 : 200;
	}

	private static String describe(int status) {
		return switch (status) {
			case 200 -> "OK";
			case 201 -> "Created (Location: the new object)";
			case 202 -> "Accepted (Location: the task doing the work)";
			case 204 -> "No content";
			case 503 -> "Unavailable";
			default -> "Status " + status;
		};
	}

	/**
	 * Tells the permission level an operation needs.
	 *
	 * @param method the resource method
	 * @param isPublic whether it needs no authentication
	 * @return the sentence
	 */
	private static String requiredLevel(Method method, boolean isPublic) {
		if (isPublic) {
			return "No authentication is needed.";
		}
		List<String> allowed = Arrays.asList(rolesOf(method).value());
		return Arrays.stream(User.Role.values()).filter(role -> allowed.contains(role.getName())).findFirst()
			.map(role -> "Required permission level: %s (%d).".formatted(role.getName(), role.getLevel())).orElseThrow();
	}

	private static RolesAllowed rolesOf(Method method) {
		RolesAllowed roles = method.getAnnotation(RolesAllowed.class);
		return roles == null ? method.getDeclaringClass().getAnnotation(RolesAllowed.class) : roles;
	}

	/**
	 * Tells whether an operation only needs the read-only level (any authenticated user has it: no 403).
	 *
	 * @param method the resource method
	 * @return true if the method allows the read-only level
	 */
	private static boolean readOnlyLevel(Method method) {
		RolesAllowed roles = rolesOf(method);
		return roles != null && Arrays.asList(roles.value()).contains(User.ROLE_READONLY);
	}

	/**
	 * Tells whether the body of a resource method is optional: its parameter (the one without JAX-RS annotation)
	 * is {@link Nullable}.
	 *
	 * @param method the resource method
	 * @return true if the body can be absent
	 */
	private static boolean hasNullableBody(Method method) {
		for (Annotation[] annotations : method.getParameterAnnotations()) {
			boolean jaxrs = false;
			boolean nullable = false;
			for (Annotation annotation : annotations) {
				String name = annotation.annotationType().getPackageName();
				jaxrs |= name.startsWith("jakarta.ws.rs") || annotation.annotationType() == Context.class;
				nullable |= annotation.annotationType() == Nullable.class;
			}
			if (!jaxrs) {
				return nullable;
			}
		}
		return false;
	}

	private static void addParameter(Operation operation, String name) {
		List<Parameter> parameters = operation.getParameters() == null ? new ArrayList<>() : new ArrayList<>(operation.getParameters());
		parameters.add(new Parameter().$ref(PARAMETERS + name));
		operation.setParameters(parameters);
	}

	/**
	 * Adds the shared answers, headers and parameters the operations refer to.
	 *
	 * @param components the components of the document
	 */
	private static void addComponents(Components components) {
		for (Map.Entry<Integer, String[]> error : new TreeMap<>(ERRORS).entrySet()) {
			Content content = new Content();
			for (String type : PROBLEM_TYPES) {
				content.addMediaType(type, new MediaType().schema(new Schema<>().$ref(SCHEMAS + PROBLEM_SCHEMA)));
			}
			components.addResponses(error.getValue()[0], new ApiResponse().description(error.getValue()[1]).content(content));
		}
		for (String header : AUTHENTICATION_HEADERS) {
			components.getResponses().get(ERRORS.get(401)[0]).addHeaderObject(header, new Header().$ref(HEADERS + header));
		}
		components.addHeaders(HttpHeaders.CONTENT_DISPOSITION, new Header().schema(new StringSchema())
			.description("Download or export: attachment, with the name of the file"));
		components.addHeaders(HttpHeaders.SET_COOKIE, new Header().schema(new StringSchema())
			.description("The session cookie, to send with the next requests"));
		components.addHeaders(HttpHeaders.WWW_AUTHENTICATE, new Header().schema(new StringSchema())
			.description("The authentication scheme to use (Bearer), for a request without valid authentication"));
		components.addHeaders("X-OIDC-AuthorizationEndpoint", new Header().schema(new StringSchema())
			.description("When OpenID Connect is configured: the endpoint of the identity provider to send the user to, to log in"));
		components.addHeaders("X-OIDC-ClientID", new Header().schema(new StringSchema())
			.description("When OpenID Connect is configured: the ID of Netshot as a client of the identity provider"));
		components.addHeaders("X-OIDC-EndSessionEndpoint", new Header().schema(new StringSchema())
			.description("For a user of the identity provider: its endpoint to send the user to, to end the session there too"));
		components.addHeaders(LOCATION, new Header().schema(new StringSchema())
			.description("Path of the new object (201), or of the task doing the work (202)"));
		components.addHeaders(ETAG, new Header().schema(new StringSchema())
			.description("Revision of the object, as a strong ETag (\"3\"): to give in If-Match or If-None-Match"));
		components.addHeaders(LINK, new Header().schema(new StringSchema())
			.description("CSV or Excel export with a limit: the next rows (<...cursor=...>; rel=\"next\"), absent on the last rows"));
		components.addHeaders(ExportFilter.TOTAL_COUNT, new Header().schema(new IntegerSchema().format("int64"))
			.description("CSV or Excel export with count=true: the number of matching items"));
		components.addParameters(IF_MATCH, new Parameter().in("header").name(HttpHeaders.IF_MATCH).required(false)
			.schema(new StringSchema()).description("The revision (ETag, \"3\") the object must still be at, or the change is refused (412)"));
		components.addParameters(IF_NONE_MATCH, new Parameter().in("header").name(HttpHeaders.IF_NONE_MATCH).required(false)
			.schema(new StringSchema()).description("The revision (ETag) the client has: 304 if the object is still at it"));
	}
}
