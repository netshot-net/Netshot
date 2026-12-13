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
package net.netshot.netshot.platform.query;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;

/**
 * Answers a list query ({@link ListQuery}) on values which are held in memory: the aggregates (distinct values
 * with counts) and the other small reference lists which are not rows of a table, so that they have no
 * {@link net.netshot.netshot.platform.database.QueryMapping}. The fields are declared once as {@link Column}s;
 * they give the {@link #schema()} and the way to filter, search and sort the values.
 *
 * <p>Only the text and integer fields are supported (the text ones are compared as text, the integer ones as
 * {@code Long}), with the lookups which need neither a regular expression nor a database function.</p>
 *
 * @param <T> the type of the values
 */
public final class InMemoryList<T> {

	/**
	 * A field of the values.
	 *
	 * @param <T> the type of the values
	 * @param name the name of the field
	 * @param type the type of the field ({@link FieldType#STRING} or {@link FieldType#INTEGER})
	 * @param getter reads the field of a value (a {@code String} or a {@code Number}, null if there is none)
	 * @param searchable whether the free text search looks into the field (text fields only)
	 */
	public record Column<T>(String name, FieldType type, Function<T, Object> getter, boolean searchable) {

		/**
		 * Declares a text field.
		 *
		 * @param <T> the type of the values
		 * @param name the name of the field
		 * @param getter reads the field
		 * @param searchable whether the free text search looks into the field
		 * @return the column
		 */
		public static <T> Column<T> string(String name, Function<T, String> getter, boolean searchable) {
			return new Column<>(name, FieldType.STRING, getter::apply, searchable);
		}

		/**
		 * Declares an integer field.
		 *
		 * @param <T> the type of the values
		 * @param name the name of the field
		 * @param getter reads the field
		 * @return the column
		 */
		public static <T> Column<T> integer(String name, Function<T, ? extends Number> getter) {
			return new Column<>(name, FieldType.INTEGER, getter::apply, false);
		}
	}

	private static final Set<Lookup> STRING_LOOKUPS = EnumSet.of(Lookup.EXACT, Lookup.N, Lookup.IE, Lookup.NIE, Lookup.IC,
		Lookup.NIC, Lookup.ISW, Lookup.NISW, Lookup.IEW, Lookup.NIEW);

	private static final Set<Lookup> INTEGER_LOOKUPS = EnumSet.of(Lookup.EXACT, Lookup.N, Lookup.LT, Lookup.LTE, Lookup.GT, Lookup.GTE);

	private final Map<String, Column<T>> columns = new LinkedHashMap<>();

	private final QuerySchema schema;

	/**
	 * Declares the fields.
	 *
	 * @param defaultSort the default order
	 * @param columns the fields (all sortable and filterable)
	 */
	@SafeVarargs
	public InMemoryList(List<SortOrder> defaultSort, Column<T>... columns) {
		Map<String, FieldSpec> specs = new LinkedHashMap<>();
		for (Column<T> column : columns) {
			if (column.type() != FieldType.STRING && column.type() != FieldType.INTEGER) {
				throw new IllegalArgumentException("Unsupported type of field " + column.name());
			}
			this.columns.put(column.name(), column);
			specs.put(column.name(), new FieldSpec(column.name(), column.type(),
				column.type() == FieldType.STRING ? STRING_LOOKUPS : INTEGER_LOOKUPS, List.of(), true, column.searchable()));
		}
		this.schema = new QuerySchema(specs, defaultSort, List.copyOf(this.columns.keySet()));
	}

	/**
	 * Gets the description of the fields.
	 *
	 * @return the schema
	 */
	public QuerySchema schema() {
		return this.schema;
	}

