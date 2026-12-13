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

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import net.netshot.netshot.api.rest.v1.ListFilters;
import net.netshot.netshot.api.rest.v1.ListParams;
import net.netshot.netshot.api.rest.v1.ListResponse;
import net.netshot.netshot.api.rest.v1.ListSchema;
import net.netshot.netshot.api.rest.v1.Selection;
import net.netshot.netshot.api.rest.v1.V1Mappers;
import net.netshot.netshot.api.rest.v1.V1Response;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.feature.driver.DeviceDriverService;
import net.netshot.netshot.platform.query.ListQuery;

/**
 * The device drivers (v1).
 */
@Path("/" + DeviceInventoryMapper.DRIVERS_PATH)
@Tag(name = "Device drivers", description = "The device drivers loaded by the server")
public class DeviceDriverResource {

	private final DeviceDriverService driverService;
	private final ListParams lists;
	private final DeviceInventoryMapper deviceInventoryMapper;

	@Context
	private HttpServletRequest request;

	@Context
	private UriInfo uriInfo;

	/**
	 * Instantiates the resource.
	 *
	 * @param driverService the device driver use cases
	 * @param lists the reader of the list parameters
	 * @param deviceInventoryMapper maps the device inventory objects
	 */
	@Inject
	public DeviceDriverResource(DeviceDriverService driverService, ListParams lists, DeviceInventoryMapper deviceInventoryMapper) {
		this.driverService = driverService;
		this.lists = lists;
		this.deviceInventoryMapper = deviceInventoryMapper;
	}

	/**
	 * Lists the device drivers.
	 *
	 * @return the page of device drivers
	 */
	@GET
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "List the device drivers", description = "Lists the device drivers loaded by the server, in their brief view by default "
		+ "(name, description, version). View full adds the attributes, options, accesses... Items have no id "
		+ "nor url: the name is what the devices refer to.")
	@ListFilters(ListSchema.DEVICE_DRIVERS)
	public ListResponse<DeviceDriverDto> listDeviceDrivers() {
		MultivaluedMap<String, String> params = this.uriInfo.getQueryParameters();
		ListQuery query = this.lists.parse(this.uriInfo, ListSchema.DEVICE_DRIVERS.schema());
		Selection selection = Selection.of(params, DeviceDriverDto.class, Selection.View.BRIEF);
		V1Response.select(this.request, selection, DeviceDriverDto.class);
		return ListResponse.of(this.uriInfo, query, this.driverService.list(query), this.deviceInventoryMapper::toDto);
	}

	/**
	 * Reloads the device drivers.
	 */
	@POST
	@Path("/reload")
	@RolesAllowed(User.ROLE_ADMIN)
	@Operation(summary = "Reload the device drivers", description = "Reloads the device drivers from their sources (the driver "
		+ "files), on this server and the other members of the cluster. A driver which can't be loaded is left out (see the logs).")
	public void reloadDeviceDrivers() {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		this.driverService.reload();
		V1Response.status(this.request, Response.Status.NO_CONTENT);
	}
}
