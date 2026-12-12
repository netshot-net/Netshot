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
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

import lombok.extern.slf4j.Slf4j;

/**
 * Holds the current configuration snapshot, and replaces it as a whole on a reload.
 *
 * <p>The store owns the source of the configuration (e.g. the configuration files given at startup): it loads the
 * configuration from it at startup ({@link #load()}), then again on each reload ({@link #reload()}).</p>
 *
 * <p>The load of a configuration is all or nothing: the new configuration is loaded and checked (configuration
 * file, secret files of the known secret settings) first; if anything fails, the current configuration is kept.
 * Then the snapshot is swapped, the {@link #bind bindings} are refreshed and the listeners are called. Applying it
 * is done component by component: a binding or a listener which fails logs the error, and the others still apply
 * the new configuration (a listener has acted already: there is nothing to roll back).</p>
 *
 * <p>The reloads are run one at a time: the store is locked while it loads a configuration and while its
 * listeners are called.</p>
 *
 * <p>Components read their settings through a binding ({@link #bind(Function)}), which maps the current
 * snapshot to an immutable settings object, recomputed when the snapshot changes.</p>
 */
@Slf4j
public final class ConfigStore {

	/** Loads a configuration from its source. */
	@FunctionalInterface
	public interface Loader {
		/**
		 * Loads the configuration.
		 *
		 * @return the configuration
		 * @throws ConfigException if the configuration can't be loaded
		 */
		Config load() throws ConfigException;
	}

	/**
	 * A setting object mapped from the current configuration snapshot.
	 *
	 * @param <T> the type of the setting object
	 */
	public static final class Binding<T> implements Supplier<T> {

		private record Value<T>(Config source, T value) {
		}

		private final ConfigStore store;
		private final Function<Config, T> mapper;
		private volatile Value<T> value;

		private Binding(ConfigStore store, Function<Config, T> mapper) {
			this.store = store;
			this.mapper = mapper;
		}

		/**
		 * Gets the settings object of the current snapshot, mapped once per snapshot (the threads which find it stale
		 * at once wait for one of them to map it).
		 *
		 * @return the settings object
		 */
		@Override
		public T get() {
			Value<T> cached = this.value;
			if (cached != null && cached.source() == this.store.current()) {
				return cached.value();
			}
			synchronized (this) {
				// Read again under the lock: the latest snapshot, possibly mapped by another thread meanwhile
				Config current = this.store.current();
				cached = this.value;
				if (cached == null || cached.source() != current) {
					cached = new Value<>(current, this.mapper.apply(current));
					this.value = cached;
				}
			}
			return cached.value();
		}
	}

	/** The source of the configuration. */
	private final Loader source;

	/** The current configuration. */
	private volatile Config current;

	/** The known settings, to check a new configuration against. */
	private volatile SettingCatalog catalog = SettingCatalog.EMPTY;

	/** The bindings, refreshed when the configuration changes (weak: they belong to their owners). */
	private final Set<Binding<?>> bindings = Collections.newSetFromMap(new WeakHashMap<>());

	/** The listeners, called when the configuration changes. */
	private final List<Consumer<Config>> listeners = new CopyOnWriteArrayList<>();

	/**
	 * Creates a store, empty until the configuration is {@link #load() loaded} from the source.
	 *
	 * @param source the source of the configuration (e.g. the configuration files)
	 */
	public ConfigStore(Loader source) {
		this.source = Objects.requireNonNull(source);
		this.current = Config.empty();
	}

	/**
	 * Creates a store holding a fixed configuration (the tools, the tests): it's also the source of a reload.
	 *
	 * @param initial the configuration
	 */
	public ConfigStore(Config initial) {
		this.current = Objects.requireNonNull(initial);
		this.source = () -> initial;
	}

	/**
	 * Creates a store whose source is a configuration file.
	 *
	 * @param files the configuration files to look at, in sequence (the first readable one is used), at each load
	 * @return the store, empty until the configuration is {@link #load() loaded}
	 */
	public static ConfigStore ofFiles(List<String> files) {
		List<String> sources = List.copyOf(files);
		return new ConfigStore(() -> Config.load(sources));
	}

	/**
	 * Creates a store whose source is a configuration file, overridden by the environment variables unless they're ignored.
	 *
	 * @param files the configuration files to look at, in sequence (the first readable one is used), at each load
	 * @param ignoreEnvironment true to ignore the environment variables (the configuration comes from the file only)
	 * @return the store, empty until the configuration is {@link #load() loaded}
	 */
	public static ConfigStore ofFiles(List<String> files, boolean ignoreEnvironment) {
		return ignoreEnvironment ? ofFiles(files, Map.of()) : ofFiles(files);
	}

