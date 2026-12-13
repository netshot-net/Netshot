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
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

/**
 * The result of a list query.
 *
 * @param <T> the type of the items
 * @param items the items of the requested window
 * @param count the total number of matching items, or null if it wasn't asked for
 * @param next the position of the last item ({@link ListQuery#after()} of the next page) when more items follow,
 *     null if this window is the last one (or the window has no limit)
 */
public record ListResult<T>(List<T> items, Long count, List<Object> next) {

	/**
	 * Copies the items.
	 */
	public ListResult {
		items = List.copyOf(items);
		if (next != null) {
			next = Collections.unmodifiableList(new ArrayList<>(next));
		}
	}

	/**
	 * Builds a result without next position (the whole list, or its last window).
	 *
	 * @param items the items of the requested window
	 * @param count the total number of matching items, or null if it wasn't asked for
	 */
	public ListResult(List<T> items, Long count) {
		this(items, count, null);
	}

	/**
	 * Gets a copy of this result with the total number of matching items.
	 *
	 * @param total the total number of matching items, or null if it wasn't asked for
	 * @return the result
	 */
	public ListResult<T> withCount(Long total) {
		return new ListResult<>(this.items, total, this.next);
	}

	/**
	 * Maps the items.
	 *
	 * @param <U> the type of the mapped items
	 * @param mapper the item mapper
	 * @return the mapped result
	 */
	public <U> ListResult<U> map(Function<? super T, ? extends U> mapper) {
		return new ListResult<>(this.items.stream().<U>map(mapper).toList(), this.count, this.next);
	}
}
