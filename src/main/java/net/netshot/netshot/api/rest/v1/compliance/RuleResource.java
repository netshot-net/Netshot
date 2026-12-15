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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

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
import net.netshot.netshot.api.rest.v1.RequestChecks;
import net.netshot.netshot.api.rest.v1.V1OtherStatuses;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.api.rest.v1.ListFilters;
import net.netshot.netshot.api.rest.v1.ListParams;
import net.netshot.netshot.api.rest.v1.ListResponse;
import net.netshot.netshot.api.rest.v1.ListSchema;
import net.netshot.netshot.api.rest.v1.MergePatch;
import net.netshot.netshot.api.rest.v1.Selection;
import net.netshot.netshot.api.rest.v1.Unpaged;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.api.rest.v1.V1Mappers;
import net.netshot.netshot.api.rest.v1.V1Response;
import net.netshot.netshot.api.rest.v1.V1Success;
import net.netshot.netshot.feature.compliance.Exemption;
import net.netshot.netshot.feature.compliance.Rule;
import net.netshot.netshot.feature.compliance.RuleService.Replacement;
import net.netshot.netshot.feature.compliance.RuleService;
import net.netshot.netshot.feature.compliance.RuleTestResult;
import net.netshot.netshot.feature.compliance.TextRule;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.Criterion;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;
import net.netshot.netshot.platform.query.Lookup;

/**
 * The compliance rules (v1): list, read, create, replace, update and delete, their exemptions, and the test of a
 * rule definition against a device.
 */
@Path("/" + RuleMapper.PATH)
@Tag(name = "Compliance rules", description = "Compliance rules (text, JavaScript, Python), their exemptions and tests")
public class RuleResource {

	private final RuleService ruleService;
	private final ComplianceRefs refs;
	private final ListParams lists;
	private final V1Links links;
	private final RuleMapper ruleMapper;
	private final RequestChecks requestChecks;

	@Context
	private HttpServletRequest request;

	@Context
	private UriInfo uriInfo;

	@Context
	private HttpHeaders headers;

	/**
	 * Instantiates the resource.
	 *
	 * @param ruleService the rule use cases
	 * @param lists the reader of the list parameters
	 * @param links the paths of the v1 objects
	 * @param ruleMapper maps the rule objects
	 * @param refs resolves the references of the compliance objects
	 * @param requestChecks the checks of the requests
	 */
	@Inject
	public RuleResource(RuleService ruleService, ListParams lists, V1Links links, RuleMapper ruleMapper, ComplianceRefs refs,
		RequestChecks requestChecks) {
		this.ruleService = ruleService;
		this.refs = refs;
		this.lists = lists;
		this.links = links;
		this.ruleMapper = ruleMapper;
		this.requestChecks = requestChecks;
	}

	/**
	 * Lists the rules, optionally restricted by a fixed filter (the rules of a policy).
	 *
	 * @param lists the reader of the list parameters
	 * @param ruleMapper maps the rule objects
	 * @param ruleService the rule use cases
	 * @param refs the loader of the referenced objects
	 * @param request the request
	 * @param uriInfo the URI of the request
	 * @param fixed the filter to add to the ones of the request, or null
	 * @return the page of rules
	 */
	static ListResponse<RuleDto> list(ListParams lists, RuleMapper ruleMapper, RuleService ruleService, ComplianceRefs refs,
		HttpServletRequest request, UriInfo uriInfo, Criterion fixed) {
		ListQuery query = lists.parse(uriInfo, ListSchema.RULES.schema());
		Selection selection = Selection.of(uriInfo.getQueryParameters(), RuleDto.class, Selection.View.BRIEF);
		V1Response.select(request, selection, RuleDto.class);
		ListQuery restricted = ListParams.scoped(query, fixed);
		ListResult<Rule> rules = ruleService.list(restricted);
		var policies = refs.policies(selection, "policy", rules.items().stream().map(Rule::policyId).toList());
		return ListResponse.of(uriInfo, query, rules, r -> ruleMapper.toDto(r, policies));
	}

