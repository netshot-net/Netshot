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

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.api.rest.v1.Ref;

/**
 * A device family, with the number of devices having it. An aggregate: it has no {@code id} nor {@code url}.
 *
 * @param driver the device driver
 * @param family the family (null for the devices which have none)
 * @param deviceCount the number of devices of the driver and family
 */
@Schema(name = "DeviceFamily", description = "Device family (driver and family) with its number of devices")
public record DeviceFamilyDto(
	@Schema(description = "The device driver (with its name only if it isn't loaded)")
	@Brief @Ref DeviceDriverDto driver,
	@Schema(description = "The family (null for the devices which have none)")
	@Brief String family,
	@Schema(description = "The number of devices of the driver and family")
	@Brief long deviceCount) {
}
