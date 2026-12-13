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

import org.quartz.SchedulerException;

/**
 * What a service needs to hand a new task over to the task engine: stores it if it is not
 * stored yet and schedules it. The services receive it by constructor; the composition root
 * ({@code boot.Wiring}) provides the real one (the task manager), the tests a recording one.
 */
@FunctionalInterface
public interface TaskSubmitter {

	/**
	 * Adds a task to the system: stores it if needed and schedules it.
	 *
	 * @param task the task
	 * @return the task as stored (with its ID)
	 * @throws SchedulerException if the task can't be scheduled
	 * @throws org.jooq.exception.DataAccessException if the task can't be stored
	 */
	Task submit(Task task) throws SchedulerException;
}
