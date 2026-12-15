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
package net.netshot.netshot.platform.database;

import java.net.InetAddress;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record;
import org.jooq.RecordMapper;
import org.jooq.Result;
import org.jooq.SelectField;
import org.jooq.SelectJoinStep;
import org.jooq.SelectLimitStep;
import org.jooq.SortField;
import org.jooq.Table;
import org.jooq.impl.DSL;
import org.jooq.impl.SQLDataType;

import net.netshot.netshot.platform.query.Criterion;
import net.netshot.netshot.platform.query.Days;
import net.netshot.netshot.platform.query.FieldSpec;
import net.netshot.netshot.platform.query.FieldType;
import net.netshot.netshot.platform.query.Interval;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;
import net.netshot.netshot.platform.query.Lookup;
import net.netshot.netshot.platform.query.QuerySchema;
import net.netshot.netshot.platform.query.SortOrder;
import net.netshot.netshot.platform.query.StatsQuery;
import net.netshot.netshot.platform.query.StatsRow;

/**
 * The translation of the list queries ({@link ListQuery}) of one kind of object into jOOQ conditions and
 * orders. A repository declares it once (a static field), with the columns (or custom conditions) behind
 * the field names of the API representation; the service publishes its {@link #schema()}.
 *
 * <pre>{@code
 * static final QueryMapping LIST = QueryMapping.builder(DOMAIN.ID)
 *     .string("name", DOMAIN.NAME, Option.SORTABLE, Option.SEARCHABLE)
 *     .inet("ipAddress", DOMAIN.IPV4_ADDRESS)
 *     .defaultSort(SortOrder.asc("name"))
 *     .build();
 * }</pre>
 *
 * <p>The ID is always a field ({@code id}, filterable and sortable), and always ends the order, so that the
 * pages are defined. A list of items without ID (a compliance result: a device and a rule) is keyed by several
 * columns instead ({@link #keyedBy}): it has no {@code id} field, and its order ends with its key.</p>
 */
public final class QueryMapping {

	/** Options of a field. */
	public enum Option {
		/** The result can be sorted by the field. */
		SORTABLE,
		/** The free text search looks into the field (text fields only). */
		SEARCHABLE,
		/** The objects can be counted by the values of the field (statistics). */
		GROUPABLE,
	}

	/**
	 * Joins the tables a grouping needs (the tags of a device...) to the query of the statistics.
	 */
	@FunctionalInterface
	public interface Join {
		/**
		 * Adds the join.
		 *
		 * @param from the query, from the main table
		 * @return the query with the join
		 */
		SelectJoinStep<Record> apply(SelectJoinStep<Record> from);
	}


	/**
	 * Builds the condition of a custom filter (one which isn't a simple comparison of a column).
	 */
	@FunctionalInterface
	public interface CustomFilter {
		/**
		 * Builds the condition matching any of the values (the negated lookups are applied by the caller).
		 *
		 * @param lookup the (positive) lookup
		 * @param values the values, as read by the type of the field
		 * @return the condition
		 */
		Condition matchAny(Lookup lookup, List<Object> values);
	}

	/**
	 * A mapped field.
	 *
	 * @param spec the neutral description of the field
	 * @param column the column (null for a custom filter)
	 * @param custom the custom filter (null for a column)
	 * @param groupExpression the expression the statistics count by (null if the field can't be grouped by)
	 * @param join the join the grouping needs, or null
	 */
	private record Mapped(FieldSpec spec, Field<?> column, CustomFilter custom, Field<?> groupExpression, Join join) {
	}

	/**
	 * A field of the complete order of a list.
	 *
	 * @param column the column (or expression)
	 * @param descending whether the order is descending
	 * @param nullable whether the column can be null (the key columns can't)
	 */
	private record Ordered(Field<?> column, boolean descending, boolean nullable) {
	}

	/** The prefix of the aliases of the {@link #positionFields}. */
	private static final String POSITION_PREFIX = "position_";

	/** The fields, by name. */
	private final Map<String, Mapped> fields;

	/** The neutral schema. */
	private final QuerySchema schema;

