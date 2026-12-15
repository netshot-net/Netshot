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
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.Predicate;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSubTypes;

import io.swagger.v3.core.converter.ModelConverters;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.ArraySchema;
import io.swagger.v3.oas.models.media.BooleanSchema;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.tags.Tag;
import jakarta.annotation.Nonnull;
import jakarta.ws.rs.HttpMethod;
import jakarta.ws.rs.Path;
import net.netshot.netshot.api.rest.v1.device.DeviceDto;
import net.netshot.netshot.platform.query.FieldSpec;
import net.netshot.netshot.platform.query.FieldType;
import net.netshot.netshot.platform.query.Lookup;
import net.netshot.netshot.platform.query.QuerySchema;

/**
 * Completes the OpenAPI document of the v1 API with what the annotations don't tell:
 * <ul>
 * <li>the properties of the representations (answers) are all written, null included: they are marked required, and
 * nullable unless their type is primitive or they are {@link Nonnull} (the request types are left as they are: their
 * absent properties have a meaning, only those needed are required);</li>
 * <li>the common parameters of the lists (paging, sort, search, selection), of the statistics, and the selection
 * parameters of the operations answering a single representation;</li>
 * <li>the filters of the lists and statistics (a parameter per field and lookup), and the fields they can be sorted,
 * searched or grouped by, from their schema ({@link ListFilters});</li>
 * <li>the optional properties of the requests can be null (null clears them);</li>
 * <li>a Java {@code Object} (any JSON value, as the values of the driver options) is any value, not an empty object;</li>
 * <li>the type value of each subtype of a polymorphic representation;</li>
 * <li>the shared definitions of the common parameters, and the order of the tags;</li>
 * <li>the shared schemas, the brief views and the merge patches ({@link V1OpenApiSchemas});</li>
 * <li>the answers, conditional requests, errors and authentication of the operations ({@link V1OpenApiResponses}).</li>
 * </ul>
 */
final class V1OpenApiEnhancer {

	/** The name of the schema of the devices, whose lists can have a search query. */
	private static final String DEVICE_SCHEMA = "Device";

	/** The common query parameters, which have a shared definition: its name by parameter. */
	private static final Map<String, String> SHARED_PARAMETERS = Map.ofEntries(
		Map.entry(ListParams.CURSOR, "Cursor"),
		Map.entry(ListParams.LIMIT, "Limit"),
		Map.entry(ListParams.COUNT, "Count"),
		Map.entry(Selection.VIEW, "View"),
		Map.entry(Selection.FIELDS, "Fields"),
		Map.entry(Selection.OMIT, "Omit"),
		Map.entry(StatsParams.INTERVAL, "StatsInterval"),
		Map.entry(StatsParams.FROM, "StatsFrom"),
		Map.entry(StatsParams.TO, "StatsTo"),
		Map.entry(StatsParams.TIME_ZONE, "StatsTimeZone"));

	/** The shared definition of the view parameter of the lists (the brief view by default). */
	private static final String LIST_VIEW = "ListView";

	/** The tags, in the order of the document: the inventory first, the administration last. */
	private static final List<String> TAGS = List.of("Devices", "Device drivers", "Groups", "Domains", "Configurations", "Tasks",
		"Diagnostics", "Scripts", "Compliance policies", "Compliance rules", "Software rules", "Hardware rules", "Compliance results",
		"Credential sets", "Vault instances", "Hooks", "Authentication", "Users", "API tokens", "System");

	/** What a date parameter accepts (more than the date-time format). */
	private static final String DATE_VALUE = "ISO-8601 date or date and time with offset";

	private V1OpenApiEnhancer() {
	}

