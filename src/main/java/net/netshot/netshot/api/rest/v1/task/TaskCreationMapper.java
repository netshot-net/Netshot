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
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.feature.task.Task;
import net.netshot.netshot.feature.task.TaskCreation;
import net.netshot.netshot.feature.task.type.TaskType;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.platform.secret.VaultSecret;

/**
 * Maps the requests which create a task to the command of the task service.
 */
@V1Component
public class TaskCreationMapper {

	/** The parameters each type of task which can be created accepts (the ones the type of task returns, but the read only ones). */
	private static final Map<TaskType, Set<String>> PARAMETERS = Map.ofEntries(
		Map.entry(TaskType.TAKE_SNAPSHOT, Set.of("runDiagnostics", "checkCompliance")),
		Map.entry(TaskType.RUN_DIAGNOSTICS, Set.of("checkCompliance")),
		Map.entry(TaskType.CHECK_COMPLIANCE, Set.of()),
		Map.entry(TaskType.RUN_DEVICE_SCRIPT, Set.of("script", "driver", "userInputValues", "secretInputs", "runSnapshot",
			"runDiagnostics", "checkCompliance")),
		Map.entry(TaskType.RUN_DEVICE_GROUP_SCRIPT, Set.of("script", "driver", "userInputValues", "secretInputs", "runSnapshot",
			"runDiagnostics", "checkCompliance")),
		Map.entry(TaskType.SCAN_SUBNETS, Set.of("domainId", "subnets")),
		Map.entry(TaskType.PURGE_DATABASE, Set.of("days", "configDays", "configSize", "configKeepDays", "moduleDays", "removeOrphanFiles")),
		Map.entry(TaskType.TAKE_GROUP_SNAPSHOT, Set.of("limitToOutofdateDeviceHours", "runDiagnostics", "checkCompliance")),
		Map.entry(TaskType.CHECK_GROUP_COMPLIANCE, Set.of()),
		Map.entry(TaskType.CHECK_GROUP_SOFTWARE, Set.of()),
		Map.entry(TaskType.RUN_GROUP_DIAGNOSTICS, Set.of("checkCompliance")));

	/** What each parameter is, by name (for the API documentation). */
	private static final List<Map.Entry<String, String>> PARAMETER_DESCRIPTIONS = List.of(
		Map.entry("runDiagnostics", "boolean, whether to run the diagnostics afterwards (by default: true after a snapshot, false after a script)"),
		Map.entry("checkCompliance", "boolean, whether to check the compliance afterwards (by default: false after a script, true otherwise)"),
		Map.entry("runSnapshot", "boolean, whether to take a snapshot after the script (false by default)"),
		Map.entry("limitToOutofdateDeviceHours", "integer, only the devices not captured for this number of hours (-1 by default: all of them)"),
		Map.entry("script", "string, the code of the script"),
		Map.entry("driver", "string, the name of the driver the script is written for"),
		Map.entry("userInputValues", "object, the value (string) of each user input of the script"),
		Map.entry("secretInputs", "object, the location of each secret input read from a Vault instance: {vaultInstance, path}"),
		Map.entry("domainId", "integer, the ID of the domain of the new devices"),
		Map.entry("subnets", "list of strings, the subnets to scan (address/length)"),
		Map.entry("days", "integer, the age in days of the tasks to delete (90 by default, 0 to keep them)"),
		Map.entry("configDays", "integer, the age in days of the configurations to delete (-1 by default: none)"),
		Map.entry("configSize", "integer, only the configurations bigger than this size in kB (0 by default: any)"),
		Map.entry("configKeepDays", "integer, keeps a configuration every this number of days (0 by default: none)"),
		Map.entry("moduleDays", "integer, the age in days of the removed modules to delete (-1 by default: none)"),
		Map.entry("removeOrphanFiles", "boolean, whether to delete the files which no configuration refers to (false by default)"));

	/** The types of task running scripts, whose diagnostics and compliance check are off unless asked for. */
	private static final Set<TaskType> SCRIPT_TYPES = Set.of(TaskType.RUN_DEVICE_SCRIPT, TaskType.RUN_DEVICE_GROUP_SCRIPT);

	/**
	 * Instantiates the mapper.
	 */
	@Inject
	public TaskCreationMapper() {
	}

