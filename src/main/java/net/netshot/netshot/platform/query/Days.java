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
package net.netshot.netshot.platform.query;

import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

/**
 * The days (dates without time, such as the end-of-sale date of a hardware) stored as a date and time: a day is stored
 * as its midnight UTC. The other values (the midnight of another time zone, as the clients of the legacy API can send)
 * are read as the day of the nearest midnight UTC.
 */
public final class Days {

	private static final Duration HALF_DAY = Duration.ofHours(12);

	private Days() {
	}

	/**
	 * Reads a stored day.
	 *
	 * @param instant the stored date and time (may be null)
	 * @return the day, or null
	 */
	public static LocalDate of(Instant instant) {
		return instant == null ? null : LocalDate.ofInstant(instant.plus(HALF_DAY), ZoneOffset.UTC);
	}

	/**
	 * Gets the date and time a day is stored as.
	 *
	 * @param day the day (may be null)
	 * @return its midnight UTC, or null
	 */
	public static Instant toInstant(LocalDate day) {
		return day == null ? null : day.atStartOfDay(ZoneOffset.UTC).toInstant();
	}

	/**
	 * Tells whether a stored day is over.
	 *
	 * @param instant the stored date and time (may be null)
	 * @return true if today (UTC) is after the day
	 */
	public static boolean isPast(Instant instant) {
		return instant != null && of(instant).isBefore(LocalDate.now(ZoneOffset.UTC));
	}
}
