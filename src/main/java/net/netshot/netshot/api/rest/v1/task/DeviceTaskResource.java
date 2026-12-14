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
package net.netshot.netshot.api.rest.v1.task;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;
import net.netshot.netshot.api.rest.v1.ListFilters;
import net.netshot.netshot.api.rest.v1.ListParams;
import net.netshot.netshot.api.rest.v1.ListResponse;
import net.netshot.netshot.api.rest.v1.ListSchema;
import net.netshot.netshot.api.rest.v1.V1Mappers;
import net.netshot.netshot.api.rest.v1.device.DeviceMapper;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.feature.inventory.device.DeviceCatalogService;
import net.netshot.netshot.feature.task.TaskService;
import net.netshot.netshot.platform.query.Criterion;
import net.netshot.netshot.platform.query.Lookup;

/**
 * The tasks of a device (v1).
 */
@Path("/" + DeviceMapper.PATH + "/{id}/tasks")
@Tag(name = "Tasks", description = "Tasks (snapshots, scripts, compliance checks...)")
public class DeviceTaskResource {

	private final DeviceCatalogService deviceCatalogService;
	private final TaskService taskService;
	private final TaskResponses responses;
	private final ListParams lists;
	private final TaskMapper taskMapper;

	@Context
	private HttpServletRequest request;

	@Context
	private UriInfo uriInfo;

	/**
	 * Instantiates the resource.
	 *
	 * @param deviceCatalogService the device sub-resource use cases (to check that the device exists)
	 * @param taskService the task use cases
	 * @param lists the reader of the list parameters
	 * @param responses builds the task responses
	 * @param taskMapper maps the task objects
	 */
	@Inject
	public DeviceTaskResource(DeviceCatalogService deviceCatalogService, TaskService taskService, ListParams lists,
		TaskResponses responses, TaskMapper taskMapper) {
		this.deviceCatalogService = deviceCatalogService;
		this.taskService = taskService;
		this.responses = responses;
		this.lists = lists;
		this.taskMapper = taskMapper;
	}

	/**
	 * Lists the tasks of a device.
	 *
	 * @param id the device ID
	 * @return the page of tasks
	 */
	@GET
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "List the tasks of a device", description = "Lists the tasks targeting a device, "
		+ "as the task list filtered on the device (same parameters).")
	@ListFilters(value = ListSchema.TASKS, scope = "device")
	public ListResponse<TaskDto> listDeviceTasks(@PathParam("id") @Parameter(description = "Device ID") long id) {
		this.deviceCatalogService.checkDevice(id);
		return TaskResource.list(this.lists, this.taskMapper, this.taskService, this.responses, this.request, this.uriInfo,
			new Criterion("device", Lookup.EXACT, List.of(id)));
	}
}