	private QueryMapping(List<String> keyFields, Map<String, Mapped> fields, List<SortOrder> defaultSort) {
		this.fields = Map.copyOf(fields);
		Map<String, FieldSpec> specs = new LinkedHashMap<>();
		fields.forEach((name, mapped) -> specs.put(name, mapped.spec()));
		this.schema = new QuerySchema(specs, defaultSort, keyFields);
	}

	/**
	 * Starts a mapping.
	 *
	 * @param idColumn the ID column (field {@code id})
	 * @return the builder
	 */
	public static Builder builder(Field<Long> idColumn) {
		// (an ID is never empty)
		Set<Lookup> lookups = EnumSet.copyOf(FieldType.INTEGER.lookups());
		lookups.remove(Lookup.EMPTY);
		return new Builder(List.of(idColumn)).column("id", FieldType.INTEGER, lookups, idColumn, List.of(), Option.SORTABLE);
	}

	/**
	 * Starts a mapping of items without ID, identified by several columns: there is no {@code id} field, and the
	 * order ends with these columns.
	 *
	 * @param keyColumns the columns which identify an item, in the order which ends the sort
	 * @return the builder
	 */
	public static Builder keyedBy(Field<?>... keyColumns) {
		return new Builder(List.of(keyColumns));
	}

	/**
	 * Gets the neutral description of the fields.
	 *
	 * @return the schema
	 */
	public QuerySchema schema() {
		return this.schema;
	}

	/**
	 * Builds the condition of the filters and of the free text search of a query.
	 *
	 * @param query the query
	 * @return the condition (true if there is no filter)
	 */
	public Condition condition(ListQuery query) {
		List<Condition> conditions = new ArrayList<>();
		for (Criterion criterion : query.criteria()) {
			conditions.add(this.condition(criterion));
		}
		if (query.search() != null) {
			List<Condition> any = new ArrayList<>();
			for (Mapped mapped : this.fields.values()) {
				if (mapped.spec().searchable() && mapped.column() != null) {
					any.add(text(mapped.column()).containsIgnoreCase(query.search()));
				}
			}
			conditions.add(any.isEmpty() ? DSL.falseCondition() : DSL.or(any));
		}
		return DSL.and(conditions);
	}

	/**
	 * Builds the order of a query: its {@linkplain QuerySchema#ordering(List) complete order}, the order of the query
	 * (or the default one) ended by the key, so that the pages are defined. The empty values (null) come last in both
	 * directions (PostgreSQL puts them first in a descending order).
	 *
	 * @param query the query
	 * @return the sort fields
	 */
	public List<SortField<?>> orderBy(ListQuery query) {
		List<SortField<?>> sortFields = new ArrayList<>();
		for (Ordered ordered : this.ordering(query)) {
			if (!ordered.descending()) {
				sortFields.add(ordered.column().asc());
			}
			else if (ordered.nullable()) {
				sortFields.add(ordered.column().desc().nullsLast());
			}
			else {
				// A non null column keeps the plain order (which its index gives)
				sortFields.add(ordered.column().desc());
			}
		}
		return sortFields;
	}

	/**
	 * Gets the fields to add to the selection of a list query read with {@link #fetch}: the expressions of its
	 * order, aliased, so that the position of the last item of a page can be read.
	 *
	 * @param query the query
	 * @return the fields to select
	 */
	public List<Field<?>> positionFields(ListQuery query) {
		List<Ordered> ordering = this.ordering(query);
		List<Field<?>> selected = new ArrayList<>();
		for (int i = 0; i < ordering.size(); i++) {
			selected.add(ordering.get(i).column().as(POSITION_PREFIX + i));
		}
		return selected;
	}

