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

import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import com.fasterxml.jackson.core.JsonGenerator;
import com.fasterxml.jackson.databind.SerializerProvider;

import jakarta.ws.rs.core.MultivaluedMap;
import net.netshot.netshot.platform.error.NetshotException;

/**
 * What a client asked to see of a representation:
 * <ul>
 * <li>{@code view=brief|full}: the brief view (the {@link Brief} properties, with {@code id}, {@code url} and
 * {@code display}), or every property;</li>
 * <li>{@code fields=name,mgmtDomain.name}: only these properties (and {@code id}), dotted paths for the nested
 * objects; it replaces the view;</li>
 * <li>{@code omit=attributes,accesses}: every property but these;</li>
 * <li>{@code expand=mgmtDomain}: the full form of these referenced objects ({@link Ref}), which are otherwise
 * written in their brief view; an expanded reference is written even when the view or the fields don't include it
 * (but it can't be omitted).</li>
 * </ul>
 * The parameters can be repeated or hold comma-separated values. The paths are checked against the
 * {@link DtoModel} of the representation (400 for an unknown property). The selection is applied by
 * {@link V1EntityProvider} while it writes the response, whatever the format.
 */
public final class Selection {

	/** The views. */
	public enum View {
		/** The brief view. */
		BRIEF,
		/** All the properties. */
		FULL
	}

	/** Name of the view parameter. */
	public static final String VIEW = "view";

	/** Name of the fields parameter. */
	public static final String FIELDS = "fields";

	/** Name of the omit parameter. */
	public static final String OMIT = "omit";

	/** Name of the expand parameter. */
	public static final String EXPAND = "expand";

	/** The query parameters of the selection. */
	public static final Set<String> PARAMETERS = Set.of(VIEW, FIELDS, OMIT, EXPAND);

	/** The name of the request attribute holding the selection to apply to the response. */
	static final String ATTRIBUTE = Selection.class.getName();

	/**
	 * A tree of property paths: {@code a.b,a.c,d} is {@code {a: {b: {}, c: {}}, d: {}}}.
	 */
	private static final class PathTree {
		private final Map<String, PathTree> children = new LinkedHashMap<>();

		PathTree child(String name) {
			return this.children.get(name);
		}

		boolean isLeaf() {
			return this.children.isEmpty();
		}

		void add(List<String> path) {
			PathTree tree = this;
			for (String name : path) {
				tree = tree.children.computeIfAbsent(name, _ -> new PathTree());
			}
		}
	}

	/** The model of the representation. */
	private final DtoModel model;

	/** The view. */
	private final View view;

	/** The selected fields (null if not restricted). */
	private final PathTree fields;

	/** The omitted fields. */
	private final PathTree omit;

	/** The expanded references. */
	private final PathTree expand;

	private Selection(DtoModel model, View view, PathTree fields, PathTree omit, PathTree expand) {
		this.model = model;
		this.view = view;
		this.fields = fields;
		this.omit = omit;
		this.expand = expand;
	}

	/**
	 * Reads the selection of the request.
	 *
	 * @param params the query parameters
	 * @param type the class of the representation (of the items, for a list)
	 * @param defaultView the view when the request doesn't tell
	 * @return the selection
	 * @throws NetshotException if a parameter is invalid
	 */
	public static Selection of(MultivaluedMap<String, String> params, Class<?> type, View defaultView) {
		DtoModel model = DtoModel.of(type);
		View view = defaultView;
		String viewText = single(params, VIEW);
		if (viewText != null) {
			try {
				view = View.valueOf(viewText.trim().toUpperCase(Locale.ROOT));
			}
			catch (IllegalArgumentException e) {
				throw NetshotException.invalidParameter(VIEW, "Invalid view '%s': brief or full is expected".formatted(viewText));
			}
		}
		PathTree fields = params.containsKey(FIELDS) ? paths(params, FIELDS, model, false) : null;
		PathTree omit = paths(params, OMIT, model, false);
		if (params.containsKey(EXPAND) && !model.hasRefs()) {
			throw NetshotException.invalidParameter(EXPAND, "Unknown parameter '%s': there is no reference to expand".formatted(EXPAND));
		}
		PathTree expand = paths(params, EXPAND, model, true);
		checkNotOmitted(expand, omit, "");
		return new Selection(model, view, fields, omit, expand);
	}

