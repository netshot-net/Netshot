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
package net.netshot.netshot.feature.task.type;

import java.util.Arrays;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * The types of task, as the APIs (v1, webhooks) name them. A task stores its type by the simple class name of its
 * specification ({@link TaskSpec#typeName()}, e.g. {@code TakeSnapshotTask}), which the legacy API also uses.
 */
public enum TaskType {
	/** Takes a snapshot of a device. */
	TAKE_SNAPSHOT(TakeSnapshotTask.class),
	/** Runs the diagnostics of a device. */
	RUN_DIAGNOSTICS(RunDiagnosticsTask.class),
	/** Checks the compliance of a device. */
	CHECK_COMPLIANCE(CheckComplianceTask.class),
	/** Runs a script on a device. */
	RUN_DEVICE_SCRIPT(RunDeviceScriptTask.class),
	/** Discovers the type (driver) of a device. */
	DISCOVER_DEVICE_TYPE(DiscoverDeviceTypeTask.class),
	/** Scans subnets for devices. */
	SCAN_SUBNETS(ScanSubnetsTask.class),
	/** Purges the database. */
	PURGE_DATABASE(PurgeDatabaseTask.class),
	/** Takes a snapshot of the devices of a group. */
	TAKE_GROUP_SNAPSHOT(TakeGroupSnapshotTask.class),
	/** Checks the compliance of the devices of a group. */
	CHECK_GROUP_COMPLIANCE(CheckGroupComplianceTask.class),
	/** Checks the software compliance of the devices of a group. */
	CHECK_GROUP_SOFTWARE(CheckGroupSoftwareTask.class),
	/** Runs the diagnostics of the devices of a group. */
	RUN_GROUP_DIAGNOSTICS(RunGroupDiagnosticsTask.class),
	/** Runs a script on the devices of a group (or a list of devices). */
	RUN_DEVICE_GROUP_SCRIPT(RunDeviceGroupScriptTask.class);

	private static final Map<String, TaskType> BY_TYPE_NAME = Arrays.stream(values())
		.collect(Collectors.toUnmodifiableMap(TaskType::typeName, Function.identity()));

	private final Class<? extends TaskSpec> specClass;

	TaskType(Class<? extends TaskSpec> specClass) {
		this.specClass = specClass;
	}

	/**
	 * Gets the class of the specification of the tasks of this type.
	 *
	 * @return the class
	 */
	public Class<? extends TaskSpec> specClass() {
		return this.specClass;
	}

	/**
	 * Gets the stored name of the type (the simple class name of its specification).
	 *
	 * @return the stored name, e.g. TakeSnapshotTask
	 */
	public String typeName() {
		return this.specClass.getSimpleName();
	}

	/**
	 * Gets the type of a stored type name.
	 *
	 * @param typeName the stored name, e.g. TakeSnapshotTask
	 * @return the type, or null if unknown
	 */
	public static TaskType ofTypeName(String typeName) {
		return typeName == null ? null : BY_TYPE_NAME.get(typeName);
	}

	/**
	 * Gets the type of an API name.
	 *
	 * @param name the name, e.g. TAKE_SNAPSHOT
	 * @return the type, or null if unknown
	 */
	public static TaskType ofName(String name) {
		if (name == null) {
			return null;
		}
		try {
			return valueOf(name);
		}
		catch (IllegalArgumentException e) {
			return null;
		}
	}

	/**
	 * Converts a stored type name to its API name.
	 *
	 * @param typeName the stored name, e.g. TakeSnapshotTask
	 * @return the API name, e.g. TAKE_SNAPSHOT (the stored name as it is if unknown)
	 */
	public static String nameOf(String typeName) {
		TaskType type = ofTypeName(typeName);
		return type == null ? typeName : type.name();
	}

	/**
	 * Converts an API name to its stored type name.
	 *
	 * @param name the API name, e.g. TAKE_SNAPSHOT
	 * @return the stored name, e.g. TakeSnapshotTask (the name as it is if unknown)
	 */
	public static String typeNameOf(String name) {
		TaskType type = ofName(name);
		return type == null ? name : type.typeName();
	}
}
