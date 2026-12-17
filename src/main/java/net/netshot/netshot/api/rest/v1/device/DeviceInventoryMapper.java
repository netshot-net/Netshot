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

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.feature.driver.AttributeDefinition;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.driver.OptionDefinition;
import net.netshot.netshot.feature.inventory.device.DeviceFamilyCount;
import net.netshot.netshot.feature.inventory.device.DeviceTagCount;
import net.netshot.netshot.feature.inventory.device.Module;
import net.netshot.netshot.feature.inventory.device.NetworkInterface;
import net.netshot.netshot.feature.inventory.device.PartNumberCount;
import net.netshot.netshot.feature.inventory.device.SoftwareVersionCount;
import net.netshot.netshot.platform.net.InetAddresses;
import net.netshot.netshot.platform.net.InterfaceAddress;

/**
 * Maps the sub-resources of the devices (interfaces, modules) and the reference lists built from the devices
 * (families, tags, part numbers, software versions, device drivers) to their v1 representation.
 */
@V1Component
public class DeviceInventoryMapper {

	/** The path of the device families. */
	public static final String FAMILIES_PATH = "device-families";

	/** The path of the device tags. */
	public static final String TAGS_PATH = "device-tags";

	/** The path of the device drivers. */
	public static final String DRIVERS_PATH = "device-drivers";

	/** The path of the part numbers. */
	public static final String PART_NUMBERS_PATH = "part-numbers";

	/** The path of the software versions. */
	public static final String SOFTWARE_VERSIONS_PATH = "software-versions";

	/**
	 * Instantiates the mapper.
	 */
	@Inject
	public DeviceInventoryMapper() {
	}

	/**
	 * Maps a network interface.
	 *
	 * @param networkInterface the interface
	 * @return the representation
	 */
	public DeviceInterfaceDto toDto(NetworkInterface networkInterface) {
		List<DeviceInterfaceDto.IpAddress> addresses = new ArrayList<>();
		networkInterface.ip4Addresses().forEach(a -> addresses.add(toDto(a)));
		networkInterface.ip6Addresses().forEach(a -> addresses.add(toDto(a)));
		return new DeviceInterfaceDto(networkInterface.id(), networkInterface.interfaceName(), networkInterface.interfaceName(),
			networkInterface.description(), networkInterface.enabled(), networkInterface.level3(), networkInterface.vrfInstance(),
			networkInterface.virtualDevice(), networkInterface.getMacAddress(), addresses);
	}

	private DeviceInterfaceDto.IpAddress toDto(InterfaceAddress address) {
		return new DeviceInterfaceDto.IpAddress(InetAddresses.format(address.address()), address.prefixLength(), address.isIpv4() ? 4 : 6, address.usage());
	}

	/**
	 * Maps a module of a device.
	 *
	 * @param module the module
	 * @return the representation
	 */
	public DeviceModuleDto toDto(Module module) {
		String display = module.partNumber().isEmpty() ? module.slot() : "%s (%s)".formatted(module.slot(), module.partNumber());
		return new DeviceModuleDto(module.id(), display, module.slot(), module.partNumber(), module.serialNumber(),
			module.firstSeenDate(), module.lastSeenDate(), module.removed());
	}

	/**
	 * Maps a device family.
	 *
	 * @param family the family and its number of devices
	 * @param driver the driver of the family
	 * @return the representation
	 */
	public DeviceFamilyDto toDto(DeviceFamilyCount family, DeviceDriverDto driver) {
		return new DeviceFamilyDto(driver, family.family(), family.deviceCount());
	}

	/**
	 * Maps a device tag.
	 *
	 * @param tag the tag and its number of devices
	 * @return the representation
	 */
	public DeviceTagDto toDto(DeviceTagCount tag) {
		return new DeviceTagDto(tag.name(), tag.deviceCount());
	}

	/**
	 * Maps a part number.
	 *
	 * @param partNumber the part number and its number of modules
	 * @return the representation
	 */
	public PartNumberDto toDto(PartNumberCount partNumber) {
		return new PartNumberDto(partNumber.partNumber(), partNumber.moduleCount());
	}

	/**
	 * Maps a software version.
	 *
	 * @param version the software version and its number of devices
	 * @return the representation
	 */
	public SoftwareVersionDto toDto(SoftwareVersionCount version) {
		return new SoftwareVersionDto(version.version(), version.deviceCount());
	}

	/**
	 * Maps a device driver.
	 *
	 * @param driver the driver
	 * @return the representation
	 */
	public DeviceDriverDto toDto(DeviceDriver driver) {
		List<DeviceDriverDto.Attribute> attributes = driver.getAttributes().stream()
			.sorted(Comparator.comparing(AttributeDefinition::getLevel).thenComparing(AttributeDefinition::getName))
			.map(a -> new DeviceDriverDto.Attribute(a.getName(), a.getTitle(), a.getType(), a.getLevel(), a.isComparable(),
				a.isSearchable(), a.isCheckable()))
			.toList();
		List<DeviceDriverDto.Option> options = driver.getOptions().entrySet().stream()
			.sorted(Map.Entry.comparingByKey())
			.map(Map.Entry::getValue)
			.map(this::toDto)
			.toList();
		List<DeviceDriverDto.Access> accesses = driver.getAccessDefinitions().entrySet().stream()
			.sorted(Map.Entry.comparingByKey())
			.map(Map.Entry::getValue)
			.map(a -> new DeviceDriverDto.Access(a.getName(), AccessProtocol.of(a.getProtocol()), a.getDescription(), a.getDefaultPort(), a.getGroup(),
				a.getPriority()))
			.toList();
		DeviceDriver.Location location = driver.getLocation();
		return new DeviceDriverDto(driver.getName(), driver.getDescription(), driver.getVersion(), driver.getAuthor(),
			driver.getPriority(), driver.getProtocols().stream().sorted().map(AccessProtocol::of).toList(), driver.getCliMainModes().stream().sorted().toList(),
			driver.getSourceHash(), location == null ? null : new DeviceDriverDto.Location(location.getType(), location.getFileName()),
			attributes, options, accesses);
	}

	private DeviceDriverDto.Option toDto(OptionDefinition option) {
		return new DeviceDriverDto.Option(option.getName(), option.getTitle(), option.getType(), option.getChoices(),
			option.getDefaultValue());
	}
}
