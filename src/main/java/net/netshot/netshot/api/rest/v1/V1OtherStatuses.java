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
 * Declares, in the OpenAPI document, the statuses a v1 resource method can answer beyond the ones
 * {@link V1OpenApiResponses} derives from its method, path and roles: an error status (a {@code 404} for an object
 * of the request body, the {@code 401} of a public login...), or another status with the same representation as
 * the success (the {@code 503} of a health check).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface V1OtherStatuses {

	/**
	 * The other error statuses (answered with a problem).
	 *
	 * @return the HTTP status codes
	 */
	int[] errors() default {};

	/**
	 * The other statuses answered with the representation of the success.
	 *
	 * @return the HTTP status codes
	 */
	int[] alternates() default {};
}
