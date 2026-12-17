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

import java.time.LocalDate;


import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.DriverRef;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.TextLimits;

/**
 * The definition of a hardware rule, to create one ({@code POST}) or replace one ({@code PUT}, and the result of a
 * {@code PATCH}). The read-only properties of the representation ({@link HardwareRuleDto}) are ignored.
 *
 * @param partNumber the part number of the modules (null: any)
 * @param eosDate the end-of-sale date of the matching modules (null: none)
 * @param eolDate the end-of-life date of the matching modules (null: none)
 * @param targetGroup the ID of the group the rule applies to (null: all the devices)
 * @param driver the name of the driver of the devices (null: any)
 * @param family the family of the devices (null: any)
 * @param familyRegExp whether the family is a regular expression (false if absent)
 * @param partNumberRegExp whether the part number is a regular expression (false if absent)
 */
@Schema(name = "HardwareRuleRequest", description = "Definition of a hardware compliance rule")
@ReadOnlyFrom(HardwareRuleDto.class)
public record HardwareRuleRequest(
	@Schema(description = "The part number of the modules (null: any)", maxLength = TextLimits.TEXT)
	String partNumber,
	@Schema(description = "The end-of-sale date of the matching modules (null: none)")
	LocalDate eosDate,
	@Schema(description = "The end-of-life date of the matching modules (null: none)")
	LocalDate eolDate,
	@Schema(description = "The ID of the group the rule applies to (null: all the devices)")
	RefId targetGroup,
	@Schema(description = "The name of the driver of the devices (null: any)")
	DriverRef driver,
	@Schema(description = "The family of the devices (null: any)", maxLength = TextLimits.TEXT)
	String family,
	@Schema(description = "Whether the family is a regular expression", defaultValue = "false")
	boolean familyRegExp,
	@Schema(description = "Whether the part number is a regular expression", defaultValue = "false")
	boolean partNumberRegExp) {
}
