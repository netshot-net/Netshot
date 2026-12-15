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

import java.lang.reflect.Method;
import java.lang.reflect.ParameterizedType;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ResourceInfo;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MultivaluedMap;
import net.netshot.netshot.platform.error.NetshotException;

/**
 * Reads the selection of the response ({@link Selection}) before the resource method runs: an invalid one is refused
 * (400) before anything is changed. It is attached to the request, for the resources which don't attach one themselves
 * (the lists, whose default view is the brief one, and the resources which only load what is written).
 * A method whose answer isn't a representation (no content, a file, counts) has no selection: its parameters are
 * refused as any unknown one.
 */
public class SelectionFilter implements ContainerRequestFilter {

	@Context
	private HttpServletRequest httpRequest;

	@Context
	private ResourceInfo resourceInfo;

	@Override
	public void filter(ContainerRequestContext requestContext) {
		Method method = this.resourceInfo.getResourceMethod();
		if (method == null) {
			return;
		}
		MultivaluedMap<String, String> params = requestContext.getUriInfo().getQueryParameters();
		Class<?> type = representationOf(method);
		if (type == null) {
			for (String name : params.keySet()) {
				if (Selection.PARAMETERS.contains(name)) {
					throw NetshotException.invalidParameter(name, "Unknown parameter '%s': the answer has no properties to select".formatted(name));
				}
			}
			return;
		}
		Selection.View view = method.getReturnType() == ListResponse.class ? Selection.View.BRIEF : Selection.View.FULL;
		V1Response.select(this.httpRequest, Selection.of(params, type, view), type);
	}

	/**
	 * Gets the representation the selection of a resource method applies to.
	 *
	 * @param method the resource method
	 * @return the class of the answer (of the items, for a list), or null if it isn't a representation (a file, counts...)
	 */
	static Class<?> representationOf(Method method) {
		Class<?> type = method.getReturnType();
		if (type == ListResponse.class && method.getGenericReturnType() instanceof ParameterizedType list
			&& list.getActualTypeArguments()[0] instanceof Class<?> item) {
			type = item;
		}
		return type == StatsResponse.class || !DtoModel.isModel(type) ? null : type;
	}
}
