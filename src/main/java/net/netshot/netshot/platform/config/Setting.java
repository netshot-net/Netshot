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
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Function;
import java.util.function.UnaryOperator;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import lombok.extern.slf4j.Slf4j;

/**
 * The declaration of a configuration setting: its key, type, default value, acceptable range, whether it's
 * a secret (which can be read from a file) and when a change is applied.
 *
 * <p>Declared once, in a {@code static final} field of the class using it, e.g.
 * {@code Setting.integer("netshot.syslog.port").defaultValue(514).range(1, 65535).restart()},
 * then read with {@link Config#get(Setting)}. An invalid value is logged and replaced by the default value.</p>
 *
 * <p>A template setting has a placeholder in its key: {@code N} for a number ({@code netshot.aaa.radiusN.ip})
 * or {@code <Name>} for any text ({@code netshot.log.class.<ClassName>}); {@link #at(Object)} gives the
 * actual setting, {@link #placeholderValues(Config)} the values of the placeholder set in a configuration.
 * The settings of the items of a numbered list ({@code netshot.aaa.radiusN.*}) are declared from a {@link SettingGroup}.</p>
 *
 * @param <T> the type of the value
 */
@Slf4j
public final class Setting<T> {

	/** When a change of the setting is applied. */
	public enum Reload {
		/** On a configuration reload (HUP signal). */
		LIVE,
		/** At the next start of Netshot only. */
		RESTART,
	}

	/** Placeholder in the key of a template setting. */
	private static final Pattern PLACEHOLDER = Pattern.compile("(?<=[a-z0-9])N(?=[.a-z]|$)|<[A-Za-z]+>");

	/** A number in an actual key: no leading zero, at most 9 digits (an int). */
	private static final String NUMBER = "[1-9][0-9]{0,8}";

	/** The key. */
	private final String key;

	/** The pattern of the actual keys of a template, with a group by placeholder (null if not a template). */
	private final Pattern keyPattern;

	/** Whether the key of the template has a single placeholder. */
	private final boolean singlePlaceholder;

	/** Whether the key of the template has a single placeholder, a number one ({@code N}). */
	private final boolean numbered;

	/** The name of the type, for the error messages. */
	private final String typeName;

	/** Parses the text value (throws IllegalArgumentException if invalid). */
	private final Function<String, T> parser;

	/** The default value (null for none). */
	private final T defaultValue;

	/** The minimum value (null for none). */
	private final Comparable<T> min;

	/** The maximum value (null for none). */
	private final Comparable<T> max;

	/** Whether the setting is a secret. */
	private final boolean secret;

	/** The legacy key, read if the setting isn't set (null for none). */
	private final String alias;

	/** Converts the value of the legacy key to the value of the setting (e.g. inverts a boolean). */
	private final UnaryOperator<T> aliasConversion;

	/** When a change of the setting is applied. */
	private final Reload reload;

	/** The group of the template, for an attribute of the items of a numbered list (null for none). */
	private final SettingGroup group;

	private Setting(Builder<T> builder, String key, Reload reload) {
		this(builder, key, reload, true);
	}

	/**
	 * Creates a setting.
	 *
	 * @param builder the builder
	 * @param key the key
	 * @param reload when a change is applied
	 * @param template false for an actual setting of a template with a single placeholder (see {@link #at(Object)}),
	 *     whose key isn't checked for placeholders (a value may look like one, e.g. {@code MyNode})
	 */
	private Setting(Builder<T> builder, String key, Reload reload, boolean template) {
		this.key = key;
		this.typeName = builder.typeName;
		this.parser = builder.parser;
		this.defaultValue = builder.defaultValue;
		this.min = builder.min;
		this.max = builder.max;
		this.secret = builder.secret;
		this.alias = builder.alias;
		this.aliasConversion = builder.aliasConversion;
		this.reload = reload;
		this.keyPattern = template ? keyPattern(key) : null;
		this.singlePlaceholder = this.keyPattern != null && this.keyPattern.matcher("").groupCount() == 1;
		this.numbered = this.singlePlaceholder && key.indexOf('<') < 0;
		this.group = builder.group;
	}

