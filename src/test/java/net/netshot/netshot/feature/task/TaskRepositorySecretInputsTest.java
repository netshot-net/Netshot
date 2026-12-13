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
package net.netshot.netshot.feature.task;

import static net.netshot.netshot.platform.database.schema.Tables.TASK;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

import org.jooq.DSLContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.feature.task.type.GroupBasedTask;
import net.netshot.netshot.feature.task.type.RunDeviceGroupScriptTask;
import net.netshot.netshot.feature.task.type.ScriptSecretInputs;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.testing.DatabaseTest;
import net.netshot.netshot.testing.TestTasks;
import net.netshot.netshot.testing.TestWiring;

/**
 * Storage of the secret user inputs of the script tasks by {@link TaskRepository}: the given values are stored
 * encrypted, and erased by every change of status to a final one.
 */
@DatabaseTest
@DisplayName("Secret user inputs of the script tasks (TaskRepository)")
class TaskRepositorySecretInputsTest {

	private static final String SECRET = "S3cr3tValue";

	@AfterEach
	void cleanUp() {
		TestTasks.deleteAll();
	}

	private static TaskRepository repository() {
		return TestWiring.get().core().repositories().task();
	}

	// Stores a script task with a given secret value and a Vault reference, in a status
	private static long addTask(Task.Status status) {
		ScriptSecretInputs secrets = ScriptSecretInputs.of(Map.of("password", SECRET), Map.of("token", Secret.vault(3, "app/creds/token", true)));
		return TestTasks.add(GroupBasedTask.of(new RunDeviceGroupScriptTask(null, List.of(), "function run(cli, device) {}", "CiscoIOS12",
			Map.of("user", "admin"), secrets, false, false, false), null, "Test", "tester"), status).id();
	}

	// The stored (encrypted) values of the secret inputs of a task
	private static String storedValues(long id) {
		return TestWiring.get().core().transactions().read(dsl ->
			dsl.select(TASK.SECRET_INPUT_VALUES).from(TASK).where(TASK.ID.eq(id)).fetchOne(TASK.SECRET_INPUT_VALUES));
	}

	private static void write(Consumer<DSLContext> action) {
		TestWiring.get().core().transactions().run(action::accept);
	}

	@Test
	@DisplayName("The given values are stored encrypted, apart from the other inputs, with the names and Vault references in clear")
	void storedEncrypted() {
		long id = addTask(Task.Status.SCHEDULED);

		String stored = storedValues(id);
		Assertions.assertNotNull(stored);
		Assertions.assertFalse(stored.contains(SECRET), "The value is encrypted");
		String all = TestWiring.get().core().transactions().read(dsl -> dsl.fetchOne("select row_to_json(t)::text from task t where id = ?", id).get(0, String.class));
		Assertions.assertFalse(all.contains(SECRET), "No column holds the value in clear text");
		Assertions.assertTrue(all.contains("app/creds/token"), all);
		RunDeviceGroupScriptTask spec = (RunDeviceGroupScriptTask) TestTasks.find(id).spec();
		Assertions.assertEquals(Map.of("user", "admin"), spec.userInputValues());
		Assertions.assertEquals(Map.of("password", SECRET), spec.secretInputs().revealLocalValues());
		Assertions.assertEquals(Map.of("token", Secret.vault(3, "app/creds/token", true)), spec.secretInputs().references());
	}

	@Test
	@DisplayName("Every change of status to a final one erases the given values, but keeps their names and the Vault references")
	void erasedByTheFinalStatuses() {
		Map<String, Consumer<Long>> changes = new LinkedHashMap<>();
		changes.put("setStatus SUCCESS", id -> write(dsl -> repository().setStatus(dsl, id, Task.Status.SUCCESS)));
		changes.put("setStatus (bulk) CANCELLED", id -> write(dsl -> repository().setStatus(dsl, TASK.ID.eq(id), Task.Status.CANCELLED, Task.Status.SCHEDULED)));
		changes.put("changeStatus FAILURE", id -> write(dsl -> repository().changeStatus(dsl, id, Task.Status.FAILURE)));
		changes.put("fail", id -> write(dsl -> repository().fail(dsl, id, "Failed")));
		changes.put("cancel", id -> write(dsl -> repository().cancel(dsl, id, "Cancelled")));
		changes.put("failRunning", id -> {
			write(dsl -> repository().setStatus(dsl, id, Task.Status.RUNNING));
			write(dsl -> repository().failRunning(dsl, id, "Stopped"));
		});
		changes.put("saveRun", id -> {
			TaskRun run = new TaskRun(TestTasks.find(id));
			run.setStatus(Task.Status.SUCCESS);
			write(dsl -> repository().saveRun(dsl, run));
		});
		for (Map.Entry<String, Consumer<Long>> change : changes.entrySet()) {
			long id = addTask(Task.Status.SCHEDULED);
			change.getValue().accept(id);
			Assertions.assertNull(storedValues(id), change.getKey());
			ScriptSecretInputs secrets = ((RunDeviceGroupScriptTask) TestTasks.find(id).spec()).secretInputs();
			Assertions.assertTrue(secrets.localValuesErased(), change.getKey());
			Assertions.assertEquals(Set.of("password"), secrets.localNames(), change.getKey());
			Assertions.assertEquals(Set.of("token"), secrets.references().keySet(), change.getKey());
		}
	}

	@Test
	@DisplayName("A change to a status which isn't final keeps the given values")
	void keptUntilTheEnd() {
		long id = addTask(Task.Status.NEW);
		write(dsl -> repository().changeStatus(dsl, id, Task.Status.SCHEDULED));
		write(dsl -> repository().assignRunner(dsl, id, "runner"));
		write(dsl -> repository().setStatus(dsl, id, Task.Status.RUNNING));
		Assertions.assertNotNull(storedValues(id));
		Assertions.assertEquals(Map.of("password", SECRET), ((RunDeviceGroupScriptTask) TestTasks.find(id).spec()).secretInputs().revealLocalValues());
	}
}
