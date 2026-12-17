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
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.UriInfo;
import net.netshot.netshot.api.rest.v1.ListFilters;
import net.netshot.netshot.api.rest.v1.ListParams;
import net.netshot.netshot.api.rest.v1.ListResponse;
import net.netshot.netshot.api.rest.v1.ListSchema;
import net.netshot.netshot.api.rest.v1.Selection;
import net.netshot.netshot.api.rest.v1.V1Mappers;
import net.netshot.netshot.api.rest.v1.V1Response;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.feature.inventory.device.DeviceCatalogService;
import net.netshot.netshot.platform.query.ListQuery;

/**
 * The device families (v1).
 */
@Path("/" + DeviceInventoryMapper.FAMILIES_PATH)
@Tag(name = "Devices", description = "Devices (network or security equipment)")
public class DeviceFamilyResource {

	private final DeviceCatalogService catalogService;
	private final ListParams lists;
	private final DeviceInventoryMapper deviceInventoryMapper;
	private final DriverRefs driverRefs;

	@Context
	private HttpServletRequest request;

	@Context
	private UriInfo uriInfo;

	/**
	 * Instantiates the resource.
	 *
	 * @param catalogService the device reference list use cases
	 * @param lists the reader of the list parameters
	 * @param deviceInventoryMapper maps the device inventory objects
	 * @param driverRefs gives the drivers of the families
	 */
	@Inject
	public DeviceFamilyResource(DeviceCatalogService catalogService, ListParams lists, DeviceInventoryMapper deviceInventoryMapper,
		DriverRefs driverRefs) {
		this.catalogService = catalogService;
		this.lists = lists;
		this.deviceInventoryMapper = deviceInventoryMapper;
		this.driverRefs = driverRefs;
	}

	/**
	 * Lists the device families.
	 *
	 * @return the page of families
	 */
	@GET
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "List the device families", description = "Lists the distinct device families (driver and family) of the devices, with their number of devices."
		+ " An aggregate: items have no id nor url.")
	@ListFilters(ListSchema.DEVICE_FAMILIES)
	public ListResponse<DeviceFamilyDto> listDeviceFamilies() {
		MultivaluedMap<String, String> params = this.uriInfo.getQueryParameters();
		ListQuery query = this.lists.parse(this.uriInfo, ListSchema.DEVICE_FAMILIES.schema());
		Selection selection = Selection.of(params, DeviceFamilyDto.class, Selection.View.BRIEF);
		V1Response.select(this.request, selection, DeviceFamilyDto.class);
		return ListResponse.of(this.uriInfo, query, this.catalogService.listFamilies(query),
			f -> this.deviceInventoryMapper.toDto(f, this.driverRefs.byName(f.driver())));
	}
}
