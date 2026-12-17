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
package net.netshot.netshot.api.rest.v1.device;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import jakarta.inject.Inject;
import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.driver.DriverRegistry;

/**
 * The device drivers other objects (devices, scripts, rules...) refer to by name.
 */
@V1Component
public class DriverRefs {

	/**
	 * The representation of a loaded driver, kept as many objects of a list refer to the same few drivers.
	 *
	 * @param driver the driver it was made from (another one once the drivers are reloaded)
	 * @param dto the representation
	 */
	private record Mapped(DeviceDriver driver, DeviceDriverDto dto) {
	}

	private final DriverRegistry driverRegistry;
	private final DeviceInventoryMapper deviceInventoryMapper;

	/** The mapped drivers, by name. */
	private final Map<String, Mapped> mapped = new ConcurrentHashMap<>();

	/**
	 * Instantiates the helper.
	 *
	 * @param driverRegistry the loaded device drivers
	 * @param deviceInventoryMapper maps the drivers
	 */
	@Inject
	public DriverRefs(DriverRegistry driverRegistry, DeviceInventoryMapper deviceInventoryMapper) {
		this.driverRegistry = driverRegistry;
		this.deviceInventoryMapper = deviceInventoryMapper;
	}

	/**
	 * Gets the driver an object refers to.
	 *
	 * @param name the name of the driver
	 * @return the driver (with its name only if it isn't loaded), or null if the name is null or empty
	 */
	public DeviceDriverDto byName(String name) {
		if (name == null || name.isEmpty()) {
			return null;
		}
		DeviceDriver driver = this.driverRegistry.getDriverByName(name);
		if (driver == null) {
			this.mapped.remove(name);
			return new DeviceDriverDto(name, null, null, null, 0, List.of(), List.of(), null, null, List.of(), List.of(), List.of());
		}
		Mapped known = this.mapped.get(name);
		// (Two drivers of the same name are equal: another instance is a reloaded driver)
		if (known == null || known.driver() != driver) {
			known = new Mapped(driver, this.deviceInventoryMapper.toDto(driver));
			this.mapped.put(name, known);
		}
		return known.dto();
	}
}
