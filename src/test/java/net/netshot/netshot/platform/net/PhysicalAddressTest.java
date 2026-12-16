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
package net.netshot.netshot.platform.net;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("MAC addresses")
class PhysicalAddressTest {

	@Test
	@DisplayName("The usual forms are read, and written in the same one")
	void parse() {
		for (String text : List.of("0011.2233.aabb", "0011-2233-AABB", "00:11:22:33:aa:bb", "00-11-22-33-AA-BB", "0:11:22:33:aa:bb")) {
			PhysicalAddress address = PhysicalAddress.of(text);
			Assertions.assertEquals(0x00112233AABBL, address.value(), text);
			Assertions.assertEquals("0011.2233.aabb", address.toString(), text);
		}
		Assertions.assertEquals("ffff.ffff.ffff", PhysicalAddress.of("ff:ff:ff:ff:ff:ff").toString());
		Assertions.assertEquals(PhysicalAddress.NONE, PhysicalAddress.of("0000.0000.0000"));
		for (String text : List.of("", "00112233aabb", "0011.2233", "00:11:22:33:aa", "00:11:22:33:aa:gg", "00:11:22:33:aa:bb:cc", " 0011.2233.aabb")) {
			Assertions.assertNull(PhysicalAddress.parse(text), text);
			Assertions.assertThrows(IllegalArgumentException.class, () -> PhysicalAddress.of(text), text);
		}
		Assertions.assertNull(PhysicalAddress.parse(null));
	}

	@Test
	@DisplayName("A value has 48 bits")
	void value() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> new PhysicalAddress(1L << 48));
		Assertions.assertThrows(IllegalArgumentException.class, () -> new PhysicalAddress(-1));
	}
}