	/**
	 * Filters, searches, sorts and cuts the values.
	 *
	 * @param values the values
	 * @param query the query (as read against the {@link #schema()})
	 * @return the window of the query, with the total number of matching values if the query asks for it
	 */
	public ListResult<T> apply(Collection<T> values, ListQuery query) {
		List<SortOrder> ordering = this.schema.ordering(query.sort());
		Comparator<List<Object>> order = comparator(ordering, this.columns);
		List<T> matching = new ArrayList<>();
		for (T value : values) {
			if (this.matches(value, query)) {
				matching.add(value);
			}
		}
		matching.sort(Comparator.comparing(v -> this.position(v, ordering), order));
		int start = query.page().offset() == null ? 0 : query.page().offset();
		if (query.after() != null) {
			if (query.after().size() != ordering.size()) {
				throw new IllegalArgumentException("The position doesn't match the order of the list");
			}
			List<Object> after = query.after().stream().map(InMemoryList::normalized).toList();
			while (start < matching.size() && order.compare(this.position(matching.get(start), ordering), after) <= 0) {
				start++;
			}
		}
		start = Math.min(start, matching.size());
		int end = query.page().limit() == null ? matching.size() : (int) Math.min((long) start + query.page().limit(), matching.size());
		List<T> window = matching.subList(start, end);
		List<Object> next = end < matching.size() && !window.isEmpty() ? this.position(window.getLast(), ordering) : null;
		return new ListResult<>(window, query.count() ? (long) matching.size() : null, next);
	}

	// The values of the fields of the order of an item (its position), the numbers as longs
	private List<Object> position(T value, List<SortOrder> ordering) {
		List<Object> position = new ArrayList<>(ordering.size());
		for (SortOrder order : ordering) {
			position.add(normalized(this.columns.get(order.field()).getter().apply(value)));
		}
		return position;
	}

	private static Object normalized(Object value) {
		return value instanceof Number number ? number.longValue() : value;
	}

	private boolean matches(T value, ListQuery query) {
		for (Criterion criterion : query.criteria()) {
			if (!this.matches(value, criterion)) {
				return false;
			}
		}
		if (query.search() == null) {
			return true;
		}
		String wanted = query.search().toLowerCase(Locale.ROOT);
		for (Column<T> column : this.columns.values()) {
			if (column.searchable() && column.getter().apply(value) instanceof String text
				&& text.toLowerCase(Locale.ROOT).contains(wanted)) {
				return true;
			}
		}
		return false;
	}

	private boolean matches(T value, Criterion criterion) {
		Object actual = this.columns.get(criterion.field()).getter().apply(value);
		Lookup positive = criterion.lookup().positive();
		boolean any = false;
		for (Object expected : criterion.values()) {
			if (actual != null && matches(actual, positive, expected)) {
				any = true;
				break;
			}
		}
		return criterion.lookup().isNegated() ? !any : any;
	}

	private static boolean matches(Object actual, Lookup lookup, Object expected) {
		if (actual instanceof String text) {
			String wanted = (String) expected;
			String lower = text.toLowerCase(Locale.ROOT);
			String lowerWanted = wanted.toLowerCase(Locale.ROOT);
			return switch (lookup) {
				case EXACT -> text.equals(wanted);
				case IE -> lower.equals(lowerWanted);
				case IC -> lower.contains(lowerWanted);
				case ISW -> lower.startsWith(lowerWanted);
				case IEW -> lower.endsWith(lowerWanted);
				default -> throw new IllegalArgumentException("Unexpected lookup " + lookup);
			};
		}
		long number = ((Number) actual).longValue();
		long wanted = (Long) expected;
		return switch (lookup) {
			case EXACT -> number == wanted;
			case LT -> number < wanted;
			case LTE -> number <= wanted;
			case GT -> number > wanted;
			case GTE -> number >= wanted;
			default -> throw new IllegalArgumentException("Unexpected lookup " + lookup);
		};
	}

	// The order of the positions: by the fields of the order of the query (or the default ones), then every field, so
	// that the pages are defined; the texts ignoring the case first (then with the case, for the order to be total);
	// the empty values come last in both directions, as in the database lists
	private static <T> Comparator<List<Object>> comparator(List<SortOrder> ordering, Map<String, Column<T>> columns) {
		Comparator<List<Object>> comparator = (_, _) -> 0;
		for (int i = 0; i < ordering.size(); i++) {
			int index = i;
			Column<T> column = columns.get(ordering.get(i).field());
			Comparator<Object> natural = column.type() == FieldType.STRING
				? Comparator.comparing(Object::toString, String.CASE_INSENSITIVE_ORDER).thenComparing(Object::toString)
				: Comparator.comparingLong(v -> ((Number) v).longValue());
			Comparator<Object> directed = ordering.get(i).descending() ? natural.reversed() : natural;
			comparator = comparator.thenComparing(position -> position.get(index), Comparator.nullsLast(directed));
		}
		return comparator;
	}
}
