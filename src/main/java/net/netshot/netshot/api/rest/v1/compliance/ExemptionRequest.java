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

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;

/**
 * One exemption of the set a rule is given.
 *
 * @param device the ID of the exempted device (the object of a previous read is accepted too)
 * @param expirationDate when the exemption ends
 */
@Schema(name = "ExemptionRequest", description = "Exemption of a device from a compliance rule")
@ReadOnlyFrom(ExemptionDto.class)
public record ExemptionRequest(
	@Schema(description = "The ID of the exempted device (the object of a previous read is accepted too)")
	@JsonProperty(required = true) RefId device,
	@Schema(description = "When the exemption ends")
	@JsonProperty(required = true) Instant expirationDate) {
}
