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
package net.netshot.netshot.api.rest.v1.config;

import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.LongFunction;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.MultivaluedMap;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import net.netshot.netshot.api.rest.v1.ListFilters;
import net.netshot.netshot.api.rest.v1.ListParams;
import net.netshot.netshot.api.rest.v1.ListResponse;
import net.netshot.netshot.api.rest.v1.ListSchema;
import net.netshot.netshot.api.rest.v1.Selection;
import net.netshot.netshot.api.rest.v1.StatsParams;
import net.netshot.netshot.api.rest.v1.StatsResponse;
import net.netshot.netshot.api.rest.v1.V1Headers;
import net.netshot.netshot.api.rest.v1.V1Mappers;
import net.netshot.netshot.api.rest.v1.V1Response;
import net.netshot.netshot.api.rest.v1.device.DeviceDto;
import net.netshot.netshot.api.rest.v1.device.DeviceMapper;
import net.netshot.netshot.api.rest.v1.device.DeviceRefs;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.feature.inventory.config.Config;
import net.netshot.netshot.feature.inventory.config.ConfigDiff;
import net.netshot.netshot.feature.inventory.config.ConfigItem;
import net.netshot.netshot.feature.inventory.config.ConfigItemException;
import net.netshot.netshot.feature.inventory.config.ConfigService;
import net.netshot.netshot.feature.inventory.search.SearchService;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.Criterion;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;
import net.netshot.netshot.platform.query.StatsRow;

/**
 * The configurations of the devices (v1): list, read, download an item, compare two.
 */
@Path("/" + ConfigMapper.PATH)
@Tag(name = "Configurations", description = "Device configurations (snapshots)")
public class ConfigResource {

	/** The parameter of the configuration to compare with. */
	static final String WITH = "with";

	private final ConfigService configService;
	private final SearchService searchService;
	private final DeviceRefs deviceRefs;
	private final ListParams lists;
	private final ConfigMapper configMapper;
	private final DeviceMapper deviceMapper;

	@Context
	private HttpServletRequest request;

	@Context
	private UriInfo uriInfo;

	/**
	 * Instantiates the resource.
	 *
	 * @param configService the configuration use cases
	 * @param searchService the device search use cases
	 * @param deviceRefs writes the devices
	 * @param lists the reader of the list parameters
	 * @param configMapper maps the config objects
	 * @param deviceMapper maps the device objects
	 */
	@Inject
	public ConfigResource(ConfigService configService, SearchService searchService, DeviceRefs deviceRefs, ListParams lists,
		ConfigMapper configMapper, DeviceMapper deviceMapper) {
		this.configService = configService;
		this.searchService = searchService;
		this.deviceRefs = deviceRefs;
		this.lists = lists;
		this.configMapper = configMapper;
		this.deviceMapper = deviceMapper;
	}