	/**
	 * Builds the pattern of the actual keys of a template.
	 *
	 * @param key the key of the setting
	 * @return the pattern, with a group by placeholder, null if the key has no placeholder
	 */
	private static Pattern keyPattern(String key) {
		Matcher matcher = PLACEHOLDER.matcher(key);
		StringBuilder regex = new StringBuilder();
		int last = 0;
		while (matcher.find()) {
			regex.append(Pattern.quote(key.substring(last, matcher.start())));
			regex.append(matcher.group().equals("N") ? "(" + NUMBER + ")" : "(.+)");
			last = matcher.end();
		}
		if (last == 0) {
			return null;
		}
		regex.append(Pattern.quote(key.substring(last)));
		return Pattern.compile(regex.toString());
	}

	/**
	 * Starts the declaration of a text setting.
	 *
	 * @param key the key
	 * @return the builder
	 */
	public static Builder<String> text(String key) {
		return new Builder<>(key, "text", Function.identity());
	}

	/**
	 * Starts the declaration of a boolean setting ({@code true} or {@code false}).
	 *
	 * @param key the key
	 * @return the builder
	 */
	public static Builder<Boolean> bool(String key) {
		return new Builder<>(key, "boolean", value -> {
			if ("true".equals(value)) {
				return true;
			}
			if ("false".equals(value)) {
				return false;
			}
			throw new IllegalArgumentException("Not a boolean");
		});
	}

	/**
	 * Starts the declaration of an integer setting.
	 *
	 * @param key the key
	 * @return the builder
	 */
	public static Builder<Integer> integer(String key) {
		return new Builder<>(key, "integer", Integer::valueOf);
	}

	/**
	 * Starts the declaration of a long integer setting.
	 *
	 * @param key the key
	 * @return the builder
	 */
	public static Builder<Long> longInteger(String key) {
		return new Builder<>(key, "long", Long::valueOf);
	}

	/**
	 * Starts the declaration of a list setting: the items are separated by the given pattern,
	 * empty items are ignored.
	 *
	 * @param key the key
	 * @param separator the separator, as a regular expression, e.g. {@code ", *"}
	 * @return the builder
	 */
	public static Builder<List<String>> list(String key, String separator) {
		Pattern pattern = Pattern.compile(separator);
		return new Builder<>(key, "list", value -> {
			List<String> items = new ArrayList<>();
			for (String item : pattern.split(value)) {
				if (!item.isEmpty()) {
					items.add(item);
				}
			}
			return List.copyOf(items);
		});
	}

	/**
	 * Starts the declaration of a setting of another type.
	 *
	 * @param <T> the type of the value
	 * @param key the key
	 * @param typeName the name of the type, for the error messages
	 * @param parser parses the text value, throws an IllegalArgumentException if the value is invalid
	 * @return the builder
	 */
	public static <T> Builder<T> of(String key, String typeName, Function<String, T> parser) {
		return new Builder<>(key, typeName, parser);
	}

	/**
	 * Gets the key.
	 *
	 * @return the key, e.g. {@code netshot.syslog.port}
	 */
	public String key() {
		return this.key;
	}

	/**
	 * Gets the legacy key, read when the setting isn't set.
	 *
	 * @return the legacy key, null if none
	 */
	public String alias() {
		return this.alias;
	}

	/**
	 * Gets the default value.
	 *
	 * @return the default value, null if none
	 */
	public T defaultValue() {
		return this.defaultValue;
	}

	/**
	 * Whether the setting is a secret, which can be read from a file (see {@link Config#getSecret(String)}).
	 *
	 * @return true for a secret
	 */
	public boolean isSecret() {
		return this.secret;
	}

	/**
	 * Gets when a change of the setting is applied.
	 *
	 * @return the reload mode
	 */
	public Reload reload() {
		return this.reload;
	}

