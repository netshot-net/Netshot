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
package net.netshot.netshot.api.rest.v1.apitoken;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.TextLimits;

/**
 * The definition of an API token to create.
 *
 * @param description the description (null: empty)
 * @param level the permission level
 * @param expirationDate the date from which the token isn't accepted anymore (null: it never expires)
 * @param token the token value to register (32 alphanumeric characters); a random one is generated if absent
 */
@Schema(name = "ApiTokenRequest", description = "Definition of an API token")
@ReadOnlyFrom(ApiTokenDto.class)
public record ApiTokenRequest(
	@Schema(description = "The description (null: empty)", maxLength = TextLimits.TEXT)
	String description,
	@Schema(description = "The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)")
	@JsonProperty(required = true) Integer level,
	@Schema(description = "The date from which the token isn't accepted anymore, in the future (null: it never expires)")
	Instant expirationDate,
	@Schema(description = "The token value to register (32 alphanumeric characters), if it isn't to be generated: "
	+ "only given at creation, and never returned afterwards") String token) {
}
