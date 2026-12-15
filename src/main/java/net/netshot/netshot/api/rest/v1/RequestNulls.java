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

import java.util.Collection;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonSetter;
import com.fasterxml.jackson.annotation.Nulls;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.introspect.Annotated;
import com.fasterxml.jackson.databind.introspect.NopAnnotationIntrospector;

/**
 * Refuses, in a request body, the nulls the OpenAPI document doesn't allow: for a required property
 * ({@link JsonProperty#required()}), as an item of a list, and as an object of a map. The other properties can be null.
 */
final class RequestNulls extends NopAnnotationIntrospector {

	private static final long serialVersionUID = 5108847721663009142L;

	@Override
	public JsonSetter.Value findSetterInfo(Annotated annotated) {
		JsonProperty property = annotated.getAnnotation(JsonProperty.class);
		Nulls value = property != null && property.required() ? Nulls.FAIL : Nulls.DEFAULT;
		return JsonSetter.Value.construct(value, hasNonNullContent(annotated.getType()) ? Nulls.FAIL : Nulls.DEFAULT);
	}

	private static boolean hasNonNullContent(JavaType type) {
		if (type == null) {
			return false;
		}
		return type.isTypeOrSubTypeOf(Collection.class)
			|| (type.isTypeOrSubTypeOf(Map.class) && type.getContentType().getRawClass().isRecord());
	}
}
