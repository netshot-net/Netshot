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

import java.time.Instant;
import java.time.LocalDate;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.api.rest.v1.Ref;
import net.netshot.netshot.api.rest.v1.device.DeviceDriverDto;
import net.netshot.netshot.api.rest.v1.group.GroupDto;

/**
 * A hardware compliance rule: the end-of-sale and end-of-life dates of the modules matching it.
 *
 * @param id the ID
 * @param url the path of the rule
 * @param display the display name
 * @param revision the revision, incremented on each change (the ETag)
 * @param changeDate the date of the last change
 * @param partNumber the part number of the modules
 * @param eosDate the end-of-sale date of the matching modules
 * @param eolDate the end-of-life date of the matching modules
 * @param targetGroup the group the rule applies to (null for all the devices)
 * @param driver the driver of the devices (null for any)
 * @param family the family of the devices (empty for any)
 * @param familyRegExp whether the family is a regular expression
 * @param partNumberRegExp whether the part number is a regular expression
 */
@Schema(name = "HardwareRule", description = "Hardware compliance rule")
public record HardwareRuleDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the rule")
	@Nonnull String url,
	@Schema(description = "The display name")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag)")
	long revision,
	@Schema(description = "The date of the last change")
	Instant changeDate,
	@Schema(description = "The part number of the modules")
	@Brief String partNumber,
	@Schema(description = "The end-of-sale date of the matching modules")
	@Brief LocalDate eosDate,
	@Schema(description = "The end-of-life date of the matching modules")
	@Brief LocalDate eolDate,
	@Schema(description = "The group the rule applies to (null for all the devices)")
	@Brief @Ref GroupDto targetGroup,
	@Schema(description = "The driver of the devices (null for any)")
	@Brief @Ref DeviceDriverDto driver,
	@Schema(description = "The family of the devices (empty for any)")
	@Brief String family,
	@Schema(description = "Whether the family is a regular expression")
	@Brief boolean familyRegExp,
	@Schema(description = "Whether the part number is a regular expression")
	@Brief boolean partNumberRegExp) {
}
