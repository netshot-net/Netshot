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

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;

/**
 * An API token. The token value is never written (only Netshot's hash of it is stored): it is given once, in the
 * answer to the creation ({@link ApiTokenCreatedDto}).
 *
 * @param id the ID
 * @param url the path of the API token
 * @param display the description (or a name made of the ID if there is none)
 * @param creationDate the date of the creation of the token (it can't change)
 * @param expirationDate the date from which the token isn't accepted anymore (null: it never expires)
 * @param description the description
 * @param level the permission level
 * @param role the name of the highest role the level gives
 */
@Schema(name = "ApiToken", description = "API token (the value of the token is not part of it)")
public record ApiTokenDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the API token")
	@Nonnull String url,
	@Schema(description = "The description (or a name made of the ID if there is none)")
	@Nonnull String display,
	@Schema(description = "The date of the creation of the token")
	Instant creationDate,
	@Schema(description = "The date from which the token isn't accepted anymore (null: it never expires)")
	@Brief Instant expirationDate,
	@Schema(description = "The description")
	@Brief @Nonnull String description,
	@Schema(description = "The permission level (10 read-only, 50 operator, 100 read-write, 500 execute-read-write, 1000 admin)")
	@Brief int level,
	@Schema(description = "The name of the highest role the level gives", nullable = true) String role) {
}
