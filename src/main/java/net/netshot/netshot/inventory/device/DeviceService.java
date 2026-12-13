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
package net.netshot.netshot.inventory.device;

import java.net.InetAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.jooq.DSLContext;
import org.jooq.exception.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.credentials.CredentialSetAssembler;
import net.netshot.netshot.credentials.CredentialSetRepository;
import net.netshot.netshot.domain.Domain;
import net.netshot.netshot.domain.DomainRepository;
import net.netshot.netshot.driver.DeviceDriver;
import net.netshot.netshot.driver.DriverRegistry;
import net.netshot.netshot.inventory.device.Device.Status;
import net.netshot.netshot.inventory.group.DynamicGroups;
import net.netshot.netshot.platform.database.DatabaseErrors;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.database.Versions;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.inventory.config.attribute.BinaryFileStorage;

/**
 * The device use cases: list, read, edit and delete devices (adding one is a task use case,
 * see {@code task.DeviceCreationService}).
 *
 * <p>Each public method is one use case. It opens its own transactions (through
 * {@link Transactions}), reports the failures the API clients know as a
 * {@link NetshotException} carrying the {@link ErrorCode}, and runs the side effects of a
 * use case (refresh of the dynamic groups, removal of files) explicitly,
 * after the transaction has been committed. It knows nothing of HTTP.</p>
 *
 * <p>The devices it returns are records loaded with everything their representation reads
 * (see {@link DeviceRepository}).</p>
 */
@Slf4j
public class DeviceService {

	/** Authentication, Authorization, Accounting logger. */
	private static final Logger AAA_LOG = LoggerFactory.getLogger("AAA");

	private final Transactions transactions;
	private final DeviceRepository repository;
	private final DriverRegistry driverRegistry;
	private final DomainRepository domainRepository;
	private final CredentialSetRepository credentialSetRepository;

	/** The refresher of the dynamic groups. */
	private final DynamicGroups dynamicGroups;
	private final CredentialSetAssembler credentialSetAssembler;
	private final BinaryFileStorage binaryFiles;

	/**
	 * Instantiates the service.
	 *
	 * @param transactions the transaction support
	 * @param repository the device repository
	 * @param driverRegistry the loaded device drivers
	 * @param dynamicGroups the refresher of the dynamic groups
	 * @param domainRepository the domain repository (to check the management domain)
	 * @param credentialSetRepository the credential set repository (to check the credentials)
	 * @param credentialSetAssembler the credential set assembler (the specific credential sets)
	 * @param binaryFiles the storage of the binary file attributes
	 */
	public DeviceService(Transactions transactions, DeviceRepository repository,
		DriverRegistry driverRegistry, DynamicGroups dynamicGroups, DomainRepository domainRepository,
		CredentialSetRepository credentialSetRepository, CredentialSetAssembler credentialSetAssembler, BinaryFileStorage binaryFiles) {
		this.dynamicGroups = dynamicGroups;
		this.transactions = transactions;
		this.repository = repository;
		this.driverRegistry = driverRegistry;
		this.domainRepository = domainRepository;
		this.credentialSetRepository = credentialSetRepository;
		this.credentialSetAssembler = credentialSetAssembler;
		this.binaryFiles = binaryFiles;
	}

	/**
	 * Gets a device with all its details (see {@link DeviceRepository} for what is loaded).
	 *
	 * @param id the device ID
	 * @return the device
	 * @throws NetshotException if the device doesn't exist, or can't be read
	 */
	public Device get(long id) {
		return this.get(id, false);
	}

