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

import com.fasterxml.jackson.databind.JsonNode;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.PATCH;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.UriInfo;
import net.netshot.netshot.api.rest.v1.ListFilters;
import net.netshot.netshot.api.rest.v1.ListParams;
import net.netshot.netshot.api.rest.v1.ListResponse;
import net.netshot.netshot.api.rest.v1.ListSchema;
import net.netshot.netshot.api.rest.v1.MergePatch;
import net.netshot.netshot.api.rest.v1.Selection;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.api.rest.v1.V1Mappers;
import net.netshot.netshot.api.rest.v1.V1Response;
import net.netshot.netshot.api.rest.v1.V1Success;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.feature.compliance.HardwareRule;
import net.netshot.netshot.feature.compliance.HardwareRuleService;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;

/**
 * The hardware compliance rules (v1): list, read, create, replace, update and delete.
 */
@Path("/" + HardwareRuleMapper.PATH)
@Tag(name = "Hardware rules", description = "Hardware compliance rules (end of sale and end of life dates)")
public class HardwareRuleResource {

	private final HardwareRuleService hardwareRuleService;
	private final ComplianceRefs refs;
	private final ListParams lists;
	private final V1Links links;
	private final HardwareRuleMapper hardwareRuleMapper;

	@Context
	private HttpServletRequest request;

	@Context
	private UriInfo uriInfo;

	@Context
	private HttpHeaders headers;

	/**
	 * Instantiates the resource.
	 *
	 * @param hardwareRuleService the hardware rule use cases
	 * @param lists the reader of the list parameters
	 * @param links the paths of the v1 objects
	 * @param hardwareRuleMapper maps the hardware rule objects
	 * @param refs resolves the references of the compliance objects
	 */
	@Inject
	public HardwareRuleResource(HardwareRuleService hardwareRuleService, ListParams lists, V1Links links,
		HardwareRuleMapper hardwareRuleMapper, ComplianceRefs refs) {
		this.hardwareRuleService = hardwareRuleService;
		this.refs = refs;
		this.lists = lists;
		this.links = links;
		this.hardwareRuleMapper = hardwareRuleMapper;
	}

	/**
	 * Lists the hardware rules.
	 *
	 * @return the page of rules
	 */
	@GET
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "List the hardware rules", description = "Lists the hardware compliance rules, in their brief view by default.")
	@ListFilters(ListSchema.HARDWARE_RULES)
	public ListResponse<HardwareRuleDto> listHardwareRules() {
		ListQuery query = this.lists.parse(this.uriInfo, ListSchema.HARDWARE_RULES.schema());
		Selection selection = Selection.of(this.uriInfo.getQueryParameters(), HardwareRuleDto.class, Selection.View.BRIEF);
		V1Response.select(this.request, selection, HardwareRuleDto.class);
		ListResult<HardwareRule> rules = this.hardwareRuleService.list(query);
		var groups = this.refs.groups(selection, "targetGroup", rules.items().stream().map(HardwareRule::targetGroupId).toList());
		return ListResponse.of(this.uriInfo, query, rules, r -> this.hardwareRuleMapper.toDto(r, groups));
	}

	/**
	 * Gets a hardware rule.
	 *
	 * @param id the rule ID
	 * @return the rule
	 */
	@GET
	@Path("/{id}")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Get a hardware rule", description = "Gets a hardware compliance rule.")
	public HardwareRuleDto getHardwareRule(@PathParam("id") @Parameter(description = "Hardware rule ID") long id) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		return this.respond(this.hardwareRuleService.get(id));
	}

	/**
	 * Creates a hardware rule.
	 *
	 * @param ruleRequest the definition of the rule
	 * @return the new rule
	 */
	@POST
	@RolesAllowed(User.ROLE_READWRITE)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Create a hardware rule", description = "Creates a hardware compliance rule: the end-of-sale and "
		+ "end-of-life dates of the modules it matches.")
	@V1Success(201)
	public HardwareRuleDto createHardwareRule(HardwareRuleRequest ruleRequest) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		HardwareRule rule = this.hardwareRuleService.create(this.hardwareRuleMapper.toRule(ruleRequest));
		V1Response.location(this.request, this.links.of(HardwareRuleMapper.PATH, rule.id()));
		return this.respond(rule);
	}

	/**
	 * Replaces a hardware rule.
	 *
	 * @param id the rule ID
	 * @param ruleRequest the new definition of the rule
	 * @return the rule
	 */
	@PUT
	@Path("/{id}")
	@RolesAllowed(User.ROLE_READWRITE)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Replace a hardware rule", description = "Replaces the definition of a hardware rule. With If-Match, the "
		+ "rule must still be at the given revision (ETag).")
	public HardwareRuleDto replaceHardwareRule(@PathParam("id") @Parameter(description = "Hardware rule ID") long id,
		HardwareRuleRequest ruleRequest) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		HardwareRule rule = this.hardwareRuleMapper.toRule(ruleRequest);
		return this.respond(this.hardwareRuleService.update(id, _ -> rule, V1Response.ifMatch(this.headers)));
	}

	/**
	 * Updates a hardware rule with a merge patch.
	 *
	 * @param id the rule ID
	 * @param patch the merge patch
	 * @return the rule
	 */
	@PATCH
	@Path("/{id}")
	@RolesAllowed(User.ROLE_READWRITE)
	@Consumes({V1Mappers.APPLICATION_MERGE_PATCH_JSON, MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Update a hardware rule", description = "Changes some properties of a hardware rule (JSON merge patch, "
		+ "RFC 7396). With If-Match, the rule must still be at the given revision (ETag).")
	public HardwareRuleDto updateHardwareRule(@PathParam("id") @Parameter(description = "Hardware rule ID") long id,
		@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "The properties to change") JsonNode patch) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		return this.respond(this.hardwareRuleService.update(id, MergePatch.of(patch, this.headers.getMediaType(),
			HardwareRuleRequest.class, this.hardwareRuleMapper::toRequest, this.hardwareRuleMapper::toRule), V1Response.ifMatch(this.headers)));
	}

	/**
	 * Deletes a hardware rule.
	 *
	 * @param id the rule ID
	 */
	@DELETE
	@Path("/{id}")
	@RolesAllowed(User.ROLE_READWRITE)
	@Operation(summary = "Delete a hardware rule", description = "Deletes a hardware rule. With If-Match, the rule must still be "
		+ "at the given revision (ETag).")
	public void deleteHardwareRule(@PathParam("id") @Parameter(description = "Hardware rule ID") long id) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		this.hardwareRuleService.delete(id, V1Response.ifMatch(this.headers));
	}

	private HardwareRuleDto respond(HardwareRule rule) {
		Selection selection = Selection.of(this.uriInfo.getQueryParameters(), HardwareRuleDto.class, Selection.View.FULL);
		V1Response.select(this.request, selection, HardwareRuleDto.class);
		V1Response.etag(this.request, rule.version());
		return this.hardwareRuleMapper.toDto(rule, this.refs.groups(selection, "targetGroup",
			rule.targetGroupId() == null ? List.of() : List.of(rule.targetGroupId())));
	}
}