	/**
	 * Describes the parameters of the creation of a task, with the types of task which take each of them.
	 *
	 * @return the description (Markdown)
	 */
	public static String describeParameters() {
		StringBuilder text = new StringBuilder("The parameters of the type of task (an unknown one, or one of another type, is refused):");
		for (Map.Entry<String, String> parameter : PARAMETER_DESCRIPTIONS) {
			text.append("\n- `").append(parameter.getKey()).append("`: ").append(parameter.getValue()).append("; ")
				.append(Arrays.stream(TaskType.values())
					.filter(type -> PARAMETERS.getOrDefault(type, Set.of()).contains(parameter.getKey()))
					.map(type -> "`" + type + "`").collect(Collectors.joining(", ")));
		}
		return text.toString();
	}

	/**
	 * Gets the role a type of task needs, when it is higher than the one which creates tasks.
	 *
	 * @param type the type of task
	 * @return the role, or null if the role of the operator is enough
	 */
	public String requiredRole(String type) {
		TaskType taskType = TaskType.ofName(type);
		if (taskType == null) {
			return null;
		}
		return switch (taskType) {
			case RUN_DEVICE_SCRIPT, RUN_DEVICE_GROUP_SCRIPT -> User.ROLE_EXECUTEREADWRITE;
			case SCAN_SUBNETS -> User.ROLE_READWRITE;
			case PURGE_DATABASE -> User.ROLE_ADMIN;
			default -> null;
		};
	}

	/**
	 * Maps a request to create a task.
	 *
	 * @param author the name of the user creating the task
	 * @param request the request
	 * @return the command
	 * @throws NetshotException if the type or a parameter is invalid, or the schedule is incomplete
	 */
	public TaskCreation toCreation(String author, TaskRequest request) {
		TaskType type = TaskType.ofName(request.type());
		Set<String> allowed = type == null ? null : PARAMETERS.get(type);
		if (allowed == null) {
			throw NetshotException.invalidParameter("type", "Unknown type of task '%s', or a type which can't be created.".formatted(request.type()));
		}
		// The diagnostics and compliance check follow a snapshot or diagnostics by default (dontRunDiagnostics and
		// dontCheckCompliance of the command), not a script (runDiagnostics and checkCompliance of the command)
		boolean followUps = !SCRIPT_TYPES.contains(type);
		Parameters p = new Parameters(request.parameters(), allowed);
		Task.ScheduleType scheduleType = request.scheduleType() == null ? Task.ScheduleType.ASAP : request.scheduleType();
		if (scheduleType == Task.ScheduleType.AT && request.scheduleReference() == null) {
			throw NetshotException.invalidParameter("scheduleReference", "The scheduled date is required for the type AT.");
		}
		List<Long> deviceList = new ArrayList<>();
		if (request.deviceList() != null) {
			for (RefId ref : request.deviceList()) {
				if (ref == null) {
					throw NetshotException.invalidParameter("deviceList", "A device reference can't be null.");
				}
				deviceList.add(ref.id());
			}
		}
		return new TaskCreation(
			author,
			type.typeName(),
			request.device() == null ? 0L : request.device().id(),
			request.group() == null ? 0L : request.group().id(),
			deviceList,
			request.scheduleMode() == null ? Task.ScheduleMode.PARALLEL : request.scheduleMode(),
			Boolean.TRUE.equals(request.stopOnFailure()),
			p.getLong("domainId", 0L),
			p.getSubnets(),
			Date.from(request.scheduleReference() == null ? Instant.now() : request.scheduleReference()),
			scheduleType,
			request.scheduleFactor() == null ? 1 : request.scheduleFactor(),
			request.priority() == null ? 5 : request.priority(),
			request.comments() == null ? "" : request.comments(),
			Boolean.TRUE.equals(request.debugEnabled()),
			p.getInt("limitToOutofdateDeviceHours", -1),
			p.getInt("days", 90),
			p.getInt("configDays", -1),
			p.getInt("configSize", 0),
			p.getInt("configKeepDays", 0),
			p.getInt("moduleDays", -1),
			p.getBoolean("removeOrphanFiles", false),
			p.getString("script", ""),
			p.getString("driver", null),
			p.getStringMap("userInputValues"),
			p.getSecretInputs("secretInputs"),
			followUps && !p.getBoolean("runDiagnostics", true),
			followUps && !p.getBoolean("checkCompliance", true),
			p.getBoolean("runSnapshot", false),
			!followUps && p.getBoolean("runDiagnostics", false),
			!followUps && p.getBoolean("checkCompliance", false));
	}

