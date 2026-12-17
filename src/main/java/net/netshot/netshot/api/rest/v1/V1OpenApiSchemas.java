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

import java.lang.reflect.ParameterizedType;
import java.lang.reflect.RecordComponent;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.core.util.AnnotationsUtils;
import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.media.BooleanSchema;
import io.swagger.v3.oas.models.media.DateTimeSchema;
import io.swagger.v3.oas.models.media.Discriminator;
import io.swagger.v3.oas.models.media.IntegerSchema;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.NumberSchema;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.media.XML;
import net.netshot.netshot.api.rest.v1.device.AccessProtocol;
import net.netshot.netshot.api.rest.v1.task.TaskParameterCatalog;
import net.netshot.netshot.feature.cluster.ClusterMember;
import net.netshot.netshot.feature.credentials.CredentialSetDefinition;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community;
import net.netshot.netshot.feature.driver.AttributeDefinition;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.hook.HookTrigger;
import net.netshot.netshot.feature.inventory.compliance.CheckResult;
import net.netshot.netshot.feature.inventory.config.ConfigDelta;
import net.netshot.netshot.feature.inventory.device.DeviceAccess;
import net.netshot.netshot.feature.inventory.group.DeviceGroup;
import net.netshot.netshot.feature.vault.HashicorpVaultKv2Instance;
import net.netshot.netshot.platform.net.InterfaceAddress;

/**
 * Completes the schemas of the v1 OpenAPI document:
 * <ul>
 * <li>the enumerations are shared schemas, named after their Java type (the domain enumerations, or the one given by
 * {@code @Schema(implementation = ...)} to a text property), rather than repeated inline;</li>
 * <li>a reference in a request ({@link RefId}) is an ID or an object with an ID;</li>
 * <li>the brief view of each representation is a schema of its own ({@code DeviceBrief}...), which types the
 * references to it ({@link Ref}: the brief view, unless expanded) and the items of the lists in their default
 * view;</li>
 * <li>the body of a {@code PATCH} (JSON merge patch) is the request of the object without required property
 * ({@code DomainPatch}...).</li>
 * </ul>
 */
final class V1OpenApiSchemas {

	/** The suffix of the schemas of the brief views. */
	static final String BRIEF_SUFFIX = "Brief";

	/** The schema of a reference in a request. */
	static final String REF_ID_SCHEMA = "RefId";

	/** The schema of a reference to a driver in a request. */
	static final String DRIVER_REF_SCHEMA = "DriverRef";

	/** The schema of a row of the statistics. */
	private static final String STATS_ROW_SCHEMA = "StatsRow";

	/** The property of a list holding its items. */
	private static final String RESULTS = "results";

	private static final String SCHEMAS = "#/components/schemas/";

	/** The names of the shared schemas of the enumerations, where the name of the Java type isn't the right one. */
	private static final Map<Class<?>, String> ENUM_NAMES = Map.ofEntries(
		Map.entry(CredentialSetDefinition.Kind.class, "CredentialSetType"),
		Map.entry(DeviceGroup.Type.class, "GroupType"),
		Map.entry(CheckResult.ResultOption.class, "ComplianceResultValue"),
		Map.entry(ConfigDelta.Type.class, "ConfigDeltaType"),
		Map.entry(AttributeDefinition.AttributeLevel.class, "AttributeLevel"),
		Map.entry(AttributeDefinition.AttributeType.class, "AttributeType"),
		Map.entry(DeviceAccess.SshHostKeyVerification.class, "SshHostKeyVerification"),
		Map.entry(AccessProtocol.class, "DriverProtocol"),
		Map.entry(DeviceDriver.LocationType.class, "DriverLocationType"),
		Map.entry(DeviceSnmpv3Community.AuthProtocol.class, "SnmpV3AuthProtocol"),
		Map.entry(DeviceSnmpv3Community.PrivProtocol.class, "SnmpV3PrivProtocol"),
		Map.entry(HashicorpVaultKv2Instance.AuthMethod.class, "VaultAuthMethod"),
		Map.entry(HookTrigger.TriggerType.class, "HookTriggerType"),
		Map.entry(InterfaceAddress.AddressUsage.class, "IpAddressUsage"),
		Map.entry(ClusterMember.MastershipStatus.class, "ClusterMemberStatus"));