	// An expanded reference can't be omitted (nor what holds it)
	private static void checkNotOmitted(PathTree expand, PathTree omit, String prefix) {
		for (Map.Entry<String, PathTree> child : expand.children.entrySet()) {
			String path = prefix + child.getKey();
			PathTree omitted = omit.child(child.getKey());
			if (omitted != null && omitted.isLeaf()) {
				throw NetshotException.invalidParameter(OMIT, "The property '%s' can't be both omitted and expanded".formatted(path));
			}
			if (omitted != null) {
				checkNotOmitted(child.getValue(), omitted, path + ".");
			}
		}
	}

	/**
	 * Builds the selection writing everything (full view, no restriction).
	 *
	 * @param type the class of the representation
	 * @return the selection
	 */
	public static Selection full(Class<?> type) {
		return new Selection(DtoModel.of(type), View.FULL, null, new PathTree(), new PathTree());
	}

	/**
	 * Tells whether a property (top level path) is part of the selection: to skip loading what won't be
	 * written.
	 *
	 * @param name the name of the property
	 * @return true if the property will be written
	 */
	public boolean includes(String name) {
		if (this.expand.child(name) != null) {
			return true;
		}
		if (this.fields != null) {
			return this.fields.child(name) != null;
		}
		PathTree omitted = this.omit.child(name);
		if (omitted != null && omitted.isLeaf()) {
			return false;
		}
		DtoModel.Prop prop = this.model.anyProp(name);
		return this.view == View.FULL || (prop != null && prop.brief());
	}

	/**
	 * Tells whether a reference (top level property) is written in its full view (expanded, or a nested field
	 * selected): to load the full referenced object only then.
	 *
	 * @param name the name of the property
	 * @return true if the referenced object is written in full
	 */
	public boolean expands(String name) {
		if (!this.includes(name)) {
			return false;
		}
		PathTree selected = this.fields == null ? null : this.fields.child(name);
		return this.expand.child(name) != null || (selected != null && !selected.isLeaf());
	}

	/**
	 * Gets the selection applied to the objects of a property (top level): to load what these objects refer to in turn.
	 *
	 * @param name the name of the property, whose value is an object or a list of objects
	 * @return the selection of the nested objects
	 */
	public Selection nested(String name) {
		DtoModel.Prop prop = this.model.anyProp(name);
		PathTree childFields = this.fields == null ? null : this.fields.child(name);
		PathTree childOmit = this.omit.child(name);
		PathTree childExpand = this.expand.child(name);
		return new Selection(prop.model(), prop.ref() && !this.expands(name) ? View.BRIEF : View.FULL,
			childFields == null || childFields.isLeaf() ? null : childFields,
			childOmit == null ? new PathTree() : childOmit, childExpand == null ? new PathTree() : childExpand);
	}

	/**
	 * Tells whether the selection writes no other top level property than the given ones (to choose a lighter
	 * query when it is enough).
	 *
	 * @param available the properties a lighter query fills
	 * @return true if every written property is available
	 */
	public boolean onlyIncludes(Set<String> available) {
		return this.model.names().stream().filter(this::includes).allMatch(available::contains);
	}

	private static String single(MultivaluedMap<String, String> params, String name) {
		List<String> values = params.get(name);
		if (values == null || values.isEmpty()) {
			return null;
		}
		if (values.size() > 1) {
			throw NetshotException.invalidParameter(name, "The parameter '%s' can only be given once".formatted(name));
		}
		return values.get(0);
	}

