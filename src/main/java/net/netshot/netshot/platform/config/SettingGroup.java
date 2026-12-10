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

import java.util.ArrayList;
import java.util.List;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.regex.Pattern;

/**
 * The items of a numbered list, e.g. the RADIUS servers: a group has a root path ({@code netshot.aaa.radius}), and
 * its settings are attributes of the items, relative to the root path and the number of the item
 * ({@code netshot.aaa.radius1.ip}, {@code netshot.aaa.radius1.secret}, {@code netshot.aaa.radius3.ip}...).
 *
 * <p>An item is defined by its anchor attribute (e.g. the IP address of a server): the other settings of an item whose
 * anchor isn't set, or is blank, are ignored (and reported, see {@link SettingCatalog#warnIncompleteItems(Config)}).
 * A blank anchor alone disables an item, silently. The numbers of the items don't need to follow each other,
 * they only give the order of the items, and they aren't limited.</p>
 *
 * <p>Declared in a {@code static final} field, before the {@code static final} {@link Setting} fields of its
 * attributes (the {@link SettingCatalog} finds the group through them, see {@link Setting#group()}), e.g.</p>
 * <pre>
 * static final SettingGroup SERVER = SettingGroup.of("netshot.aaa.radius", "ip");
 * static final Setting&lt;String&gt; IP = SERVER.text("ip").live();
 * static final Setting&lt;String&gt; SECRET = SERVER.text("secret").secret().live();
 * </pre>
 * <p>then read with {@code for (int id : SERVER.indices(config)) { config.get(IP.at(id)) ... }}.</p>
 */
public final class SettingGroup {

	/** A root path: lower case words separated by dots, ending with a letter (followed by the number of the item). */
	private static final Pattern ROOT = Pattern.compile("[a-z0-9]+(\\.[a-z0-9]+)*(?<=[a-z])");

	/** An attribute name: lower case words separated by dots. */
	private static final Pattern ATTRIBUTE = Pattern.compile("[a-z0-9]+(\\.[a-z0-9]+)*");

	/** The root path of the group, e.g. {@code netshot.aaa.radius}. */
	private final String root;

	/** The name of the anchor attribute, which defines an item, e.g. {@code ip}. */
	private final String anchorName;

	/** The settings of the attributes, in their declaration order. */
	private final List<Setting<?>> settings = new ArrayList<>();

	private SettingGroup(String root, String anchorName) {
		this.root = root;
		this.anchorName = anchorName;
	}

	/**
	 * Declares a group.
	 *
	 * @param root the root path of the items, e.g. {@code netshot.aaa.radius} for {@code netshot.aaa.radius1.ip}
	 * @param anchorName the name of the attribute which defines an item, e.g. {@code ip}; it's declared like the other
	 *     attributes, without default value
	 * @return the group
	 * @throws IllegalArgumentException if the root path or the anchor name isn't valid
	 */
	public static SettingGroup of(String root, String anchorName) {
		if (!ROOT.matcher(root).matches()) {
			throw new IllegalArgumentException("Invalid root path '%s' of a setting group".formatted(root));
		}
		if (!ATTRIBUTE.matcher(anchorName).matches()) {
			throw new IllegalArgumentException("Invalid anchor attribute name '%s' of setting group %s".formatted(anchorName, root));
		}
		return new SettingGroup(root, anchorName);
	}

	/**
	 * Gets the template key of an attribute.
	 *
	 * @param name the name of the attribute, e.g. {@code ip}
	 * @return the template key, e.g. {@code netshot.aaa.radiusN.ip}
	 * @throws IllegalArgumentException if the name isn't valid, or ends like the key of a secret file ({@code .file})
	 */
	private String key(String name) {
		if (!ATTRIBUTE.matcher(name).matches() || ("." + name).endsWith(Config.FILE_SUFFIX)) {
			throw new IllegalArgumentException("Invalid attribute name '%s' of setting group %s".formatted(name, this.root));
		}
		return this.root + "N." + name;
	}

	/**
	 * Starts the declaration of a text attribute.
	 *
	 * @param name the name of the attribute, relative to the item, e.g. {@code ip}
	 * @return the builder
	 */
	public Setting.Builder<String> text(String name) {
		return Setting.text(this.key(name)).group(this);
	}

	/**
	 * Starts the declaration of a boolean attribute.
	 *
	 * @param name the name of the attribute, relative to the item
	 * @return the builder
	 */
	public Setting.Builder<Boolean> bool(String name) {
		return Setting.bool(this.key(name)).group(this);
	}

	/**
	 * Starts the declaration of an integer attribute.
	 *
	 * @param name the name of the attribute, relative to the item, e.g. {@code port}
	 * @return the builder
	 */
	public Setting.Builder<Integer> integer(String name) {
		return Setting.integer(this.key(name)).group(this);
	}

