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

import java.time.Instant;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;

/**
 * A command script (a script to be later run over devices). The user inputs are extracted by evaluating the
 * script: they are written when the script is read, created or validated, and only on demand in a list.
 *
 * @param id the ID (0 for a script validated but not saved)
 * @param url the path of the script (null for a script validated but not saved)
 * @param display the display name
 * @param revision the revision, incremented on each change (the ETag; 0 for a script validated but not saved)
 * @param changeDate the date of the last change (null for a script validated but not saved)
 * @param name the name
 * @param folder the folder
 * @param driver the name of the device driver the script is written for
 * @param driverDescription the description of the driver
 * @param creator the user who created the script
 * @param script the JavaScript code
 * @param userInputDefinitions the user inputs the script asks for, by name (null if they couldn't be extracted)
 */
@Schema(name = "Script", description = "Command script")
public record ScriptDto(
	@Schema(description = "The ID (0 for a script validated but not saved)")
	long id,
	@Schema(description = "The path of the script (null for a script validated but not saved)")
	String url,
	@Schema(description = "The display name")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag; 0 for a script validated but not saved)")
	long revision,
	@Schema(description = "The date of the last change (null for a script validated but not saved)")
	Instant changeDate,
	@Schema(description = "The name")
	@Brief @Nonnull String name,
	@Schema(description = "The folder")
	@Brief String folder,
	@Schema(description = "The name of the device driver the script is written for")
	@Brief String driver,
	@Schema(description = "The description of the driver")
	@Brief String driverDescription,
	@Schema(description = "The user who created the script")
	@Brief String creator,
	@Schema(description = "The JavaScript code")
	String script,
	@Schema(description = "The user inputs the script asks for, by name (null if they couldn't be extracted)")
	Map<String, UserInputDefinitionDto> userInputDefinitions) {
}
