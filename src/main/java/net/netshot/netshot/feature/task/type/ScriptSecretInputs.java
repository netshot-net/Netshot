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
package net.netshot.netshot.feature.task.type;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.TreeSet;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;

import net.netshot.netshot.platform.secret.LocalSecret;
import net.netshot.netshot.platform.secret.VaultSecret;

/**
 * The secret user inputs of a script task (declared with {@code secret: true} by the script). Each one is either a
 * value given when the task was created, or a reference to a Vault secret, read when the task runs.
 * <p>
 * The given values are held together, encrypted at rest (one JSON object, by input name), and erased when the
 * task ends: only their names remain. The Vault references are kept (they are not secrets).
 *
 * @param localNames the names of the inputs whose value was given at creation
 * @param localValues the given values (a JSON object, by input name), or null once they are erased
 * @param references the Vault references, by input name (device-level references, see {@link VaultSecret#deviceLevel()})
 */
public record ScriptSecretInputs(Set<String> localNames, LocalSecret localValues, Map<String, VaultSecret> references) {

	/** No secret input. */
	public static final ScriptSecretInputs EMPTY = new ScriptSecretInputs(Set.of(), null, Map.of());

	private static final ObjectMapper JSON = new ObjectMapper();

	private static final TypeReference<Map<String, String>> VALUES_TYPE = new TypeReference<>() {
	};

	/**
	 * Canonical constructor: null collections are replaced by empty ones, and without given value, there is nothing to hold.
	 */
	public ScriptSecretInputs {
		localNames = localNames == null ? Set.of() : Set.copyOf(localNames);
		references = references == null ? Map.of() : Map.copyOf(references);
		if (localNames.isEmpty()) {
			localValues = null;
		}
	}

	/**
	 * Gets the secret inputs from their values.
	 *
	 * @param values the values given at creation, by input name, in clear text
	 * @param references the Vault references, by input name
	 * @return the secret inputs
	 */
	public static ScriptSecretInputs of(Map<String, String> values, Map<String, VaultSecret> references) {
		if (values == null || values.isEmpty()) {
			return new ScriptSecretInputs(Set.of(), null, references);
		}
		try {
			return new ScriptSecretInputs(values.keySet(), LocalSecret.of(JSON.writeValueAsString(new TreeMap<>(values))), references);
		}
		catch (JsonProcessingException e) {
			throw new IllegalStateException("Unable to serialize the secret inputs", e);
		}
	}

	/**
	 * Tells whether there is no secret input.
	 *
	 * @return true if there is none
	 */
	public boolean isEmpty() {
		return this.localNames.isEmpty() && this.references.isEmpty();
	}

	/**
	 * Gets the names of all the secret inputs.
	 *
	 * @return the names, sorted
	 */
	public Set<String> names() {
		Set<String> names = new TreeSet<>(this.localNames);
		names.addAll(this.references.keySet());
		return names;
	}

	/**
	 * Tells whether the values given at creation were erased (the task ended, or this is a later occurrence of a
	 * repeating task): the task can't run anymore.
	 *
	 * @return true if values were given and are not available anymore
	 */
	public boolean localValuesErased() {
		return !this.localNames.isEmpty() && this.localValues == null;
	}

	/**
	 * Gets the message telling why a task can't run when the values given at creation were erased.
	 *
	 * @return the message
	 */
	public String erasedValuesMessage() {
		return ("The values of the secret inputs (%s) are not available anymore: they are only kept for one run "
			+ "(not for the next occurrences of a repeating task). Create the task again.").formatted(String.join(", ", new TreeSet<>(this.localNames)));
	}

	/**
	 * Gets the same inputs, without the values given at creation (only their names are kept).
	 *
	 * @return the secret inputs without the given values
	 */
	public ScriptSecretInputs withoutLocalValues() {
		return this.localValues == null ? this : new ScriptSecretInputs(this.localNames, null, this.references);
	}

	/**
	 * Gets the values given at creation, in clear text (decrypting them).
	 *
	 * @return the values, by input name (empty if there is none)
	 * @throws IllegalStateException if the values were erased, or can't be read
	 */
	public Map<String, String> revealLocalValues() {
		if (this.localNames.isEmpty()) {
			return Map.of();
		}
		if (this.localValues == null) {
			throw new IllegalStateException("The values of the secret inputs were erased");
		}
		try {
			return JSON.readValue(this.localValues.reveal(), VALUES_TYPE);
		}
		catch (JsonProcessingException e) {
			throw new IllegalStateException("Unable to read the values of the secret inputs", e);
		}
	}

	@Override
	public String toString() {
		return "ScriptSecretInputs[local=%s, erased=%s, references=%s]".formatted(new TreeSet<>(this.localNames), this.localValuesErased(), this.references);
	}
}
