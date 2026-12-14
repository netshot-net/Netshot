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
package net.netshot.netshot.feature.task.type;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Task type names")
class TaskTypeTest {

	@Test
	@DisplayName("One name per type of task, which converts both ways")
	void everyType() {
		Set<Class<?>> mapped = Arrays.stream(TaskType.values()).map(TaskType::specClass).collect(Collectors.toSet());
		Assertions.assertEquals(Set.of(TaskSpec.class.getPermittedSubclasses()), mapped);
		for (TaskType type : TaskType.values()) {
			Assertions.assertEquals(type, TaskType.ofTypeName(type.typeName()));
			Assertions.assertEquals(type.name(), TaskType.nameOf(type.typeName()));
			Assertions.assertEquals(type.typeName(), TaskType.typeNameOf(type.name()));
		}
		Assertions.assertEquals("TAKE_SNAPSHOT", TaskType.nameOf("TakeSnapshotTask"));
		Assertions.assertEquals("Unknown", TaskType.nameOf("Unknown"));
		Assertions.assertEquals("Unknown", TaskType.typeNameOf("Unknown"));
		Assertions.assertNull(TaskType.ofName("TakeSnapshotTask"));
		Assertions.assertNull(TaskType.ofName(null));
	}
}