	/**
	 * Gets the group of this template: the numbered list whose items it's an attribute of (see {@link SettingGroup}).
	 * An actual setting ({@link #at(Object)}) has no group.
	 *
	 * @return the group, null if none
	 */
	public SettingGroup group() {
		return this.group;
	}

	/**
	 * Whether this setting is a template (its key has a placeholder, see {@link #at(Object)}).
	 *
	 * @return true for a template
	 */
	public boolean isTemplate() {
		return this.keyPattern != null;
	}

	/**
	 * Whether this setting is a template with a single number placeholder ({@code N}).
	 *
	 * @return true for a numbered template
	 */
	boolean isNumbered() {
		return this.numbered;
	}

	/**
	 * Gets the actual setting of a template, replacing the (first) placeholder of the key.
	 *
	 * @param value the value of the placeholder, e.g. {@code 2} for {@code netshot.aaa.radiusN.ip}
	 * @return the actual setting, e.g. {@code netshot.aaa.radius2.ip}
	 */
	public Setting<T> at(Object value) {
		Matcher matcher = PLACEHOLDER.matcher(this.key);
		if (!matcher.find()) {
			throw new IllegalStateException("Setting %s is not a template".formatted(this.key));
		}
		String actualKey = this.key.substring(0, matcher.start()) + value + this.key.substring(matcher.end());
		return new Setting<>(this.toBuilder(), actualKey, this.reload, !this.singlePlaceholder);
	}

	/**
	 * Whether the given key is the key of this setting (or of an actual setting of this template).
	 *
	 * @param candidate the key to check
	 * @return true if it matches
	 */
	public boolean matches(String candidate) {
		if (this.key.equals(candidate) || candidate.equals(this.alias)) {
			return true;
		}
		return this.isTemplate() && this.keyPattern.matcher(candidate).matches();
	}

	/**
	 * Gets the values of the placeholder of this template set in a configuration: the values for which an actual setting
	 * (or, for a secret, its file) is set. A number placeholder ({@code N}) is looked for in the configuration file and the
	 * environment variables, a text placeholder ({@code <Name>}) in the configuration file only (the names of the environment
	 * variables can't carry the case and the dots of a text).
	 *
	 * @param config the configuration
	 * @return the values, sorted as text (e.g. {@code 1}, {@code 3})
	 * @throws IllegalStateException if this setting isn't a template with a single placeholder
	 */
	public Set<String> placeholderValues(Config config) {
		if (!this.singlePlaceholder) {
			throw new IllegalStateException("Setting %s is not a template with a single placeholder".formatted(this.key));
		}
		Set<String> values = new TreeSet<>();
		for (String configured : this.isNumbered() ? config.keys() : config.fileKeys()) {
			String candidate = configured;
			if (this.secret && candidate.endsWith(Config.FILE_SUFFIX)) {
				candidate = candidate.substring(0, candidate.length() - Config.FILE_SUFFIX.length());
			}
			Matcher matcher = this.keyPattern.matcher(candidate);
			if (matcher.matches()) {
				values.add(matcher.group(1));
			}
		}
		return values;
	}

	/**
	 * Reads the setting from a configuration.
	 *
	 * @param config the configuration
	 * @return the value, or the default value if not set or invalid
	 */
	T read(Config config) {
		String textValue = this.readText(config, this.key);
		String readKey = this.key;
		if (textValue == null && this.alias != null) {
			textValue = this.readText(config, this.alias);
			readKey = this.alias;
		}
		if (textValue == null) {
			return this.defaultValue;
		}
		T value;
		try {
			value = this.parser.apply(textValue);
			if (!readKey.equals(this.key)) {
				value = this.aliasConversion.apply(value);
			}
		}
		catch (IllegalArgumentException e) {
			log.error("Unable to parse the {} value of configuration item '{}', using default value {}.",
				this.typeName, readKey, this.defaultValue);
			return this.defaultValue;
		}
		if ((this.min != null && this.min.compareTo(value) > 0) || (this.max != null && this.max.compareTo(value) < 0)) {
			log.error("Unacceptable {} value for configuration item '{}' (not in the range {} to {}), using default value {}",
				this.typeName, readKey, this.min, this.max, this.defaultValue);
			return this.defaultValue;
		}
		return value;
	}