	/**
	 * Counts the configurations.
	 *
	 * @return the counts
	 */
	@GET
	@Path("/stats")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Count the configurations", description = "Counts the configurations (the configuration changes) matching "
		+ "the filters of the configuration list, by the values of up to two fields (groupBy) and/or by time bucket "
		+ "(interval, on changeDate).")
	@ListFilters(ListSchema.CONFIGS)
	public StatsResponse getConfigStats() {
		StatsParams.Parsed parsed = StatsParams.parse(this.lists, this.uriInfo.getQueryParameters(), ListSchema.CONFIGS.schema(), "changeDate");
		ListResult<StatsRow> rows = this.configService.stats(parsed.query(), parsed.stats());
		return StatsResponse.of(parsed.stats(), rows.items(), rows.count(), Map.of("device", this.deviceMapper.resolver(this.searchService)));
	}

	/**
	 * Lists the configurations.
	 *
	 * @return the page of configurations
	 */
	@GET
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "List the configurations", description = "Lists the configurations of all the devices, "
		+ "in their brief view by default (device, date, author), the latest first. The attributes are only there "
		+ "in the full view (or with fields=attributes), and never hold the long texts and files: download them "
		+ "from their url. The filters on domain and group apply to the device of the configuration.")
	@ListFilters(ListSchema.CONFIGS)
	public ListResponse<ConfigDto> listConfigs() {
		return list(this.lists, this.configMapper, this.configService, this.deviceRefs, this.request, this.uriInfo, null);
	}

	/**
	 * Answers a page of configurations (of the configuration list, or of a list of configurations of another object).
	 *
	 * @param lists the reader of the list parameters
	 * @param configMapper maps the configuration objects
	 * @param configService the configuration use cases
	 * @param deviceRefs writes the devices (the device of each configuration)
	 * @param request the current request
	 * @param uriInfo the URI of the request (its query parameters are the list parameters)
	 * @param scope a criterion the configurations must also match (the configurations of a device...), or null
	 * @return the page of configurations
	 * @throws NetshotException if a parameter is invalid
	 */
	public static ListResponse<ConfigDto> list(ListParams lists, ConfigMapper configMapper, ConfigService configService, DeviceRefs deviceRefs,
		HttpServletRequest request, UriInfo uriInfo, Criterion scope) {
		MultivaluedMap<String, String> params = uriInfo.getQueryParameters();
		ListQuery listQuery = lists.parse(uriInfo, ListSchema.CONFIGS.schema());
		Selection selection = Selection.of(params, ConfigDto.class, Selection.View.BRIEF);
		V1Response.select(request, selection, ConfigDto.class);
		boolean withAttributes = selection.includes("attributes");
		ListResult<Config> configs = configService.list(ListParams.scoped(listQuery, scope), withAttributes);
		LongFunction<DeviceDto> devices = deviceRefs.byIds(selection, "device",
			configs.items().stream().map(Config::deviceId).toList());
		return ListResponse.of(uriInfo, listQuery, configs, c -> configMapper.toDto(c, devices, withAttributes));
	}

	/**
	 * Gets a configuration.
	 *
	 * @param id the configuration ID
	 * @return the configuration
	 */
	@GET
	@Path("/{id}")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Get a configuration", description = "Gets a configuration with its attributes. The long texts "
		+ "and files are not inlined: the attributes give the url to download them.")
	public ConfigDto getConfig(@PathParam("id") @Parameter(description = "Configuration ID") long id) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		Selection selection = Selection.of(this.uriInfo.getQueryParameters(), ConfigDto.class, Selection.View.FULL);
		V1Response.select(this.request, selection, ConfigDto.class);
		Config config = this.configService.get(id);
		return this.configMapper.toDto(config, this.deviceRefs.byIds(selection, "device", List.of(config.deviceId())), true);
	}

	/**
	 * Downloads an item of a configuration.
	 *
	 * @param id the configuration ID
	 * @param item the name of the item
	 * @return the content of the item
	 */
	@GET
	@Path("/{id}/items/{item}")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.TEXT_PLAIN, MediaType.APPLICATION_OCTET_STREAM})
	@Operation(summary = "Download an item of a configuration", description = "Downloads a long text item "
		+ "(text/plain, UTF-8) or a file item (application/octet-stream) of a configuration, as an attachment. "
		+ "404 if the configuration has no such item, or not a downloadable one (a short value), or if it has no content.")
	@V1Headers(HttpHeaders.CONTENT_DISPOSITION)
	public Response getConfigItem(@PathParam("id") @Parameter(description = "Configuration ID") long id,
		@PathParam("item") @Parameter(description = "Name of the item (an attribute of the configuration)") String item) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		ConfigItem content;
		try {
			content = this.configService.getItem(id, item);
		}
		catch (ConfigItemException e) {
			throw switch (e.getReason()) {
				case CONFIG_NOT_FOUND -> new NetshotException(ErrorCode.NETSHOT_CONFIG_NOT_FOUND, "The configuration doesn't exist.");
				case ITEM_NOT_AVAILABLE, INVALID_ITEM -> new NetshotException(ErrorCode.NETSHOT_CONFIG_NOT_FOUND,
					"The configuration has no downloadable item '%s'.".formatted(item));
				case DATABASE_ERROR -> new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, e.getMessage());
			};
		}
		boolean file = content.file() != null;
		MediaType type = file ? MediaType.APPLICATION_OCTET_STREAM_TYPE : new MediaType("text", "plain", "UTF-8");
		return Response.ok(file ? content.file() : content.text(), type)
			.header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"%s\"".formatted(content.fileName()))
			.header(HttpHeaders.CONTENT_LENGTH, content.length())
			.build();
	}

	/**
	 * Compares a configuration with another one.
	 *
	 * @param id the ID of the revised configuration
	 * @param with the ID of the original configuration, or none for the previous one of the same device
	 * @return the differences
	 */
	@GET
	@Path("/{id}/diff")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Compare a configuration with another one", description = "Compares the configuration (the revised "
		+ "one) with another one (the original one, given by with, by default the one gathered just before it on the same "
		+ "device, or an empty configuration if it is the first). The configurations must be of the same type of device. "
		+ "The configurations are written in their brief view unless expanded (expand=original,revised).")
	public ConfigDiffDto getConfigDiff(@PathParam("id") @Parameter(description = "Configuration ID (the revised one)") long id,
		@QueryParam(WITH) @Parameter(description = "ID of the configuration to compare with (the original one)",
			schema = @Schema(type = "integer", format = "int64")) String with) {
		MultivaluedMap<String, String> params = this.uriInfo.getQueryParameters();
		ListParams.checkSelectionOnly(params, WITH);
		Selection selection = Selection.of(params, ConfigDiffDto.class, Selection.View.FULL);
		V1Response.select(this.request, selection, ConfigDiffDto.class);
		long originalId = 0;
		if (with != null) {
			try {
				originalId = Long.parseLong(with.trim());
			}
			catch (NumberFormatException e) {
				throw NetshotException.invalidParameter(WITH, "Invalid parameter 'with': a configuration ID is expected");
			}
			if (originalId <= 0) {
				throw NetshotException.invalidParameter(WITH, "Invalid parameter 'with': a configuration ID is expected");
			}
		}
		ConfigDiff diff = this.configService.diff(originalId, id, true, false);
		Set<Long> ids = new LinkedHashSet<>();
		if (diff.originalConfigId() != 0) {
			ids.add(diff.originalConfigId());
		}
		ids.add(diff.revisedConfigId());
		Map<Long, Config> configs = new HashMap<>();
		boolean withAttributes = selection.expands("original") || selection.expands("revised");
		this.configService.list(ListQuery.byIds(ids), withAttributes).items().forEach(c -> configs.put(c.id(), c));
		return this.configMapper.toDto(diff, this.toDto(configs.get(diff.originalConfigId()), selection.nested("original"), withAttributes),
			this.toDto(configs.get(diff.revisedConfigId()), selection.nested("revised"), withAttributes));
	}

	// A compared configuration (null if there is none), with its device as the selection of the configuration writes it
	private ConfigDto toDto(Config config, Selection selection, boolean withAttributes) {
		return config == null ? null : this.configMapper.toDto(config,
			this.deviceRefs.byIds(selection, "device", List.of(config.deviceId())), withAttributes);
	}
}
