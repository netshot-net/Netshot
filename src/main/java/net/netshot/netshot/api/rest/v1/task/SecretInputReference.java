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
package net.netshot.netshot.api.rest.v1.task;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Where to read the value of a secret user input of a script from: a secret of a Vault instance (one which allows the
 * non-admin use), read when the script runs.
 *
 * @param vaultInstanceId the ID of the Vault instance
 * @param vaultPath the path and key of the secret in the Vault instance ({@code app/creds/password})
 */
@Schema(name = "SecretInputReference", description = "Location of the value of a secret script input in a Vault instance")
public record SecretInputReference(
	@Schema(description = "The ID of the Vault instance")
	@JsonProperty(required = true) long vaultInstanceId,
	@Schema(description = "The path and key of the secret in the Vault instance (app/creds/password)")
	@JsonProperty(required = true) String vaultPath) {
}