	private String readText(Config config, String readKey) {
		return this.secret ? config.getSecret(readKey) : config.get(readKey);
	}

	private Builder<T> toBuilder() {
		Builder<T> builder = new Builder<>(this.key, this.typeName, this.parser);
		builder.defaultValue = this.defaultValue;
		builder.min = this.min;
		builder.max = this.max;
		builder.secret = this.secret;
		builder.alias = this.alias;
		builder.aliasConversion = this.aliasConversion;
		return builder;
	}

	@Override
	public String toString() {
		return this.key;
	}

	/**
	 * Builder of a setting, ended by {@link #live()} or {@link #restart()}.
	 *
	 * @param <T> the type of the value
	 */
	public static final class Builder<T> {

		private final String key;
		private final String typeName;
		private final Function<String, T> parser;
		private T defaultValue;
		private Comparable<T> min;
		private Comparable<T> max;
		private boolean secret;
		private String alias;
		private UnaryOperator<T> aliasConversion = UnaryOperator.identity();
		private SettingGroup group;

		private Builder(String key, String typeName, Function<String, T> parser) {
			this.key = key;
			this.typeName = typeName;
			this.parser = parser;
		}

		/**
		 * Sets the default value.
		 *
		 * @param value the default value
		 * @return this builder
		 */
		public Builder<T> defaultValue(T value) {
			this.defaultValue = value;
			return this;
		}

		/**
		 * Sets the acceptable range.
		 *
		 * @param <C> the type of the bounds
		 * @param minValue the minimum value
		 * @param maxValue the maximum value
		 * @return this builder
		 */
		public <C extends Comparable<T>> Builder<T> range(C minValue, C maxValue) {
			this.min = minValue;
			this.max = maxValue;
			return this;
		}

		/**
		 * Marks the setting as a secret, which can be read from a file (see {@link Config#getSecret(String)}).
		 *
		 * @return this builder
		 */
		public Builder<T> secret() {
			this.secret = true;
			return this;
		}

		/**
		 * Sets a legacy key, read when the setting isn't set.
		 *
		 * @param legacyKey the legacy key
		 * @return this builder
		 */
		public Builder<T> alias(String legacyKey) {
			return this.alias(legacyKey, UnaryOperator.identity());
		}

		/**
		 * Sets a legacy key, read when the setting isn't set, whose value is converted
		 * (e.g. {@code .alias("netshot.syslog.disabled", disabled -> !disabled)} for {@code netshot.syslog.enabled}).
		 *
		 * @param legacyKey the legacy key
		 * @param conversion converts the value of the legacy key to the value of the setting
		 * @return this builder
		 */
		public Builder<T> alias(String legacyKey, UnaryOperator<T> conversion) {
			this.alias = legacyKey;
			this.aliasConversion = conversion;
			return this;
		}

		/**
		 * Sets the group the setting belongs to (see {@link SettingGroup}), which registers it when it's built.
		 *
		 * @param settingGroup the group
		 * @return this builder
		 */
		Builder<T> group(SettingGroup settingGroup) {
			this.group = settingGroup;
			return this;
		}

		/**
		 * Ends the declaration of a setting applied on a configuration reload.
		 *
		 * @return the setting
		 */
		public Setting<T> live() {
			return this.build(Reload.LIVE);
		}

		/**
		 * Ends the declaration of a setting applied at the next start only.
		 *
		 * @return the setting
		 */
		public Setting<T> restart() {
			return this.build(Reload.RESTART);
		}

		private Setting<T> build(Reload reload) {
			Setting<T> setting = new Setting<>(this, this.key, reload);
			if (this.group != null) {
				this.group.register(setting);
			}
			return setting;
		}
	}
}
