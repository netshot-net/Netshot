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
package net.netshot.netshot.api.rest.v1.task;

import java.time.Instant;
import java.util.Map;
import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.api.rest.v1.Ref;
import net.netshot.netshot.api.rest.v1.device.DeviceDto;
import net.netshot.netshot.api.rest.v1.group.GroupDto;
import net.netshot.netshot.feature.task.Task;
import net.netshot.netshot.feature.task.type.TaskType;

/**
 * A task.
 *
 * @param id the ID
 * @param url the path of the task
 * @param display the display name (the description of the type and the target)
 * @param revision the revision, incremented on each change (the ETag)
 * @param type the type (TAKE_SNAPSHOT, RUN_DEVICE_SCRIPT...)
 * @param status the status
 * @param description the description of the type
 * @param target the description of the target
 * @param creator the user who created the task
 * @param comments the comments
 * @param device the target device (of a device task)
 * @param group the target group (of a group task)
 * @param parentTask the parent task (of a per-device child of a group task)
 * @param childOrder the position among the children of the parent task
 * @param priority the priority (1 to 9)
 * @param scheduleType the type of schedule
 * @param scheduleFactor the factor of the schedule (every n days...)
 * @param scheduleReference the reference date of the schedule
 * @param nextExecutionDate the date of the next execution (null for as soon as possible)
 * @param repeating whether the task is repeated
 * @param scheduleMode how the child tasks run
 * @param stopOnFailure whether the sequential child tasks stop on the first failure
 * @param creationDate the creation date
 * @param changeDate the date of the last change
 * @param executionDate the date of the (last) execution
 * @param runnerId the cluster member running the task
 * @param debugEnabled whether the debug log is kept
 * @param cancelRequested whether the cancellation was requested while the task runs
 * @param log the log of the last run
 * @param parameters the parameters of the type of task
 */
@Schema(name = "Task", description = "Task")
public record TaskDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the task")
	@Nonnull String url,
	@Schema(description = "The display name (the description of the type and the target)")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag)")
	@Nonnull Long revision,
	@Schema(description = "The type (TAKE_SNAPSHOT, RUN_DEVICE_SCRIPT...)", implementation = TaskType.class)
	@Brief @Nonnull String type,
	@Schema(description = "The status")
	@Brief @Nonnull Task.Status status,
	@Schema(description = "The description of the type")
	@Nonnull String description,
	@Schema(description = "The description of the target")
	String target,
	@Schema(description = "The user who created the task")
	String creator,
	@Schema(description = "The comments")
	String comments,
	@Schema(description = "The target device (of a device task)")
	@Ref DeviceDto device,
	@Schema(description = "The target group (of a group task)")
	@Ref GroupDto group,
	@Schema(description = "The parent task (of a per-device child of a group task)")
	@Ref TaskDto parentTask,
	@Schema(description = "The position among the children of the parent task")
	@Nonnull Integer childOrder,
	@Schema(description = "The priority (1 to 9)")
	@Nonnull Integer priority,
	@Schema(description = "The type of schedule")
	Task.ScheduleType scheduleType,
	@Schema(description = "The factor of the schedule (every n days...)")
	Integer scheduleFactor,
	@Schema(description = "The reference date of the schedule")
	Instant scheduleReference,
	@Schema(description = "The date of the next execution (null for as soon as possible)")
	Instant nextExecutionDate,
	@Schema(description = "Whether the task is repeated")
	@Nonnull Boolean repeating,
	@Schema(description = "How the child tasks run")
	@Nonnull Task.ScheduleMode scheduleMode,
	@Schema(description = "Whether the sequential child tasks stop on the first failure")
	@Nonnull Boolean stopOnFailure,
	@Schema(description = "The creation date")
	@Brief Instant creationDate,
	@Schema(description = "The date of the last change")
	Instant changeDate,
	@Schema(description = "The date of the (last) execution")
	@Brief Instant executionDate,
	@Schema(description = "The cluster member running the task")
	String runnerId,
	@Schema(description = "Whether the debug log is kept")
	@Nonnull Boolean debugEnabled,
	@Schema(description = "Whether the cancellation was requested while the task runs")
	@Nonnull Boolean cancelRequested,
	@Schema(description = "The log of the last run")
	String log,
	@Schema(description = "Parameters of the type of task") @Nonnull Map<String, Object> parameters) {

	/** The properties a task summary (the light list query) fills. */
	public static final Set<String> SUMMARY_PROPERTIES = Set.of("id", "url", "display", "revision", "type", "status",
		"description", "target", "creator", "comments", "device", "group", "parentTask", "childOrder", "priority",
		"scheduleType", "scheduleFactor", "scheduleReference", "scheduleMode", "stopOnFailure", "creationDate", "changeDate",
		"executionDate", "runnerId", "debugEnabled");
}