	/**
	 * Gets a device, from the read-only pool or from the primary database (to see a change just committed).
	 *
	 * @param id the device ID
	 * @param primary true to read the primary database
	 * @return the device
	 * @throws NetshotException if the device doesn't exist, or can't be read
	 */
	private Device get(long id, boolean primary) {
		Function<DSLContext, Device> work = dsl -> {
			Device device = this.repository.find(dsl, id);
			if (device == null) {
				throw new NetshotException(ErrorCode.NETSHOT_DEVICE_NOT_FOUND, "Can't find this device");
			}
			return device;
		};
		try {
			return primary ? this.transactions.readPrimary(work) : this.transactions.read(work);
		}
		catch (DataAccessException e) {
			log.error("Unable to fetch the device", e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to fetch the device");
		}
	}

	/**
	 * Replaces the editable properties of a device, if it is at a given version: the new properties are computed
	 * from the device as it is, which can't change meanwhile (to apply a patch).
	 *
	 * @param id the device ID
	 * @param change gives the new properties from the current device
	 * @param expectedVersion the version the device must be at, or null for any
	 * @return the device as it is once edited, as {@link #get(long)} returns it (read from the primary database, which
	 *         holds the change for sure)
	 * @throws NetshotException if the device doesn't exist or isn't at the expected version, a property is invalid,
	 *         the management address is already used by an active device, or the device can't be stored
	 */
	public Device update(long id, Function<Device, DeviceChange> change, Long expectedVersion) {
		Edit edit;
		try {
			edit = this.transactions.write(dsl -> {
				Integer version = this.repository.lock(dsl, id);
				if (version == null) {
					throw new NetshotException(ErrorCode.NETSHOT_DEVICE_NOT_FOUND, "The device doesn't exist.");
				}
				Versions.check("device", version, expectedVersion);
				Device existing = this.repository.find(dsl, id);
				Device edited = this.applyChange(dsl, existing, change.apply(existing));
				if (!Device.Status.DISABLED.equals(edited.status())) {
					DeviceSummary duplicate = this.repository.findActiveByMgmtAddress(dsl, edited.mgmtAddress(), edited.id());
					if (duplicate != null) {
						throw new NetshotException(ErrorCode.NETSHOT_DUPLICATE_DEVICE, String.format(
							"The device '%s' (%d) already exists with this IP address.",
							duplicate.name(), duplicate.id()));
					}
				}
				this.repository.save(dsl, existing, edited);
				return new Edit(existing, edited);
			});
			AAA_LOG.info("{} has been edited.", edit.edited());
		}
		catch (DataAccessException e) {
			log.error("Cannot edit the device.", e);
			if (DatabaseErrors.isUniqueViolation(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_DUPLICATE_DEVICE, "A device with this IP address already exists.");
			}
			if (DeviceRepository.isUnknownDomain(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_INVALID_DOMAIN, "Unable to find the domain");
			}
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to save the device.");
		}
		if (!edit.edited().mgmtAddress().equals(edit.existing().mgmtAddress())) {
			this.refreshCachedIpAddress(id, edit.edited().mgmtAddress());
		}
		this.dynamicGroups.refreshAllGroupsOfOneDevice(id);
		return this.get(id, true);
	}

	/**
	 * A change of a device.
	 *
	 * @param existing the device before the change
	 * @param edited the device once changed
	 */
	private record Edit(Device existing, Device edited) {
	}

	/**
	 * Resolves the new management address of a device, outside of any transaction (a name resolution can be slow),
	 * and records the IP address it resolves to. A failure is only logged: the address is resolved again whenever
	 * the device is connected to.
	 *
	 * @param id the device ID
	 * @param mgmtAddress the management address
	 */
	private void refreshCachedIpAddress(long id, String mgmtAddress) {
		InetAddress ipAddress = Device.resolveIpAddress(mgmtAddress);
		if (ipAddress == null) {
			return;
		}
		try {
			this.transactions.run(dsl -> this.repository.saveCachedIpAddress(dsl, id, mgmtAddress, ipAddress));
		}
		catch (DataAccessException e) {
			log.error("Unable to save the IP address of the device {}.", id, e);
		}
	}

	private Device applyChange(DSLContext dsl, Device device, DeviceChange change) {
		if (!change.mgmtAddress().equals(device.mgmtAddress())) {
			DeviceValidation.validateMgmtAddress(change.mgmtAddress(), false);
		}
		DeviceValidation.validateTags(change.tags() == null ? null : List.copyOf(change.tags()));
		DeviceValidation.validateComments(change.comments());
		Domain domain = this.domainRepository.find(dsl, change.mgmtDomainId());
		if (domain == null) {
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_DOMAIN, "Invalid domain");
		}
		DeviceDriver driver = this.driverRegistry.getDriverByName(device.driver());
		List<DeviceAccess> accesses = DeviceValidation.validateAccesses(this.credentialSetRepository, dsl, driver,
			change.accesses() == null ? List.of() : change.accesses(), change.specificCredentials());
		accesses = DeviceValidation.applySpecificCredentials(this.credentialSetRepository, this.credentialSetAssembler, dsl, driver, device.accesses(), accesses,
			change.specificCredentials());
		Map<String, Object> options = DeviceValidation.validateOptions(driver, change.options());
		Device.DeviceBuilder edited = device.toBuilder()
			.status(change.status() == null ? Status.INPRODUCTION : change.status())
			.comments(change.comments() == null ? "" : change.comments())
			.mgmtAddress(change.mgmtAddress())
			.mgmtDomain(domain)
			.accesses(Device.mergeAccesses(device.accesses(), accesses))
			.options(options == null ? Map.of() : options)
			.tags(Device.normalizeTags(change.tags()));
		if (!change.mgmtAddress().equals(device.mgmtAddress())) {
			// The new address is resolved once the change is committed (see refreshCachedIpAddress)
			edited.cachedIpAddress(null);
		}
		return edited.build();
	}

	/**
	 * Deletes a device if it is at a given version, with everything attached to it.
	 *
	 * @param id the device ID
	 * @param expectedVersion the version the device must be at, or null for any
	 * @throws NetshotException if the device doesn't exist, isn't at the expected version, other objects use it, or it can't be deleted
	 */
	public void delete(long id, Long expectedVersion) {
		List<Path> filesToDelete;
		try {
			filesToDelete = this.transactions.write(dsl -> {
				Integer version = this.repository.lock(dsl, id);
				if (version == null) {
					throw new NetshotException(ErrorCode.NETSHOT_DEVICE_NOT_FOUND, "The device doesn't exist.");
				}
				Versions.check("device", version, expectedVersion);
				List<Path> paths = this.repository.findConfigBinaryFiles(dsl, id).stream()
					.map(file -> this.binaryFiles.filePath(file.attribute(), id, file.configId()))
					.toList();
				this.repository.remove(dsl, id);
				return paths;
			});
		}
		catch (DataAccessException e) {
			log.error("Unable to delete the device {}.", id, e);
			if (DatabaseErrors.isForeignKeyViolation(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_DEVICE_IN_USE,
					"Unable to delete the device, there must be other objects using it.");
			}
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to delete the device");
		}
		AAA_LOG.info("Device of ID {} has been deleted.", id);
		for (Path path : filesToDelete) {
			try {
				Files.delete(path);
			}
			catch (Exception e) {
				log.error("Error while removing binary file {}", path, e);
			}
		}
	}
}