	private V1OpenApiSchemas() {
	}

	/**
	 * Completes the schemas of a document.
	 *
	 * @param openApi the document
	 * @param answers the records of the answers, by schema name
	 * @param requests the records of the requests, by schema name
	 * @param polymorphic the polymorphic types (of answers and requests), by schema name
	 * @param fullItems the schemas of the lists whose items are full by default ({@link FullItems})
	 * @param roots the classes of the whole answers (which name the root element of their XML form)
	 */
	@SuppressWarnings("rawtypes")
	static void complete(OpenAPI openApi, Map<String, Class<?>> answers, Map<String, Class<?>> requests, Map<String, Class<?>> polymorphic,
		Set<String> fullItems, Set<Class<?>> roots) {
		Map<String, Schema> schemas = openApi.getComponents().getSchemas();
		Map<String, Class<?>> records = new LinkedHashMap<>(answers);
		records.putAll(requests);
		Map<String, Schema> added = new LinkedHashMap<>();
		for (Map.Entry<String, Class<?>> entry : records.entrySet()) {
			Schema schema = schemas.get(entry.getKey());
			if (schema != null && schema.getProperties() != null && entry.getValue().isRecord()) {
				sharedTypes(schema, entry.getValue(), added);
			}
		}
		schemas.putAll(added);
		briefs(schemas, answers, polymorphic, fullItems);
		patches(openApi, schemas);
		schemas.values().forEach(schema -> unions(schemas, schema));
		for (Map.Entry<String, Class<?>> entry : answers.entrySet()) {
			Schema schema = schemas.get(entry.getKey());
			if (schema != null) {
				scalarValues(schema, entry.getValue());
				if (roots.stream().anyMatch(root -> root.isAssignableFrom(entry.getValue()))) {
					schema.setXml(new XML().name(V1EntityProvider.rootName(entry.getValue())));
				}
			}
		}
		statsRows(schemas);
		if (schemas.get("TaskRequest") instanceof Schema request && request.getProperties().get("parameters") instanceof Schema parameters) {
			parameters.setDescription(TaskParameterCatalog.describe());
		}
	}

