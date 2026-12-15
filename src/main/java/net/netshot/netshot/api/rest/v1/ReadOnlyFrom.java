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
 * Marks a v1 request record as the writable part of a representation: the properties of the representation
 * which the request doesn't have (the read-only ones: {@code id}, {@code url}, {@code revision}, dates...) are
 * ignored in a request body, so that an object read with {@code GET} can be modified and sent back. Any other
 * unknown property is still refused. Not for the request of an action, or of a creation whose properties aren't those of the
 * object (adding a device): a property which would have no effect there is refused. Applied by {@link V1Mappers} (see {@link ReadOnlyProperties}).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.TYPE)
public @interface ReadOnlyFrom {

	/**
	 * The representation the request is the writable part of.
	 *
	 * @return the class of the representation
	 */
	Class<?> value();
}
