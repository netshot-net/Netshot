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

import java.util.List;
import java.util.concurrent.locks.ReentrantLock;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.driver.DriverLoader;
import net.netshot.netshot.feature.driver.DriverRegistry;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.lifecycle.ServiceManager;
import net.netshot.netshot.platform.lifecycle.ServiceStartException;

/**
 * The running application: the object graph ({@link Wiring}) built from a configuration, and the lifecycle of its
 * services. The server, the tools and the tests all go through it: create (without side effect), migrate the
 * database schema, start the services (all, or the ones needed), close. A close requested while the schema is updated
 * (SIGTERM) waits for the update to end: killed in the middle, Liquibase would leave its lock row set in the database.
 */
@Slf4j
public final class Application implements AutoCloseable {

	private final Wiring wiring;
	private final ServiceManager services;
	/** Held while the database schema is updated, so that a close waits for the update to end. */
	private final ReentrantLock migration = new ReentrantLock();

	private Application(Wiring wiring) {
		this.wiring = wiring;
		this.services = wiring.services();
	}

	/**
	 * Builds the application, without side effect (nothing is started).
	 *
	 * @param config the configuration store
	 * @return the application
	 */
	public static Application create(ConfigStore config) {
		return create(config, new DriverRegistry(new DriverLoader(config)));
	}

	/**
	 * Builds the application around an existing registry of device drivers (loaded or not), without side effect.
	 *
	 * @param config the configuration store
	 * @param driverRegistry the registry of the device drivers
	 * @return the application
	 */
	public static Application create(ConfigStore config, DriverRegistry driverRegistry) {
		return new Application(Wiring.create(config, driverRegistry));
	}

	/**
	 * Gets the object graph.
	 *
	 * @return the wiring
	 */
	public Wiring wiring() {
		return this.wiring;
	}

	/**
	 * Updates the database schema, if necessary (before the services are started). A close requested meanwhile waits
	 * for the update to end; once the application is closed, the schema isn't updated.
	 *
	 * @throws Exception if the update fails
	 */
	public void migrate() throws Exception {
		this.migration.lock();
		try {
			if (this.isClosed()) {
				log.info("A stop was requested: the database schema isn't updated.");
				return;
			}
			log.info("Updating the database schema, if necessary.");
			this.wiring.core().database().migrate();
		}
		finally {
			this.migration.unlock();
		}
	}

	/**
	 * Starts all the services, in order.
	 *
	 * @throws ServiceStartException if a service fails to start (the started ones are stopped then)
	 */
	public void start() throws ServiceStartException {
		this.services.start();
	}

	/**
	 * Starts some of the services, in order (the tools and the tests).
	 *
	 * @param ids the IDs of the services to start (e.g. {@code database})
	 * @throws ServiceStartException if a service fails to start (the started ones are stopped then)
	 */
	public void start(String... ids) throws ServiceStartException {
		this.services.start(List.of(ids));
	}

	/**
	 * Reloads the configuration from its source, the files given at startup (the services are notified of the change
	 * by the configuration store). If the configuration can't be read, the current one is kept. Once the application
	 * is closing (e.g. a HUP received during the shutdown), the configuration isn't reloaded.
	 *
	 * @return true if the configuration was reloaded
	 */
	public boolean reload() {
		if (this.isClosed()) {
			log.info("Netshot is stopping: the configuration isn't reloaded.");
			return false;
		}
		return this.wiring.core().config().reload();
	}

	/**
	 * Stops the started services, in the reverse order. Can be called several times. Called while the database schema
	 * is updated (from another thread, e.g. on SIGTERM), it waits for the update to end, and no service is started
	 * afterwards.
	 */
	@Override
	public void close() {
		// Marks the stop first: no service starts and no schema update begins from now on
		this.services.stop();
		if (!this.migration.tryLock()) {
			log.warn("The database schema is being updated: the stop waits for the update to end.");
			this.migration.lock();
		}
		this.migration.unlock();
	}

	/**
	 * Whether the application is being closed or was closed: a stop requested while the database schema is updated
	 * or while the services start (SIGTERM) waits for the update or the start to end.
	 *
	 * @return true if closing or closed
	 */
	public boolean isClosed() {
		return this.services.isStopping();
	}
}
