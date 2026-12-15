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

import java.time.Instant;
import java.util.List;
import java.util.Map;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Ref;
import net.netshot.netshot.feature.inventory.config.ConfigDelta;

/**
 * The differences between two configurations of the same kind of device.
 *
 * @param original the original configuration (null for the empty configuration standing for "no previous
 *        configuration")
 * @param revised the revised configuration
 * @param originalDate the change date of the original configuration
 * @param revisedDate the change date of the revised configuration
 * @param deltas the differences, by title of the compared item of the driver (none for an item which didn't change)
 */
@Schema(name = "ConfigDiff", description = "Differences between two configurations")
public record ConfigDiffDto(
	@Schema(description = "The original configuration (null for the empty configuration standing for \"no previous configuration\")")
	@Ref ConfigDto original,
	@Schema(description = "The revised configuration")
	@Ref ConfigDto revised,
	@Schema(description = "The change date of the original configuration")
	Instant originalDate,
	@Schema(description = "The change date of the revised configuration")
	Instant revisedDate,
	@Schema(description = "The differences, by title of the compared item of the driver (none for an item which didn't change)")
	@Nonnull Map<String, List<Delta>> deltas) {

	/**
	 * One difference between two versions of a configuration item.
	 *
	 * @param type the type of difference
	 * @param originalPosition the position (line index) of the difference in the original lines
	 * @param revisedPosition the position (line index) of the difference in the revised lines
	 * @param originalLines the original lines
	 * @param revisedLines the revised lines
	 * @param preContext the (up to 3) original lines before the difference
	 * @param postContext the (up to 3) original lines after the difference
	 * @param hierarchy the (indentation-based) hierarchy of the original lines the difference is in
	 */
	@Schema(name = "ConfigDelta", description = "Difference between two configurations, in an item")
	public record Delta(
	@Schema(description = "The type of difference")
	@Nonnull ConfigDelta.Type type,
	@Schema(description = "The position (line index) of the difference in the original lines")
	int originalPosition,
	@Schema(description = "The position (line index) of the difference in the revised lines")
	int revisedPosition,
	@Schema(description = "The original lines")
	@Nonnull List<String> originalLines,
	@Schema(description = "The revised lines")
	@Nonnull List<String> revisedLines,
	@Schema(description = "The (up to 3) original lines before the difference")
	@Nonnull List<String> preContext,
	@Schema(description = "The (up to 3) original lines after the difference")
	@Nonnull List<String> postContext,
	@Schema(description = "The (indentation-based) hierarchy of the original lines the difference is in")
	@Nonnull List<LineWithPosition> hierarchy) {
	}

	/**
	 * A line of a configuration with its number (position).
	 *
	 * @param line the line
	 * @param position the position
	 */
	@Schema(name = "ConfigDiffLine", description = "Line of a configuration, with its position")
	public record LineWithPosition(
	@Schema(description = "The line")
	@Nonnull String line,
	@Schema(description = "The position")
	int position) {
	}
}