	/**
	 * Completes a document.
	 *
	 * @param openApi the document built from the resources
	 * @param resources the resource classes
	 */
	@SuppressWarnings("rawtypes")
	static void enhance(OpenAPI openApi, Set<Class<?>> resources) {
		Map<String, Class<?>> answers = new LinkedHashMap<>();
		Map<String, Class<?>> polymorphic = new LinkedHashMap<>();
		Map<String, Class<?>> requests = new LinkedHashMap<>();
		Set<String> fullItems = new HashSet<>();
		Set<Class<?>> roots = new HashSet<>();
		List<V1OpenApiResponses.Endpoint> endpoints = new ArrayList<>();
		// The errors, which no operation returns as such
		collect(ProblemDto.class, answers, polymorphic, new HashSet<>());
		if (openApi.getComponents() != null) {
			ModelConverters.getInstance().readAll(ProblemDto.class).forEach(openApi.getComponents()::addSchemas);
		}
		for (Class<?> resource : resources) {
			for (Method method : resource.getDeclaredMethods()) {
				String httpMethod = httpMethodOf(method);
				if (httpMethod == null) {
					continue;
				}
				collect(method.getGenericReturnType(), answers, polymorphic, new HashSet<>());
				roots.add(method.getReturnType());
				for (Type parameter : method.getGenericParameterTypes()) {
					collectRequest(parameter, requests, polymorphic, new HashSet<>());
				}
				if (method.isAnnotationPresent(FullItems.class) && method.getGenericReturnType() instanceof ParameterizedType list
					&& list.getActualTypeArguments()[0] instanceof Class<?> item) {
					fullItems.add("ListResponse" + schemaName(item));
				}
				String path = pathOf(resource, method);
				Operation operation = operation(openApi, path, httpMethod);
				if (operation == null) {
					continue;
				}
				endpoints.add(new V1OpenApiResponses.Endpoint(path, httpMethod, method, operation));
				ListFilters filters = method.getAnnotation(ListFilters.class);
				QuerySchema querySchema = filters == null ? null : filters.value().schema();
				Class<?> representation = SelectionFilter.representationOf(method);
				if (method.getReturnType() == ListResponse.class && method.isAnnotationPresent(Unpaged.class)) {
					addSelectionParameters(operation, representation, defaultView(method));
				}
				else if (method.getReturnType() == ListResponse.class) {
					addListParameters(operation, querySchema);
					addSelectionParameters(operation, representation, defaultView(method));
					addFilterParameters(operation, querySchema, filters.scope());
				}
				else if (method.getReturnType() == StatsResponse.class) {
					addStatsParameters(operation, querySchema);
					addFilterParameters(operation, querySchema, filters.scope());
				}
				else if (DtoModel.isModel(method.getReturnType())) {
					// A single representation (read or written): the selection applies to it
					addSelectionParameters(operation, representation, Selection.View.FULL);
				}
			}
		}
		Map<String, Schema> schemas = openApi.getComponents() == null ? null : openApi.getComponents().getSchemas();
		if (schemas == null) {
			return;
		}
		for (Map.Entry<String, Class<?>> record : answers.entrySet()) {
			describe(schemas.get(record.getKey()), record.getValue());
		}
		for (Map.Entry<String, Class<?>> record : requests.entrySet()) {
			describe(schemas.get(record.getKey()), record.getValue());
			require(schemas.get(record.getKey()), record.getValue());
		}
		for (Map.Entry<String, Class<?>> answer : answers.entrySet()) {
			Schema<?> schema = schemas.get(answer.getKey());
			if (schema != null) {
				complete(schema, answer.getValue());
				if (answer.getValue() == ListResponse.class) {
					listQuery(schema, answer.getKey());
				}
			}
		}
		for (Map.Entry<String, Schema> entry : schemas.entrySet()) {
			if (entry.getKey().endsWith("Request")) {
				nullableOptionals(entry.getValue());
			}
			anyValues(entry.getValue(), new HashSet<>());
		}
		for (Map.Entry<String, Schema> entry : schemas.entrySet()) {
			Class<?> base = polymorphic.get(entry.getKey());
			if (base != null && entry.getValue().getDiscriminator() != null) {
				flattenSubtypes(schemas, entry.getValue(), base);
			}
		}
		V1OpenApiSchemas.complete(openApi, answers, requests, polymorphic, fullItems, roots);
		V1OpenApiResponses.complete(openApi, endpoints);
		shareParameters(openApi, endpoints);
		if (openApi.getTags() != null) {
			List<Tag> tags = new ArrayList<>(openApi.getTags());
			tags.sort(Comparator.comparingInt(tag -> TAGS.contains(tag.getName()) ? TAGS.indexOf(tag.getName()) : TAGS.size()));
			openApi.setTags(tags);
		}
		// By name: the order the schemas are found in depends on the caches of swagger (stable document)
		openApi.getComponents().setSchemas(new TreeMap<>(openApi.getComponents().getSchemas()));
	}