	/**
	 * Builds the condition of the items which follow the position of a query ({@link ListQuery#after()}) in its order:
	 * keyset paging. True if the query has no position.
	 *
	 * @param query the query
	 * @return the condition
	 * @throws IllegalArgumentException if the position doesn't match the order of the query
	 */
	@SuppressWarnings("unchecked")
	public Condition after(ListQuery query) {
		if (query.after() == null) {
			return DSL.noCondition();
		}
		List<Ordered> ordering = this.ordering(query);
		List<Object> values = query.after();
		if (values.size() != ordering.size()) {
			throw new IllegalArgumentException("The position doesn't match the order of the list");
		}
		boolean simple = ordering.stream().noneMatch(Ordered::nullable)
			&& ordering.stream().allMatch(o -> o.descending() == ordering.get(0).descending())
			&& values.stream().allMatch(v -> v != null);
		if (simple) {
			// Row value comparison, which an index on the ordered columns can serve
			List<Field<?>> columns = new ArrayList<>();
			List<Field<?>> bound = new ArrayList<>();
			for (int i = 0; i < ordering.size(); i++) {
				Field<Object> column = (Field<Object>) ordering.get(i).column();
				columns.add(column);
				bound.add(DSL.val(values.get(i), column));
			}
			return ordering.get(0).descending() ? DSL.row(columns).lt(DSL.row(bound)) : DSL.row(columns).gt(DSL.row(bound));
		}
		// Lexicographic order: equal on the first fields, then after on the next one; null is the last value
		List<Condition> any = new ArrayList<>();
		List<Condition> equal = new ArrayList<>();
		for (int i = 0; i < ordering.size(); i++) {
			Ordered ordered = ordering.get(i);
			Field<Object> column = (Field<Object>) ordered.column();
			Object value = values.get(i);
			if (value != null) {
				Field<Object> bound = DSL.val(value, column);
				Condition next = ordered.descending() ? column.lt(bound) : column.gt(bound);
				if (ordered.nullable()) {
					next = next.or(column.isNull());
				}
				any.add(DSL.and(equal).and(next));
				equal.add(column.eq(bound));
			}
			else {
				// Nothing follows null in this field
				equal.add(column.isNull());
			}
		}
		return DSL.or(any);
	}

	/**
	 * Reads the window of a list query: runs the query (which selects the {@link #positionFields}, has the
	 * {@link #after} condition and the {@link #orderBy} order), with one more item than the limit to know whether
	 * more items follow, and gives the position of the last item when they do.
	 *
	 * @param <R> the type of the records
	 * @param <T> the type of the items
	 * @param query the list query
	 * @param select the select statement, ordered
	 * @param mapper the mapper from the records to the items
	 * @return the items, with the next position (without total number)
	 */
	public <R extends Record, T> ListResult<T> fetch(ListQuery query, SelectLimitStep<R> select,
		RecordMapper<? super R, ? extends T> mapper) {
		Page page = query.page();
		Integer limit = page.limit();
		Page window = limit == null || limit == Integer.MAX_VALUE ? page : new Page(page.offset(), limit + 1);
		Result<R> records = window.apply(select).fetch();
		List<Object> next = null;
		if (limit != null && records.size() > limit) {
			R last = records.get(limit - 1);
			int count = this.ordering(query).size();
			next = new ArrayList<>(count);
			for (int i = 0; i < count; i++) {
				next.add(last.get(POSITION_PREFIX + i));
			}
		}
		int size = limit == null ? records.size() : Math.min(limit, records.size());
		List<T> items = new ArrayList<>(size);
		for (int i = 0; i < size; i++) {
			items.add(mapper.map(records.get(i)));
		}
		return new ListResult<>(items, null, next);
	}

	private List<Ordered> ordering(ListQuery query) {
		List<Ordered> ordering = new ArrayList<>();
		for (SortOrder order : this.schema.ordering(query.sort())) {
			Mapped mapped = this.fields.get(order.field());
			boolean key = this.schema.keyFields().contains(order.field());
			if (mapped == null || mapped.column() == null || !(key || mapped.spec().sortable())) {
				throw new IllegalArgumentException("Can't sort by " + order.field());
			}
			boolean nullable = !key && mapped.column().getDataType().nullable();
			ordering.add(new Ordered(mapped.column(), order.descending(), nullable));
		}
		return ordering;
	}

	/**
	 * Gets the day a column holds, as {@link Days} reads it.
	 *
	 * @param column the column
	 * @return the midnight (UTC) of the day
	 */
	public static Field<Instant> day(Field<Instant> column) {
		return DSL.field("date_trunc('day', {0} + interval '12 hours')", column.getDataType(), column);
	}