	/**
	 * Replaces the enumerations and the request references of the properties of a record by shared schemas.
	 *
	 * @param schema the schema of the record
	 * @param record the record class
	 * @param added the shared schemas, added as they are found
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void sharedTypes(Schema schema, Class<?> record, Map<String, Schema> added) {
		Map<String, Schema> properties = schema.getProperties();
		for (RecordComponent component : record.getRecordComponents()) {
			String name = propertyName(component);
			Schema property = name == null ? null : properties.get(name);
			if (property == null) {
				continue;
			}
			Class<?> element = elementOf(component.getGenericType());
			// (@Schema doesn't apply to a record component: it is on the accessor)
			io.swagger.v3.oas.annotations.media.Schema annotation = component.getAccessor()
				.getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class);
			if (annotation != null && annotation.implementation() != Void.class) {
				element = annotation.implementation();
			}
			String shared;
			if (element == RefId.class) {
				shared = REF_ID_SCHEMA;
				added.computeIfAbsent(REF_ID_SCHEMA, _ -> refIdSchema());
				added.computeIfAbsent(RefId.IdObject.class.getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class).name(),
					_ -> new ObjectSchema().addProperty("id", new IntegerSchema().format("int64").description("The ID")).required(List.of("id"))
						.description("A reference to an object by its ID"));
			}
			else if (element == DriverRef.class) {
				shared = DRIVER_REF_SCHEMA;
				added.computeIfAbsent(DRIVER_REF_SCHEMA, _ -> driverRefSchema());
				added.computeIfAbsent(DriverRef.NameObject.class.getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class).name(),
					_ -> new ObjectSchema().addProperty("name", new StringSchema().description("The name of the driver")).required(List.of("name"))
						.description("A reference to a device driver by its name"));
			}
			else if (element != null && element.isEnum()) {
				shared = enumName(element);
				Class<?> enumType = element;
				added.computeIfAbsent(shared, _ -> enumSchema(enumType));
			}
			else {
				continue;
			}
			Schema ref = new Schema<>().$ref(SCHEMAS + shared);
			if ("array".equals(property.getType()) && property.getItems() != null) {
				property.setItems(ref);
				property.getItems().setDescription(null);
			}
			else {
				Schema wrapper = new Schema<>().allOf(List.of(ref));
				wrapper.setNullable(property.getNullable());
				wrapper.setDescription(property.getDescription());
				if (property.getDefault() != null) {
					wrapper.setDefault(property.getDefault());
				}
				properties.put(name, Boolean.TRUE.equals(property.getNullable()) || property.getDescription() != null ? wrapper : ref);
			}
		}
	}

	/**
	 * Types the values of an attribute, result or option (a Java {@code Object}): a text, a number or a boolean.
	 *
	 * @param schema the schema of the record
	 * @param record the record class
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void scalarValues(Schema schema, Class<?> record) {
		if (!record.isRecord() || schema.getProperties() == null) {
			return;
		}
		for (RecordComponent component : record.getRecordComponents()) {
			String name = propertyName(component);
			if (component.getType() == Object.class && schema.getProperties().get(name) instanceof Schema value) {
				value.setOneOf(List.of(new StringSchema(), new NumberSchema(), new BooleanSchema()));
			}
		}
	}

	/**
	 * Gives the rows of the statistics a schema: their count, the start of their time bucket, and a property per
	 * grouped field.
	 *
	 * @param schemas the schemas of the document
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void statsRows(Map<String, Schema> schemas) {
		if (schemas.get("Stats") instanceof Schema stats && stats.getProperties().get(RESULTS) instanceof Schema rows) {
			Schema row = new ObjectSchema()
				.addProperty("start", new DateTimeSchema().description("The start of the time bucket (with an interval only)"))
				.addProperty("count", new IntegerSchema().format("int64").description("The number of objects"))
				.required(List.of("count"))
				.description("Number of objects for a time bucket and/or the values of the grouped fields: a property per grouped field "
					+ "(groupBy), with its value (null: none) or, for a reference field, a reference (id, url, display)");
			row.setAdditionalProperties(Boolean.TRUE);
			schemas.put(STATS_ROW_SCHEMA, row);
			rows.setItems(new Schema<>().$ref(SCHEMAS + STATS_ROW_SCHEMA));
		}
	}

	private static Schema<?> refIdSchema() {
		Schema<?> schema = new Schema<>();
		schema.setOneOf(List.of(new IntegerSchema().format("int64"), new Schema<>().$ref(SCHEMAS + "RefObject")));
		schema.setDescription("Reference to another object: its ID, or an object with its ID (such as the one read)");
		return schema;
	}

	private static Schema<?> driverRefSchema() {
		Schema<?> schema = new Schema<>();
		schema.setOneOf(List.of(new StringSchema(), new Schema<>().$ref(SCHEMAS + "DriverRefObject")));
		schema.setDescription("Reference to a device driver: its name, or an object with its name (such as the one read)");
		return schema;
	}

	private static Schema<?> enumSchema(Class<?> type) {
		StringSchema schema = new StringSchema();
		List<String> values = new ArrayList<>();
		for (Object constant : type.getEnumConstants()) {
			values.add(Json.mapper().convertValue(constant, String.class));
		}
		schema.setEnum(values);
		schema.setDescription(V1OpenApiEnums.descriptionOf(enumName(type)));
		return schema;
	}

	/**
	 * Gets the name of the shared schema of an enumeration: the given one, or the name of the type, prefixed by the
	 * name of the class it is in ({@code DeviceStatus} for {@code Device.Status}).
	 *
	 * @param type the enumeration
	 * @return the name
	 */
	static String enumName(Class<?> type) {
		String name = ENUM_NAMES.get(type);
		if (name != null) {
			return name;
		}
		return type.getEnclosingClass() == null ? type.getSimpleName() : type.getEnclosingClass().getSimpleName() + type.getSimpleName();
	}