	/**
	 * Collects the record types an answer is made of (by schema name), through generic types, components and subtypes.
	 *
	 * @param type the type
	 * @param answers the records found, by schema name
	 * @param polymorphic the polymorphic types found (with subtypes), by schema name
	 * @param seen the types already walked
	 */
	private static void collect(Type type, Map<String, Class<?>> answers, Map<String, Class<?>> polymorphic, Set<Type> seen) {
		if (!seen.add(type)) {
			return;
		}
		if (type instanceof ParameterizedType parameterized) {
			Class<?> raw = (Class<?>) parameterized.getRawType();
			for (Type argument : parameterized.getActualTypeArguments()) {
				collect(argument, answers, polymorphic, seen);
			}
			if (raw == ListResponse.class && parameterized.getActualTypeArguments()[0] instanceof Class<?> item) {
				answers.put("ListResponse" + schemaName(item), ListResponse.class);
			}
			return;
		}
		if (!(type instanceof Class<?> clazz)) {
			return;
		}
		if (clazz.isRecord() && clazz.getPackageName().startsWith(V1Application.class.getPackageName())
			&& !clazz.isAnnotationPresent(ReadOnlyFrom.class) && !clazz.getSimpleName().endsWith("Request")) {
			if (clazz != ListResponse.class) {
				answers.put(schemaName(clazz), clazz);
			}
			for (RecordComponent component : clazz.getRecordComponents()) {
				collect(component.getGenericType(), answers, polymorphic, seen);
			}
		}
		JsonSubTypes subTypes = clazz.getAnnotation(JsonSubTypes.class);
		if (subTypes != null) {
			polymorphic.put(schemaName(clazz), clazz);
			for (JsonSubTypes.Type subType : subTypes.value()) {
				collect(subType.value(), answers, polymorphic, seen);
			}
		}
	}

	/**
	 * Makes the count of the lists optional (written only with count=true, never null), and keeps their search query
	 * only in the device lists, where it is optional (written when given).
	 *
	 * @param schema the schema of a list
	 * @param name the name of the schema
	 */
	@SuppressWarnings("rawtypes")
	private static void listQuery(Schema schema, String name) {
		if (schema.getRequired() != null) {
			schema.getRequired().remove("count");
			schema.getRequired().remove("query");
		}
		if (schema.getProperties() != null && schema.getProperties().get("count") instanceof Schema count) {
			count.setNullable(null);
		}
		if (!("ListResponse" + DEVICE_SCHEMA).equals(name) && schema.getProperties() != null) {
			schema.getProperties().remove("query");
		}
	}

