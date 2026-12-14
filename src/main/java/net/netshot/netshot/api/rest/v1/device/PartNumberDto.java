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

/**
 * A part number of modules, with the number of modules having it. An aggregate: it has no {@code id} nor
 * {@code url}.
 *
 * @param partNumber the part number (empty for the modules which have none)
 * @param moduleCount the number of modules with this part number, the ones removed from their device included
 */
@Schema(name = "PartNumber", description = "Part number of modules with its number of modules")
public record PartNumberDto(
	@Schema(description = "The part number (empty for the modules which have none)")
	@Brief String partNumber,
	@Schema(description = "The number of modules with this part number, the ones removed from their device included")
	@Brief long moduleCount) {
}
