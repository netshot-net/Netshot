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
package net.netshot.netshot.api.rest.v1.hook;

import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.TextLimits;
import net.netshot.netshot.feature.hook.HookTrigger.TriggerType;

/**
 * An event which triggers a hook.
 *
 * @param type the kind of event ({@code POST_TASK}: a task has finished)
 * @param item what the event is about (for {@code POST_TASK}: the type of task, such as {@code TAKE_SNAPSHOT})
 */
@Schema(name = "HookTrigger", description = "Event which triggers a hook")
public record HookTriggerDto(
	@Schema(description = "The kind of event (POST_TASK: a task has finished)")
	@JsonProperty(required = true) @Nonnull TriggerType type,
	@Schema(description = "What the event is about (for POST_TASK: the type of task, such as TAKE_SNAPSHOT)", maxLength = TextLimits.TEXT)
	@Nonnull String item) {
}