	/**
	 * Creates the schemas of the brief views, and types the references with them.
	 *
	 * @param schemas the schemas of the document
	 * @param answers the records of the answers, by schema name
	 * @param polymorphic the polymorphic types, by schema name
	 * @param fullItems the schemas of the lists whose items are full by default
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void briefs(Map<String, Schema> schemas, Map<String, Class<?>> answers, Map<String, Class<?>> polymorphic,
		Set<String> fullItems) {
		Set<String> viewed = viewedBriefly(schemas, answers, polymorphic, fullItems);
		Map<String, Schema> briefs = new LinkedHashMap<>();
		for (Map.Entry<String, Class<?>> answer : answers.entrySet()) {
			Schema schema = schemas.get(answer.getKey());
			Class<?> record = answer.getValue();
			if (schema == null || schema.getProperties() == null || !record.isRecord() || !viewed.contains(answer.getKey())) {
				continue;
			}
			DtoModel model = DtoModel.of(record);
			Set<String> names = new LinkedHashSet<>();
			if (model.typeId() != null) {
				names.add(model.typeId().getKey());
			}
			names.addAll(model.briefNames());
			Map<String, Schema> properties = schema.getProperties();
			if (names.isEmpty() || names.containsAll(properties.keySet())) {
				continue;
			}
			ObjectSchema brief = new ObjectSchema();
			brief.setDescription("Brief view of " + answer.getKey() + " (the default view of the lists, and the form of a reference)");
			List<String> required = new ArrayList<>();
			for (Map.Entry<String, Schema> property : properties.entrySet()) {
				if (names.contains(property.getKey())) {
					brief.addProperty(property.getKey(), property.getValue());
					if (schema.getRequired() != null && schema.getRequired().contains(property.getKey())) {
						required.add(property.getKey());
					}
				}
			}
			brief.setRequired(required);
			briefs.put(answer.getKey() + BRIEF_SUFFIX, brief);
		}
		for (String base : polymorphic.keySet()) {
			Schema schema = schemas.get(base);
			if (schema == null || schema.getOneOf() == null || schema.getDiscriminator() == null || base.endsWith("Request")) {
				continue;
			}
			List<Schema> oneOf = new ArrayList<>();
			Discriminator discriminator = new Discriminator().propertyName(schema.getDiscriminator().getPropertyName());
			boolean complete = true;
			for (Map.Entry<String, String> mapping : schema.getDiscriminator().getMapping().entrySet()) {
				String briefName = mapping.getValue().substring(SCHEMAS.length()) + BRIEF_SUFFIX;
				complete &= briefs.containsKey(briefName);
				oneOf.add(new Schema<>().$ref(SCHEMAS + briefName));
				discriminator.mapping(mapping.getKey(), SCHEMAS + briefName);
			}
			if (complete) {
				Schema brief = new Schema<>();
				brief.setOneOf(oneOf);
				brief.setDiscriminator(discriminator);
				brief.setDescription("Brief view of " + base);
				briefs.put(base + BRIEF_SUFFIX, brief);
			}
		}
		schemas.putAll(briefs);
		// The items of the lists are written in their brief view by default
		for (Map.Entry<String, Class<?>> answer : answers.entrySet()) {
			Schema items = answer.getValue() == ListResponse.class && !fullItems.contains(answer.getKey())
				? itemsOf(schemas.get(answer.getKey())) : null;
			if (items != null && schemas.containsKey(items.get$ref().substring(SCHEMAS.length()) + BRIEF_SUFFIX)) {
				String full = items.get$ref().substring(SCHEMAS.length());
				items.set$ref(items.get$ref() + BRIEF_SUFFIX);
				((Schema) schemas.get(answer.getKey()).getProperties().get(RESULTS)).setDescription(
					"The items of the page, in their brief view by default (" + full + " with view=full)");
			}
		}
		// The references are written in their brief view
		for (Map.Entry<String, Class<?>> answer : answers.entrySet()) {
			Schema schema = schemas.get(answer.getKey());
			if (schema == null || schema.getProperties() == null || !answer.getValue().isRecord()) {
				continue;
			}
			for (RecordComponent component : answer.getValue().getRecordComponents()) {
				String name = propertyName(component);
				if (name == null || !component.isAnnotationPresent(Ref.class) || !(schema.getProperties().get(name) instanceof Schema property)) {
					continue;
				}
				Schema ref = property.getItems() != null ? property.getItems() : property;
				if (ref.getAllOf() != null && ref.getAllOf().size() == 1) {
					ref = (Schema) ref.getAllOf().get(0);
				}
				if (ref.get$ref() != null && schemas.containsKey(ref.get$ref().substring(SCHEMAS.length()) + BRIEF_SUFFIX)) {
					ref.set$ref(ref.get$ref() + BRIEF_SUFFIX);
				}
			}
		}
	}

	/**
	 * Finds the representations which are written in their brief view: the items of the lists (their default view),
	 * the objects of the references, and the subtypes of those which are polymorphic.
	 *
	 * @param schemas the schemas of the document
	 * @param answers the records of the answers, by schema name
	 * @param polymorphic the polymorphic types, by schema name
	 * @param fullItems the schemas of the lists whose items are full by default
	 * @return the names of their schemas
	 */
	@SuppressWarnings("rawtypes")
	private static Set<String> viewedBriefly(Map<String, Schema> schemas, Map<String, Class<?>> answers, Map<String, Class<?>> polymorphic,
		Set<String> fullItems) {
		Set<String> viewed = new LinkedHashSet<>();
		for (Map.Entry<String, Class<?>> answer : answers.entrySet()) {
			if (answer.getValue() == ListResponse.class) {
				Schema items = fullItems.contains(answer.getKey()) ? null : itemsOf(schemas.get(answer.getKey()));
				if (items != null) {
					viewed.add(items.get$ref().substring(SCHEMAS.length()));
				}
			}
			else if (answer.getValue().isRecord()) {
				for (DtoModel.Prop prop : DtoModel.of(answer.getValue()).props()) {
					if (prop.ref() && prop.target() != null) {
						viewed.add(schemaName(prop.target()));
					}
				}
			}
		}
		for (String name : List.copyOf(viewed)) {
			Schema schema = schemas.get(name);
			if (polymorphic.containsKey(name) && schema != null && schema.getDiscriminator() != null) {
				schema.getDiscriminator().getMapping().values().forEach(ref -> viewed.add(((String) ref).substring(SCHEMAS.length())));
			}
		}
		return viewed;
	}

