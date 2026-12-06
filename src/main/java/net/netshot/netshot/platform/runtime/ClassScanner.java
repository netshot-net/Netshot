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

import java.io.IOException;
import java.io.InputStream;
import java.lang.annotation.Annotation;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.classfile.Attributes;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.FieldModel;
import java.lang.reflect.AccessFlag;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Predicate;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

/**
 * Finds the classes of a package from their bytecode (JDK class-file API), without loading the classes which don't
 * match: used where the code is discovered rather than listed (the classes declaring configuration settings, the
 * components of the REST API).
 *
 * <p>Only the classpath entry of a given class is scanned (its JAR file or its class directory): neither the
 * libraries, nor the test classes when the tests run.</p>
 */
public final class ClassScanner {

	/** Suffix of the class files. */
	private static final String CLASS_SUFFIX = ".class";

	private ClassScanner() {
	}

	/**
	 * Finds the classes of a package (and of its subpackages) which match a filter, and loads them.
	 *
	 * @param anchor a class of the classpath entry to scan
	 * @param packageName the package to scan
	 * @param filter the filter, on the parsed class files
	 * @param initialize whether to initialize the loaded classes (run their static initializers)
	 * @return the matching classes, in the order of their names
	 * @throws IllegalStateException if the classes can't be scanned or loaded
	 */
	public static List<Class<?>> scan(Class<?> anchor, String packageName, Predicate<ClassModel> filter, boolean initialize) {
		Path root = classpathEntry(anchor);
		String prefix = packageName.replace('.', '/') + "/";
		Set<String> classNames = new TreeSet<>();
		try {
			if (Files.isDirectory(root)) {
				Path directory = root.resolve(prefix);
				if (Files.isDirectory(directory)) {
					try (Stream<Path> files = Files.walk(directory)) {
						Iterator<Path> it = files.iterator();
						while (it.hasNext()) {
							Path file = it.next();
							if (file.toString().endsWith(CLASS_SUFFIX)) {
								addIfMatching(Files.readAllBytes(file), filter, classNames);
							}
						}
					}
				}
			}
			else {
				try (JarFile jar = new JarFile(root.toFile())) {
					Enumeration<JarEntry> entries = jar.entries();
					while (entries.hasMoreElements()) {
						JarEntry entry = entries.nextElement();
						if (entry.getName().startsWith(prefix) && entry.getName().endsWith(CLASS_SUFFIX)) {
							try (InputStream input = jar.getInputStream(entry)) {
								addIfMatching(input.readAllBytes(), filter, classNames);
							}
						}
					}
				}
			}
		}
		catch (IOException | IllegalArgumentException e) {
			throw new IllegalStateException("Unable to scan the classes of %s".formatted(root), e);
		}
		List<Class<?>> classes = new ArrayList<>();
		for (String className : classNames) {
			try {
				classes.add(Class.forName(className, initialize, anchor.getClassLoader()));
			}
			catch (ClassNotFoundException e) {
				throw new IllegalStateException("Unable to load the class %s".formatted(className), e);
			}
		}
		return classes;
	}

	/**
	 * Filter of the classes having a {@code static final} field of a type (exactly this type).
	 *
	 * @param type the type of the field
	 * @return the filter
	 */
	public static Predicate<ClassModel> withStaticFinalField(Class<?> type) {
		String descriptor = type.descriptorString();
		return model -> {
			for (FieldModel field : model.fields()) {
				if (field.fieldType().equalsString(descriptor)
						&& field.flags().has(AccessFlag.STATIC) && field.flags().has(AccessFlag.FINAL)) {
					return true;
				}
			}
			return false;
		};
	}

	/**
	 * Filter of the classes annotated with an annotation (directly, not inherited).
	 *
	 * @param annotation the annotation, retained at runtime
	 * @return the filter
	 * @throws IllegalArgumentException if the annotation isn't retained at runtime
	 */
	public static Predicate<ClassModel> annotatedWith(Class<? extends Annotation> annotation) {
		Retention retention = annotation.getAnnotation(Retention.class);
		if (retention == null || retention.value() != RetentionPolicy.RUNTIME) {
			throw new IllegalArgumentException("Annotation %s isn't retained at runtime".formatted(annotation.getName()));
		}
		String descriptor = annotation.descriptorString();
		return model -> model.findAttribute(Attributes.runtimeVisibleAnnotations())
			.map(attribute -> attribute.annotations().stream().anyMatch(a -> a.className().equalsString(descriptor)))
			.orElse(false);
	}

	/**
	 * Gets the classpath entry of a class: its JAR file or its class directory.
	 *
	 * @param anchor the class
	 * @return the path of the entry
	 */
	private static Path classpathEntry(Class<?> anchor) {
		CodeSource source = anchor.getProtectionDomain().getCodeSource();
		if (source == null) {
			throw new IllegalStateException("Unable to find the classpath entry of %s".formatted(anchor.getName()));
		}
		try {
			return Path.of(source.getLocation().toURI());
		}
		catch (URISyntaxException | IllegalArgumentException e) {
			throw new IllegalStateException("Invalid classpath entry of %s: %s".formatted(anchor.getName(), source.getLocation()), e);
		}
	}

	/**
	 * Adds the name of a class to a set if it matches a filter.
	 *
	 * @param bytecode the content of the class file
	 * @param filter the filter
	 * @param classNames the names of the matching classes
	 */
	private static void addIfMatching(byte[] bytecode, Predicate<ClassModel> filter, Set<String> classNames) {
		ClassModel model = ClassFile.of().parse(bytecode);
		if (filter.test(model)) {
			classNames.add(model.thisClass().asInternalName().replace('/', '.'));
		}
	}
}