	/**
	 * Reads and checks the paths of a parameter.
	 *
	 * @param params the query parameters
	 * @param parameter the parameter name
	 * @param root the model of the representation
	 * @param refs whether the last element of each path must be a reference ({@code expand})
	 * @return the tree of the paths
	 */
	private static PathTree paths(MultivaluedMap<String, String> params, String parameter, DtoModel root, boolean refs) {
		PathTree tree = new PathTree();
		List<String> values = params.get(parameter);
		if (values == null) {
			return tree;
		}
		for (String value : values) {
			for (String item : value.split(",")) {
				String pathText = item.trim();
				if (pathText.isEmpty()) {
					continue;
				}
				List<String> path = List.of(pathText.split("\\."));
				DtoModel model = root;
				for (int i = 0; i < path.size(); i++) {
					DtoModel.Prop prop = model == null ? null : model.anyProp(path.get(i));
					if (prop == null) {
						throw NetshotException.invalidParameter(parameter,
							"Unknown property '%s' in parameter '%s'".formatted(pathText, parameter));
					}
					boolean last = i == path.size() - 1;
					if (refs && last && !prop.ref()) {
						throw NetshotException.invalidParameter(parameter,
							"The property '%s' isn't a reference to another object and can't be expanded".formatted(pathText));
					}
					model = prop.model();
				}
				tree.add(path);
			}
		}
		return tree;
	}

	/**
	 * Writes a representation with the selection applied: only the selected properties are written (the brief view
	 * of a referenced object unless it is expanded), the values themselves are written by Jackson.
	 *
	 * @param generator the generator (of the mapper of the response format)
	 * @param provider the serializer provider of the mapper, for the values
	 * @param value the representation (a record, or a collection of records)
	 * @throws IOException if the representation can't be written
	 */
	public void write(JsonGenerator generator, SerializerProvider provider, Object value) throws IOException {
		write(generator, provider, value, this.model, this.view, this.fields, this.omit, this.expand);
	}

	private static void write(JsonGenerator generator, SerializerProvider provider, Object value, DtoModel model, View view,
		PathTree fields, PathTree omit, PathTree expand) throws IOException {
		if (value instanceof Collection<?> items && model != null) {
			generator.writeStartArray();
			for (Object item : items) {
				write(generator, provider, item, model, view, fields, omit, expand);
			}
			generator.writeEndArray();
			return;
		}
		if (value == null || model == null || !value.getClass().isRecord()) {
			provider.defaultSerializeValue(value, generator);
			return;
		}
		DtoModel record = model.resolve(value);
		Set<String> keep = null;
		if (fields != null && !fields.isLeaf()) {
			keep = new LinkedHashSet<>(fields.children.keySet());
			keep.add("id");
		}
		else if (view == View.BRIEF) {
			keep = record.briefNames();
		}
		if (keep != null && model.isPolymorphic()) {
			keep.add("type");
		}
		if (keep != null && expand != null) {
			keep.addAll(expand.children.keySet());
		}
		generator.writeStartObject(value);
		Map.Entry<String, String> typeId = record.typeId();
		if (typeId != null && isWritten(typeId.getKey(), keep, omit)) {
			generator.writeStringField(typeId.getKey(), typeId.getValue());
		}
		for (DtoModel.Prop prop : record.props()) {
			String name = prop.name();
			if (!isWritten(name, keep, omit)) {
				continue;
			}
			generator.writeFieldName(name);
			Object propValue = prop.get(value);
			if (prop.target() == null) {
				provider.defaultSerializeValue(propValue, generator);
				continue;
			}
			PathTree childFields = fields == null ? null : fields.child(name);
			PathTree childExpand = expand == null ? null : expand.child(name);
			boolean expanded = childExpand != null || (childFields != null && !childFields.isLeaf());
			View childView = prop.ref() && !expanded ? View.BRIEF : View.FULL;
			write(generator, provider, propValue, prop.model(), childView,
				childFields == null || childFields.isLeaf() ? null : childFields,
				omit == null ? null : omit.child(name), childExpand);
		}
		generator.writeEndObject();
	}

	private static boolean isWritten(String name, Set<String> keep, PathTree omit) {
		PathTree omitted = omit == null ? null : omit.child(name);
		return (keep == null || keep.contains(name)) && (omitted == null || !omitted.isLeaf());
	}
}
