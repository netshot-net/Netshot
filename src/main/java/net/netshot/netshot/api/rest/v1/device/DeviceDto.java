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

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.api.rest.v1.Ref;
import net.netshot.netshot.api.rest.v1.domain.DomainDto;
import net.netshot.netshot.api.rest.v1.group.GroupDto;
import net.netshot.netshot.feature.inventory.compliance.ConformanceLevel;
import net.netshot.netshot.feature.inventory.device.Device;

/**
 * A device. The interfaces, modules, configurations, tasks and results of a device are sub-resources
 * ({@code /devices/{id}/interfaces}...).
 *
 * @param id the ID
 * @param url the path of the device
 * @param display the display name
 * @param revision the revision, incremented on each change (the ETag)
 * @param changeDate the date of the last change
 * @param creationDate the creation date
 * @param creator the user who added the device
 * @param name the name
 * @param mgmtAddress the management address (IP address or host name)
 * @param status the status
 * @param mgmtDomain the management domain
 * @param family the family (model range)
 * @param driver the name of the driver
 * @param driverDescription the description of the driver
 * @param networkClass the network class
 * @param softwareVersion the software version
 * @param softwareLevel the software compliance level
 * @param serialNumber the serial number
 * @param location the location
 * @param contact the contact
 * @param comments the comments
 * @param cachedIpAddress the IP address the management address last resolved to
 * @param compliant whether the device has no non-conforming configuration compliance result
 * @param endOfLife whether the device is past its end of life date
 * @param endOfSale whether the device is past its end of sale date
 * @param eolDate the end of life date
 * @param eolModule the module responsible for the end of life
 * @param eosDate the end of sale date
 * @param eosModule the module responsible for the end of sale
 * @param lastSnapshotSuccessDate when the last snapshot succeeded (null if never)
 * @param lastSnapshotFailureDate when the last snapshot failed (null if never)
 * @param tags the tags
 * @param virtualDevices the names of the virtual devices
 * @param vrfInstances the names of the VRF instances
 * @param options the values of the driver options
 * @param attributes the attributes collected by the driver
 * @param accesses the per-access settings
 * @param ownerGroups the groups the device belongs to
 */
@Schema(name = "Device", description = "Device (network or security equipment)")
public record DeviceDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the device")
	@Nonnull String url,
	@Schema(description = "The display name")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag)")
	@Nonnull Long revision,
	@Schema(description = "The date of the last change")
	Instant changeDate,
	@Schema(description = "The creation date")
	Instant creationDate,
	@Schema(description = "The user who added the device")
	String creator,
	@Schema(description = "The name")
	@Brief @Nonnull String name,
	@Schema(description = "The management address (IP address or host name)")
	@Brief @Nonnull String mgmtAddress,
	@Schema(description = "The status")
	@Brief @Nonnull Device.Status status,
	@Schema(description = "The management domain")
	@Ref @Nonnull DomainDto mgmtDomain,
	@Schema(description = "The family (model range)")
	@Brief String family,
	@Schema(description = "The name of the driver")
	@Brief String driver,
	@Schema(description = "The description of the driver")
	@Brief @Nonnull String driverDescription,
	@Schema(description = "The network class")
	@Brief Device.NetworkClass networkClass,
	@Schema(description = "The software version")
	String softwareVersion,
	@Schema(description = "The software compliance level")
	@Brief ConformanceLevel softwareLevel,
	@Schema(description = "The serial number")
	String serialNumber,
	@Schema(description = "The location")
	String location,
	@Schema(description = "The contact")
	String contact,
	@Schema(description = "The comments")
	String comments,
	@Schema(description = "The IP address the management address last resolved to")
	String cachedIpAddress,
	@Schema(description = "Whether the device has no non-conforming configuration compliance result")
	@Brief Boolean compliant,
	@Schema(description = "Whether the device is past its end of life date")
	@Brief @Nonnull Boolean endOfLife,
	@Schema(description = "Whether the device is past its end of sale date")
	@Brief @Nonnull Boolean endOfSale,
	@Schema(description = "The end of life date")
	LocalDate eolDate,
	@Schema(description = "The module responsible for the end of life")
	DeviceModuleDto eolModule,
	@Schema(description = "The end of sale date")
	LocalDate eosDate,
	@Schema(description = "The module responsible for the end of sale")
	DeviceModuleDto eosModule,
	@Schema(description = "When the last snapshot succeeded (null if never)")
	Instant lastSnapshotSuccessDate,
	@Schema(description = "When the last snapshot failed (null if never)")
	Instant lastSnapshotFailureDate,
	@Schema(description = "The tags")
	@Nonnull Set<String> tags,
	@Schema(description = "The names of the virtual devices")
	@Nonnull Set<String> virtualDevices,
	@Schema(description = "The names of the VRF instances")
	@Nonnull Set<String> vrfInstances,
	@Schema(description = "The values of the driver options")
	@Nonnull Map<String, Object> options,
	@Schema(description = "The attributes collected by the driver")
	@Nonnull List<DeviceAttributeDto> attributes,
	@Schema(description = "The per-access settings")
	@Nonnull List<DeviceAccessDto> accesses,
	@Schema(description = "The groups the device belongs to")
	@Ref @Nonnull List<GroupDto> ownerGroups) {

	/** The properties a device summary (the light list query) can fill. */
	public static final Set<String> SUMMARY_PROPERTIES = Set.of("id", "url", "display", "name", "mgmtAddress", "status",
		"family", "driver", "driverDescription", "networkClass", "softwareLevel", "compliant", "endOfLife", "endOfSale");
}
