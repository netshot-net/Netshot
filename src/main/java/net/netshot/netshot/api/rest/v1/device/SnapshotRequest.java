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
package net.netshot.netshot.api.rest.v1.device;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.task.TaskDto;
import net.netshot.netshot.api.rest.v1.task.TaskScheduling;
import net.netshot.netshot.feature.task.Task;

/**
 * Options of a snapshot of a device (all optional).
 *
 * @param runDiagnostics whether to run the diagnostics after the snapshot (true if absent)
 * @param checkCompliance whether to check the compliance after the snapshot (true if absent)
 * @param comments the comments of the task
 * @param scheduleType the type of schedule ({@code ASAP} by default)
 * @param scheduleReference the reference date of the schedule
 * @param scheduleFactor the factor of the recurrence
 * @param priority the priority, from 1 to 9 (5 by default)
 * @param debugEnabled whether to record a debug log of the execution
 */
@Schema(name = "SnapshotRequest", description = "Options of a snapshot of a device")
@ReadOnlyFrom(TaskDto.class)
public record SnapshotRequest(
	@Schema(description = "Whether to run the diagnostics after the snapshot", defaultValue = "true")
	Boolean runDiagnostics,
	@Schema(description = "Whether to check the compliance after the snapshot", defaultValue = "true")
	Boolean checkCompliance,
	@Schema(description = "The comments of the task")
	String comments,
	@Schema(description = "The type of schedule", defaultValue = "ASAP")
	Task.ScheduleType scheduleType,
	@Schema(description = "The reference date of the schedule: when to run the task (AT, required, at least one minute from now), or when its "
		+ "recurrence starts")
	Instant scheduleReference,
	@Schema(description = "The factor of the recurrence (2 with DAILY: every other day)", defaultValue = "1", minimum = "1")
	Integer scheduleFactor,
	@Schema(description = "The priority, from 1 to 9 (more is better)", defaultValue = "5", minimum = "1", maximum = "9")
	Integer priority,
	@Schema(description = "Whether to record a debug log of the execution", defaultValue = "false")
	Boolean debugEnabled) implements TaskScheduling {
}
