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
package net.netshot.netshot.api.rest.v1.vault;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * The outcome of a test of the connection to a Vault server.
 *
 * @param success whether Netshot could log in
 * @param message why it couldn't, or null on success
 */
@Schema(name = "VaultConnectionTest", description = "Outcome of a test of the connection to a Vault server")
public record VaultConnectionTestDto(
	@Schema(description = "Whether Netshot could log in")
	boolean success,
	@Schema(description = "Why it couldn't, or null on success")
	String message) {
}
