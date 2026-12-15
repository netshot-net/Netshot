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
package net.netshot.netshot.api.rest.v1;

import java.util.Objects;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

import jakarta.inject.Inject;

import net.netshot.netshot.feature.driver.DriverRegistry;
import net.netshot.netshot.platform.error.NetshotException;

/**
 * Checks shared by the v1 requests, beyond the type of their properties.
 */
@V1Component
public class RequestChecks {

	/** The loaded device drivers. */
	private final DriverRegistry driverRegistry;

	/**
	 * Instantiates the checks.
	 *
	 * @param driverRegistry the loaded device drivers
	 */
	@Inject
	public RequestChecks(DriverRegistry driverRegistry) {
		this.driverRegistry = driverRegistry;
	}

	/**
	 * Checks that the driver an object is given exists. The driver the object already has is accepted, so that the
	 * object can still be changed (disabled...) once its driver isn't loaded anymore.
	 *
	 * @param driver the name of the driver (null or empty: none)
	 * @param current the current driver of the object (null or empty: none, or a new object)
	 * @throws NetshotException if there is no such driver
	 */
	public void driver(String driver, String current) {
		if (driver != null && !driver.isEmpty() && !Objects.equals(driver, current) && this.driverRegistry.getDriverByName(driver) == null) {
			throw NetshotException.invalidParameter("driver", "Unknown device driver '%s'.".formatted(driver));
		}
	}

	/**
	 * Checks a regular expression.
	 *
	 * @param property the name of the property
	 * @param value the regular expression (null: none)
	 * @throws NetshotException if the syntax is invalid
	 */
	public static void regExp(String property, String value) {
		if (value == null) {
			return;
		}
		try {
			Pattern.compile(value);
		}
		catch (PatternSyntaxException e) {
			throw NetshotException.invalidParameter(property, "Invalid regular expression: %s".formatted(e.getDescription()));
		}
	}

	/**
	 * Checks that a property which doesn't apply to the type of the object isn't given.
	 *
	 * @param property the name of the property
	 * @param value the value (null: not given)
	 * @param type the type of the object
	 * @throws NetshotException if the property is given
	 */
	public static void notApplicable(String property, Object value, String type) {
		if (value != null) {
			throw NetshotException.invalidParameter(property, "The property '%s' doesn't apply to the type %s.".formatted(property, type));
		}
	}
}
