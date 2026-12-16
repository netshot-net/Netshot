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
package net.netshot.netshot.platform.net;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * A MAC address.
 *
 * @param value the 48 bits of the address
 */
public record PhysicalAddress(long value) {

	/** The address of an interface which has none. */
	public static final PhysicalAddress NONE = new PhysicalAddress(0);

	private static final int BYTES = 6;

	/** 0011.2233.4455, 0011-2233-4455. */
	private static final Pattern WORDS = Pattern.compile(
		"([0-9A-F]{2})([0-9A-F]{2})[-.]([0-9A-F]{2})([0-9A-F]{2})[-.]([0-9A-F]{2})([0-9A-F]{2})", Pattern.CASE_INSENSITIVE);

	/** 00:11:22:33:44:55, 00-11-22-33-44-55, 0:11:22:33:44:55. */
	private static final Pattern SEPARATE_BYTES = Pattern.compile(
		"([0-9A-F]{1,2})[-.:]([0-9A-F]{1,2})[-.:]([0-9A-F]{1,2})[-.:]([0-9A-F]{1,2})[-.:]([0-9A-F]{1,2})[-.:]([0-9A-F]{1,2})",
		Pattern.CASE_INSENSITIVE);

	/**
	 * Checks the value.
	 */
	public PhysicalAddress {
		if (value >>> (BYTES * 8) != 0) {
			throw new IllegalArgumentException("Invalid MAC address %x".formatted(value));
		}
	}

	/**
	 * Reads a MAC address, in any of the usual forms.
	 *
	 * @param text the text
	 * @return the address, or null if the text isn't a MAC address
	 */
	public static PhysicalAddress parse(String text) {
		if (text == null) {
			return null;
		}
		for (Pattern pattern : new Pattern[] { WORDS, SEPARATE_BYTES }) {
			Matcher matcher = pattern.matcher(text);
			if (matcher.matches()) {
				long value = 0;
				for (int i = 1; i <= BYTES; i++) {
					value = value << 8 | Integer.parseInt(matcher.group(i), 16);
				}
				return new PhysicalAddress(value);
			}
		}
		return null;
	}

	/**
	 * Reads a MAC address, as {@link #parse}.
	 *
	 * @param text the text
	 * @return the address
	 * @throws IllegalArgumentException if the text isn't a MAC address
	 */
	public static PhysicalAddress of(String text) {
		PhysicalAddress address = parse(text);
		if (address == null) {
			throw new IllegalArgumentException("Invalid MAC address '%s'".formatted(text));
		}
		return address;
	}

	/**
	 * Gets the canonical text of the address ({@code 0011.2233.4455}).
	 */
	@Override
	public String toString() {
		return "%04x.%04x.%04x".formatted(this.value >>> 32, this.value >>> 16 & 0xFFFF, this.value & 0xFFFF);
	}
}