	/**
	 * Starts the declaration of a long integer attribute.
	 *
	 * @param name the name of the attribute, relative to the item
	 * @return the builder
	 */
	public Setting.Builder<Long> longInteger(String name) {
		return Setting.longInteger(this.key(name)).group(this);
	}

	/**
	 * Starts the declaration of a list attribute, see {@link Setting#list(String, String)}.
	 *
	 * @param name the name of the attribute, relative to the item
	 * @param separator the separator, as a regular expression
	 * @return the builder
	 */
	public Setting.Builder<List<String>> list(String name, String separator) {
		return Setting.list(this.key(name), separator).group(this);
	}

	/**
	 * Starts the declaration of an attribute of another type, see {@link Setting#of(String, String, Function)}.
	 *
	 * @param <T> the type of the value
	 * @param name the name of the attribute, relative to the item
	 * @param typeName the name of the type, for the error messages
	 * @param parser parses the text value, throws an IllegalArgumentException if the value is invalid
	 * @return the builder
	 */
	public <T> Setting.Builder<T> of(String name, String typeName, Function<String, T> parser) {
		return Setting.of(this.key(name), typeName, parser).group(this);
	}

	/**
	 * Registers the setting of an attribute, when it's built.
	 *
	 * @param setting the setting
	 * @throws IllegalArgumentException if the anchor attribute has a default value, the attribute has a legacy key (not
	 *     looked for in the items) or is declared twice
	 */
	synchronized void register(Setting<?> setting) {
		if (setting.alias() != null) {
			throw new IllegalArgumentException("The setting %s of a group can't have a legacy key".formatted(setting.key()));
		}
		if (setting.key().equals(this.key(this.anchorName)) && setting.defaultValue() != null) {
			throw new IllegalArgumentException("The anchor setting %s of a group can't have a default value".formatted(setting.key()));
		}
		for (Setting<?> other : this.settings) {
			if (other.key().equals(setting.key())) {
				throw new IllegalArgumentException("Setting %s is declared twice in its group".formatted(setting.key()));
			}
		}
		this.settings.add(setting);
	}

	/**
	 * Gets the root path of the items.
	 *
	 * @return the root path, e.g. {@code netshot.aaa.radius}
	 */
	public String root() {
		return this.root;
	}

	/**
	 * Gets the root path of an item.
	 *
	 * @param index the number of the item
	 * @return the root path of the item, e.g. {@code netshot.aaa.radius2}
	 */
	public String root(int index) {
		return this.root + index;
	}

	/**
	 * Gets the setting of the anchor attribute, which defines an item.
	 *
	 * @return the anchor setting
	 * @throws IllegalStateException if the anchor attribute isn't declared
	 */
	public synchronized Setting<?> anchor() {
		String anchorKey = this.key(this.anchorName);
		for (Setting<?> setting : this.settings) {
			if (setting.key().equals(anchorKey)) {
				return setting;
			}
		}
		throw new IllegalStateException("The anchor attribute '%s' of setting group %s isn't declared".formatted(this.anchorName, this.root));
	}

	/**
	 * Gets the settings of the attributes.
	 *
	 * @return the settings, in their declaration order
	 */
	public synchronized List<Setting<?>> settings() {
		return List.copyOf(this.settings);
	}

	/**
	 * Gets the numbers of the items set in a configuration (file or environment): those whose anchor is set,
	 * and not blank.
	 *
	 * @param config the configuration
	 * @return the numbers, in ascending order
	 */
	public SortedSet<Integer> indices(Config config) {
		SortedSet<Integer> indices = new TreeSet<>();
		Setting<?> anchor = this.anchor();
		for (String value : anchor.placeholderValues(config)) {
			int index = Integer.parseInt(value);
			Object anchorValue = config.get(anchor.at(index));
			if (anchorValue != null && !anchorValue.toString().isBlank()) {
				indices.add(index);
			}
		}
		return indices;
	}

	/**
	 * Gets the numbers of the incomplete items of a configuration: those with an attribute other than the anchor set,
	 * but not their anchor (or a blank one). They're ignored. An item with a blank anchor and no other attribute set
	 * (a disabled item) isn't incomplete.
	 *
	 * @param config the configuration
	 * @return the numbers, in ascending order
	 */
	public SortedSet<Integer> incompleteIndices(Config config) {
		SortedSet<Integer> incomplete = new TreeSet<>();
		Setting<?> anchor = this.anchor();
		for (Setting<?> setting : this.settings()) {
			if (setting == anchor) {
				continue;
			}
			for (String value : setting.placeholderValues(config)) {
				incomplete.add(Integer.parseInt(value));
			}
		}
		incomplete.removeAll(this.indices(config));
		return incomplete;
	}

	@Override
	public String toString() {
		return this.root + "N.*";
	}
}
