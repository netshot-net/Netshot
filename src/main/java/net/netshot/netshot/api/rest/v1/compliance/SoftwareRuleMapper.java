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

import java.util.function.LongFunction;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.api.rest.v1.group.GroupDto;
import net.netshot.netshot.feature.compliance.RankedSoftwareRule;
import net.netshot.netshot.feature.compliance.SoftwareRule;

/**
 * Maps the software rules to their v1 representation, and the requests to the rules the service takes.
 */
@V1Component
public class SoftwareRuleMapper {

	/** The path of the software rules. */
	public static final String PATH = "compliance/software-rules";

	/** The paths of the v1 objects. */
	private final V1Links links;

	/**
	 * Instantiates the mapper.
	 *
	 * @param links the paths of the v1 objects
	 */
	@Inject
	public SoftwareRuleMapper(V1Links links) {
		this.links = links;
	}

	/**
	 * Maps a rule.
	 *
	 * @param ranked the rule with its position (null gives null)
	 * @param groups the groups, already mapped, by ID
	 * @return the representation
	 */
	public SoftwareRuleDto toDto(RankedSoftwareRule ranked, LongFunction<GroupDto> groups) {
		if (ranked == null) {
			return null;
		}
		SoftwareRule r = ranked.rule();
		StringBuilder display = new StringBuilder(String.valueOf(r.level()));
		for (String part : new String[] {r.driver(), r.family(), r.softwareVersion(), r.partNumber()}) {
			if (part != null && !part.isEmpty()) {
				display.append(' ').append(part);
			}
		}
		return new SoftwareRuleDto(r.id(), this.links.of(PATH, r.id()), display.toString(), r.version(), r.changeDate(), ranked.rank(), r.level(),
			r.targetGroupId() == null ? null : groups.apply(r.targetGroupId()), r.driver(), r.family(), r.familyRegExp(), r.softwareVersion(),
			r.softwareVersionRegExp(), r.partNumber(), r.partNumberRegExp());
	}

	/**
	 * Maps a rule to the request which would define it as it is (the base of a merge patch).
	 *
	 * @param ranked the rule with its position
	 * @return the request
	 */
	public SoftwareRuleRequest toRequest(RankedSoftwareRule ranked) {
		SoftwareRule r = ranked.rule();
		return new SoftwareRuleRequest(ranked.rank(), r.level(), r.targetGroupId() == null ? null : new RefId(r.targetGroupId()), r.driver(), r.family(), r.familyRegExp(), r.softwareVersion(),
			r.softwareVersionRegExp(), r.partNumber(), r.partNumberRegExp());
	}

	private String orEmpty(String value) {
		return value == null ? "" : value;
	}

	/**
	 * Maps a request to the rule the service takes (its ID and priority are not set).
	 *
	 * @param request the request
	 * @return the rule
	 */
	public SoftwareRule toRule(SoftwareRuleRequest request) {
		return SoftwareRule.builder()
			.targetGroupId(request.group() == null ? null : request.group().id())
			.driver(request.driver() == null || request.driver().isEmpty() ? null : request.driver())
			.family(orEmpty(request.family()))
			.familyRegExp(request.familyRegExp())
			.softwareVersion(orEmpty(request.softwareVersion()))
			.softwareVersionRegExp(request.softwareVersionRegExp())
			.partNumber(orEmpty(request.partNumber()))
			.partNumberRegExp(request.partNumberRegExp())
			.level(request.level())
			.build();
	}
}
