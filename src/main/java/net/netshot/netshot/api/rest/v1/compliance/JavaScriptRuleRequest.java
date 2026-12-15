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

import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.annotation.JsonTypeName;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.TextLimits;

/**
 * The definition of a JavaScript rule.
 *
 * @param name the name
 * @param enabled whether the rule is checked (false if absent)
 * @param policy the ID of the policy (required to create a rule; it can't change)
 * @param script the script (null: the template script)
 */
@Schema(name = "JavaScriptRuleRequest", description = "Definition of a JavaScript compliance rule")
@ReadOnlyFrom(JavaScriptRuleDto.class)
@JsonTypeName("JAVASCRIPT")
public record JavaScriptRuleRequest(
	@Schema(description = "The name", maxLength = TextLimits.TEXT)
	@JsonProperty(required = true) String name,
	@Schema(description = "Whether the rule is checked", defaultValue = "false")
	boolean enabled,
	@Schema(description = "The ID of the policy (required to create a rule; it can't change)")
	RefId policy,
	@Schema(description = "The script (null: the template script)")
	String script) implements RuleRequest {
}
