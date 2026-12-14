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

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Names the schema of a v1 list or statistics endpoint: its filters (one parameter per field and lookup), sort fields
 * and grouping fields are declared from it in the OpenAPI document. The endpoint reads its query with the same
 * schema ({@link ListSchema#schema()}).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface ListFilters {

	/**
	 * Gets the schema.
	 *
	 * @return the schema of the list
	 */
	ListSchema value();

	/**
	 * Gets the field the path of the list fixes (the device of {@code /devices/{id}/configs}...): the list is
	 * already filtered on it, so it isn't a filter of the list ({@link ListParams#scoped}).
	 *
	 * @return the name of the field, or an empty string for none
	 */
	String scope() default "";
}
