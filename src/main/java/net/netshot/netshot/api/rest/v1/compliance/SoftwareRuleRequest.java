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
package net.netshot.netshot.api.rest.v1.compliance;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.DriverRef;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.TextLimits;
import net.netshot.netshot.feature.inventory.compliance.ConformanceLevel;

/**
 * The definition of a software rule, to create one ({@code POST}) or replace one ({@code PUT}, and the result of a
 * {@code PATCH}). The read-only properties of the representation ({@link SoftwareRuleDto}) are ignored.
 *
 * @param priority the position of the rule among the software rules, from 1 (clamped to the number of rules): the
 *        rule is moved there and the other rules shift. Absent: the last position for a new rule, the current one
 *        for an existing rule
 * @param level the conformance level of the matching devices (GOLD, SILVER or BRONZE)
 * @param targetGroup the ID of the group the rule applies to (null: all the devices)
 * @param driver the name of the driver of the devices (null: any)
 * @param family the family of the devices (null: any)
 * @param familyRegExp whether the family is a regular expression (false if absent)
 * @param softwareVersion the software version of the devices (null: any)
 * @param softwareVersionRegExp whether the software version is a regular expression (false if absent)
 * @param partNumber the part number of a module of the devices (null: any)
 * @param partNumberRegExp whether the part number is a regular expression (false if absent)
 */
@Schema(name = "SoftwareRuleRequest", description = "Definition of a software compliance rule")
@ReadOnlyFrom(SoftwareRuleDto.class)
public record SoftwareRuleRequest(
	@Schema(description = "The position of the rule among the software rules, from 1 (clamped to the number of rules): the rule is moved there "
		+ "and the other rules shift. Absent: the last position for a new rule, the current one for an existing rule", minimum = "1") Integer priority,
	@Schema(description = "The conformance level of the matching devices: GOLD, SILVER or BRONZE")
	@JsonProperty(required = true) ConformanceLevel level,
	@Schema(description = "The ID of the group the rule applies to (null: all the devices)")
	RefId targetGroup,
	@Schema(description = "The name of the driver of the devices (null: any)")
	DriverRef driver,
	@Schema(description = "The family of the devices (null: any)", maxLength = TextLimits.TEXT)
	String family,
	@Schema(description = "Whether the family is a regular expression", defaultValue = "false")
	boolean familyRegExp,
	@Schema(description = "The software version of the devices (null: any)", maxLength = TextLimits.TEXT)
	String softwareVersion,
	@Schema(description = "Whether the software version is a regular expression", defaultValue = "false")
	boolean softwareVersionRegExp,
	@Schema(description = "The part number of a module of the devices (null: any)", maxLength = TextLimits.TEXT)
	String partNumber,
	@Schema(description = "Whether the part number is a regular expression", defaultValue = "false")
	boolean partNumberRegExp) {
}
