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

import java.net.URI;
import java.util.List;
import java.util.function.Function;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import jakarta.ws.rs.core.UriInfo;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;

/**
 * A page of a list: every list of the v1 API is written in this envelope.
 *
 * @param <T> the type of the items
 * @param count the total number of matching items (null, and not written, unless the request asked for it with {@code count=true})
 * @param limit the maximum number of items of the page (0: all the items)
 * @param next the path of the next page, with its cursor (null on the last page)
 * @param results the items of the page
 * @param query the search query of a device list, as it is applied (null for the other lists, or without query)
 */
public record ListResponse<T>(
	@Schema(description = "Total number of matching items; absent unless count=true (always given by a list without paging)") Long count,
	@Schema(description = "Maximum number of items of the page (0: all the items)") int limit,
	@Schema(description = "Path of the next page (with its cursor); null on the last page", nullable = true) String next,
	@Schema(description = "The items of the page") @Nonnull List<T> results,
	@Schema(description = "The search query of a device list, as it is applied (canonical form); absent without query",
		nullable = true) String query) {

	/**
	 * Builds a list response without search query.
	 *
	 * @param count the total number of matching items, or null
	 * @param limit the maximum number of items (0: all the items)
	 * @param next the path of the next page, or null
	 * @param results the items of the page
	 */
	public ListResponse(Long count, int limit, String next, List<T> results) {
		this(count, limit, next, results, null);
	}

	/**
	 * Builds the single page of a list which is always given whole.
	 *
	 * @param <T> the type of the items
	 * @param items the items
	 * @return the page
	 */
	public static <T> ListResponse<T> whole(List<T> items) {
		return new ListResponse<>((long) items.size(), 0, null, items);
	}

	/**
	 * Gets a copy of this response with the search query it applied.
	 *
	 * @param searchQuery the formatted search query, or null
	 * @return the response
	 */
	public ListResponse<T> withQuery(String searchQuery) {
		return new ListResponse<>(this.count, this.limit, this.next, this.results, searchQuery);
	}

	/**
	 * Builds the page of a list result.
	 *
	 * @param <S> the type of the result items
	 * @param <T> the type of the representation of the items
	 * @param uriInfo the request URI (to build the link to the next page)
	 * @param query the list query (with its window)
	 * @param result the result
	 * @param mapper the mapper from the result item to its representation
	 * @return the page
	 */
	public static <S, T> ListResponse<T> of(UriInfo uriInfo, ListQuery query, ListResult<S> result, Function<? super S, ? extends T> mapper) {
		Integer limit = query.page().limit();
		String next = null;
		if (limit != null && result.next() != null) {
			String cursor = ListCursor.encode(ListCursor.scope(uriInfo.getPath(), uriInfo.getQueryParameters()), result.next());
			URI uri = uriInfo.getRequestUriBuilder()
				.replaceQueryParam(ListParams.EXPORT)
				.replaceQueryParam(ListParams.CURSOR, cursor)
				.replaceQueryParam(ListParams.LIMIT, limit)
				.build();
			next = uri.getRawQuery() == null ? uri.getRawPath() : uri.getRawPath() + "?" + uri.getRawQuery();
		}
		List<T> results = result.items().stream().<T>map(mapper).toList();
		return new ListResponse<>(result.count(), limit == null ? 0 : limit, next, results);
	}
}
