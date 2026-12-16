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

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;

/**
 * A device domain.
 *
 * @param id the ID
 * @param url the path of the domain
 * @param display the display name
 * @param revision the revision, incremented on each change (the ETag)
 * @param changeDate the date of the last change
 * @param name the name
 * @param description the description
 * @param server4Address the IPv4 address of Netshot as seen by the devices of the domain
 * @param server6Address the IPv6 address of Netshot as seen by the devices of the domain
 */
@Schema(name = "Domain", description = "Device domain")
public record DomainDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the domain")
	@Nonnull String url,
	@Schema(description = "The display name")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag)")
	long revision,
	@Schema(description = "The date of the last change")
	Instant changeDate,
	@Schema(description = "The name")
	@Brief @Nonnull String name,
	@Schema(description = "The description")
	@Brief String description,
	@Schema(description = "The IPv4 address of Netshot as seen by the devices of the domain")
	@Brief String server4Address,
	@Schema(description = "The IPv6 address of Netshot as seen by the devices of the domain")
	@Brief String server6Address) {
}
