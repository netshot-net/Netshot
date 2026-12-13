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

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.feature.cluster.ClusterMember;
import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("v1 system mapper")
class SystemMapperTest {

	private static ClusterMember member() {
		return new ClusterMember("id1", "host1", 1, 100, 100, 100, "1.0", "21", "hash");
	}

	@Test
	@DisplayName("Cluster member never seen (local member): no last seen date")
	void neverSeenMember() {
		ClusterMember member = member();
		ClusterMemberDto dto = new SystemMapper().toDto(member);
		Assertions.assertNull(dto.lastSeenDate());
		Assertions.assertEquals(Instant.ofEpochMilli(member.getLastStatusChangeTime()), dto.lastStatusChangeDate());
	}

	@Test
	@DisplayName("Cluster member seen: last seen date")
	void seenMember() {
		ClusterMember member = member();
		member.setLastSeenTime(1700000000000L);
		ClusterMemberDto dto = new SystemMapper().toDto(member);
		Assertions.assertEquals(Instant.ofEpochMilli(1700000000000L), dto.lastSeenDate());
	}
}
