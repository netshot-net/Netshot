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
package net.netshot.netshot.api.rest.v1.diagnostic;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.DriverRef;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.TextLimits;

/**
 * The definition of a diagnostic, to create one ({@code POST}) or replace one ({@code PUT}, and the result of a
 * {@code PATCH}). The properties which don't apply to the type are refused. The read-only properties of the
 * representation ({@link DiagnosticDto}) are ignored.
 *
 * @param name the name
 * @param type SIMPLE, JAVASCRIPT or PYTHON (it can't change)
 * @param resultType the type of the result: TEXT, LONGTEXT, NUMERIC or BINARY
 * @param enabled whether the diagnostic is run (false if absent)
 * @param targetGroup the group of devices the diagnostic is run on, by ID (null: none)
 * @param script the script (JAVASCRIPT and PYTHON: required)
 * @param driver the name of the driver the command is for (SIMPLE: required)
 * @param cliMode the CLI mode the command is run in (SIMPLE: required)
 * @param command the CLI command (SIMPLE: required)
 * @param modifierPattern the regular expression replaced in the output (SIMPLE; null: none)
 * @param modifierReplacement the replacement of the pattern (SIMPLE; null: empty)
 */
@Schema(name = "DiagnosticRequest", description = "Definition of a diagnostic (a property which doesn't apply to its type is refused)")
@ReadOnlyFrom(DiagnosticDto.class)
public record DiagnosticRequest(
	@Schema(description = "The name", maxLength = TextLimits.TEXT)
	@JsonProperty(required = true) String name,
	@JsonProperty(required = true) @Schema(description = "SIMPLE, JAVASCRIPT or PYTHON (it can't change)", implementation = DiagnosticType.class) String type,
	@JsonProperty(required = true) @Schema(description = "The type of the result: TEXT, LONGTEXT, NUMERIC or BINARY", implementation = DiagnosticResultType.class) String resultType,
	@Schema(description = "Whether the diagnostic is run", defaultValue = "false")
	boolean enabled,
	@Schema(description = "The target group: its ID, or an object with its ID (such as the one read)") RefId targetGroup,
	@Schema(description = "The script (JAVASCRIPT and PYTHON: required; refused for SIMPLE)")
	String script,
	@Schema(description = "The name of the driver the command is for: the diagnostic only runs on the devices with this driver (SIMPLE: required)")
	DriverRef driver,
	@Schema(description = "The CLI mode the command is run in (SIMPLE: required)", maxLength = TextLimits.TEXT)
	String cliMode,
	@Schema(description = "The CLI command (SIMPLE: required)", maxLength = TextLimits.TEXT)
	String command,
	@Schema(description = "The regular expression replaced in the output (SIMPLE; null: none)", maxLength = TextLimits.TEXT)
	String modifierPattern,
	@Schema(description = "The replacement of the pattern (SIMPLE; null: empty)", maxLength = TextLimits.TEXT)
	String modifierReplacement) {
}
