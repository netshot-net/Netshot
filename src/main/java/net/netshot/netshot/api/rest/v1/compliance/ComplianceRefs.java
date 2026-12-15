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

import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.LongFunction;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.Selection;
import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.api.rest.v1.device.DeviceDto;
import net.netshot.netshot.api.rest.v1.device.DeviceRefs;
import net.netshot.netshot.api.rest.v1.group.GroupDto;
import net.netshot.netshot.api.rest.v1.group.GroupMapper;
import net.netshot.netshot.feature.compliance.Policy;
import net.netshot.netshot.feature.compliance.PolicyService;
import net.netshot.netshot.feature.compliance.Rule;
import net.netshot.netshot.feature.compliance.RuleService;
import net.netshot.netshot.feature.inventory.group.GroupService;
import net.netshot.netshot.platform.query.ListQuery;

/**
 * Loads, in one query per kind of object, the objects the compliance representations refer to (only for the
 * references the response writes, in their full representation only when expanded). A reference to an object which
 * isn't loaded is given by ID only.
 */
@V1Component
public class ComplianceRefs {

	private final GroupService groupService;
	private final PolicyService policyService;
	private final RuleService ruleService;
	private final DeviceRefs deviceRefs;
	private final V1Links links;
	private final GroupMapper groupMapper;
	private final PolicyMapper policyMapper;
	private final RuleMapper ruleMapper;

	/**
	 * Instantiates the helper.
	 *
	 * @param groupService the group use cases
	 * @param policyService the policy use cases
	 * @param ruleService the rule use cases
	 * @param deviceRefs writes the devices
	 * @param links the paths of the v1 objects
	 * @param groupMapper maps the group objects
	 * @param policyMapper maps the policy objects
	 * @param ruleMapper maps the rule objects
	 */
	@Inject
	public ComplianceRefs(GroupService groupService, PolicyService policyService, RuleService ruleService, DeviceRefs deviceRefs,
		V1Links links, GroupMapper groupMapper, PolicyMapper policyMapper, RuleMapper ruleMapper) {
		this.groupService = groupService;
		this.policyService = policyService;
		this.ruleService = ruleService;
		this.deviceRefs = deviceRefs;
		this.links = links;
		this.groupMapper = groupMapper;
		this.policyMapper = policyMapper;
		this.ruleMapper = ruleMapper;
	}

	private static Set<Long> nonNull(Collection<Long> ids) {
		Set<Long> set = new HashSet<>(ids.size());
		ids.stream().filter(Objects::nonNull).forEach(set::add);
		return set;
	}

	// The loaded object, or a reference by ID only
	private static <T> LongFunction<T> orIds(Map<Long, T> loaded, LongFunction<T> byId) {
		return id -> {
			T found = loaded.get(id);
			return found != null ? found : byId.apply(id);
		};
	}

	/**
	 * Resolves groups.
	 *
	 * @param selection the selection of the response
	 * @param property the name of the property holding the references
	 * @param ids the IDs
	 * @return the groups by ID
	 */
	LongFunction<GroupDto> groups(Selection selection, String property, Collection<Long> ids) {
		Map<Long, GroupDto> groups = new HashMap<>();
		Set<Long> wanted = nonNull(ids);
		if (!wanted.isEmpty() && selection.includes(property)) {
			this.groupService.list(ListQuery.byIds(wanted)).items().forEach(g -> groups.put(g.id(), this.groupMapper.toDto(g)));
		}
		return orIds(groups, this.policyMapper::groupRef);
	}

	/**
	 * Resolves policies.
	 *
	 * @param selection the selection of the response
	 * @param property the name of the property holding the references
	 * @param ids the IDs
	 * @return the policies by ID
	 */
	LongFunction<PolicyDto> policies(Selection selection, String property, Collection<Long> ids) {
		return policies(this.loadedPolicies(selection, property, ids));
	}

	/**
	 * Loads policies, to be shared by several resolutions of the same response.
	 *
	 * @param selection the selection of the response
	 * @param property the name of the property holding the references
	 * @param ids the IDs
	 * @return the loaded policies by ID (empty when the response doesn't write the property)
	 */
	Map<Long, PolicyDto> loadedPolicies(Selection selection, String property, Collection<Long> ids) {
		return selection.includes(property) ? this.loadPolicies(selection.nested(property), ids) : Map.of();
	}

	/**
	 * Resolves policies from the loaded ones.
	 *
	 * @param loaded the loaded policies by ID
	 * @return the policies by ID
	 */
	LongFunction<PolicyDto> policies(Map<Long, PolicyDto> loaded) {
		return orIds(loaded, id -> new PolicyDto(id, this.links.of(PolicyMapper.PATH, id), null, 0, null, null, null));
	}

	private Map<Long, PolicyDto> loadPolicies(Selection policySelection, Collection<Long> ids) {
		Map<Long, PolicyDto> policies = new HashMap<>();
		Set<Long> wanted = nonNull(ids);
		if (!wanted.isEmpty()) {
			List<Policy> found = this.policyService.list(ListQuery.byIds(wanted)).items();
			LongFunction<GroupDto> groups = this.groups(policySelection, "targetGroups",
				found.stream().flatMap(p -> p.targetGroupIds().stream()).toList());
			found.forEach(p -> policies.put(p.id(), this.policyMapper.toDto(p, groups)));
		}
		return policies;
	}

	/**
	 * Resolves rules.
	 *
	 * @param selection the selection of the response
	 * @param property the name of the property holding the references
	 * @param ids the IDs
	 * @param loadedPolicies the policies already loaded for the response, not loaded again for the rules
	 * @return the rules by ID (null for a rule which couldn't be loaded)
	 */
	LongFunction<RuleDto> rules(Selection selection, String property, Collection<Long> ids, Map<Long, PolicyDto> loadedPolicies) {
		Map<Long, RuleDto> rules = new HashMap<>();
		Set<Long> wanted = nonNull(ids);
		if (!wanted.isEmpty() && selection.includes(property)) {
			List<Rule> found = this.ruleService.list(ListQuery.byIds(wanted)).items();
			Selection ruleSelection = selection.nested(property);
			List<Long> policyIds = found.stream().map(Rule::policyId).toList();
			Map<Long, PolicyDto> policies;
			if (ruleSelection.expands("policy")) {
				// In full: the ones already loaded may not be
				policies = this.loadedPolicies(ruleSelection, "policy", policyIds);
			}
			else {
				policies = new HashMap<>(loadedPolicies);
				policies.putAll(this.loadedPolicies(ruleSelection, "policy", policyIds.stream().filter(id -> !loadedPolicies.containsKey(id)).toList()));
			}
			LongFunction<PolicyDto> rulePolicies = policies(policies);
			found.forEach(r -> rules.put(r.id(), this.ruleMapper.toDto(r, rulePolicies)));
		}
		return id -> rules.get(id);
	}

	/**
	 * Resolves devices.
	 *
	 * @param selection the selection of the response
	 * @param property the name of the property holding the references
	 * @param ids the IDs
	 * @return the devices by ID
	 */
	LongFunction<DeviceDto> devices(Selection selection, String property, Collection<Long> ids) {
		return this.deviceRefs.byIds(selection, property, ids);
	}
}