	/**
	 * Reads the parameters of a task, checking their names and types.
	 */
	private static final class Parameters {

		private final Map<String, Object> values;

		Parameters(Map<String, Object> values, Set<String> allowed) {
			this.values = values == null ? Map.of() : values;
			for (String name : this.values.keySet()) {
				if (!allowed.contains(name)) {
					throw NetshotException.invalidParameter("parameters." + name, "Unknown parameter '%s' for this type of task.".formatted(name));
				}
			}
		}

		private static NetshotException invalid(String name, String expected) {
			return NetshotException.invalidParameter("parameters." + name, "The parameter '%s' must be %s.".formatted(name, expected));
		}

		boolean getBoolean(String name, boolean defaultValue) {
			Object value = this.values.get(name);
			if (value == null) {
				return defaultValue;
			}
			if (value instanceof Boolean b) {
				return b;
			}
			throw invalid(name, "a boolean");
		}

		long getLong(String name, long defaultValue) {
			Object value = this.values.get(name);
			if (value == null) {
				return defaultValue;
			}
			if (value instanceof Integer || value instanceof Long) {
				return ((Number) value).longValue();
			}
			throw invalid(name, "an integer");
		}

		int getInt(String name, int defaultValue) {
			long value = this.getLong(name, defaultValue);
			if (value > Integer.MAX_VALUE || value < Integer.MIN_VALUE) {
				throw invalid(name, "a smaller integer");
			}
			return (int) value;
		}

		String getString(String name, String defaultValue) {
			Object value = this.values.get(name);
			if (value == null) {
				return defaultValue;
			}
			if (value instanceof String s) {
				return s;
			}
			throw invalid(name, "a string");
		}

		// The subnets, as a list of prefixes or as a text (separated by commas, spaces or new lines)
		String getSubnets() {
			Object value = this.values.get("subnets");
			if (value == null) {
				return "";
			}
			if (value instanceof String s) {
				return s;
			}
			if (value instanceof List<?> list && list.stream().allMatch(String.class::isInstance)) {
				return String.join(",", list.stream().map(String.class::cast).toList());
			}
			throw invalid("subnets", "a list of strings");
		}

		/**
		 * Reads the Vault references of the secret inputs of a script: an object whose values are objects with a
		 * {@code vaultInstanceId} and a {@code vaultPath}.
		 *
		 * @param name the name of the parameter
		 * @return the device-level Vault references, by input name (empty if the parameter is not given)
		 */
		Map<String, VaultSecret> getSecretInputs(String name) {
			Object value = this.values.get(name);
			if (value == null) {
				return Map.of();
			}
			String expected = "an object whose values are objects with a 'vaultInstance' (an ID, or an object with an 'id') and a 'path' (string)";
			if (!(value instanceof Map<?, ?> map)) {
				throw invalid(name, expected);
			}
			Map<String, VaultSecret> result = new LinkedHashMap<>();
			for (Map.Entry<?, ?> entry : map.entrySet()) {
				if (!(entry.getValue() instanceof Map<?, ?> reference)
					|| !(refId(reference.get("vaultInstance")) instanceof Number instanceId)
					|| !(reference.get("path") instanceof String path)
					|| reference.size() != 2) {
					throw invalid(name, expected);
				}
				result.put(String.valueOf(entry.getKey()), Secret.vault(instanceId.longValue(), path, true));
			}
			return result;
		}

		// The ID of a reference: an ID, or an object with only an ID (null if neither)
		private static Object refId(Object reference) {
			if (reference instanceof Map<?, ?> object) {
				return object.size() == 1 ? object.get("id") : null;
			}
			return reference;
		}

		Map<String, String> getStringMap(String name) {
			Object value = this.values.get(name);
			if (value == null) {
				return null;
			}
			if (value instanceof Map<?, ?> map) {
				Map<String, String> result = new LinkedHashMap<>();
				for (Map.Entry<?, ?> entry : map.entrySet()) {
					if (entry.getValue() != null && !(entry.getValue() instanceof String)) {
						throw invalid(name, "an object whose values are strings");
					}
					result.put(String.valueOf(entry.getKey()), (String) entry.getValue());
				}
				return result;
			}
			throw invalid(name, "an object whose values are strings");
		}
	}
}
