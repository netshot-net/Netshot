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
package net.netshot.netshot.api.rest.v1.domain;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.TextLimits;

/**
 * The definition of a domain, to create one ({@code POST}) or replace one ({@code PUT}, and the result of a
 * {@code PATCH}). The read-only properties of the representation ({@link DomainDto}) are ignored.
 *
 * @param name the name
 * @param description the description (null: none)
 * @param server4Address the IPv4 address of Netshot as seen by the devices of the domain (null: none)
 * @param server6Address the IPv6 address of Netshot as seen by the devices of the domain (null: none)
 */
@Schema(name = "DomainRequest", description = "Definition of a device domain")
@ReadOnlyFrom(DomainDto.class)
public record DomainRequest(
	@Schema(description = "The name", maxLength = TextLimits.TEXT)
	@JsonProperty(required = true) String name,
	@Schema(description = "The description (null: none)", maxLength = TextLimits.TEXT)
	String description,
	@Schema(description = "The IPv4 address of Netshot as seen by the devices of the domain (null: none; at least one of the two addresses is required)")
	String server4Address,
	@Schema(description = "The IPv6 address of Netshot as seen by the devices of the domain (null: none; at least one of the two addresses is required)")
	String server6Address) {
}
