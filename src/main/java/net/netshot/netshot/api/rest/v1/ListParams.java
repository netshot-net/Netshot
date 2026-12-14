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

import jakarta.inject.Inject;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.config.Setting;
import net.netshot.netshot.platform.database.Page;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.Criterion;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.Lookup;
import net.netshot.netshot.platform.query.QuerySchema;
import net.netshot.netshot.platform.query.SortOrder;

/**
 * Reads the list query of a v1 list request: the window ({@code cursor}, {@code limit}), the order
 * ({@code sort=name,-changeDate}), the free text search ({@code q}), whether to count ({@code count}), and the
 * filters (every other parameter, {@code <field>[__<lookup>]=<value>}, checked against the {@link QuerySchema}
 * of the list). The parameters of the field selection ({@link Selection}) are left to it. An unknown parameter
 * is refused.
 */
@V1Component
public final class ListParams {

	/** Cursor parameter: the position to continue from (see {@link ListCursor}). */
	public static final String CURSOR = "cursor";

	/** The offset parameter, which the v1 API doesn't have (the pages follow each other by cursor). */
	private static final String OFFSET = "offset";

	/** Limit parameter. */
	public static final String LIMIT = "limit";

	/** Sort parameter. */
	public static final String SORT = "sort";

	/** Free text search parameter. */
	public static final String SEARCH = "q";

	/** Count parameter. */
	public static final String COUNT = "count";

	/**
	 * The internal parameter telling that the list is exported (CSV or Excel), set by the export negotiation
	 * (the value is the format) and never by a client (it is removed from the requests).
	 */
	public static final String EXPORT = "_export";

	/** The parameters which are not filters. */
	private static final Set<String> RESERVED;

	static {
		Set<String> reserved = new HashSet<>(Selection.PARAMETERS);
		reserved.addAll(Set.of(CURSOR, LIMIT, SORT, SEARCH, COUNT, EXPORT));
		RESERVED = Set.copyOf(reserved);
	}

	/** The number of items of a page when the request gives no limit. */
	static final Setting<Integer> DEFAULT_PAGE_SIZE = Setting.integer("netshot.http.api.pagesize.default")
		.defaultValue(100).range(1, Integer.MAX_VALUE).live();

	/** The maximum number of rows of an export. */
	static final Setting<Integer> EXPORT_MAX_ROWS = Setting.integer("netshot.http.api.export.maxrows")
		.defaultValue(100000).range(1, 5000000).live();

	/** The default page size, from the configuration. */
	private final ConfigStore.Binding<Integer> pageSize;

	/** The maximum number of rows of an export, from the configuration. */
	private final ConfigStore.Binding<Integer> exportRows;

	/**
	 * Creates the reader of the list parameters (one for the application: it binds the configuration).
	 *
	 * @param config the configuration store (the default page size and the maximum number of rows of an export)
	 */
	@Inject
	public ListParams(ConfigStore config) {
		this.pageSize = config.bind(current -> current.get(DEFAULT_PAGE_SIZE));
		this.exportRows = config.bind(current -> current.get(EXPORT_MAX_ROWS));
	}

	/**
	 * Gets the number of items of a page when the request gives no limit.
	 *
	 * @return the default page size
	 */
	public int defaultPageSize() {
		return this.pageSize.get();
	}

	/**
	 * Gets the maximum number of rows of an export (CSV or Excel), which is not paged: all the rows are written
	 * unless the request has a limit.
	 *
	 * @return the maximum number of rows
	 */
	public int exportMaxRows() {
		return this.exportRows.get();
	}

	/**
	 * Reads the list query of a request. An export ({@link #EXPORT}) has no page by default: it asks for one row
	 * more than {@link #exportMaxRows()} (so that a bigger export is detected and refused), unless the request
	 * has a {@code limit}, which can then be up to {@link #exportMaxRows()}. {@code limit=0} asks for all the
	 * items (no page). A {@code cursor} continues the list after the last item of the previous page; it must come
	 * from the same list (same path and parameters, but the limit, the count and the selection).
	 *
	 * @param uriInfo the request URI (the path and the query parameters)
	 * @param schema what the list can be filtered and sorted on
	 * @param handled the other parameters the resource reads itself (not filters)
	 * @return the list query
	 * @throws NetshotException if a parameter is unknown or invalid
	 */
	public ListQuery parse(UriInfo uriInfo, QuerySchema schema, String... handled) {
		return this.parse(uriInfo.getQueryParameters(), uriInfo.getPath(), schema, handled);
	}

