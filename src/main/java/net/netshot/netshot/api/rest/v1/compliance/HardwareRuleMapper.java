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

import net.netshot.netshot.api.rest.v1.DriverRef;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.RequestChecks;
import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.api.rest.v1.device.DriverRefs;
import net.netshot.netshot.api.rest.v1.group.GroupDto;
import net.netshot.netshot.feature.compliance.HardwareRule;
import net.netshot.netshot.platform.query.Days;

/**
 * Maps the hardware rules to their v1 representation, and the requests to the rules the service takes.
 */
@V1Component
public class HardwareRuleMapper {

	/** The path of the hardware rules. */
	public static final String PATH = "compliance/hardware-rules";

	/** The paths of the v1 objects. */
	private final V1Links links;

	/** Gives the device drivers the objects refer to. */
	private final DriverRefs driverRefs;

	/**
	 * Instantiates the mapper.
	 *
	 * @param links the paths of the v1 objects
	 * @param driverRefs gives the device drivers the objects refer to
	 */
	@Inject
	public HardwareRuleMapper(V1Links links, DriverRefs driverRefs) {
		this.links = links;
		this.driverRefs = driverRefs;
	}

	/**
	 * Maps a rule.
	 *
	 * @param rule the rule (null gives null)
	 * @param groups the groups, already mapped, by ID
	 * @return the representation
	 */
	public HardwareRuleDto toDto(HardwareRule rule, LongFunction<GroupDto> groups) {
		if (rule == null) {
			return null;
		}
		StringBuilder display = new StringBuilder("Hardware rule");
		for (String part : new String[] {rule.driver(), rule.family(), rule.partNumber()}) {
			if (part != null && !part.isEmpty()) {
				display.append(' ').append(part);
			}
		}
		return new HardwareRuleDto(rule.id(), this.links.of(PATH, rule.id()), display.toString(), rule.version(), rule.changeDate(),
			rule.partNumber(), Days.of(rule.endOfSale()),
			Days.of(rule.endOfLife()), rule.targetGroupId() == null ? null : groups.apply(rule.targetGroupId()), this.driverRefs.byName(rule.driver()), rule.family(),
			rule.familyRegExp(), rule.partNumberRegExp());
	}

	/**
	 * Maps a rule to the request which would define it as it is (the base of a merge patch).
	 *
	 * @param rule the rule
	 * @return the request
	 */
	public HardwareRuleRequest toRequest(HardwareRule rule) {
		return new HardwareRuleRequest(rule.partNumber(), Days.of(rule.endOfSale()), Days.of(rule.endOfLife()),
			rule.targetGroupId() == null ? null : new RefId(rule.targetGroupId()), DriverRef.of(rule.driver()),
			rule.family(), rule.familyRegExp(), rule.partNumberRegExp());
	}

	private String orEmpty(String value) {
		return value == null ? "" : value;
	}

	/**
	 * Maps a request to the rule the service takes (without ID). An invalid regular expression is refused.
	 *
	 * @param request the request
	 * @return the rule
	 */
	public HardwareRule toRule(HardwareRuleRequest request) {
		if (request.familyRegExp()) {
			RequestChecks.regExp("family", request.family());
		}
		if (request.partNumberRegExp()) {
			RequestChecks.regExp("partNumber", request.partNumber());
		}
		return HardwareRule.builder()
			.targetGroupId(request.targetGroup() == null ? null : request.targetGroup().id())
			.driver(DriverRef.nameOf(request.driver()))
			.family(orEmpty(request.family()))
			.familyRegExp(request.familyRegExp())
			.partNumber(orEmpty(request.partNumber()))
			.partNumberRegExp(request.partNumberRegExp())
			.endOfSale(Days.toInstant(request.eosDate()))
			.endOfLife(Days.toInstant(request.eolDate()))
			.build();
	}
}
