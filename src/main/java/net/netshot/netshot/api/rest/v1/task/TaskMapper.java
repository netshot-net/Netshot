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

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.LongFunction;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.api.rest.v1.device.DeviceDto;
import net.netshot.netshot.api.rest.v1.device.DeviceMapper;
import net.netshot.netshot.api.rest.v1.group.GroupDto;
import net.netshot.netshot.feature.task.Task;
import net.netshot.netshot.feature.task.TaskSummary;
import net.netshot.netshot.feature.task.type.CheckComplianceTask;
import net.netshot.netshot.feature.task.type.CheckGroupComplianceTask;
import net.netshot.netshot.feature.task.type.CheckGroupSoftwareTask;
import net.netshot.netshot.feature.task.type.DeviceBasedTask;
import net.netshot.netshot.feature.task.type.DiscoverDeviceTypeTask;
import net.netshot.netshot.feature.task.type.GroupBasedTask;
import net.netshot.netshot.feature.task.type.PurgeDatabaseTask;
import net.netshot.netshot.feature.task.type.RunDeviceGroupScriptTask;
import net.netshot.netshot.feature.task.type.RunDeviceScriptTask;
import net.netshot.netshot.feature.task.type.RunDiagnosticsTask;
import net.netshot.netshot.feature.task.type.RunGroupDiagnosticsTask;
import net.netshot.netshot.feature.task.type.ScanSubnetsTask;
import net.netshot.netshot.feature.task.type.ScriptSecretInputs;
import net.netshot.netshot.feature.task.type.TakeGroupSnapshotTask;
import net.netshot.netshot.feature.task.type.TakeSnapshotTask;
import net.netshot.netshot.feature.task.type.TaskSpecs;
import net.netshot.netshot.feature.task.type.TaskType;
import net.netshot.netshot.platform.net.NetworkAddress;

/**
 * Maps the tasks to their v1 representation.
 */
@V1Component
public class TaskMapper {

	/** The path of the tasks. */
	public static final String PATH = "tasks";

	/**
	 * The objects a task refers to, already mapped (brief or full representations).
	 *
	 * @param devices the devices by ID (null for a missing one)
	 * @param groups the groups by ID
	 * @param tasks the (parent) tasks by ID
	 */
	public record Refs(LongFunction<DeviceDto> devices, LongFunction<GroupDto> groups, LongFunction<TaskDto> tasks) {
	}

	/** The paths of the v1 objects. */
	private final V1Links links;

	/** No reference resolved: the references are given by ID only. */
	private final Refs idsOnly;

	/**
	 * Instantiates the mapper.
	 *
	 * @param links the paths of the v1 objects
	 * @param deviceMapper maps the device objects (the devices of the references by ID only)
	 */
	@Inject
	public TaskMapper(V1Links links, DeviceMapper deviceMapper) {
		this.links = links;
		this.idsOnly = new Refs(
			deviceMapper::byId,
			id -> new GroupDto(id, links.of("groups", id), null, 0, null, null, null, null, false, null),
			id -> this.brief(id, null, null, null));
	}

	/**
	 * Gives the references resolved to none: the references are given by ID only.
	 *
	 * @return the references
	 */
	public Refs idsOnly() {
		return this.idsOnly;
	}

	private String display(String typeName, String target) {
		String description = TaskSpecs.description(typeName);
		return target == null || target.isBlank() ? description : description + " - " + target;
	}

	/**
	 * Builds the brief representation of a task.
	 *
	 * @param id the ID
	 * @param typeName the type
	 * @param status the status
	 * @param target the target
	 * @return the representation
	 */
	public TaskDto brief(long id, String typeName, Task.Status status, String target) {
		return new TaskDto(id, this.links.of(PATH, id), typeName == null ? null : display(typeName, target), null, TaskType.nameOf(typeName), status,
			null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null,
			null, null, null, null, null);
	}

	/**
	 * Maps a task summary.
	 *
	 * @param summary the summary
	 * @param refs the referenced objects
	 * @return the representation (without the parameters, the log and the next execution)
	 */
	public TaskDto toDto(TaskSummary summary, Refs refs) {
		return new TaskDto(summary.id(), this.links.of(PATH, summary.id()), display(summary.type(), summary.target()),
			(long) summary.version(), TaskType.nameOf(summary.type()), summary.status(), TaskSpecs.description(summary.type()), summary.target(),
			summary.author(), summary.comments(),
			summary.deviceId() == null ? null : refs.devices().apply(summary.deviceId()),
			summary.deviceGroupId() == null ? null : refs.groups().apply(summary.deviceGroupId()),
			summary.parentTaskId() == null ? null : refs.tasks().apply(summary.parentTaskId()),
			summary.childOrder(), summary.priority(), summary.scheduleType(), summary.scheduleFactor(), summary.scheduleReference(),
			null, null, summary.scheduleMode(), summary.stopOnFailure(), summary.creationDate(), summary.changeDate(),
			summary.executionDate(), summary.runnerId(), summary.debugEnabled(), null, null, null);
	}