	/**
	 * Reads the list query of a request, given its query parameters only (the scope of a cursor is then the parameters).
	 *
	 * @param params the query parameters
	 * @param schema what the list can be filtered and sorted on
	 * @param handled the other parameters the resource reads itself (not filters)
	 * @return the list query
	 * @throws NetshotException if a parameter is unknown or invalid
	 */
	ListQuery parse(MultivaluedMap<String, String> params, QuerySchema schema, String... handled) {
		return this.parse(params, null, schema, handled);
	}

	private ListQuery parse(MultivaluedMap<String, String> params, String path, QuerySchema schema, String... handled) {
		if (params.containsKey(OFFSET)) {
			throw NetshotException.invalidParameter(OFFSET, "There is no offset: follow the next link of a page (cursor)");
		}
		Integer limit = integer(params, LIMIT, 0);
		if (params.containsKey(EXPORT)) {
			if (limit == null || limit == 0) {
				limit = this.exportMaxRows() + 1;
			}
			else if (limit > this.exportMaxRows()) {
				throw NetshotException.invalidParameter(LIMIT, "The limit of an export can't be more than %d".formatted(this.exportMaxRows()));
			}
		}
		else if (limit == null) {
			limit = this.defaultPageSize();
		}
		else if (limit == 0) {
			limit = null;
		}
		String countText = single(params, COUNT);
		boolean count = false;
		if (countText != null) {
			if ("true".equalsIgnoreCase(countText.trim())) {
				count = true;
			}
			else if (!"false".equalsIgnoreCase(countText.trim())) {
				throw NetshotException.invalidParameter(COUNT, "Invalid count parameter: true or false is expected");
			}
		}
		String sortText = single(params, SORT);
		List<SortOrder> sort = sortText == null ? List.of() : schema.sort(SORT, sortText);
		String cursor = single(params, CURSOR);
		List<Object> after = cursor == null ? null
			: ListCursor.decode(cursor, ListCursor.scope(path, params), schema.positionTypes(sort));
		String search = single(params, SEARCH);
		Set<String> skipped = Set.of(handled);
		List<Criterion> criteria = new ArrayList<>();
		for (Map.Entry<String, List<String>> param : params.entrySet()) {
			if (RESERVED.contains(param.getKey()) || skipped.contains(param.getKey())) {
				continue;
			}
			criteria.add(schema.criterion(param.getKey(), param.getValue()));
		}
		return new ListQuery(criteria, search, sort, new Page(null, limit), count, after);
	}

	/**
	 * Restricts a list query to the objects of the path of the list (the configurations of a device...): the field
	 * the path fixes isn't a filter of such a list.
	 *
	 * @param query the list query read from the request
	 * @param scope the criterion of the path (null: none)
	 * @return the restricted query
	 * @throws NetshotException if the request filters on the field of the path
	 */
	public static ListQuery scoped(ListQuery query, Criterion scope) {
		if (scope == null) {
			return query;
		}
		for (Criterion criterion : query.criteria()) {
			if (criterion.field().equals(scope.field())) {
				String parameter = criterion.lookup() == Lookup.EXACT ? criterion.field()
					: criterion.field() + QuerySchema.LOOKUP_SEPARATOR + criterion.lookup().suffix();
				throw NetshotException.invalidParameter(parameter,
					"Unknown parameter '%s': the list is already restricted to its %s".formatted(parameter, scope.field()));
			}
		}
		return query.and(scope);
	}

	/**
	 * Checks that a request which isn't a list has no other query parameter than the selection ones
	 * ({@link Selection#PARAMETERS}) and the given ones.
	 *
	 * @param params the query parameters
	 * @param handled the other parameters the resource reads
	 * @throws NetshotException if there is another parameter
	 */
	public static void checkSelectionOnly(MultivaluedMap<String, String> params, String... handled) {
		Set<String> skipped = Set.of(handled);
		for (String name : params.keySet()) {
			if (!Selection.PARAMETERS.contains(name) && !skipped.contains(name)) {
				throw NetshotException.invalidParameter(name, "Unknown parameter '%s'".formatted(name));
			}
		}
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

	private static Integer integer(MultivaluedMap<String, String> params, String name, int min) {
		String text = single(params, name);
		if (text == null) {
			return null;
		}
		try {
			int value = Integer.parseInt(text.trim());
			if (value < min) {
				throw NetshotException.invalidParameter(name, "The parameter '%s' must be at least %d".formatted(name, min));
			}
			return value;
		}
		catch (NumberFormatException e) {
			throw NetshotException.invalidParameter(name, "Invalid parameter '%s': an integer is expected".formatted(name));
		}
	}
}