	/**
	 * Lists the rules.
	 *
	 * @return the page of rules
	 */
	@GET
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "List the compliance rules", description = "Lists the compliance rules of all the policies, in their brief "
		+ "view by default (the type, TEXT, JAVASCRIPT or PYTHON, tells which other properties a rule has).")
	@ListFilters(ListSchema.RULES)
	public ListResponse<RuleDto> listRules() {
		return list(this.lists, this.ruleMapper, this.ruleService, this.refs, this.request, this.uriInfo, null);
	}

	/**
	 * Gets a rule.
	 *
	 * @param id the rule ID
	 * @return the rule
	 */
	@GET
	@Path("/{id}")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Get a compliance rule", description = "Gets a compliance rule: its type tells its properties. Its exemptions have their "
		+ "own list.")
	public RuleDto getRule(@PathParam("id") @Parameter(description = "Rule ID") long id) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		return this.respond(this.ruleService.get(id));
	}

	/**
	 * Creates a rule.
	 *
	 * @param ruleRequest the definition of the rule
	 * @return the new rule
	 */
	@POST
	@RolesAllowed(User.ROLE_READWRITE)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Create a compliance rule", description = "Creates a rule in a policy (required). "
		+ "A script rule without script gets the template script; the rule is disabled unless enabled is true.")
	@V1Success(201)
	public RuleDto createRule(RuleRequest ruleRequest) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		if (ruleRequest.policy() == null) {
			throw NetshotException.invalidParameter("policy", "The policy is required.");
		}
		Rule rule = this.ruleService.create(this.checked(this.ruleMapper.toRule(ruleRequest), null));
		V1Response.location(this.request, this.links.of(RuleMapper.PATH, rule.id()));
		return this.respond(rule);
	}

	/**
	 * Replaces a rule.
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
	@Operation(summary = "Replace a compliance rule", description = "Replaces the definition of a rule (its type and its policy "
		+ "can't change; its exemptions are unchanged). With If-Match, the rule must still be at the given revision (ETag).")
	public RuleDto replaceRule(@PathParam("id") @Parameter(description = "Rule ID") long id, RuleRequest ruleRequest) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		Rule rule = this.ruleMapper.toRule(ruleRequest);
		return this.respond(this.ruleService.update(id, current -> Replacement.of(this.checked(rule, current)), V1Response.ifMatch(this.headers)));
	}

	/**
	 * Updates a rule with a merge patch.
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
	@Operation(summary = "Update a compliance rule", description = "Changes some properties of a rule (JSON merge patch, RFC 7396). "
		+ "With If-Match, the rule must still be at the given revision (ETag).")
	public RuleDto updateRule(@PathParam("id") @Parameter(description = "Rule ID") long id,
		@io.swagger.v3.oas.annotations.parameters.RequestBody(description = "The properties to change") JsonNode patch) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		Function<Rule, Rule> change = MergePatch.of(patch, this.headers.getMediaType(), RuleRequest.class,
			this.ruleMapper::toRequest, this.ruleMapper::toRule);
		return this.respond(this.ruleService.update(id, current -> Replacement.of(this.checked(change.apply(current), current)), V1Response.ifMatch(this.headers)));
	}

	/**
	 * Deletes a rule.
	 *
	 * @param id the rule ID
	 */
	@DELETE
	@Path("/{id}")
	@RolesAllowed(User.ROLE_READWRITE)
	@Operation(summary = "Delete a compliance rule", description = "Deletes a rule, with its exemptions and results. With If-Match, "
		+ "the rule must still be at the given revision (ETag).")
	public void deleteRule(@PathParam("id") @Parameter(description = "Rule ID") long id) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		this.ruleService.delete(id, V1Response.ifMatch(this.headers));
	}

	/**
	 * Lists the exemptions of a rule.
	 *
	 * @param id the rule ID
	 * @return the page of exemptions
	 */
	@GET
	@Path("/{id}/exemptions")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "List the exemptions of a rule", description = "Lists the devices exempted from a rule, with the date "
		+ "their exemption ends. Filters: device, expirationDate.")
	@ListFilters(value = ListSchema.EXEMPTIONS, scope = "rule")
	public ListResponse<ExemptionDto> listExemptions(@PathParam("id") @Parameter(description = "Rule ID") long id) {
		ListQuery query = this.lists.parse(this.uriInfo, ListSchema.EXEMPTIONS.schema());
		return this.exemptions(id, query);
	}

	private ListResponse<ExemptionDto> exemptions(long id, ListQuery query) {
		Selection selection = Selection.of(this.uriInfo.getQueryParameters(), ExemptionDto.class, Selection.View.BRIEF);
		V1Response.select(this.request, selection, ExemptionDto.class);
		// (the rule of the path isn't a filter: the service restricts the list to it)
		ListResult<Exemption> exemptions = this.ruleService.listExemptions(id, ListParams.scoped(query, new Criterion("rule", Lookup.EXACT, List.of(id))));
		var devices = this.refs.devices(selection, "device", exemptions.items().stream().map(Exemption::deviceId).toList());
		return ListResponse.of(this.uriInfo, query, exemptions, e -> new ExemptionDto(devices.apply(e.deviceId()), e.expirationDate()));
	}

	/**
	 * Replaces the exemptions of a rule.
	 *
	 * @param id the rule ID
	 * @param exemptionsRequest the new set of exemptions
	 * @return the new set of exemptions, whole
	 */
	@PUT
	@Path("/{id}/exemptions")
	@RolesAllowed(User.ROLE_READWRITE)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Replace the exemptions of a rule", description = "Replaces the whole set of devices exempted from a rule "
		+ "(an empty list removes them all), and answers the whole new set. The list of the exemptions, read whole (limit=0), can be "
		+ "modified and sent back. The exemptions are part of the rule: the revision of the rule "
		+ "is incremented (it is the ETag of the answer); with If-Match, the rule must still be at the given revision (ETag).")
	@Unpaged
	public ListResponse<ExemptionDto> replaceExemptions(@PathParam("id") @Parameter(description = "Rule ID") long id,
		ExemptionsRequest exemptionsRequest) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		if (exemptionsRequest.next() != null) {
			throw NetshotException.invalidParameter("next", "The list is incomplete: the whole set of exemptions is expected (read it with limit=0).");
		}
		Map<Long, Instant> expirations = new LinkedHashMap<>();
		for (ExemptionRequest exemption : exemptionsRequest.results()) {
			if (expirations.put(exemption.device().id(), exemption.expirationDate()) != null) {
				throw NetshotException.invalidParameter("results", "The device %d is given twice.".formatted(exemption.device().id()));
			}
		}
		Long expectedVersion = V1Response.ifMatch(this.headers);
		try {
			V1Response.etag(this.request, this.ruleService.replaceExemptions(id, expirations, expectedVersion));
		}
		catch (NetshotException e) {
			if ("exemptions".equals(e.getTarget())) {
				// The property of this request which holds the exemptions
				throw NetshotException.invalidParameter("results", e.getMessage());
			}
			throw e;
		}
		return this.exemptions(id, ListQuery.ALL);
	}

	/**
	 * Tests a rule definition against a device.
	 *
	 * @param testRequest the rule definition and the device
	 * @return the result of the check
	 */
	@POST
	@Path("/test")
	@RolesAllowed(User.ROLE_READWRITE)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML, V1Mappers.APPLICATION_YAML})
	@Operation(summary = "Test a compliance rule", description = "Checks a rule definition (which isn't stored) against a device, "
		+ "without any side effect, and answers the result, with what the check logged. "
		+ "A device without configuration gives a NOTAPPLICABLE result.")
	@V1OtherStatuses(errors = 404)
	public RuleTestResultDto testRule(RuleTestRequest testRequest) {
		ListParams.checkSelectionOnly(this.uriInfo.getQueryParameters());
		RuleTestResult result = this.ruleService.test(testRequest.device().id(), this.ruleMapper.toRule(testRequest.rule(), true));
		return new RuleTestResultDto(result.result(), result.log(), result.comment());
	}

	/**
	 * Checks that the driver of a text rule exists.
	 *
	 * @param rule the definition of the rule
	 * @param current the rule as it is, null for a new one
	 * @return the definition
	 */
	private Rule checked(Rule rule, Rule current) {
		if (rule instanceof TextRule textRule) {
			this.requestChecks.driver(textRule.deviceDriver(), current instanceof TextRule currentTextRule ? currentTextRule.deviceDriver() : null);
		}
		return rule;
	}

	private RuleDto respond(Rule rule) {
		Selection selection = Selection.of(this.uriInfo.getQueryParameters(), RuleDto.class, Selection.View.FULL);
		V1Response.select(this.request, selection, RuleDto.class);
		V1Response.etag(this.request, rule.version());
		return this.ruleMapper.toDto(rule, this.refs.policies(selection, "policy", java.util.List.of(rule.policyId())));
	}
}