	/**
	 * Maps a task.
	 *
	 * @param task the task
	 * @param refs the referenced objects
	 * @return the representation
	 */
	public TaskDto toDto(Task task, Refs refs) {
		Long deviceId = task.spec() instanceof DeviceBasedTask t ? t.deviceId() : null;
		Long groupId = task.spec() instanceof GroupBasedTask t ? t.deviceGroupId() : null;
		String type = task.spec().typeName();
		return new TaskDto(task.id(), this.links.of(PATH, task.id()), display(type, task.target()), (long) task.version(), TaskType.nameOf(type),
			task.status(), task.description(), task.target(), task.author(), task.comments(),
			deviceId == null ? null : refs.devices().apply(deviceId),
			groupId == null ? null : refs.groups().apply(groupId),
			task.parentTaskId() == null ? null : refs.tasks().apply(task.parentTaskId()),
			task.childOrder(), task.priority(), task.scheduleType(), task.scheduleFactor(), task.scheduleReference(),
			task.nextExecutionDate() == null ? null : task.nextExecutionDate().toInstant(), task.isRepeating(),
			task.scheduleMode(), task.stopOnFailure(), task.creationDate(), task.changeDate(), task.executionDate(),
			task.runnerId(), task.debugEnabled(), task.cancelRequested(), task.log(), parameters(task));
	}

	/**
	 * Maps the secret inputs of a script, without their values: by input name, the Vault reference
	 * ({@code vaultInstance}, an object with its ID, and {@code path}), or whether the value given at creation is still stored
	 * ({@code valueStored}, until the end of the task).
	 *
	 * @param inputs the secret inputs
	 * @return the secret inputs, by name
	 */
	Map<String, Object> secretInputs(ScriptSecretInputs inputs) {
		Map<String, Object> result = new TreeMap<>();
		for (String name : inputs.localNames()) {
			result.put(name, Map.of("valueStored", !inputs.localValuesErased()));
		}
		inputs.references().forEach((name, reference) ->
			result.put(name, Map.of("vaultInstance", Map.of("id", reference.vaultInstanceId()), "path", reference.vaultPath())));
		return result;
	}

	/**
	 * Gets the parameters of the type of a task (the target device or group is a reference of its own).
	 *
	 * @param task the task
	 * @return the parameters, by name
	 */
	Map<String, Object> parameters(Task task) {
		Map<String, Object> p = new LinkedHashMap<>();
		switch (task.spec()) {
			case TakeSnapshotTask s -> {
				p.put("automatic", s.automatic());
				p.put("runDiagnostics", !s.dontRunDiagnostics());
				p.put("checkCompliance", !s.dontCheckCompliance());
			}
			case RunDiagnosticsTask s -> p.put("checkCompliance", !s.dontCheckCompliance());
			case CheckComplianceTask _ -> {
			}
			case RunDeviceScriptTask s -> {
				p.put("script", s.script());
				p.put("driver", s.deviceDriver());
				p.put("userInputValues", s.userInputValues());
				p.put("secretInputs", this.secretInputs(s.secretInputs()));
				p.put("runSnapshot", s.runSnapshot());
				p.put("runDiagnostics", s.runDiagnostics());
				p.put("checkCompliance", s.checkCompliance());
			}
			case DiscoverDeviceTypeTask s -> {
				p.put("deviceAddress", s.deviceAddress());
				p.put("domainId", s.domainId());
				p.put("credentialSetIds", s.credentialSetIds());
				p.put("deviceComments", s.deviceComments());
				p.put("deviceTags", s.deviceTags());
				p.put("discoveredDriver", s.discoveredDeviceType());
				p.put("snapshotTaskId", s.snapshotTaskId() == 0 ? null : s.snapshotTaskId());
				p.put("discoveredDeviceId", s.discoverResultDeviceId());
			}
			case ScanSubnetsTask s -> {
				p.put("domainId", s.domainId());
				p.put("subnets", s.subnets().stream().map(NetworkAddress::getCanonicalPrefix).sorted().toList());
			}
			case PurgeDatabaseTask s -> {
				p.put("days", s.days());
				p.put("configDays", s.configDays());
				p.put("configSize", s.configSize());
				p.put("configKeepDays", s.configKeepDays());
				p.put("moduleDays", s.moduleDays());
				p.put("removeOrphanFiles", s.removeOrphanFiles());
			}
			case TakeGroupSnapshotTask s -> {
				p.put("limitToOutofdateDeviceHours", s.limitToOutofdateDeviceHours());
				p.put("runDiagnostics", !s.dontRunDiagnostics());
				p.put("checkCompliance", !s.dontCheckCompliance());
			}
			case CheckGroupComplianceTask _ -> {
			}
			case CheckGroupSoftwareTask _ -> {
			}
			case RunGroupDiagnosticsTask s -> p.put("checkCompliance", !s.dontCheckCompliance());
			case RunDeviceGroupScriptTask s -> {
				p.put("script", s.script());
				p.put("driver", s.deviceDriver());
				p.put("userInputValues", s.userInputValues());
				p.put("secretInputs", this.secretInputs(s.secretInputs()));
				p.put("runSnapshot", s.runSnapshot());
				p.put("runDiagnostics", s.runDiagnostics());
				p.put("checkCompliance", s.checkCompliance());
			}
		}
		return p;
	}
}