	/**
	 * Counts the objects matching a list query, by the values of fields and/or by time buckets
	 * ({@link StatsQuery}). With time buckets, every bucket of the range is in the result, with a count of 0 if no
	 * object falls in it, for each combination of the grouped values found.
	 *
	 * @param dsl the jOOQ context
	 * @param table the main table
	 * @param query the filters (its window and order are ignored)
	 * @param stats what to count by
	 * @param extra an additional condition (the device search query...), or null
	 * @return the rows: by combination of values then by time with time buckets, by decreasing count otherwise
	 * @throws IllegalArgumentException if a field can't be grouped by, or the field of the buckets isn't a date
	 */
	@SuppressWarnings("unchecked")
	public List<StatsRow> stats(DSLContext dsl, Table<?> table, ListQuery query, StatsQuery stats, Condition extra) {
		List<Field<?>> keys = new ArrayList<>();
		List<Join> joins = new ArrayList<>();
		for (String name : stats.groupBy()) {
			Mapped mapped = this.fields.get(name);
			if (mapped == null || mapped.groupExpression() == null) {
				throw new IllegalArgumentException("Can't group by " + name);
			}
			keys.add(mapped.groupExpression().as("k" + keys.size()));
			if (mapped.join() != null) {
				joins.add(mapped.join());
			}
		}
		Condition condition = this.condition(query).and(extra == null ? DSL.noCondition() : extra);
		Field<Integer> bucket = null;
		List<Instant> starts = null;
		if (stats.interval() != null) {
			Mapped on = this.fields.get(stats.on());
			if (on == null || on.column() == null || (on.spec().type() != FieldType.DATE && on.spec().type() != FieldType.DAY)) {
				throw new IllegalArgumentException("Can't count by time on " + stats.on());
			}
			Field<Instant> column = (Field<Instant>) on.column();
			starts = stats.interval().starts(stats.from(), stats.to(), stats.timeZone(), Interval.MAX_BUCKETS);
			if (starts == null) {
				throw new IllegalArgumentException("Too many time buckets");
			}
			// The bucket boundaries are computed once, in Java (time zone rules, daylight saving changes), and each row
			// is placed in them by the database (1 for the first bucket): truncating the local time in SQL would merge
			// the two hours of the same local time at the end of the daylight saving time
			String boundaries = starts.stream().map(start -> LocalDateTime.ofInstant(start, ZoneOffset.UTC).toString())
				.collect(Collectors.joining(",", "{", "}"));
			bucket = DSL.field("width_bucket({0}, cast({1} as timestamp[]))", Integer.class, column, DSL.inline(boundaries));
			condition = condition.and(column.ge(stats.from())).and(column.lt(stats.to()));
		}
		List<SelectField<?>> select = new ArrayList<>(keys);
		Field<Integer> bucketAlias = bucket == null ? null : bucket.as("bucket");
		if (bucketAlias != null) {
			select.add(bucketAlias);
		}
		Field<Integer> count = DSL.count().as("n");
		select.add(count);
		SelectJoinStep<Record> from = dsl.select(select).from(table);
		for (Join join : joins) {
			from = join.apply(from);
		}
		List<Field<?>> groupFields = new ArrayList<>();
		for (int i = 0; i < keys.size(); i++) {
			groupFields.add(DSL.field(DSL.name("k" + i)));
		}
		if (bucket != null) {
			groupFields.add(DSL.field(DSL.name("bucket")));
		}
		List<StatsRow> rows = new ArrayList<>();
		for (Record r : from.where(condition).groupBy(groupFields).fetch()) {
			List<Object> values = new ArrayList<>();
			for (int i = 0; i < keys.size(); i++) {
				Object value = r.get(keys.get(i));
				values.add(value instanceof Instant day && this.fields.get(stats.groupBy().get(i)).spec().type() == FieldType.DAY
					? Days.of(day) : value);
			}
			Instant start = null;
			if (bucketAlias != null) {
				int index = r.get(bucketAlias);
				if (index < 1 || index > starts.size()) {
					continue;
				}
				start = starts.get(index - 1);
			}
			rows.add(new StatsRow(values, start, r.get(count)));
		}
		if (starts == null) {
			rows.sort(Comparator.comparingLong(StatsRow::count).reversed());
			return rows;
		}
		return fillBuckets(rows, starts, stats.groupBy().isEmpty());
	}

