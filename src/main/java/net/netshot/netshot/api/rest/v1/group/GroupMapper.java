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
package net.netshot.netshot.api.rest.v1.group;

import java.util.List;
import java.util.stream.Collectors;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.RefDto;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.RequestChecks;
import net.netshot.netshot.api.rest.v1.StatsResponse;
import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.feature.inventory.group.DeviceGroup;
import net.netshot.netshot.feature.inventory.group.DynamicDeviceGroup;
import net.netshot.netshot.feature.inventory.group.GroupDefinition;
import net.netshot.netshot.feature.inventory.group.GroupService;
import net.netshot.netshot.feature.inventory.group.StaticDeviceGroup;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.ListQuery;

/**
 * Maps the device groups to their v1 representation.
 */
@V1Component
public class GroupMapper {

	/** The path of the groups. */
	public static final String PATH = "groups";

	/** The paths of the v1 objects. */
	private final V1Links links;

	/**
	 * Instantiates the mapper.
	 *
	 * @param links the paths of the v1 objects
	 */
	@Inject
	public GroupMapper(V1Links links) {
		this.links = links;
	}

	/**
	 * Maps a group.
	 *
	 * @param group the group (null gives null)
	 * @return the representation
	 */
	public GroupDto toDto(DeviceGroup group) {
		return switch (group) {
			case null -> null;
			case StaticDeviceGroup g -> new GroupDto(g.id(), this.links.of(PATH, g.id()), g.name(), g.version(), g.changeDate(),
				g.name(), g.folder(), "STATIC", g.hiddenFromReports(), null);
			case DynamicDeviceGroup g -> new GroupDto(g.id(), this.links.of(PATH, g.id()), g.name(), g.version(), g.changeDate(),
				g.name(), g.folder(), "DYNAMIC", g.hiddenFromReports(), g.query());
		};
	}

	/**
	 * Maps a group to the request which would define it as it is (the base of a merge patch), without its
	 * devices (unchanged unless the patch gives them).
	 *
	 * @param group the group
	 * @return the request
	 */
	public GroupRequest toRequest(DeviceGroup group) {
		return new GroupRequest(group.name(), group.folder(), group.type().name(), group.hiddenFromReports(),
			group instanceof DynamicDeviceGroup dynamic ? dynamic.query() : null, null);
	}

	/**
	 * Maps a request to the definition the service takes.
	 *
	 * @param request the request
	 * @return the definition
	 * @throws NetshotException if the type is unknown, or a property doesn't apply to it
	 */
	public GroupDefinition toDefinition(GroupRequest request) {
		String type = switch (request.type() == null ? "" : request.type()) {
			case "STATIC" -> "StaticDeviceGroup";
			case "DYNAMIC" -> "DynamicDeviceGroup";
			default -> throw NetshotException.invalidParameter("type", "Invalid group type: STATIC or DYNAMIC is expected");
		};
		if ("STATIC".equals(request.type())) {
			RequestChecks.notApplicable("query", request.query(), request.type());
		}
		else {
			RequestChecks.notApplicable("devices", request.devices(), request.type());
		}
		return new GroupDefinition(type, request.name(), deviceIds(request.devices()), request.query(),
			request.folder() == null ? "" : request.folder(), request.hiddenFromReports());
	}

	private List<Long> deviceIds(List<RefId> devices) {
		if (devices == null) {
			return null;
		}
		return devices.stream().map(RefId::id).toList();
	}

	/**
	 * Builds the resolver of group IDs into references (statistics grouped by group).
	 *
	 * @param groupService the group use cases
	 * @return the resolver
	 */
	public StatsResponse.Resolver resolver(GroupService groupService) {
		return ids -> groupService.list(ListQuery.byIds(ids)).items().stream()
			.collect(Collectors.toMap(DeviceGroup::id, g -> new RefDto(g.id(), this.links.of(PATH, g.id()), g.name())));
	}
}
