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

import java.util.Map;

/**
 * Global info about the tasks: the number of tasks by status, and the number of task
 * threads of the task engine.
 *
 * @param countByStatus the number of tasks of every status
 * @param threadCount the number of threads of the task engine
 */
public record TaskOverview(Map<Task.Status, Long> countByStatus, int threadCount) {
}