	/**
	 * Gets the schema of the items of a list.
	 *
	 * @param list the schema of the list (null if absent)
	 * @return the reference to the schema of the items, or null
	 */
	@SuppressWarnings("rawtypes")
	private static Schema itemsOf(Schema list) {
		return list != null && list.getProperties() != null && list.getProperties().get(RESULTS) instanceof Schema results
			&& results.getItems() != null && results.getItems().get$ref() != null ? results.getItems() : null;
	}

	/**
	 * Wraps the references to a union (a polymorphic schema) in oneOf rather than in allOf (which carries what a
	 * reference can't have, as its description): the generators read allOf as an inheritance, and drop the
	 * discriminator.
	 *
	 * @param schemas the schemas of the document
	 * @param schema the schema whose properties are completed
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static void unions(Map<String, Schema> schemas, Schema schema) {
		if (schema.getProperties() == null) {
			return;
		}
		for (Object value : schema.getProperties().values()) {
			Schema property = (Schema) value;
			if (property.getAllOf() != null && property.getAllOf().size() == 1 && property.getAllOf().get(0) instanceof Schema ref
				&& ref.get$ref() != null && schemas.get(ref.get$ref().substring(SCHEMAS.length())) instanceof Schema target
				&& target.getOneOf() != null) {
				property.setAllOf(null);
				property.setOneOf(List.of(ref));
			}
		}
	}

	private static String schemaName(Class<?> type) {
		io.swagger.v3.oas.annotations.media.Schema schema = type.getAnnotation(io.swagger.v3.oas.annotations.media.Schema.class);
		return schema != null && !schema.name().isEmpty() ? schema.name() : type.getSimpleName();
	}

	/**
	 * Types the bodies of the {@code PATCH} operations with the request of the {@code PUT} of the same path, without
	 * required property ({@code DomainPatch}...).
	 *
	 * @param openApi the document
	 * @param schemas the schemas of the document
	 */
	@SuppressWarnings("rawtypes")
	private static void patches(OpenAPI openApi, Map<String, Schema> schemas) {
		for (PathItem item : openApi.getPaths().values()) {
			Operation patch = item.getPatch();
			Operation put = item.getPut();
			if (patch == null || put == null || patch.getRequestBody() == null || put.getRequestBody() == null) {
				continue;
			}
			MediaType putJson = put.getRequestBody().getContent().get(jakarta.ws.rs.core.MediaType.APPLICATION_JSON);
			String request = putJson == null || putJson.getSchema() == null || putJson.getSchema().get$ref() == null ? null
				: putJson.getSchema().get$ref().substring(SCHEMAS.length());
			if (request == null || !schemas.containsKey(request)) {
				continue;
			}
			String name = patchSchema(schemas, request);
			for (MediaType mediaType : patch.getRequestBody().getContent().values()) {
				mediaType.setSchema(new Schema<>().$ref(SCHEMAS + name));
			}
		}
		if (!Json.pretty(openApi).contains("\"" + SCHEMAS + "JsonNode\"")) {
			schemas.remove("JsonNode");
		}
	}

