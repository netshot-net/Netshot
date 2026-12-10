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
package net.netshot.netshot.platform.config;

import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Configuration setting groups (numbered lists)")
class SettingGroupTest {

	/** Group and settings declared as in the code, to build a catalog from this class. */
	static final class Declared {
		static final SettingGroup SERVER = SettingGroup.of("netshot.test.server", "host");
		static final Setting<String> HOST = SERVER.text("host").live();
		static final Setting<Integer> PORT = SERVER.integer("port").defaultValue(514).range(1, 65535).live();
		static final Setting<String> SECRET = SERVER.text("secret").secret().live();
	}

	private static Config config(Map<String, String> file, Map<String, String> environment) {
		Properties properties = new Properties();
		properties.putAll(file);
		return Config.of(properties, environment);
	}

	private static Config config(Map<String, String> file) {
		return config(file, Map.of());
	}

	@Test
	@DisplayName("The items are found by number, from the file and the environment, in ascending order, with gaps and without limit")
	void indices() {
		Assertions.assertEquals(Set.of(), Declared.SERVER.indices(config(Map.of())));
		Config config = config(Map.of(
			"netshot.test.server12.host", "h12",
			"netshot.test.server3.host", "h3",
			"netshot.test.server1.host", "h1"),
			Map.of("NETSHOT_TEST_SERVER7_HOST", "h7", "OTHER_TEST_SERVER8_HOST", "h8"));
		Assertions.assertEquals(List.of(1, 3, 7, 12), List.copyOf(Declared.SERVER.indices(config)));
		Assertions.assertEquals(Set.of(), Declared.SERVER.incompleteIndices(config));
	}

	@Test
	@DisplayName("An item without anchor, or with a blank one, is incomplete and ignored; a blank anchor alone disables an item")
	void incomplete() {
		Config config = config(Map.of(
			"netshot.test.server1.host", "h1",
			"netshot.test.server2.port", "1514",
			"netshot.test.server3.host", "  ",
			"netshot.test.server3.port", "1514",
			"netshot.test.server4.secret.file", "/nowhere",
			"netshot.test.server6.host", ""),
			Map.of("NETSHOT_TEST_SERVER5_SECRET", "s5", "NETSHOT_TEST_SERVER7_HOST", " "));
		Assertions.assertEquals(List.of(1), List.copyOf(Declared.SERVER.indices(config)));
		Assertions.assertEquals(List.of(2, 3, 4, 5), List.copyOf(Declared.SERVER.incompleteIndices(config)));

		SettingCatalog catalog = SettingCatalog.fromClasses(List.of(Declared.class));
		Assertions.assertEquals(List.of(Declared.SERVER), catalog.groups());
		Assertions.assertEquals(Map.of(
			"netshot.test.server2", "netshot.test.server2.host",
			"netshot.test.server3", "netshot.test.server3.host",
			"netshot.test.server4", "netshot.test.server4.host",
			"netshot.test.server5", "netshot.test.server5.host"), catalog.incompleteItems(config));
		Assertions.assertEquals(Set.of(), catalog.unknownKeys(config), "Incomplete items aren't unknown");
	}

	@Test
	@DisplayName("A number with a leading zero isn't an item number (it's an unknown item)")
	void leadingZero() {
		Config config = config(Map.of("netshot.test.server01.host", "h1", "netshot.test.server0.host", "h0"));
		Assertions.assertEquals(Set.of(), Declared.SERVER.indices(config));
		Assertions.assertEquals(Set.of(), Declared.SERVER.incompleteIndices(config));
		Assertions.assertEquals(Set.of("netshot.test.server01.host", "netshot.test.server0.host"),
			SettingCatalog.fromClasses(List.of(Declared.class)).unknownKeys(config));
	}

	@Test
	@DisplayName("The attributes are declared relative to the root path; the declaration is checked")
	void declaration() {
		Assertions.assertEquals("netshot.test.server", Declared.SERVER.root());
		Assertions.assertEquals("netshot.test.server2", Declared.SERVER.root(2));
		Assertions.assertEquals("netshot.test.serverN.host", Declared.HOST.key());
		Assertions.assertEquals("netshot.test.server2.port", Declared.PORT.at(2).key());
		Assertions.assertTrue(Declared.SECRET.isSecret());
		Assertions.assertEquals(Declared.HOST, Declared.SERVER.anchor());
		Assertions.assertEquals(List.of(Declared.HOST, Declared.PORT, Declared.SECRET), Declared.SERVER.settings());
		Assertions.assertEquals(Declared.SERVER, Declared.HOST.group());
		Assertions.assertNull(Declared.HOST.at(1).group(), "An actual setting has no group");
		Assertions.assertNull(Setting.text("netshot.test.plain").live().group());

		Assertions.assertThrows(IllegalArgumentException.class, () -> SettingGroup.of("netshot.test.server1", "host"), "Root ending with a digit");
		Assertions.assertThrows(IllegalArgumentException.class, () -> SettingGroup.of("netshot.test.server.", "host"), "Root ending with a dot");
		Assertions.assertThrows(IllegalArgumentException.class, () -> SettingGroup.of("netshot.test.server", ".host"), "Invalid anchor name");
		SettingGroup group = SettingGroup.of("netshot.test.other", "host");
		Assertions.assertThrows(IllegalArgumentException.class, () -> group.text("Port"), "Invalid attribute name");
		Assertions.assertThrows(IllegalArgumentException.class, () -> group.text("file"), "Key of a secret file");
		Assertions.assertThrows(IllegalArgumentException.class, () -> group.text("key.file"), "Key of a secret file");
		Assertions.assertThrows(IllegalArgumentException.class, () -> group.integer("oldport").alias("netshot.test.oldport").live(),
			"Legacy key");
		Assertions.assertThrows(IllegalStateException.class, group::anchor, "Anchor not declared yet");
		Assertions.assertThrows(IllegalArgumentException.class, () -> group.text("host").defaultValue("h").live(), "Anchor with a default value");
		group.integer("port").live();
		Assertions.assertThrows(IllegalArgumentException.class, () -> group.integer("port").live(), "Attribute declared twice");
	}
}