	/**
	 * Creates a store whose source is a configuration file, overridden by the given environment (the tests).
	 *
	 * @param files the configuration files to look at, in sequence (the first readable one is used), at each load
	 * @param environment the environment variables
	 * @return the store, empty until the configuration is {@link #load() loaded}
	 */
	static ConfigStore ofFiles(List<String> files, Map<String, String> environment) {
		List<String> sources = List.copyOf(files);
		Map<String, String> variables = Map.copyOf(environment);
		return new ConfigStore(() -> Config.load(sources, variables));
	}

	/**
	 * Gets the current configuration snapshot.
	 *
	 * @return the current configuration
	 */
	public Config current() {
		return this.current;
	}

	/**
	 * Sets the known settings (at startup, after the load), and checks the current configuration against them: the
	 * secret files of the secret settings must be readable, the unknown, the incomplete (numbered lists) and the deprecated (legacy)
	 * items are logged. The next configurations (reloads) are checked against them too (secret files, changes of the settings which
	 * need a restart, unknown, incomplete and deprecated items).
	 *
	 * @param newCatalog the known settings
	 * @throws ConfigException if a secret file of the current configuration can't be read
	 */
	public synchronized void setCatalog(SettingCatalog newCatalog) throws ConfigException {
		this.catalog = Objects.requireNonNull(newCatalog);
		this.check(this.current);
		this.catalog.warnUnknownItems(this.current);
		this.catalog.warnIncompleteItems(this.current);
		this.catalog.warnLegacyItems(this.current);
	}

	/**
	 * Loads the initial configuration from the source (at startup): it replaces the current one if it can be loaded.
	 * The unknown, incomplete and deprecated items aren't reported yet (see {@link #setCatalog(SettingCatalog)}),
	 * as the logging is set up from this configuration.
	 *
	 * @throws ConfigException if the configuration can't be loaded (the current one is kept)
	 */
	public synchronized void load() throws ConfigException {
		this.replace(this.check(this.source.load()));
	}

	/**
	 * Reloads the configuration from the source (HUP signal): on success, the new configuration replaces the current
	 * one, otherwise the current one is kept (the error is logged).
	 *
	 * @return true if the configuration was reloaded
	 */
	public synchronized boolean reload() {
		Config config;
		try {
			config = this.check(this.source.load());
		}
		catch (ConfigException e) {
			log.error("Unable to reload the configuration, the current configuration is kept: {}", e.getMessage(), e);
			return false;
		}
		this.catalog.warnUnknownItems(config);
		this.catalog.warnIncompleteItems(config);
		this.catalog.warnLegacyItems(config);
		this.catalog.warnRestartChanges(this.current, config);
		this.replace(config);
		if (config.fileName() == null) {
			log.warn("The configuration was reloaded.");
		}
		else {
			log.warn("The configuration was reloaded from {}.", config.fileName());
		}
		return true;
	}

	private Config check(Config config) throws ConfigException {
		config.checkSecrets(this.catalog.secretKeys(config));
		return config;
	}

	/**
	 * Replaces the current configuration, without any check (tests), then refreshes the bindings
	 * and calls the listeners.
	 *
	 * @param config the new configuration
	 */
	public synchronized void replace(Config config) {
		this.current = Objects.requireNonNull(config);
		List<Binding<?>> toRefresh;
		synchronized (this.bindings) {
			toRefresh = new ArrayList<>(this.bindings);
		}
		for (Binding<?> binding : toRefresh) {
			try {
				binding.get();
			}
			catch (RuntimeException e) {
				log.error("Error while applying the new configuration", e);
			}
		}
		for (Consumer<Config> listener : this.listeners) {
			try {
				listener.accept(config);
			}
			catch (RuntimeException e) {
				log.error("Error while applying the new configuration", e);
			}
		}
	}

	/**
	 * Binds a settings object to the configuration: the returned supplier gives the object mapped from the current
	 * snapshot, mapped again (once) after each change of the configuration.
	 *
	 * @param <T> the type of the settings object
	 * @param mapper maps a configuration snapshot to the settings object (logs the invalid values)
	 * @return the binding
	 */
	public <T> Binding<T> bind(Function<Config, T> mapper) {
		Binding<T> binding = new Binding<>(this, mapper);
		synchronized (this.bindings) {
			this.bindings.add(binding);
		}
		return binding;
	}

	/**
	 * Adds a listener, called with the new configuration after each change (after the bindings are refreshed).
	 * For the components which must act on a change (restart a listener, rebuild a client...).
	 *
	 * <p>The listeners are called in registration order, by the thread of the reload, while the store is locked: a
	 * listener must return in a bounded time (the next reload waits for it), must not reload the store, and should
	 * handle its own errors (an exception is logged, and the next listeners are still called).</p>
	 *
	 * @param listener the listener
	 */
	public void addListener(Consumer<Config> listener) {
		this.listeners.add(listener);
	}

	/**
	 * Removes a listener.
	 *
	 * @param listener the listener
	 */
	public void removeListener(Consumer<Config> listener) {
		this.listeners.remove(listener);
	}
}
