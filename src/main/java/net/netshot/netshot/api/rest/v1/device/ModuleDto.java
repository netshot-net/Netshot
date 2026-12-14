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
package net.netshot.netshot.api.rest.v1.device;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * A module (line card, power supply...) of a device.
 *
 * @param id the ID
 * @param slot the slot
 * @param partNumber the part number
 * @param serialNumber the serial number
 * @param firstSeenDate when the module was first seen
 * @param lastSeenDate when the module was last seen
 * @param removed whether the module isn't in the device anymore
 */
@Schema(name = "Module", description = "Device module")
public record ModuleDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The slot")
	String slot,
	@Schema(description = "The part number")
	String partNumber,
	@Schema(description = "The serial number")
	String serialNumber,
	@Schema(description = "When the module was first seen")
	Instant firstSeenDate,
	@Schema(description = "When the module was last seen")
	Instant lastSeenDate,
	@Schema(description = "Whether the module isn't in the device anymore")
	boolean removed) {
}
