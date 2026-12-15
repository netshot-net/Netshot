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

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ListResponse;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;

/**
 * The whole set of exemptions of a rule ({@code PUT}): it replaces the current set. It has the shape of the list of
 * exemptions, which can be modified and sent back.
 *
 * @param results the exemptions (an empty list removes them all)
 * @param next the path of the next page, in the list which was read: it must be null, the set being replaced as a whole
 */
@Schema(name = "ExemptionsRequest", description = "Set of exemptions of a compliance rule")
@ReadOnlyFrom(ListResponse.class)
public record ExemptionsRequest(
	@Schema(description = "The exemptions (an empty list removes them all)")
	@JsonProperty(required = true) List<ExemptionRequest> results,
	@Schema(description = "The path of the next page, in a list which is sent back: it must be null (400 otherwise), as the whole set is replaced")
	String next) {
}
