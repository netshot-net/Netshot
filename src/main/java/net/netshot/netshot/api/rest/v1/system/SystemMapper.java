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
package net.netshot.netshot.api.rest.v1.system;

import java.time.Instant;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.feature.cluster.ClusterMember;
import net.netshot.netshot.feature.cluster.ClusterService.MasterStatus;
import net.netshot.netshot.feature.system.ServerInfo;
import net.netshot.netshot.platform.lifecycle.ServiceStatus;

/**
 * Maps the system information to its v1 representation.
 */
@V1Component
public class SystemMapper {

	/**
	 * Instantiates the mapper.
	 */
	@Inject
	public SystemMapper() {
	}

	/**
	 * Maps the server information.
	 *
	 * @param info the information
	 * @param now the current time
	 * @return the representation
	 */
	public SystemInfoDto toDto(ServerInfo info, Instant now) {
		return new SystemInfoDto(info.serverVersion(), now, info.maxIdleTimeout());
	}

	/**
	 * Maps a cluster member.
	 *
	 * @param member the member
	 * @return the representation
	 */
	public ClusterMemberDto toDto(ClusterMember member) {
		return new ClusterMemberDto(member.getInstanceId(), member.getHostname(), member.isLocal(), member.getHostname(),
			member.getClusteringVersion(), member.getMasterPriority(), member.getRunnerPriority(), member.getRunnerWeight(),
			member.getAppVersion(), member.getJvmVersion(), member.getDriverHash(),
			member.getStatus() == null ? null : member.getStatus().name(),
			toInstant(member.getLastStatusChangeTime()), toInstant(member.getLastSeenTime()));
	}

	/**
	 * Converts a cluster member time, where 0 means never (the local member is never seen).
	 *
	 * @param epochMillis the time in epoch milliseconds, 0 if not set
	 * @return the instant, null if not set
	 */
	private static Instant toInstant(long epochMillis) {
		return epochMillis == 0L ? null : Instant.ofEpochMilli(epochMillis);
	}

	/**
	 * Maps the mastership status of the local server.
	 *
	 * @param status the status
	 * @return the representation
	 */
	public ClusterMasterDto toDto(MasterStatus status) {
		return new ClusterMasterDto(status.clusterEnabled(), status.master(), status.currentMasterId());
	}

	/**
	 * Maps the status of a service.
	 *
	 * @param status the status
	 * @return the representation
	 */
	public ServiceDto toDto(ServiceStatus status) {
		return new ServiceDto(status.name(), status.id(), status.state().name(), status.healthy(), status.error(), status.stats());
	}
}
