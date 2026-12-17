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

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.feature.driver.AttributeDefinition.AttributeLevel;
import net.netshot.netshot.feature.driver.AttributeDefinition.AttributeType;
import net.netshot.netshot.feature.driver.DeviceDriver.LocationType;
import net.netshot.netshot.feature.driver.DriverValueType;

/**
 * A device driver loaded by the server. It has no {@code id} nor {@code url}: the name of the
 * driver is what the other objects refer to ({@code driver} property of a device, a script...). A driver which is
 * referred to but not loaded has its name only.
 *
 * @param name the name of the driver
 * @param description the description of the driver
 * @param version the version of the driver
 * @param author the author of the driver
 * @param priority the priority of the driver for autodiscovery
 * @param protocols the protocols the driver provides
 * @param cliMainModes the main CLI modes the driver supports
 * @param sourceHash the hash of the source of the driver
 * @param location where the driver comes from
 * @param attributes the attributes the driver collects
 * @param options the options the driver declares
 * @param accesses the accesses the driver declares
 */
@Schema(name = "DeviceDriver", description = "Device driver loaded by the server")
public record DeviceDriverDto(
	@Schema(description = "The name of the driver")
	@Brief @Nonnull String name,
	@Schema(description = "The description of the driver")
	@Brief String description,
	@Schema(description = "The version of the driver")
	String version,
	@Schema(description = "The author of the driver")
	String author,
	@Schema(description = "The priority of the driver for autodiscovery")
	int priority,
	@Schema(description = "The protocols the driver provides")
	@Nonnull List<AccessProtocol> protocols,
	@Schema(description = "The main CLI modes the driver supports")
	@Nonnull List<String> cliMainModes,
	@Schema(description = "The hash of the source of the driver")
	String sourceHash,
	@Schema(description = "Where the driver comes from (null for a driver which isn't loaded)")
	Location location,
	@Schema(description = "The attributes the driver collects")
	@Nonnull List<Attribute> attributes,
	@Schema(description = "The options the driver declares")
	@Nonnull List<Option> options,
	@Schema(description = "The accesses the driver declares")
	@Nonnull List<Access> accesses) {

	/**
	 * An attribute collected by a driver.
	 *
	 * @param name the name
	 * @param title the title
	 * @param type the type of the values
	 * @param level the level (device or configuration)
	 * @param comparable whether the values can be compared
	 * @param searchable whether the values can be searched
	 * @param checkable whether the values can be checked by compliance rules
	 */
	@Schema(name = "DriverAttribute", description = "Attribute a driver declares (of the devices or of their configurations)")
	public record Attribute(
	@Schema(description = "The name")
	@Nonnull String name,
	@Schema(description = "The title")
	String title,
	@Schema(description = "The type of the values")
	@Nonnull AttributeType type,
	@Schema(description = "The level (device or configuration)")
	@Nonnull AttributeLevel level,
	@Schema(description = "Whether the values can be compared")
	boolean comparable,
	@Schema(description = "Whether the values can be searched")
	boolean searchable,
	@Schema(description = "Whether the values can be checked by compliance rules")
	boolean checkable) {
	}

	/**
	 * An option declared by a driver.
	 *
	 * @param name the name
	 * @param title the title
	 * @param type the type of the values
	 * @param choices the valid choices of a text option
	 * @param defaultValue the default value
	 */
	@Schema(name = "DriverOption", description = "Option a driver declares (set per device)")
	public record Option(
	@Schema(description = "The name")
	@Nonnull String name,
	@Schema(description = "The title")
	String title,
	@Schema(description = "The type of the values")
	@Nonnull DriverValueType type,
	@Schema(description = "The valid choices of a text option")
	List<String> choices,
	@Schema(description = "The default value")
	Object defaultValue) {
	}

	/**
	 * Where a driver comes from.
	 *
	 * @param type the type of location
	 * @param fileName the name of the file
	 */
	@Schema(name = "DriverLocation", description = "Where a driver is loaded from")
	public record Location(
	@Schema(description = "The type of location")
	@Nonnull LocationType type,
	@Schema(description = "The name of the file")
	String fileName) {
	}

	/**
	 * An access declared by a driver.
	 *
	 * @param name the name
	 * @param protocol the protocol
	 * @param description the description
	 * @param defaultPort the default port
	 * @param group the group of alternative accesses
	 * @param priority the priority within the group
	 */
	@Schema(name = "DriverAccess", description = "Access (connection method) a driver declares")
	public record Access(
	@Schema(description = "The name")
	@Nonnull String name,
	@Schema(description = "The protocol")
	@Nonnull AccessProtocol protocol,
	@Schema(description = "The description")
	String description,
	@Schema(description = "The default port")
	int defaultPort,
	@Schema(description = "The group of alternative accesses")
	String group,
	@Schema(description = "The priority within the group")
	int priority) {
	}
}
