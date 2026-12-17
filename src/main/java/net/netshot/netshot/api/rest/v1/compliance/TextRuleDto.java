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

import com.fasterxml.jackson.annotation.JsonTypeName;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.api.rest.v1.Ref;
import net.netshot.netshot.api.rest.v1.device.DeviceDriverDto;

/**
 * A rule matching a text in a field of the devices (configuration or device attribute).
 *
 * @param id the ID
 * @param url the path of the rule
 * @param display the display name
 * @param revision the revision, incremented on each change (the ETag)
 * @param changeDate the date of the last change
 * @param type the kind of rule
 * @param name the name
 * @param enabled whether the rule is checked
 * @param policy the policy of the rule
 * @param field the field to match the text in
 * @param context the context (the blocks of the field to look in, as a regular expression)
 * @param text the text to look for
 * @param regExp whether the text is a regular expression
 * @param invert whether the result is inverted
 * @param anyBlock whether one block of the context matching is enough
 * @param matchAll whether the text must match all the content (instead of a part)
 * @param normalize whether the white spaces of the field are normalized first
 * @param driver the driver the rule applies to (null for any)
 */
@Schema(name = "TextRule", description = "Compliance rule matching a text")
@JsonTypeName("TEXT")
public record TextRuleDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the rule")
	@Nonnull String url,
	@Schema(description = "The display name")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag)")
	long revision,
	@Schema(description = "The date of the last change")
	Instant changeDate,
	@Schema(description = "The kind of rule")
	@Brief @Nonnull String type,
	@Schema(description = "The name")
	@Brief @Nonnull String name,
	@Schema(description = "Whether the rule is checked")
	@Brief boolean enabled,
	@Schema(description = "The policy of the rule")
	@Ref @Nonnull PolicyDto policy,
	@Schema(description = "The field to match the text in")
	String field,
	@Schema(description = "The context (the blocks of the field to look in, as a regular expression)")
	String context,
	@Schema(description = "The text to look for")
	String text,
	@Schema(description = "Whether the text is a regular expression")
	boolean regExp,
	@Schema(description = "Whether the result is inverted")
	boolean invert,
	@Schema(description = "Whether one block of the context matching is enough")
	boolean anyBlock,
	@Schema(description = "Whether the text must match all the content (instead of a part)")
	boolean matchAll,
	@Schema(description = "Whether the white spaces of the field are normalized first")
	boolean normalize,
	@Schema(description = "The driver the rule applies to (null for any)")
	@Ref DeviceDriverDto driver) implements RuleDto {
}