	/**
	 * Completes time bucket rows: every bucket for every combination of values.
	 *
	 * @param rows the counted rows
	 * @param starts the starts of the buckets
	 * @param single true without grouped values (one series, even if empty)
	 * @return the complete rows, by combination of values then by time
	 */
	private static List<StatsRow> fillBuckets(List<StatsRow> rows, List<Instant> starts, boolean single) {
		Map<List<Object>, Map<Instant, Long>> series = new LinkedHashMap<>();
		if (single) {
			series.put(List.of(), new HashMap<>());
		}
		for (StatsRow row : rows) {
			series.computeIfAbsent(row.keys(), _ -> new HashMap<>()).merge(row.start(), row.count(), Long::sum);
		}
		List<List<Object>> keys = new ArrayList<>(series.keySet());
		keys.sort(Comparator.comparing(Object::toString));
		List<StatsRow> filled = new ArrayList<>();
		for (List<Object> key : keys) {
			Map<Instant, Long> counts = series.get(key);
			for (Instant start : starts) {
				filled.add(new StatsRow(key, start, counts.getOrDefault(start, 0L)));
			}
		}
		return filled;
	}

	/**
	 * Builds the condition of a filter.
	 *
	 * @param criterion the filter
	 * @return the condition
	 */
	private Condition condition(Criterion criterion) {
		Mapped mapped = this.fields.get(criterion.field());
		if (mapped == null || !mapped.spec().lookups().contains(criterion.lookup())) {
			throw new IllegalArgumentException("Can't filter on " + criterion.field() + " with " + criterion.lookup());
		}
		Lookup lookup = criterion.lookup();
		if (lookup == Lookup.EMPTY) {
			Condition empty = mapped.custom() != null ? mapped.custom().matchAny(lookup, List.of(true)) : isEmpty(mapped);
			// "true" and "false" given together match everything
			boolean wantEmpty = criterion.values().contains(Boolean.TRUE);
			boolean wantNotEmpty = criterion.values().contains(Boolean.FALSE);
			if (wantEmpty && wantNotEmpty) {
				return DSL.trueCondition();
			}
			return wantEmpty ? empty : DSL.not(empty);
		}
		Lookup positive = lookup.positive();
		Condition any = mapped.custom() != null
			? mapped.custom().matchAny(positive, criterion.values())
			: matchAny(mapped.column(), mapped.spec().type(), positive, criterion.values());
		if (!lookup.isNegated()) {
			return any;
		}
		if (mapped.column() != null) {
			return mapped.column().isNull().or(DSL.not(any));
		}
		return DSL.not(any);
	}

	private static Condition isEmpty(Mapped mapped) {
		Field<?> column = mapped.column();
		if (mapped.spec().type() == FieldType.STRING) {
			return column.isNull().or(text(column).eq(""));
		}
		return column.isNull();
	}

	/**
	 * Gets a column as text.
	 *
	 * @param column the column
	 * @return the column itself if it holds text, otherwise its cast to text
	 */
	@SuppressWarnings("unchecked")
	private static Field<String> text(Field<?> column) {
		return column.getType() == String.class ? (Field<String>) column : column.cast(SQLDataType.VARCHAR);
	}

	/**
	 * Builds the condition matching a column against any of the values with a positive lookup.
	 *
	 * @param column the column
	 * @param type the type of the field
	 * @param lookup the lookup (positive)
	 * @param values the values
	 * @return the condition
	 */
	@SuppressWarnings("unchecked")
	private static Condition matchAny(Field<?> column, FieldType type, Lookup lookup, List<Object> values) {
		Field<Object> field = (Field<Object>) column;
		if (lookup == Lookup.EXACT) {
			List<Field<Object>> bound = values.stream().<Field<Object>>map(v -> DSL.val(v, field)).toList();
			return bound.size() == 1 ? field.eq(bound.get(0)) : field.in(bound);
		}
		List<Condition> any = new ArrayList<>();
		for (Object value : values) {
			any.add(switch (lookup) {
				case IE -> text(field).equalIgnoreCase((String) value);
				case IC -> text(field).containsIgnoreCase((String) value);
				case ISW -> text(field).startsWithIgnoreCase((String) value);
				case IEW -> text(field).endsWithIgnoreCase((String) value);
				case REGEX -> DSL.condition("{0} ~ {1}", field, DSL.val((String) value));
				case IREGEX -> DSL.condition("{0} ~* {1}", field, DSL.val((String) value));
				case LT -> field.lt(DSL.val(value, field));
				case LTE -> field.le(DSL.val(value, field));
				case GT -> field.gt(DSL.val(value, field));
				case GTE -> field.ge(DSL.val(value, field));
				case NET -> DSL.condition("{0} <<= cast({1} as inet)", field, DSL.val((String) value));
				default -> throw new IllegalArgumentException("Unexpected lookup " + lookup + " for a " + type + " field");
			});
		}
		return DSL.or(any);
	}

