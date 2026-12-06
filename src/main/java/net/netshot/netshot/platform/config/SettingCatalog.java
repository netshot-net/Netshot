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

import java.io.IOException;
import java.io.InputStream;
import java.lang.classfile.ClassFile;
import java.lang.classfile.ClassModel;
import java.lang.classfile.FieldModel;
import java.lang.reflect.AccessFlag;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.CodeSource;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Enumeration;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.jar.JarEntry;
import java.util.jar.JarFile;
import java.util.stream.Stream;

import lombok.extern.slf4j.Slf4j;

/**
 * The known configuration settings, collected from the {@code static final} {@link Setting} fields
 * of the classes declaring them.
 *
 * <p>Used to check a configuration: the secret files to read, the items which don't match any setting
 * (likely typos), the changed settings which need a restart.</p>
 */
@Slf4j
public final class SettingCatalog {

	/** Empty catalog: nothing is checked. */
	public static final SettingCatalog EMPTY = new SettingCatalog(List.of());

	/** Prefix of the configuration items. */
	private static final String KEY_PREFIX = "netshot.";

	/** Type descriptor of a setting field. */
	private static final String SETTING_DESCRIPTOR = Setting.class.descriptorString();

	/** Suffix of the class files. */
	private static final String CLASS_SUFFIX = ".class";

	/** Suffix of the item giving the file of a secret. */
	private static final String FILE_SUFFIX = ".file";

	/** The settings. */
	private final List<Setting<?>> settings;

	private SettingCatalog(Collection<Setting<?>> settings) {
		this.settings = List.copyOf(settings);
	}

	/**
	 * Creates a catalog from settings.
	 *
	 * @param settings the settings
	 * @return the catalog
	 */
	public static SettingCatalog of(Collection<Setting<?>> settings) {
		return new SettingCatalog(settings);
	}

	/**
	 * Creates a catalog from the {@code static final} {@link Setting} fields of the given classes
	 * (and of their nested classes).
	 *
	 * @param classes the classes declaring the settings
	 * @return the catalog
	 */
	public static SettingCatalog fromClasses(Collection<Class<?>> classes) {
		List<Setting<?>> settings = new ArrayList<>();
		for (Class<?> declaring : classes) {
			settings.addAll(declaredSettings(declaring));
		}
		return new SettingCatalog(settings);
	}

