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

/**
 * What the task engine needs from the clustering (implemented by the cluster manager): the ID of the
 * local member, and the requests to the other members. Without clustering, {@link #NONE}.
 */
public interface ClusterCoordinator {

	/** No clustering: no instance ID, the requests do nothing. */
	ClusterCoordinator NONE = new ClusterCoordinator() {
		@Override
		public String localInstanceId() {
			return null;
		}

		@Override
		public void requestTasksAssignment() {
		}

		@Override
		public void requestTasksLoad() {
		}

		@Override
		public void requestAutoSnapshot(long deviceId) {
		}
	};

	/**
	 * Gets the ID of the local cluster member.
	 *
	 * @return the ID, null without clustering
	 */
	String localInstanceId();

	/**
	 * Requests the master to assign the new tasks to runners.
	 */
	void requestTasksAssignment();

	/**
	 * Requests all the runners to load and run their new tasks.
	 */
	void requestTasksLoad();

	/**
	 * Requests the master an automatic snapshot of a device.
	 *
	 * @param deviceId the ID of the device
	 */
	void requestAutoSnapshot(long deviceId);
}
