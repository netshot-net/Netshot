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
package net.netshot.netshot.feature.vault;

import net.netshot.netshot.platform.secret.Secret;

/**
 * What a client wants done to a secret field when it defines an object: keep it, clear it, give it a (local)
 * value, or make it read from a Vault instance. A field a client doesn't mention is {@link #UNCHANGED}.
 */
public sealed interface SecretChange {

	/** Keep the current value (or reference). */
	SecretChange UNCHANGED = new Unchanged();

	/** Remove the current value (and reference). */
	SecretChange CLEARED = new Cleared();

	/** The field is kept as it is. */
	record Unchanged() implements SecretChange {
	}

	/** The field is emptied. */
	record Cleared() implements SecretChange {
	}

	/**
	 * The field gets a local (encrypted-at-rest) value, and no Vault reference.
	 *
	 * @param value the value
	 */
	record Local(String value) implements SecretChange {
	}

	/**
	 * The field is read from a Vault instance, and has no local value.
	 *
	 * @param vaultInstanceId the ID of the Vault instance
	 * @param vaultPath the path (and key) of the secret in the instance
	 */
	record Referenced(long vaultInstanceId, String vaultPath) implements SecretChange {
	}

	/**
	 * Applies the change to the current state of a field.
	 *
	 * @param current the current state (null if the field is not set)
	 * @return the new state (null if the field is not set) (the Vault instance is not checked)
	 */
	default Secret applyTo(Secret current) {
		return this.applyTo(current, false);
	}

	/**
	 * Applies the change to the current state of a field, defined globally or at device level.
	 *
	 * @param current the current state (null if the field is not set)
	 * @param deviceLevel whether the field is defined at device level (a Vault reference is then a device-level one)
	 * @return the new state (null if the field is not set) (the Vault instance is not checked)
	 */
	default Secret applyTo(Secret current, boolean deviceLevel) {
		return switch (this) {
			case Unchanged _ -> current;
			case Cleared _ -> null;
			case Local l -> Secret.local(l.value());
			case Referenced r -> Secret.vault(r.vaultInstanceId(), r.vaultPath(), deviceLevel);
		};
	}
}