	/**
	 * Creates a catalog from the {@code static final} {@link Setting} fields found in a package (and its subpackages),
	 * in the classpath entry of a class only (its JAR file or class directory: not the test classes, nor the
	 * libraries). The classes are found from their bytecode (JDK class-file API): only the ones declaring settings are
	 * loaded (and initialized), in the order of their names.
	 *
	 * @param anchor a class of the classpath entry to scan
	 * @param packageName the package to scan
	 * @return the catalog
	 * @throws IllegalStateException if the classes can't be scanned, or no setting is found
	 */
	public static SettingCatalog scan(Class<?> anchor, String packageName) {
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
								addIfDeclaringSettings(Files.readAllBytes(file), classNames);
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
								addIfDeclaringSettings(input.readAllBytes(), classNames);
							}
						}
					}
				}
			}
		}
		catch (IOException | IllegalArgumentException e) {
			throw new IllegalStateException("Unable to scan the classes of %s".formatted(root), e);
		}
		List<Setting<?>> settings = new ArrayList<>();
		for (String className : classNames) {
			try {
				settings.addAll(ownSettings(Class.forName(className, true, anchor.getClassLoader())));
			}
			catch (ClassNotFoundException e) {
				throw new IllegalStateException("Unable to load the class %s declaring settings".formatted(className), e);
			}
		}
		if (settings.isEmpty()) {
			throw new IllegalStateException("No setting found in package %s of %s".formatted(packageName, root));
		}
		return new SettingCatalog(settings);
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
	 * Adds the name of a class to a set if the class has a {@code static final} field of type {@link Setting}.
	 *
	 * @param bytecode the content of the class file
	 * @param classNames the names of the classes declaring settings
	 */
	private static void addIfDeclaringSettings(byte[] bytecode, Set<String> classNames) {
		ClassModel model = ClassFile.of().parse(bytecode);
		for (FieldModel field : model.fields()) {
			if (field.fieldType().equalsString(SETTING_DESCRIPTOR)
					&& field.flags().has(AccessFlag.STATIC) && field.flags().has(AccessFlag.FINAL)) {
				classNames.add(model.thisClass().asInternalName().replace('/', '.'));
				return;
			}
		}
	}

	/**
	 * Gets the settings declared by the {@code static final} {@link Setting} fields of a class
	 * and of its nested classes.
	 *
	 * @param declaring the class
	 * @return the settings
	 */
	public static List<Setting<?>> declaredSettings(Class<?> declaring) {
		List<Setting<?>> settings = new ArrayList<>();
		for (Class<?> nested : declaring.getDeclaredClasses()) {
			settings.addAll(declaredSettings(nested));
		}
		settings.addAll(ownSettings(declaring));
		return settings;
	}

	/**
	 * Gets the settings declared by the {@code static final} {@link Setting} fields of a class (not of its nested
	 * classes).
	 *
	 * @param declaring the class
	 * @return the settings
	 */
	private static List<Setting<?>> ownSettings(Class<?> declaring) {
		List<Setting<?>> settings = new ArrayList<>();
		for (Field field : declaring.getDeclaredFields()) {
			int modifiers = field.getModifiers();
			if (Setting.class.equals(field.getType()) && Modifier.isStatic(modifiers) && Modifier.isFinal(modifiers)) {
				try {
					field.setAccessible(true);
					settings.add((Setting<?>) Objects.requireNonNull(field.get(null)));
				}
				catch (IllegalAccessException e) {
					throw new IllegalStateException("Unable to read setting field %s".formatted(field), e);
				}
			}
		}
		return settings;
	}

	/**
	 * Gets the settings.
	 *
	 * @return the settings
	 */
	public List<Setting<?>> settings() {
		return this.settings;
	}

	/**
	 * Finds the setting matching a key.
	 *
	 * @param key the key
	 * @return the setting, null if none
	 */
	public Setting<?> find(String key) {
		for (Setting<?> setting : this.settings) {
			if (setting.matches(key)) {
				return setting;
			}
		}
		return null;
	}

	/**
	 * Converts the name of an environment variable to the key of a configuration item.
	 *
	 * @param name the name of the variable, e.g. {@code NETSHOT_LOG_FILE}
	 * @return the key, e.g. {@code netshot.log.file}
	 */
	private static String keyOfEnvironmentName(String name) {
		return name.toLowerCase().replace('_', '.');
	}

	/**
	 * Gets the keys of the configuration items set in a configuration (file and environment), with the
	 * keys of the secret files ({@code <key>.file}) as is.
	 *
	 * @param config the configuration
	 * @return the keys
	 */
	private static Set<String> configuredKeys(Config config) {
		Set<String> keys = new TreeSet<>(config.fileKeys());
		for (String name : config.environmentNames(Config.environmentName(KEY_PREFIX))) {
			keys.add(keyOfEnvironmentName(name));
		}
		return keys;
	}

	/**
	 * Gets the keys of the secret items of a configuration whose value comes from a secret file.
	 *
	 * @param config the configuration
	 * @return the keys of the secrets
	 */
	Set<String> secretKeys(Config config) {
		Set<String> keys = new TreeSet<>();
		for (String key : configuredKeys(config)) {
			if (key.endsWith(FILE_SUFFIX)) {
				String secretKey = key.substring(0, key.length() - FILE_SUFFIX.length());
				Setting<?> setting = this.find(secretKey);
				if (setting != null && setting.isSecret()) {
					keys.add(secretKey);
				}
			}
		}
		return keys;
	}

	/**
	 * Gets the keys of the items of a configuration which don't match any known setting.
	 *
	 * @param config the configuration
	 * @return the unknown keys
	 */
	public Set<String> unknownKeys(Config config) {
		Set<String> unknown = new TreeSet<>();
		if (this.settings.isEmpty()) {
			return unknown;
		}
		for (String key : configuredKeys(config)) {
			if (!key.startsWith(KEY_PREFIX) || this.find(key) != null || this.isLegacyEnvironmentKey(key)) {
				continue;
			}
			if (key.endsWith(FILE_SUFFIX)) {
				Setting<?> setting = this.find(key.substring(0, key.length() - FILE_SUFFIX.length()));
				if (setting != null && setting.isSecret()) {
					continue;
				}
			}
			unknown.add(key);
		}
		return unknown;
	}

	/**
	 * Whether a key converted from the name of an environment variable is the legacy key of a setting
	 * (or of its secret file): the conversion turns {@code NETSHOT_DB_DRIVER_CLASS} into {@code netshot.db.driver.class},
	 * not {@code netshot.db.driver_class}.
	 *
	 * @param key the key converted from the name of an environment variable
	 * @return true if it's a legacy key
	 */
	private boolean isLegacyEnvironmentKey(String key) {
		for (Setting<?> setting : this.settings) {
			if (setting.alias() != null) {
				String legacyKey = keyOfEnvironmentName(Config.environmentName(setting.alias()));
				if (key.equals(legacyKey) || (setting.isSecret() && key.equals(legacyKey + FILE_SUFFIX))) {
					return true;
				}
			}
		}
		return false;
	}

	/**
	 * Gets the legacy keys set in a configuration (file or environment), with the key of their setting.
	 *
	 * @param config the configuration
	 * @return the key of the setting, by legacy key
	 */
	public Map<String, String> legacyKeys(Config config) {
		Map<String, String> keys = new TreeMap<>();
		for (Setting<?> setting : this.settings) {
			String alias = setting.alias();
			if (alias != null && (isLegacySet(config, alias, setting.key())
				|| (setting.isSecret() && isLegacySet(config, alias + FILE_SUFFIX, setting.key() + FILE_SUFFIX)))) {
				keys.put(alias, setting.key());
			}
		}
		return keys;
	}

	/**
	 * Whether a legacy key is set under its own name: in the file, or as an environment variable which isn't the one of
	 * the current key (a legacy key which differs only by case, e.g. {@code netshot.db.encryptionPassword}, has the
	 * environment variable of the current key).
	 *
	 * @param config the configuration
	 * @param legacyKey the legacy key
	 * @param key the current key
	 * @return true if the legacy key is set
	 */
	private static boolean isLegacySet(Config config, String legacyKey, String key) {
		if (config.getFromFile(legacyKey) != null) {
			return true;
		}
		return !Config.environmentName(legacyKey).equals(Config.environmentName(key)) && config.getFromEnvironment(legacyKey) != null;
	}

	/**
	 * Logs a warning for each legacy key set in the configuration.
	 *
	 * @param config the configuration
	 */
	public void warnLegacyItems(Config config) {
		this.legacyKeys(config).forEach((legacyKey, key) ->
			log.warn("Configuration item '{}' (or environment variable {}) is deprecated, use '{}' ({}) instead.",
				legacyKey, Config.environmentName(legacyKey), key, Config.environmentName(key)));
	}

	/**
	 * Logs a warning for each item of the configuration which doesn't match any known setting.
	 *
	 * @param config the configuration
	 */
	public void warnUnknownItems(Config config) {
		for (String key : this.unknownKeys(config)) {
			log.warn("Unknown configuration item '{}' (or environment variable {}): it is ignored, check its name.",
				key, Config.environmentName(key));
		}
	}

	/**
	 * Gets the keys of the settings which need a restart and are changed between two configurations.
	 *
	 * @param previous the previous configuration
	 * @param next the new configuration
	 * @return the keys of the changed settings
	 */
	public Set<String> changedRestartKeys(Config previous, Config next) {
		Set<String> keys = new TreeSet<>(configuredKeys(previous));
		keys.addAll(configuredKeys(next));
		Set<String> changed = new TreeSet<>();
		for (String key : keys) {
			String settingKey = key;
			Setting<?> setting = this.find(key);
			if (setting == null && key.endsWith(FILE_SUFFIX)) {
				settingKey = key.substring(0, key.length() - FILE_SUFFIX.length());
				setting = this.find(settingKey);
			}
			if (setting != null && setting.reload() == Setting.Reload.RESTART
					&& !Objects.equals(previous.get(key), next.get(key))) {
				changed.add(settingKey);
			}
		}
		return changed;
	}

	/**
	 * Logs a warning for each setting which needs a restart and is changed between two configurations.
	 *
	 * @param previous the previous configuration
	 * @param next the new configuration
	 */
	void warnRestartChanges(Config previous, Config next) {
		for (String key : this.changedRestartKeys(previous, next)) {
			log.warn("Configuration item '{}' was changed: the change will only be applied at the next start of Netshot.", key);
		}
	}
}
