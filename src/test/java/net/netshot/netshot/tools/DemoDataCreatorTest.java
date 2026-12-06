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
package net.netshot.netshot.tools;

import org.jooq.exception.DataAccessException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.boot.Wiring;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.testing.DatabaseTest;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestWiring;

@DatabaseTest
@DisplayName("Demo data creator")
class DemoDataCreatorTest {

	@AfterEach
	void cleanUp() {
		TestDevices.deleteAll();
	}

	private static DemoDataCreator creator() {
		Wiring wiring = TestWiring.get();
		return new DemoDataCreator(wiring.core().transactions(), wiring.core().dynamicGroups(), wiring.core().repositories());
	}

	@Test
	@DisplayName("Fails (so the command exits with an error) when the database already has a domain")
	void existingData() {
		TestDevices.addDomain("Existing", "Domain already in the database");
		IllegalStateException e = Assertions.assertThrows(IllegalStateException.class, () -> creator().createData(false));
		Assertions.assertEquals("Data already exist in the DB (domain found): use --force to add the demo data anyway", e.getMessage());
	}

	@Test
	@DisplayName("Forced, goes on despite the existing domains, and creates nothing if a demo name is taken")
	void forcedWithTakenName() {
		// The first demo domain is named "Domain 1": the creation goes past the check of the existing data, then fails
		TestDevices.addDomain("Domain 1", "Domain already in the database");
		Assertions.assertThrows(DataAccessException.class, () -> creator().createData(true));
		Wiring wiring = TestWiring.get();
		Assertions.assertEquals(1L, (long) wiring.core().transactions().read(dsl -> wiring.core().repositories().domain().count(dsl, ListQuery.ALL)),
			"Nothing is created (one transaction)");
		Assertions.assertEquals(0L, (long) wiring.core().transactions().read(dsl -> wiring.core().repositories().group().count(dsl, ListQuery.ALL)));
	}
}
