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
import net.netshot.netshot.api.rest.v1.DriverRef;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.TextLimits;

/**
 * The definition of a text rule.
 *
 * @param name the name
 * @param enabled whether the rule is checked (false if absent)
 * @param policy the ID of the policy (required to create a rule; it can't change)
 * @param field the field to match the text in
 * @param context the context (the blocks of the field to look in, as a regular expression)
 * @param text the text to look for
 * @param regExp whether the text is a regular expression (false if absent)
 * @param invert whether to invert the result (false if absent)
 * @param anyBlock whether one block of the context matching is enough (false if absent)
 * @param matchAll whether the text must match all the content (false if absent)
 * @param normalize whether to normalize the white spaces of the field first (false if absent)
 * @param driver the name of the driver the rule applies to (null: any)
 */
@Schema(name = "TextRuleRequest", description = "Definition of a text compliance rule")
@ReadOnlyFrom(TextRuleDto.class)
@JsonTypeName("TEXT")
public record TextRuleRequest(
	@Schema(description = "The name", maxLength = TextLimits.TEXT)
	@JsonProperty(required = true) String name,
	@Schema(description = "Whether the rule is checked", defaultValue = "false")
	boolean enabled,
	@Schema(description = "The ID of the policy (required to create a rule; it can't change)")
	RefId policy,
	@Schema(description = "The field to match the text in", maxLength = TextLimits.TEXT)
	String field,
	@Schema(description = "The context (the blocks of the field to look in, as a regular expression)", maxLength = TextLimits.RULE_CONTEXT)
	String context,
	@Schema(description = "The text to look for")
	String text,
	@Schema(description = "Whether the text is a regular expression", defaultValue = "false")
	boolean regExp,
	@Schema(description = "Whether to invert the result", defaultValue = "false")
	boolean invert,
	@Schema(description = "Whether one block of the context matching is enough", defaultValue = "false")
	boolean anyBlock,
	@Schema(description = "Whether the text must match all the content", defaultValue = "false")
	boolean matchAll,
	@Schema(description = "Whether to normalize the white spaces of the field first", defaultValue = "false")
	boolean normalize,
	@Schema(description = "The name of the driver the rule applies to (null: any)")
	DriverRef driver) implements RuleRequest {
}
