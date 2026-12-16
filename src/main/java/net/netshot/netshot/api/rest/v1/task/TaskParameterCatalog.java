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

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import net.netshot.netshot.feature.task.type.TaskType;

/**
 * The parameters each type of task takes at its creation ({@link TaskRequest#parameters()}), and their descriptions.
 */
public final class TaskParameterCatalog {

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
		Map.entry("subnets", "list of strings, the subnets to scan (address/length, from /22 to /32 in IPv4, from /118 to /128 in IPv6)"),
		Map.entry("days", "integer, the age in days of the tasks to delete, at least 2 (90 by default)"),
		Map.entry("configDays", "integer, the age in days of the configurations to delete, more than 3 and than configKeepDays (-1 by default: none)"),
		Map.entry("configSize", "integer, only the configurations bigger than this size in kB (0 by default: any)"),
		Map.entry("configKeepDays", "integer, keeps a configuration every this number of days (0 by default: none)"),
		Map.entry("moduleDays", "integer, the age in days of the removed modules to delete, at least 3 (-1 by default: none)"),
		Map.entry("removeOrphanFiles", "boolean, whether to delete the files which no configuration refers to (false by default)"));

	private TaskParameterCatalog() {
	}

	/**
	 * Gets the parameters a type of task takes.
	 *
	 * @param type the type of task
	 * @return the names of the parameters, or null if this type of task can't be created
	 */
	static Set<String> of(TaskType type) {
		return PARAMETERS.get(type);
	}

	/**
	 * Describes the parameters of the creation of a task, with the types of task which take each of them.
	 *
	 * @return the description (Markdown)
	 */
	public static String describe() {
		StringBuilder text = new StringBuilder("The parameters of the type of task (an unknown one, or one of another type, is refused):");
		for (Map.Entry<String, String> parameter : PARAMETER_DESCRIPTIONS) {
			text.append("\n- `").append(parameter.getKey()).append("`: ").append(parameter.getValue()).append("; ")
				.append(Arrays.stream(TaskType.values())
					.filter(type -> PARAMETERS.getOrDefault(type, Set.of()).contains(parameter.getKey()))
					.map(type -> "`" + type + "`").collect(Collectors.joining(", ")));
		}
		return text.toString();
	}
}
