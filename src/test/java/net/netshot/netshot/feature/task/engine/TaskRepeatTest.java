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
package net.netshot.netshot.feature.task.engine;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInstance;
import org.junit.jupiter.api.TestInstance.Lifecycle;

import net.netshot.netshot.feature.task.Task;
import net.netshot.netshot.feature.task.Task.ScheduleType;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.feature.task.type.GroupBasedTask;
import net.netshot.netshot.feature.task.type.PurgeDatabaseTask;
import net.netshot.netshot.feature.task.type.RunDeviceGroupScriptTask;
import net.netshot.netshot.feature.task.type.ScriptSecretInputs;
import net.netshot.netshot.testing.DatabaseTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestTasks;
import net.netshot.netshot.testing.TestWiring;

/**
 * Tests of {@link TaskManager#repeatTask(Task)}: once a recurring task has run, its next occurrence
 * is stored, with the same parameters (the group or the device list included).
 *
 * <p>Regression tests: with the former Hibernate entities, the clone of a task reloaded after its run
 * touched lazy collections which were not initialized, and the next occurrence was silently never stored.</p>
 */
@DatabaseTest
@DisplayName("Recurring task rescheduling after execution (TaskManager.repeatTask, DB-backed)")
@TestInstance(Lifecycle.PER_CLASS)
class TaskRepeatTest {

	@BeforeAll
	void initDb() throws Exception {
		TestWiring.get().task().taskManager().startSchedulers();
	}

	@AfterEach
	void cleanUpData() {
		TestTasks.deleteAll();
		TestDevices.deleteAll();
	}

	// Stores a recurring purge task, restricted to a group (or not), and returns its ID.
	private long persistRecurringPurgeTask(Long groupId) {
		return TestTasks.add(Task.of(PurgeDatabaseTask.builder().deviceGroupId(groupId).days(1).configDays(0).moduleDays(0).build(),
			"Test", "Global", "tester").scheduled(Instant.now(), ScheduleType.DAILY, 1)).id();
	}

	// The tasks but the given one
	private static List<Task> others(long taskId) {
		return TestTasks.all().stream().filter(t -> t.id() != taskId).toList();
	}

	@Test
	@DisplayName("An unrestricted recurring purge task is repeated after execution")
	void recurringPurgeTaskIsRepeatedAfterExecution() {
		long taskId = this.persistRecurringPurgeTask(null);
		Task reloaded = TestTasks.find(taskId);

		Assertions.assertDoesNotThrow(() -> TestWiring.get().task().taskManager().repeatTask(reloaded),
			"Repeating the task should not throw");

		List<Task> others = others(taskId);
		Assertions.assertEquals(1, others.size(), "A new occurrence of the recurring task should have been persisted");
		Assertions.assertEquals(reloaded.spec(), others.get(0).spec(), "Same parameters");
		Assertions.assertEquals(Task.Status.SCHEDULED, others.get(0).status());
	}

	@Test
	@DisplayName("A per-group recurring purge task is repeated after execution, still restricted to the group")
	void recurringPerGroupPurgeTaskIsRepeatedAfterExecution() {
		long groupId;
		groupId = TestDevices.addStaticGroup("Group for repeat test").id();
		long taskId = this.persistRecurringPurgeTask(groupId);
		Task reloaded = TestTasks.find(taskId);

		Assertions.assertDoesNotThrow(() -> TestWiring.get().task().taskManager().repeatTask(reloaded),
			"Repeating a per-group task should not throw");

		List<Task> others = others(taskId);
		Assertions.assertEquals(1, others.size(), "A new occurrence of the recurring task should have been persisted");
		Assertions.assertEquals(groupId, ((PurgeDatabaseTask) others.get(0).spec()).deviceGroupId());
	}

	@Test
	@DisplayName("A recurring script task is repeated without the values of its secret inputs, but with their Vault references; "
		+ "the occurrence without the values is not repeated")
	void recurringScriptTaskWithSecretInputs() {
		long groupId = TestDevices.addStaticGroup("Group for secret repeat test").id();
		ScriptSecretInputs secrets = ScriptSecretInputs.of(Map.of("password", "S3cr3t"), Map.of("token", Secret.vault(5, "app/creds/token", true)));
		Task task = GroupBasedTask.of(new RunDeviceGroupScriptTask(groupId, null, "function run(cli, device) {}", "CiscoIOS12", Map.of("user", "admin"),
			secrets, false, false, false), "Group for secret repeat test", "Test", "tester").scheduled(Instant.now(), ScheduleType.DAILY, 1);
		long taskId = TestTasks.add(task).id();
		Task reloaded = TestTasks.find(taskId);
		Assertions.assertEquals(Map.of("password", "S3cr3t"), ((RunDeviceGroupScriptTask) reloaded.spec()).secretInputs().revealLocalValues());

		Assertions.assertDoesNotThrow(() -> TestWiring.get().task().taskManager().repeatTask(reloaded));

		List<Task> others = others(taskId);
		Assertions.assertEquals(1, others.size(), "A new occurrence of the recurring task should have been persisted");
		RunDeviceGroupScriptTask next = (RunDeviceGroupScriptTask) others.get(0).spec();
		Assertions.assertTrue(next.secretInputs().localValuesErased(), "The values of the secret inputs are not repeated");
		Assertions.assertEquals(Set.of("password"), next.secretInputs().localNames());
		Assertions.assertEquals(Map.of("token", Secret.vault(5, "app/creds/token", true)), next.secretInputs().references());
		Assertions.assertEquals(Map.of("user", "admin"), next.userInputValues());

		Task occurrence = others.get(0);
		Assertions.assertDoesNotThrow(() -> TestWiring.get().task().taskManager().repeatTask(occurrence));
		Assertions.assertEquals(2, TestTasks.all().size(), "The occurrence without the values of its secret inputs is not repeated");
	}
}