	/**
	 * Builder of a mapping.
	 */
	public static final class Builder {

		private final List<Field<?>> keyColumns;
		private final Map<String, Mapped> fields = new LinkedHashMap<>();
		private List<SortOrder> defaultSort = List.of();

		private Builder(List<Field<?>> keyColumns) {
			this.keyColumns = keyColumns;
		}

		private Builder column(String name, FieldType type, Field<?> column, List<String> enumValues, Option... options) {
			return this.column(name, type, type.lookups(), column, enumValues, options);
		}

		private Builder column(String name, FieldType type, Set<Lookup> lookups, Field<?> column, List<String> enumValues, Option... options) {
			Set<Option> opts = options.length == 0 ? EnumSet.noneOf(Option.class) : EnumSet.copyOf(Arrays.asList(options));
			if (opts.contains(Option.SEARCHABLE) && type != FieldType.STRING) {
				throw new IllegalArgumentException("Only a text field can be searchable: " + name);
			}
			if (opts.contains(Option.GROUPABLE) && type == FieldType.INET) {
				throw new IllegalArgumentException("An IP address field can't be grouped by: " + name);
			}
			FieldSpec spec = new FieldSpec(name, type, lookups, enumValues,
				opts.contains(Option.SORTABLE), opts.contains(Option.SEARCHABLE), opts.contains(Option.GROUPABLE));
			if (this.fields.put(name, new Mapped(spec, column, null, opts.contains(Option.GROUPABLE) ? column : null, null)) != null) {
				throw new IllegalArgumentException("Duplicate field " + name);
			}
			return this;
		}

		/**
		 * Adds a text field.
		 *
		 * @param name the name of the field
		 * @param column the column
		 * @param options the options
		 * @return this builder
		 */
		public Builder string(String name, Field<String> column, Option... options) {
			return this.column(name, FieldType.STRING, column, List.of(), options);
		}

		/**
		 * Adds an integer field (number, or reference to another object by ID).
		 *
		 * @param name the name of the field
		 * @param column the column
		 * @param options the options
		 * @return this builder
		 */
		public Builder integer(String name, Field<? extends Number> column, Option... options) {
			return this.column(name, FieldType.INTEGER, column, List.of(), options);
		}

		/**
		 * Adds a reference to another object, by its ID.
		 *
		 * @param name the name of the field
		 * @param column the column (of the ID of the referenced object)
		 * @param options the options
		 * @return this builder
		 */
		public Builder reference(String name, Field<? extends Number> column, Option... options) {
			return this.column(name, FieldType.REFERENCE, column, List.of(), options);
		}

		/**
		 * Adds a boolean field.
		 *
		 * @param name the name of the field
		 * @param column the column
		 * @param options the options
		 * @return this builder
		 */
		public Builder bool(String name, Field<Boolean> column, Option... options) {
			return this.column(name, FieldType.BOOLEAN, column, List.of(), options);
		}

		/**
		 * Adds a date field.
		 *
		 * @param name the name of the field
		 * @param column the column
		 * @param options the options
		 * @return this builder
		 */
		public Builder date(String name, Field<Instant> column, Option... options) {
			return this.column(name, FieldType.DATE, column, List.of(), options);
		}

