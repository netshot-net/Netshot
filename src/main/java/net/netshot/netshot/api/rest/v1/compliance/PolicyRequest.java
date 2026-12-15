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
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.TextLimits;

/**
 * The definition of a policy, to create one ({@code POST}) or replace one ({@code PUT}, and the result of a
 * {@code PATCH}). The read-only properties of the representation ({@link PolicyDto}) are ignored.
 *
 * @param name the name
 * @param targetGroups the IDs of the groups the policy applies to (null: none); the compliance results of the
 *        devices of a group removed from the policy are deleted
 */
@Schema(name = "PolicyRequest", description = "Definition of a compliance policy")
@ReadOnlyFrom(PolicyDto.class)
public record PolicyRequest(
	@Schema(description = "The name", maxLength = TextLimits.TEXT)
	@JsonProperty(required = true) String name,
	@Schema(description = "The IDs of the groups the policy applies to (null: none); the compliance results of the devices of a group removed from the policy are deleted")
	List<RefId> targetGroups) {
}
