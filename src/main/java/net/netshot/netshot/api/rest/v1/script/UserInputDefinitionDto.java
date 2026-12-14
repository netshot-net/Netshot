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
package net.netshot.netshot.api.rest.v1.script;

import java.util.List;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.feature.driver.DriverValueType;

/**
 * The declaration of a user input of a command script.
 *
 * @param name the name of the input
 * @param type the type of value
 * @param label the label shown to the user
 * @param description the description
 * @param choices the valid choices restricting a text input, or null
 * @param defaultValue the default value, as a raw string
 * @param optional whether the input can be left without value
 * @param secret whether the value is a secret (a text input): stored encrypted, erased when the task ends, and never
 *        returned; it may be read from a Vault instance instead
 */
@Schema(name = "UserInputDefinition", description = "User input of a command script")
public record UserInputDefinitionDto(
	@Schema(description = "The name of the input")
	@Nonnull String name,
	@Schema(description = "The type of value")
	@Nonnull DriverValueType type,
	@Schema(description = "The label shown to the user")
	String label,
	@Schema(description = "The description")
	String description,
	@Schema(description = "The valid choices restricting a text input, or null")
	List<String> choices,
	@Schema(description = "The default value, as a raw string")
	String defaultValue,
	@Schema(description = "Whether the input can be left without value")
	boolean optional,
	@Schema(description = "Whether the value is a secret (a text input): stored encrypted, erased when the task ends, and never returned; it may be read from a Vault instance instead")
	boolean secret) {
}
