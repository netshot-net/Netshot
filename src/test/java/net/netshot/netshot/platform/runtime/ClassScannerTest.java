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
package net.netshot.netshot.platform.runtime;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Class scanner")
class ClassScannerTest {

	@Retention(RetentionPolicy.RUNTIME)
	@interface Marker {
	}

	@Retention(RetentionPolicy.CLASS)
	@interface NotAtRuntime {
	}

	@Marker
	static final class Marked {
	}

	static final class WithField {
		static final ClassScannerTest FIELD = null;
	}

	static final class WithFieldsNotStaticFinal {
		static ClassScannerTest notFinal;
		final ClassScannerTest notStatic = null;
	}

	@Test
	@DisplayName("Finds the classes annotated with an annotation")
	void annotated() {
		Assertions.assertEquals(List.of(Marked.class),
			ClassScanner.scan(ClassScannerTest.class, ClassScannerTest.class.getPackageName(), ClassScanner.annotatedWith(Marker.class), false));
	}

	@Test
	@DisplayName("Finds the classes with a static final field of a type")
	void staticFinalField() {
		Assertions.assertEquals(List.of(WithField.class),
			ClassScanner.scan(ClassScannerTest.class, ClassScannerTest.class.getPackageName(),
				ClassScanner.withStaticFinalField(ClassScannerTest.class), false));
	}

	@Test
	@DisplayName("Scans only the classpath entry of the anchor class")
	void classpathEntryOnly() {
		Assertions.assertEquals(List.of(),
			ClassScanner.scan(ClassScanner.class, ClassScannerTest.class.getPackageName(), ClassScanner.annotatedWith(Marker.class), false));
	}

	@Test
	@DisplayName("Refuses an annotation not retained at runtime")
	void notRetainedAtRuntime() {
		Assertions.assertThrows(IllegalArgumentException.class, () -> ClassScanner.annotatedWith(NotAtRuntime.class));
	}
}