	/**
	 * Creates (once) the merge patch schema of a request schema.
	 *
	 * @param schemas the schemas of the document
	 * @param request the name of the request schema
	 * @return the name of the patch schema
	 */
	@SuppressWarnings({"rawtypes", "unchecked"})
	private static String patchSchema(Map<String, Schema> schemas, String request) {
		String name = (request.endsWith("Request") ? request.substring(0, request.length() - "Request".length()) : request) + "Patch";
		if (schemas.containsKey(name)) {
			return name;
		}
		Schema source = schemas.get(request);
		Schema patch;
		if (source.getOneOf() != null) {
			// Any of them: without its type, a patch can be valid for several ones
			List<Schema> anyOf = new ArrayList<>();
			for (Object part : source.getOneOf()) {
				String ref = ((Schema) part).get$ref();
				anyOf.add(new Schema<>().$ref(SCHEMAS + patchSchema(schemas, ref.substring(SCHEMAS.length()))));
			}
			patch = new Schema<>();
			patch.setAnyOf(anyOf);
		}
		else {
			patch = new ObjectSchema();
			Map<String, Schema> properties = new LinkedHashMap<>();
			for (Map.Entry<String, Schema> property : ((Map<String, Schema>) source.getProperties()).entrySet()) {
				// Without the default value: an absent property is unchanged
				Schema copy = AnnotationsUtils.clone(property.getValue(), false);
				copy.setDefault(null);
				copy.setDefaultSetFlag(false);
				properties.put(property.getKey(), copy);
			}
			patch.setProperties(properties);
		}
		patch.setDescription("JSON merge patch (RFC 7396) of " + request + ": the properties to change only; null clears an optional one, "
			+ "a list is replaced as a whole");
		schemas.put(name, patch);
		return name;
	}

	/**
	 * Gets the name of the JSON property of a record component.
	 *
	 * @param component the component
	 * @return the name, or null if it isn't written
	 */
	private static String propertyName(RecordComponent component) {
		if (component.isAnnotationPresent(JsonIgnore.class)) {
			return null;
		}
		JsonProperty jsonProperty = component.getAnnotation(JsonProperty.class);
		return jsonProperty != null && !jsonProperty.value().isEmpty() ? jsonProperty.value() : component.getName();
	}

	/**
	 * Gets the class of a property, or of the elements of a collection property.
	 *
	 * @param type the type of the property
	 * @return the class, or null
	 */
	private static Class<?> elementOf(Type type) {
		if (type instanceof Class<?> c) {
			return c;
		}
		if (type instanceof ParameterizedType p && p.getRawType() instanceof Class<?> raw && Collection.class.isAssignableFrom(raw)
			&& p.getActualTypeArguments().length == 1 && p.getActualTypeArguments()[0] instanceof Class<?> element) {
			return element;
		}
		return null;
	}
}