		/**
		 * Declares a day (a date without time) stored as a date and time ({@link QueryMapping#day}).
		 *
		 * @param name the name of the field
		 * @param column the column
		 * @param options the options
		 * @return this builder
		 */
		public Builder day(String name, Field<Instant> column, Option... options) {
			return this.column(name, FieldType.DAY, QueryMapping.day(column), List.of(), options);
		}

		/**
		 * Adds an IP address field.
		 *
		 * @param name the name of the field
		 * @param column the column ({@code inet})
		 * @param options the options
		 * @return this builder
		 */
		public Builder inet(String name, Field<InetAddress> column, Option... options) {
			return this.column(name, FieldType.INET, column, List.of(), options);
		}

		/**
		 * Adds an enumeration field (stored by name).
		 *
		 * @param name the name of the field
		 * @param column the column (holding the names of the constants)
		 * @param enumClass the enumeration
		 * @param options the options
		 * @return this builder
		 */
		public Builder enumeration(String name, Field<String> column, Class<? extends Enum<?>> enumClass, Option... options) {
			List<String> names = Arrays.stream(enumClass.getEnumConstants()).map(Enum::name).toList();
			return this.column(name, FieldType.ENUM, column, names, options);
		}

		/**
		 * Adds an enumeration field, of given values.
		 *
		 * @param name the name of the field
		 * @param column the column (holding one of the values)
		 * @param values the possible values
		 * @param options the options
		 * @return this builder
		 */
		public Builder enumeration(String name, Field<String> column, Collection<String> values, Option... options) {
			return this.column(name, FieldType.ENUM, column, values.stream().sorted().toList(), options);
		}

		/**
		 * Adds a custom filter, which can't be sorted on.
		 *
		 * @param name the name of the field
		 * @param type the type of the values
		 * @param lookups the lookups the filter supports (the negated ones are built from the positive ones)
		 * @param filter the condition builder
		 * @return this builder
		 */
		public Builder custom(String name, FieldType type, Set<Lookup> lookups, CustomFilter filter) {
			FieldSpec spec = new FieldSpec(name, type, lookups, List.of(), false, false);
			if (this.fields.put(name, new Mapped(spec, null, filter, null, null)) != null) {
				throw new IllegalArgumentException("Duplicate field " + name);
			}
			return this;
		}

		/**
		 * Makes a custom filter a grouping too (the statistics count by it), with the expression giving its value, and
		 * the join this expression needs (a device counted once per tag, per group...).
		 *
		 * @param name the name of the (custom) field
		 * @param expression the expression of the value
		 * @param join the join the expression needs, or null
		 * @return this builder
		 */
		public Builder grouping(String name, Field<?> expression, Join join) {
			Mapped mapped = this.fields.get(name);
			if (mapped == null) {
				throw new IllegalArgumentException("Unknown field " + name);
			}
			FieldSpec spec = mapped.spec();
			this.fields.put(name, new Mapped(new FieldSpec(spec.name(), spec.type(), spec.lookups(), spec.enumValues(),
				spec.sortable(), spec.searchable(), true), mapped.column(), mapped.custom(), expression, join));
			return this;
		}

		/**
		 * Sets the default order.
		 *
		 * @param orders the sort keys
		 * @return this builder
		 */
		public Builder defaultSort(SortOrder... orders) {
			this.defaultSort = List.of(orders);
			return this;
		}

		/**
		 * Builds the mapping.
		 *
		 * @return the mapping
		 */
		public QueryMapping build() {
			for (SortOrder order : this.defaultSort) {
				Mapped mapped = this.fields.get(order.field());
				if (mapped == null || !mapped.spec().sortable()) {
					throw new IllegalArgumentException("The default sort field isn't sortable: " + order.field());
				}
			}
			// The key columns are fields (to end the order and give the position of an item by name)
			List<String> keyFields = new ArrayList<>();
			for (Field<?> key : this.keyColumns) {
				String name = this.fields.entrySet().stream()
					.filter(e -> key.equals(e.getValue().column()))
					.map(Map.Entry::getKey)
					.findFirst()
					.orElseThrow(() -> new IllegalArgumentException("The key column isn't a field: " + key));
				keyFields.add(name);
			}
			return new QueryMapping(keyFields, this.fields, this.defaultSort);
		}
	}
}
