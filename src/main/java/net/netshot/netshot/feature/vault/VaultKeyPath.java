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

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.fasterxml.jackson.databind.JsonNode;

/**
 * A {@link net.netshot.netshot.platform.secret.VaultSecret#vaultPath()} value,
 * split into the KV v2 secret path (everything up to the last {@code /}) and
 * the key within that secret's JSON data (everything after it).
 * <p>
 * The key part may itself use {@code .} to address a value nested inside a
 * JSON object, e.g. {@code secret/app/creds/parent.child}. A literal
 * {@code .} or {@code \} in a key segment is written as {@code \.} / {@code \\}.
 * <p>
 * The secret path is checked so that it can't designate another secret than the one it names: Vault cleans the
 * request path (redirecting {@code a/../b} to {@code b}, even out of the KV mount), so a path has no empty,
 * {@code .} or {@code ..} segment, and none of the characters {@code %}, {@code ?}, {@code #} or a control character
 * (see {@link #checkPath(String, String)}). The other characters are URL-encoded when the path is sent
 * ({@link #encodePath(String)}).
 */
public final class VaultKeyPath {

	private final String kvPath;
	private final List<String> keySegments;

	private VaultKeyPath(String kvPath, List<String> keySegments) {
		this.kvPath = kvPath;
		this.keySegments = keySegments;
	}

	/**
	 * Parses a merged path+key value.
	 * @param value the value to parse, e.g. {@code "secret/app/creds/username"} (leading slashes are ignored)
	 * @return the parsed path and key
	 * @throws VaultException if the value doesn't hold both a path and a key, or the path is invalid
	 */
	public static VaultKeyPath parse(String value) throws VaultException {
		String trimmed = value == null ? "" : value.replaceFirst("^/+", "");
		int lastSlash = trimmed.lastIndexOf('/');
		if (lastSlash < 0) {
			throw new VaultException(
				"Vault path '%s' must be of the form <secret path>/<key>".formatted(value));
		}
		String kvPath = trimmed.substring(0, lastSlash);
		String rawKey = trimmed.substring(lastSlash + 1);
		if (kvPath.isEmpty() || rawKey.isEmpty()) {
			throw new VaultException(
				"Vault path '%s' must be of the form <secret path>/<key>".formatted(value));
		}
		checkPath("Vault path", kvPath);
		return new VaultKeyPath(kvPath, splitKey(rawKey));
	}

	/**
	 * Checks a path to be sent to Vault (a secret path, or the path of a mount): its segments are not empty,
	 * {@code .} or {@code ..}, and it has no {@code %}, {@code ?}, {@code #} or control character.
	 * @param what what the path is, for the error message (e.g. "Vault path")
	 * @param path the path, without leading or trailing slash
	 * @throws VaultException if the path is invalid
	 */
	public static void checkPath(String what, String path) throws VaultException {
		if (path == null || path.isEmpty()) {
			throw new VaultException("%s is empty".formatted(what));
		}
		for (String segment : path.split("/", -1)) {
			if (segment.isEmpty() || ".".equals(segment) || "..".equals(segment)) {
				throw new VaultException(
					"%s '%s' is invalid: empty, '.' and '..' segments are not allowed".formatted(what, path));
			}
		}
		for (int i = 0; i < path.length(); i++) {
			char c = path.charAt(i);
			if (c == '%' || c == '?' || c == '#' || Character.isISOControl(c)) {
				throw new VaultException(
					"%s '%s' is invalid: the characters '%%', '?', '#' and control characters are not allowed".formatted(what, path));
			}
		}
	}

	/**
	 * URL-encodes a (checked) path, segment by segment: the unreserved characters of RFC 3986 are kept, the other
	 * ones are percent-encoded (in UTF-8).
	 * @param path the path, as checked by {@link #checkPath(String, String)}
	 * @return the encoded path
	 */
	public static String encodePath(String path) {
		StringBuilder encoded = new StringBuilder();
		for (byte b : path.getBytes(StandardCharsets.UTF_8)) {
			int c = b & 0xff;
			if (c == '/' || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9')
				|| c == '-' || c == '.' || c == '_' || c == '~') {
				encoded.append((char) c);
			}
			else {
				encoded.append('%').append(Character.toUpperCase(Character.forDigit(c >> 4, 16)))
					.append(Character.toUpperCase(Character.forDigit(c & 0xf, 16)));
			}
		}
		return encoded.toString();
	}

	/**
	 * @return the KV v2 secret path, relative to the mount
	 */
	public String getKvPath() {
		return this.kvPath;
	}

	/**
	 * Navigates the given secret data down the (possibly nested) key.
	 * @param data the secret's JSON data, as returned by Vault
	 * @return the resolved node, or a missing node if any segment of the key doesn't exist
	 */
	public JsonNode resolve(JsonNode data) {
		JsonNode node = data;
		for (String segment : this.keySegments) {
			node = node.path(segment);
		}
		return node;
	}

	@Override
	public String toString() {
		return String.join(".", this.keySegments);
	}

	private static List<String> splitKey(String rawKey) {
		List<String> segments = new ArrayList<>();
		StringBuilder current = new StringBuilder();
		for (int i = 0; i < rawKey.length(); i++) {
			char c = rawKey.charAt(i);
			if (c == '\\' && i + 1 < rawKey.length() && (rawKey.charAt(i + 1) == '.' || rawKey.charAt(i + 1) == '\\')) {
				current.append(rawKey.charAt(i + 1));
				i++;
			}
			else if (c == '.') {
				segments.add(current.toString());
				current.setLength(0);
			}
			else {
				current.append(c);
			}
		}
		segments.add(current.toString());
		return Collections.unmodifiableList(segments);
	}
}
