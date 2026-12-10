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
package net.netshot.netshot.boot;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.tngtech.archunit.core.domain.JavaClass;
import com.tngtech.archunit.core.domain.JavaClasses;
import com.tngtech.archunit.core.domain.JavaField;
import com.tngtech.archunit.core.domain.JavaModifier;
import com.tngtech.archunit.core.importer.ClassFileImporter;
import com.tngtech.archunit.core.importer.ImportOption;

import net.netshot.netshot.platform.config.Setting;
import net.netshot.netshot.platform.config.SettingCatalog;
import net.netshot.netshot.platform.config.SettingGroup;
import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Catalog of the configuration settings, scanned from the classes")
class SettingCatalogScanTest {

	private static final JavaClasses MAIN_CLASSES = new ClassFileImporter()
		.withImportOption(ImportOption.Predefined.DO_NOT_INCLUDE_TESTS)
		.importPackages("net.netshot.netshot");

	/**
	 * Gets the fields of type Setting of the main classes.
	 * @return the fields
	 */
	private static List<JavaField> settingFields() {
		List<JavaField> fields = new ArrayList<>();
		for (JavaClass javaClass : MAIN_CLASSES) {
			for (JavaField field : javaClass.getFields()) {
				if (field.getRawType().isEquivalentTo(Setting.class)) {
					fields.add(field);
				}
			}
		}
		return fields;
	}

	@Test
	@DisplayName("Settings are static final fields")
	void staticFinalFields() {
		List<String> notStaticFinal = new ArrayList<>();
		for (JavaField field : settingFields()) {
			if (!field.getModifiers().contains(JavaModifier.STATIC) || !field.getModifiers().contains(JavaModifier.FINAL)) {
				notStaticFinal.add(field.getFullName());
			}
		}
		Assertions.assertEquals(List.of(), notStaticFinal, "Settings must be declared as static final fields");
	}

	@Test
	@DisplayName("The scan finds every setting of the main classes")
	void scanFindsAllSettings() throws Exception {
		List<String> declared = new ArrayList<>();
		for (JavaField field : settingFields()) {
			Field reflected = field.reflect();
			reflected.setAccessible(true);
			declared.add(((Setting<?>) reflected.get(null)).key());
		}
		List<String> scanned = new ArrayList<>();
		for (Setting<?> setting : Bootstrap.settingCatalog().settings()) {
			scanned.add(setting.key());
		}
		declared.sort(null);
		scanned.sort(null);
		Assertions.assertEquals(declared, scanned);
	}

	@Test
	@DisplayName("The setting groups come with their settings, and their anchor is declared")
	void groups() {
		SettingCatalog catalog = Bootstrap.settingCatalog();
		Assertions.assertFalse(catalog.groups().isEmpty());
		for (SettingGroup group : catalog.groups()) {
			Assertions.assertTrue(catalog.settings().containsAll(group.settings()),
				"The settings of group %s are in the catalog".formatted(group));
			Assertions.assertDoesNotThrow(group::anchor, "The anchor of group %s is declared".formatted(group));
		}
	}

	@Test
	@DisplayName("Each setting key is declared once")
	void uniqueKeys() {
		Set<String> keys = new HashSet<>();
		Set<String> duplicates = new TreeSet<>();
		for (Setting<?> setting : Bootstrap.settingCatalog().settings()) {
			if (!keys.add(setting.key())) {
				duplicates.add(setting.key());
			}
			if (setting.alias() != null && !keys.add(setting.alias())) {
				duplicates.add(setting.alias());
			}
		}
		Assertions.assertEquals(Set.of(), duplicates);
	}
}