	private static String schemaName(Class<?> clazz) {
		io.swagger.v3.oas.annotations.media.Schema schema = clazz.getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class);
		return schema != null && !schema.name().isEmpty() ? schema.name() : clazz.getSimpleName();
	}

	/**
	 * Gives the properties of a record the description of their component, which swagger drops from a reference
	 * (a sibling of $ref is ignored in OpenAPI 3.0: the reference is wrapped in allOf to carry it).
	 *
	 * @param schema the schema of the record (null if absent)
	 * @param record the record
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void describe(Schema schema, Class<?> record) {
		if (schema == null || !record.isRecord()) {
			return;
		}
		if (schema.getAllOf() != null) {
			for (Object part : schema.getAllOf()) {
				if (part instanceof Schema partSchema && partSchema.getProperties() != null) {
					describe(partSchema, record);
				}
			}
		}
		Map<String, Schema> properties = schema.getProperties();
		if (properties == null) {
			return;
		}
		for (RecordComponent component : record.getRecordComponents()) {
			JsonProperty jsonProperty = component.getAnnotation(JsonProperty.class);
			String name = jsonProperty != null && !jsonProperty.value().isEmpty() ? jsonProperty.value() : component.getName();
			Schema property = properties.get(name);
			// (@Schema doesn't apply to a record component: it is on the accessor)
			io.swagger.v3.oas.annotations.media.Schema annotation = component.getAccessor()
				.getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class);
			if (property == null || property.getDescription() != null || annotation == null || annotation.description().isEmpty()) {
				continue;
			}
			if (property.get$ref() != null) {
				Schema wrapper = new Schema<>().allOf(List.of(new Schema<>().$ref(property.get$ref())));
				wrapper.setDescription(annotation.description());
				properties.put(name, wrapper);
			}
			else {
				property.setDescription(annotation.description());
			}
		}
	}

	/**
	 * Marks the properties a request needs ({@code @JsonProperty(required = true)}) required: swagger loses them in the
	 * subtypes of a polymorphic request, whose properties are in a part of allOf.
	 *
	 * @param schema the schema of the request (null if absent)
	 * @param record the record of the request
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void require(Schema schema, Class<?> record) {
		if (schema == null || !record.isRecord()) {
			return;
		}
		if (schema.getAllOf() != null) {
			for (Object part : schema.getAllOf()) {
				require((Schema) part, record);
			}
		}
		Map<String, Schema> properties = schema.getProperties();
		if (properties == null) {
			return;
		}
		List<String> required = schema.getRequired() == null ? new ArrayList<>() : new ArrayList<>(schema.getRequired());
		for (RecordComponent component : record.getRecordComponents()) {
			// (@JsonProperty doesn't apply to a record component: it is on the accessor)
			JsonProperty jsonProperty = component.getAccessor().getAnnotation(JsonProperty.class);
			if (jsonProperty == null || !jsonProperty.required()) {
				continue;
			}
			String name = jsonProperty.value().isEmpty() ? component.getName() : jsonProperty.value();
			if (properties.containsKey(name) && !required.contains(name)) {
				required.add(name);
			}
		}
		if (!required.isEmpty()) {
			schema.setRequired(required);
		}
	}

	/**
	 * Marks the properties of a representation required, and nullable unless primitive.
	 *
	 * @param schema the schema of the representation
	 * @param record the record of the representation
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void complete(Schema schema, Class<?> record) {
		Map<String, Schema> properties = schema.getProperties();
		if (properties == null && schema.getAllOf() != null) {
			// A subtype of a polymorphic representation: its properties are in an inline part of allOf
			for (Object part : schema.getAllOf()) {
				if (part instanceof Schema partSchema && partSchema.getProperties() != null) {
					complete(partSchema, record);
				}
			}
			return;
		}
		if (properties == null) {
			return;
		}
		List<String> required = new ArrayList<>();
		for (RecordComponent component : record.getRecordComponents()) {
			if (component.isAnnotationPresent(JsonIgnore.class)) {
				continue;
			}
			JsonProperty jsonProperty = component.getAnnotation(JsonProperty.class);
			String name = jsonProperty != null && !jsonProperty.value().isEmpty() ? jsonProperty.value() : component.getName();
			Schema property = properties.get(name);
			if (property == null) {
				continue;
			}
			required.add(name);
			// An answer is read only as a whole: the requests have their own schemas
			property.setReadOnly(null);
			if (!component.getType().isPrimitive() && !component.isAnnotationPresent(Nonnull.class)) {
				if (property.get$ref() != null) {
					// A sibling of $ref is ignored (OpenAPI 3.0): wrap the reference to make it nullable
					Schema wrapper = new Schema<>().allOf(List.of(new Schema<>().$ref(property.get$ref())));
					wrapper.setNullable(true);
					wrapper.setDescription(property.getDescription());
					properties.put(name, wrapper);
				}
				else {
					property.setNullable(true);
				}
			}
		}
		schema.setRequired(required);
	}

	/**
	 * Collects the records and the polymorphic types (sealed interfaces with subtypes) of a request body, through the
	 * components of its records.
	 *
	 * @param type the type of the body
	 * @param requests the records found, by schema name
	 * @param polymorphic the polymorphic types found, by schema name
	 * @param seen the types already walked
	 */
	private static void collectRequest(Type type, Map<String, Class<?>> requests, Map<String, Class<?>> polymorphic, Set<Type> seen) {
		if (!seen.add(type)) {
			return;
		}
		if (type instanceof ParameterizedType parameterized) {
			for (Type argument : parameterized.getActualTypeArguments()) {
				collectRequest(argument, requests, polymorphic, seen);
			}
			return;
		}
		if (!(type instanceof Class<?> clazz) || !clazz.getPackageName().startsWith(V1Application.class.getPackageName())) {
			return;
		}
		JsonSubTypes subTypes = clazz.getAnnotation(JsonSubTypes.class);
		if (subTypes != null) {
			polymorphic.put(schemaName(clazz), clazz);
			for (JsonSubTypes.Type subType : subTypes.value()) {
				collectRequest(subType.value(), requests, polymorphic, seen);
			}
		}
		if (clazz.isRecord()) {
			requests.put(schemaName(clazz), clazz);
			for (RecordComponent component : clazz.getRecordComponents()) {
				collectRequest(component.getGenericType(), requests, polymorphic, seen);
			}
		}
	}

	/**
	 * Makes the subtypes of a polymorphic schema self-contained: the reference to the base (an allOf part) is removed
	 * (the base is the union of the subtypes: the reference made the types circular), and the type property of each
	 * subtype is its value only. The discriminator maps the values to the subtypes.
	 *
	 * @param schemas the schemas of the document
	 * @param base the base schema
	 * @param type the sealed interface
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void flattenSubtypes(Map<String, Schema> schemas, Schema base, Class<?> type) {
		String property = base.getDiscriminator().getPropertyName();
		List<Schema> oneOf = new ArrayList<>();
		for (JsonSubTypes.Type subType : type.getAnnotation(JsonSubTypes.class).value()) {
			String name = schemaName(subType.value());
			base.getDiscriminator().mapping(subType.name(), "#/components/schemas/" + name);
			oneOf.add(new Schema<>().$ref("#/components/schemas/" + name));
			Schema schema = schemas.get(name);
			if (schema == null) {
				continue;
			}
			if (schema.getAllOf() != null) {
				for (Object part : schema.getAllOf()) {
					Schema partSchema = (Schema) part;
					if (partSchema.get$ref() == null) {
						schema.setProperties(partSchema.getProperties());
						schema.setRequired(partSchema.getRequired());
					}
				}
				schema.setAllOf(null);
				schema.setType("object");
			}
			if (schema.getProperties() == null) {
				schema.setProperties(new LinkedHashMap<>());
			}
			if (!(schema.getProperties().get(property) instanceof Schema)) {
				// The type property written by Jackson, not declared by the record
				Map<String, Schema> properties = new LinkedHashMap<>();
				properties.put(property, new StringSchema());
				properties.putAll(schema.getProperties());
				schema.setProperties(properties);
			}
			Schema typeSchema = (Schema) schema.getProperties().get(property);
			typeSchema.setNullable(null);
			if (typeSchema.getDescription() == null) {
				typeSchema.setDescription("The type");
			}
			typeSchema.setEnum(List.of(subType.name()));
			List<String> required = schema.getRequired() == null ? new ArrayList<>() : new ArrayList<>(schema.getRequired());
			// Always written in an answer, always needed in a request
			if (!required.contains(property)) {
				required.add(0, property);
			}
			schema.setRequired(required);
		}
		if (base.getOneOf() == null || base.getOneOf().isEmpty()) {
			base.setOneOf(oneOf);
		}
		if (base.getProperties() != null && base.getProperties().get(property) instanceof Schema typeSchema
			&& typeSchema.getDescription() == null) {
			typeSchema.setDescription("The type");
		}
	}

	/**
	 * Makes the optional properties of a request nullable (an explicit null clears the value).
	 *
	 * @param schema the schema of the request
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void nullableOptionals(Schema schema) {
		if (schema.getAllOf() != null) {
			for (Object part : schema.getAllOf()) {
				if (part instanceof Schema partSchema) {
					nullableOptionals(partSchema);
				}
			}
		}
		Map<String, Schema> properties = schema.getProperties();
		if (properties == null) {
			return;
		}
		List<String> required = schema.getRequired() == null ? List.of() : schema.getRequired();
		for (Map.Entry<String, Schema> property : properties.entrySet()) {
			if (required.contains(property.getKey()) || Boolean.TRUE.equals(property.getValue().getReadOnly())) {
				continue;
			}
			Schema value = property.getValue();
			if (value.get$ref() != null) {
				Schema wrapper = new Schema<>().allOf(List.of(new Schema<>().$ref(value.get$ref())));
				wrapper.setNullable(true);
				wrapper.setDescription(value.getDescription());
				property.setValue(wrapper);
			}
			else {
				value.setNullable(true);
			}
		}
	}

	/**
	 * Turns the schemas of a Java {@code Object} (an object type without any property) into "any value", in a schema and
	 * the schemas it contains.
	 *
	 * @param schema the schema
	 * @param seen the schemas already walked
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void anyValues(Schema schema, Set<Schema> seen) {
		if (schema == null || !seen.add(schema)) {
			return;
		}
		if (schema.getProperties() != null) {
			for (Object property : schema.getProperties().values()) {
				Schema propertySchema = (Schema) property;
				if (isAnyObject(propertySchema)) {
					propertySchema.setType(null);
					propertySchema.setTypes(null);
				}
				anyValues(propertySchema, seen);
			}
		}
		if (schema.getAdditionalProperties() instanceof Schema additional) {
			if (isAnyObject(additional)) {
				schema.setAdditionalProperties(Boolean.TRUE);
			}
			else {
				anyValues(additional, seen);
			}
		}
		if (schema.getItems() != null) {
			if (isAnyObject(schema.getItems())) {
				schema.getItems().setType(null);
				schema.getItems().setTypes(null);
			}
			anyValues(schema.getItems(), seen);
		}
		if (schema.getAllOf() != null) {
			for (Object part : schema.getAllOf()) {
				anyValues((Schema) part, seen);
			}
		}
	}

	@SuppressWarnings("rawtypes")
	private static boolean isAnyObject(Schema schema) {
		return "object".equals(schema.getType()) && schema.getProperties() == null && schema.getAdditionalProperties() == null
			&& schema.get$ref() == null && schema.getAllOf() == null && schema.getOneOf() == null && schema.getAnyOf() == null;
	}

	private static String httpMethodOf(Method method) {
		for (Annotation annotation : method.getAnnotations()) {
			HttpMethod httpMethod = annotation.annotationType().getAnnotation(HttpMethod.class);
			if (httpMethod != null) {
				return httpMethod.value();
			}
		}
		return null;
	}

	/**
	 * Gets the path of a resource method, as the document has it.
	 *
	 * @param resource the resource class
	 * @param method the resource method
	 * @return the path (with its parameters, without their patterns)
	 */
	private static String pathOf(Class<?> resource, Method method) {
		Path classPath = resource.getAnnotation(Path.class);
		Path methodPath = method.getAnnotation(Path.class);
		String path = ("/" + (classPath == null ? "" : classPath.value()) + "/" + (methodPath == null ? "" : methodPath.value()))
			.replaceAll("/+", "/").replaceAll("\\{([^}:]+):[^}]*}", "{$1}");
		if (path.length() > 1 && path.endsWith("/")) {
			path = path.substring(0, path.length() - 1);
		}
		return path;
	}

	private static Operation operation(OpenAPI openApi, String path, String httpMethod) {
		PathItem item = openApi.getPaths() == null ? null : openApi.getPaths().get(path);
		if (item == null) {
			return null;
		}
		return item.readOperationsMap().get(PathItem.HttpMethod.valueOf(httpMethod));
	}

	/**
	 * Adds a query parameter to an operation, unless it has it already (a path parameter can have the same name).
	 *
	 * @param operation the operation
	 * @param name the name of the parameter
	 * @param schema the schema of its value
	 * @param description its description
	 * @return the parameter (the one the operation already had, if any)
	 */
	private static Parameter add(Operation operation, String name, Schema<?> schema, String description) {
		List<Parameter> parameters = operation.getParameters() == null ? new ArrayList<>() : new ArrayList<>(operation.getParameters());
		for (Parameter parameter : parameters) {
			if (name.equals(parameter.getName()) && "query".equals(parameter.getIn())) {
				return parameter;
			}
		}
		Parameter added = new Parameter().in("query").name(name).required(false).schema(schema).description(description);
		parameters.add(added);
		operation.setParameters(parameters);
		return added;
	}

	/**
	 * Moves the common query parameters, repeated by most operations, to the shared components.
	 *
	 * @param openApi the document
	 * @param endpoints the operations
	 */
	private static void shareParameters(OpenAPI openApi, List<V1OpenApiResponses.Endpoint> endpoints) {
		// The definitions, as any operation has them (but one which declares the parameter itself, with another meaning)
		Operation any = new Operation();
		addListParameters(any, null);
		addSelectionParameters(any, DeviceDto.class, Selection.View.FULL);
		addStatsParameters(any, null);
		Map<String, Parameter> definitions = new LinkedHashMap<>();
		// (the lists have another default view)
		Parameter listView = viewParameter(new Operation(), Selection.View.BRIEF);
		openApi.getComponents().addParameters(LIST_VIEW, listView);
		for (Parameter parameter : any.getParameters()) {
			if (SHARED_PARAMETERS.containsKey(parameter.getName())) {
				definitions.put(parameter.getName(), parameter);
				openApi.getComponents().addParameters(SHARED_PARAMETERS.get(parameter.getName()), parameter);
			}
		}
		for (V1OpenApiResponses.Endpoint endpoint : endpoints) {
			List<Parameter> parameters = endpoint.operation().getParameters();
			if (parameters == null) {
				continue;
			}
			for (Parameter parameter : parameters) {
				Schema<?> items = parameter.getSchema() == null ? null : parameter.getSchema().getItems();
				if (items == null) {
					continue;
				}
				if (parameter.getExplode() == null) {
					// Declared by the resource: swagger drops the style of an array
					parameter.style(Parameter.StyleEnum.FORM).explode(false);
				}
				if (Selection.EXPAND.equals(parameter.getName()) && items.getName() != null) {
					openApi.getComponents().addSchemas(items.getName(), items);
					parameter.setSchema(new ArraySchema().items(new Schema<>().$ref(items.getName())));
				}
			}
			endpoint.operation().setParameters(parameters.stream()
				.map(parameter -> parameter.equals(listView) ? new Parameter().$ref("#/components/parameters/" + LIST_VIEW)
					: parameter.equals(definitions.get(parameter.getName()))
					? new Parameter().$ref("#/components/parameters/" + SHARED_PARAMETERS.get(parameter.getName())) : parameter)
				.toList());
		}
	}

	private static void addListParameters(Operation operation, QuerySchema querySchema) {
		add(operation, ListParams.CURSOR, new StringSchema(), "Position to continue the list from: the cursor of the next link of the "
			+ "previous page (opaque); only the limit and the selection parameters can change from a page to the next one");
		add(operation, ListParams.LIMIT, new IntegerSchema().minimum(BigDecimal.ZERO),
			"Number of items of the page (0: all the items); by default, the page size of the server (100 unless configured otherwise)");
		addValues(operation, ListParams.SORT, fieldNames(querySchema, FieldSpec::sortable).stream().flatMap(name -> Stream.of(name, "-" + name)).toList(),
			"Sort fields, comma-separated, - for a descending order");
		add(operation, ListParams.SEARCH, new StringSchema(), "Free text search" + fieldList(querySchema, FieldSpec::searchable));
		add(operation, ListParams.COUNT, new BooleanSchema(), "true to count the matching items (in count; not counted by default)");
	}

	/**
	 * Declares the filters of a list: a parameter per field and lookup (field=value, field__lookup=value), which can be
	 * repeated.
	 *
	 * @param operation the operation of the list (or of its statistics)
	 * @param querySchema the schema of the list (null if not named, nothing is declared then)
	 * @param scope the field the path of the list fixes, which isn't a filter (empty for none)
	 */
	private static void addFilterParameters(Operation operation, QuerySchema querySchema, String scope) {
		if (querySchema == null) {
			return;
		}
		for (FieldSpec field : querySchema.fields().values()) {
			if (field.name().equals(scope)) {
				continue;
			}
			for (Lookup lookup : Lookup.values()) {
				if (!field.lookups().contains(lookup)) {
					continue;
				}
				String name = lookup == Lookup.EXACT ? field.name() : field.name() + QuerySchema.LOOKUP_SEPARATOR + lookup.suffix();
				Schema<?> value = filterValueSchema(field, lookup);
				String description = "Filter: " + field.name() + " " + lookup.description();
				if (!lookup.isRepeatable()) {
					add(operation, name, value, description);
				}
				else {
					// Repeated: any of the values (none of them for a negated lookup)
					add(operation, name, new ArraySchema().items(value), description).style(Parameter.StyleEnum.FORM).explode(true);
				}
			}
		}
	}

	private static Schema<?> filterValueSchema(FieldSpec field, Lookup lookup) {
		if (lookup == Lookup.EMPTY) {
			return new BooleanSchema();
		}
		if (lookup == Lookup.REGEX || lookup == Lookup.IREGEX) {
			return new StringSchema();
		}
		return switch (field.type()) {
			case STRING -> new StringSchema();
			case INTEGER, REFERENCE -> new IntegerSchema().format("int64");
			case BOOLEAN -> new BooleanSchema();
			case ENUM -> {
				StringSchema values = new StringSchema();
				values.setEnum(field.enumValues());
				yield values;
			}
			// A date (midnight UTC) or a date and time with offset
			case DATE -> new StringSchema().description(DATE_VALUE);
			case DAY -> new StringSchema().format("date");
			case INET -> new StringSchema().description(lookup == Lookup.NET ? "IP subnet (address/length)" : "IP address");
		};
	}

	/**
	 * Lists the fields of a schema which have a capability, for a parameter description.
	 *
	 * @param querySchema the schema (null: nothing)
	 * @param capability the capability (sortable...)
	 * @return the text ("" if no schema)
	 */
	private static String fieldList(QuerySchema querySchema, Predicate<FieldSpec> capability) {
		List<String> names = fieldNames(querySchema, capability);
		return names.isEmpty() ? "" : "; fields: " + String.join(", ", names);
	}

	/**
	 * Lists the fields of a schema which have a capability.
	 *
	 * @param querySchema the schema (null: none)
	 * @param capability the capability (groupable...)
	 * @return the names of the fields
	 */
	private static List<String> fieldNames(QuerySchema querySchema, Predicate<FieldSpec> capability) {
		if (querySchema == null) {
			return List.of();
		}
		return querySchema.fields().values().stream().filter(capability).map(FieldSpec::name).toList();
	}

	// The view an answer has by default: the brief one for the lists, but the ones whose items are full
	private static Selection.View defaultView(Method method) {
		return method.getReturnType() == ListResponse.class && !method.isAnnotationPresent(FullItems.class)
			? Selection.View.BRIEF : Selection.View.FULL;
	}

	private static Parameter viewParameter(Operation operation, Selection.View defaultView) {
		StringSchema view = new StringSchema();
		view.setEnum(List.of("brief", "full"));
		view.setDefault(defaultView.name().toLowerCase(Locale.ROOT));
		return add(operation, Selection.VIEW, view, defaultView == Selection.View.BRIEF
			? "View of the items: brief (the declared schema), or full (all the properties of the object)"
			: "View of the object: full (the declared schema), or brief (the identifying properties only)");
	}

	/**
	 * Declares the parameters selecting the properties of an answer.
	 *
	 * @param operation the operation
	 * @param representation the representation the selection applies to
	 * @param defaultView the view when the request doesn't tell
	 */
	private static void addSelectionParameters(Operation operation, Class<?> representation, Selection.View defaultView) {
		viewParameter(operation, defaultView);
		add(operation, Selection.FIELDS, new StringSchema(), "Properties to write, comma-separated (dotted paths for nested ones); the other ones, even required, are absent from the answer");
		add(operation, Selection.OMIT, new StringSchema(), "Properties not to write, even required, comma-separated");
		if (DtoModel.of(representation).hasRefs()) {
			// (a named schema: the same references can be expanded in all the operations on this representation)
			addValues(operation, Selection.EXPAND, DtoModel.of(representation).refPaths(),
				"References to write in their full view (written even when the view or the fields don't include them), comma-separated")
				.getSchema().getItems().name(schemaName(representation) + "Expand")
				.description("The references of a representation which can be expanded (dotted paths for the nested ones)");
		}
	}

	/**
	 * Declares a parameter taking a comma-separated list of known values.
	 *
	 * @param operation the operation
	 * @param name the name of the parameter
	 * @param values the possible values (empty if they aren't known)
	 * @param description its description
	 * @return the parameter
	 */
	private static Parameter addValues(Operation operation, String name, List<String> values, String description) {
		StringSchema value = new StringSchema();
		value.setEnum(values.isEmpty() ? null : values);
		return add(operation, name, new ArraySchema().items(value), description).style(Parameter.StyleEnum.FORM).explode(false);
	}

	private static void addStatsParameters(Operation operation, QuerySchema querySchema) {
		add(operation, ListParams.SEARCH, new StringSchema(), "Free text search (as in the list)");
		addValues(operation, StatsParams.GROUP_BY, fieldNames(querySchema, FieldSpec::groupable), "Fields to count by (up to two), comma-separated")
			.getSchema().setMaxItems(2);
		StringSchema interval = new StringSchema();
		interval.setEnum(List.of("hour", "day", "week", "month"));
		add(operation, StatsParams.INTERVAL, interval, "Size of the time buckets");
		StringSchema on = new StringSchema();
		List<String> dates = fieldNames(querySchema, field -> field.type() == FieldType.DATE || field.type() == FieldType.DAY);
		on.setEnum(dates.isEmpty() ? null : dates);
		add(operation, StatsParams.ON, on, "Date field of the time buckets");
		add(operation, StatsParams.FROM, new StringSchema().description(DATE_VALUE), "Start of the range (included)");
		add(operation, StatsParams.TO, new StringSchema().description(DATE_VALUE), "End of the range (excluded)");
		add(operation, StatsParams.TIME_ZONE, new StringSchema(), "Time zone of the buckets (IANA name, UTC by default)");
	}
}
