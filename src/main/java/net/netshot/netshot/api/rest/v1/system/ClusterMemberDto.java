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

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.feature.cluster.ClusterMember;

/**
 * A member of the high availability cluster.
 *
 * @param instanceId the unique ID of the instance
 * @param display the host name of the member
 * @param local whether the member is the server answering
 * @param hostname the host name
 * @param clusteringVersion the version of the clustering protocol
 * @param masterPriority the priority to become the master (the higher the better)
 * @param runnerPriority the priority to run tasks
 * @param runnerWeight the weight of the member when tasks are distributed
 * @param appVersion the version of Netshot
 * @param jvmVersion the version of the JVM
 * @param driverHash the hash of the loaded drivers
 * @param status the mastership status ({@code MEMBER}, {@code MASTER}, {@code EXPIRED} or {@code NEGOTIATING})
 * @param lastStatusChangeDate when the status last changed
 * @param lastSeenDate when the member was last seen
 */
@Schema(name = "ClusterMember", description = "Member of the high availability cluster")
public record ClusterMemberDto(
	@Schema(description = "The unique ID of the instance")
	@Nonnull String instanceId,
	@Schema(description = "The host name of the member")
	@Nonnull String display,
	@Schema(description = "Whether the member is the server answering")
	boolean local,
	@Schema(description = "The host name")
	String hostname,
	@Schema(description = "The version of the clustering protocol")
	int clusteringVersion,
	@Schema(description = "The priority to become the master (the higher the better)")
	int masterPriority,
	@Schema(description = "The priority to run tasks")
	int runnerPriority,
	@Schema(description = "The weight of the member when tasks are distributed")
	int runnerWeight,
	@Schema(description = "The version of Netshot")
	String appVersion,
	@Schema(description = "The version of the JVM")
	String jvmVersion,
	@Schema(description = "The hash of the loaded drivers")
	String driverHash,
	@Schema(description = "The mastership status (MEMBER, MASTER, EXPIRED or NEGOTIATING)", implementation = ClusterMember.MastershipStatus.class) String status,
	@Schema(description = "When the status last changed")
	Instant lastStatusChangeDate,
	@Schema(description = "When the member was last seen")
	Instant lastSeenDate) {
}
