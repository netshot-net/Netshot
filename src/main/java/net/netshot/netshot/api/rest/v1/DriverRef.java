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

import java.io.IOException;

import com.fasterxml.jackson.annotation.JsonValue;
import com.fasterxml.jackson.core.JsonParser;
import com.fasterxml.jackson.databind.DeserializationContext;
import com.fasterxml.jackson.databind.JsonDeserializer;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A reference to a device driver in a request: the name of the driver ({@code "driver": "CiscoIOS12"}), or an object
 * holding it ({@code "driver": {"name": "CiscoIOS12"}}), such as the one read in a response.
 *
 * @param name the name of the driver (empty: none)
 */
@JsonDeserialize(using = DriverRef.Deserializer.class)
public record DriverRef(@JsonValue String name) {

	/**
	 * The object form of a reference (the schema of the documentation).
	 *
	 * @param name the name of the driver
	 */
	@Schema(name = "DriverRefObject", description = "A reference to a device driver by its name")
	public record NameObject(
		@Schema(description = "The name of the driver")
		String name) {
	}

	/**
	 * Makes a reference.
	 *
	 * @param name the name of the driver
	 * @return the reference, or null if the name is null or empty
	 */
	public static DriverRef of(String name) {
		return name == null || name.isEmpty() ? null : new DriverRef(name);
	}

	/**
	 * Gets the name of the driver a property refers to.
	 *
	 * @param ref the reference
	 * @return the name, or null if there is no reference or if its name is empty
	 */
	public static String nameOf(DriverRef ref) {
		return ref == null || ref.name().isEmpty() ? null : ref.name();
	}

	/** Reads a reference. */
	static final class Deserializer extends JsonDeserializer<DriverRef> {
		@Override
		public DriverRef deserialize(JsonParser p, DeserializationContext ctxt) throws IOException {
			JsonNode node = ctxt.readTree(p);
			JsonNode nameNode = node.isObject() ? node.get("name") : node;
			if (nameNode != null && nameNode.isTextual()) {
				return new DriverRef(nameNode.asText());
			}
			return ctxt.reportInputMismatch(DriverRef.class, "the name of a driver, or an object with a name, is expected");
		}
	}
}
