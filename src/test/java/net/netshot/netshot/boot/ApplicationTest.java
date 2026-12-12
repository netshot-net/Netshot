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
package net.netshot.netshot.boot;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.platform.config.Config;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.database.Database;
import net.netshot.netshot.platform.lifecycle.ServiceState;
import net.netshot.netshot.platform.lifecycle.ServiceStatus;
import net.netshot.netshot.testing.DatabaseTest;
import net.netshot.netshot.testing.TestDatabase;
import net.netshot.netshot.testing.TestDrivers;

@DatabaseTest
@DisplayName("Application")
class ApplicationTest {

	private static Map<String, ServiceState> states(Application application) {
		Map<String, ServiceState> states = new LinkedHashMap<>();
		for (ServiceStatus status : application.wiring().services().status()) {
			states.put(status.id(), status.state());
		}
		return states;
	}

	@Test
	@DisplayName("Is built without any I/O: nothing is started, even with an unreachable database")
	void createWithoutSideEffect() {
		Properties properties = new Properties();
		properties.setProperty("netshot.db.url", "jdbc:postgresql://127.0.0.1:1/unreachable");
		Application application = Application.create(new ConfigStore(Config.of(properties)), TestDrivers.registry());
		Assertions.assertTrue(states(application).values().stream().allMatch(ServiceState.NEW::equals));
		application.close();
	}

	@Test
	@DisplayName("Doesn't reload the configuration once closed (HUP during the shutdown)")
	void reloadAfterClose() {
		AtomicInteger loads = new AtomicInteger();
		ConfigStore config = new ConfigStore(() -> {
			loads.incrementAndGet();
			return Config.of(new Properties());
		});
		Application application = Application.create(config, TestDrivers.registry());
		Assertions.assertTrue(application.reload());
		Assertions.assertEquals(1, loads.get());
		application.close();
		Assertions.assertFalse(application.reload());
		Assertions.assertEquals(1, loads.get(), "The source isn't read once closed");
	}

	@Test
	@DisplayName("Starts the services it is asked for, and stops them on close (once), then tells it is closed")
	void startSomeAndClose(TestDatabase database) throws Exception {
		Application application = Application.create(new ConfigStore(Config.of(database.netshotConfig())), TestDrivers.registry());
		application.start("database");
		Assertions.assertEquals(ServiceState.RUNNING, states(application).get("database"));
		Assertions.assertEquals(ServiceState.NEW, states(application).get("task-manager"));
		Assertions.assertEquals(1, (int) application.wiring().core().transactions().read(dsl -> dsl.selectOne().fetchOne(0, Integer.class)));
		Assertions.assertFalse(application.isClosed());
		application.close();
		Assertions.assertTrue(application.isClosed());
		application.close();
		Assertions.assertEquals(ServiceState.STOPPED, states(application).get("database"));
		Assertions.assertEquals(List.of(), states(application).entrySet().stream()
			.filter(e -> e.getValue() == ServiceState.RUNNING).toList());
	}

	private static boolean tableExists(Config config, String table) throws Exception {
		try (Connection connection = Database.openUnpooledConnection(config);
			ResultSet tables = connection.getMetaData().getTables(null, connection.getSchema(), table, null)) {
			return tables.next();
		}
	}

	/**
	 * Waits until a session of the database waits for a lock while running a query on the Liquibase lock table.
	 *
	 * @param connection the connection used to observe the sessions
	 */
	private static void awaitLockWait(Connection connection) throws Exception {
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(60);
		while (System.nanoTime() < deadline) {
			try (Statement statement = connection.createStatement();
				ResultSet result = statement.executeQuery("SELECT count(*) FROM pg_stat_activity WHERE wait_event_type = 'Lock' "
					+ "AND query ILIKE '%databasechangeloglock%' AND pid <> pg_backend_pid()")) {
				result.next();
				if (result.getInt(1) > 0) {
					return;
				}
			}
			Thread.sleep(50);
		}
		Assertions.fail("The schema update didn't reach the Liquibase lock");
	}

	@Test
	@DisplayName("Doesn't update the database schema, nor start services, once closed")
	void migrateAfterClose(TestDatabase database) throws Exception {
		Config config = Config.of(database.freshConfig("app_migrate_closed"));
		Application application = Application.create(new ConfigStore(config), TestDrivers.registry());
		application.close();
		Assertions.assertTrue(application.isClosed());
		application.migrate();
		Assertions.assertFalse(tableExists(config, "databasechangelog"));
		application.start();
		Assertions.assertTrue(states(application).values().stream().allMatch(ServiceState.NEW::equals));
	}

	@Test
	@DisplayName("A close requested while the database schema is updated waits for the update to end, then no service starts")
	void closeWaitsForMigration(TestDatabase database) throws Exception {
		Config config = Config.of(database.freshConfig("app_migrate_close"));
		Application application = Application.create(new ConfigStore(config), TestDrivers.registry());
		try (Connection blocker = Database.openUnpooledConnection(config)) {
			// Empty schema but the Liquibase lock table (an up-to-date schema is checked without taking the lock), whose
			// row is held: the update blocks when it takes the lock
			try (Statement statement = blocker.createStatement()) {
				statement.execute("CREATE TABLE databasechangeloglock (id INTEGER PRIMARY KEY, locked BOOLEAN NOT NULL, "
					+ "lockgranted TIMESTAMP, lockedby VARCHAR(255))");
				statement.execute("INSERT INTO databasechangeloglock (id, locked) VALUES (1, FALSE)");
			}
			blocker.setAutoCommit(false);
			try (Statement statement = blocker.createStatement()) {
				statement.execute("SELECT * FROM databasechangeloglock FOR UPDATE");
			}
			CompletableFuture<Void> migration = CompletableFuture.runAsync(() -> {
				try {
					application.migrate();
				}
				catch (Exception e) {
					throw new IllegalStateException(e);
				}
			});
			try (Connection observer = Database.openUnpooledConnection(config)) {
				awaitLockWait(observer);
			}
			CompletableFuture<Void> close = CompletableFuture.runAsync(application::close);
			Assertions.assertThrows(TimeoutException.class, () -> close.get(500, TimeUnit.MILLISECONDS),
				"The close must wait for the schema update to end");
			Assertions.assertTrue(application.isClosed());
			blocker.rollback();
			migration.get(60, TimeUnit.SECONDS);
			close.get(60, TimeUnit.SECONDS);
		}
		Assertions.assertTrue(application.isClosed());
		application.start();
		Assertions.assertTrue(states(application).values().stream().allMatch(ServiceState.NEW::equals));
		try (Connection connection = Database.openUnpooledConnection(config);
			Statement statement = connection.createStatement();
			ResultSet result = statement.executeQuery("SELECT locked FROM databasechangeloglock WHERE id = 1")) {
			Assertions.assertTrue(result.next());
			Assertions.assertFalse(result.getBoolean(1), "The Liquibase lock must be released");
		}
	}
}
