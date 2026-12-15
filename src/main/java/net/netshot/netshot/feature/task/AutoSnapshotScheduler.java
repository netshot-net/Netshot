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
package net.netshot.netshot.feature.task;

import static net.netshot.netshot.platform.database.schema.Tables.DEVICE;
import static net.netshot.netshot.platform.database.schema.Tables.NETWORK_INTERFACE;
import static net.netshot.netshot.platform.database.schema.Tables.NETWORK_INTERFACE_IP4ADDRESSES;
import static net.netshot.netshot.platform.database.schema.Tables.NETWORK_INTERFACE_IP6ADDRESSES;

import java.util.List;
import java.util.Objects;

import org.jooq.Condition;
import org.jooq.DSLContext;
import org.jooq.Record1;
import org.jooq.Select;
import org.jooq.impl.DSL;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.feature.inventory.device.DeviceRepository;
import net.netshot.netshot.feature.task.engine.TaskManager;
import net.netshot.netshot.feature.task.type.TakeSnapshotTask;
import net.netshot.netshot.platform.config.Config;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.config.Setting;
import net.netshot.netshot.platform.net.IpAddresses;
import net.netshot.netshot.platform.net.Network6Address;
import net.netshot.netshot.platform.net.NetworkAddress;

/**
 * Schedules the automatic snapshots of the devices which signal a configuration change
 * (syslog message, SNMP trap, cluster notification).
 */
@Slf4j
public class AutoSnapshotScheduler {

	/**
	 * The settings of the automatic snapshots.
	 *
	 * @param autoSnapshotAnyIp whether a message from any IP address of a device (not only the management one)
	 *        triggers an automatic snapshot
	 * @param autoSnapshotInterval the minutes to wait before starting an automatic snapshot
	 */
	public record Settings(boolean autoSnapshotAnyIp, int autoSnapshotInterval) {

		/** Whether a message from any IP address of a device triggers an automatic snapshot. */
		static final Setting<Boolean> ANY_IP = Setting.bool("netshot.snapshots.auto.anyip").defaultValue(false).live();

		/** Minutes to wait before starting an automatic snapshot. */
		static final Setting<Integer> INTERVAL = Setting.integer("netshot.snapshots.auto.interval")
			.defaultValue(10).range(1, 60 * 24 * 7).live();

		/**
		 * Reads the settings.
		 * @param config the configuration
		 * @return the settings
		 */
		static Settings from(Config config) {
			return new Settings(config.get(ANY_IP), config.get(INTERVAL));
		}
	}

	private final ConfigStore.Binding<Settings> settings;
	private final TaskSubmitter taskSubmitter;
	private final TaskManager taskManager;
	private final AutoSnapshotQueue queue;
	private final DeviceRepository deviceRepository;

	/**
	 * Creates the scheduler.
	 * @param taskSubmitter what new tasks are handed to
	 * @param config the configuration store, to read the settings from
	 * @param taskManager the task manager (to know whether the local instance is a cluster member)
	 * @param queue the devices with a queued automatic snapshot
	 * @param deviceRepository the device repository
	 */
	public AutoSnapshotScheduler(TaskSubmitter taskSubmitter, ConfigStore config, TaskManager taskManager, AutoSnapshotQueue queue,
		DeviceRepository deviceRepository) {
		this.taskSubmitter = taskSubmitter;
		this.settings = config.bind(Settings::from);
		this.taskManager = taskManager;
		this.queue = queue;
		this.deviceRepository = deviceRepository;
	}

	/**
	 * Gets the settings.
	 * @return the settings
	 */
	public Settings getSettings() {
		return this.settings.get();
	}

	/**
	 * Schedules a snapshot of the device(s) a message comes from, if needed.
	 * @param drivers the names of the drivers which recognized the message
	 * @param address the address the message comes from
	 * @return true if a snapshot is scheduled (or was already)
	 */
	public boolean scheduleSnapshotIfNeeded(List<String> drivers, NetworkAddress address) {
		log.debug("Request to take a snapshot of device with IP {}, if necessary.", address.getCanonicalIp());
		List<Device> devices;
		try {
			log.trace("Retrieving the device.");
			devices = this.taskManager.transactions().read(dsl -> this.findSenders(dsl, address).stream()
				.map(deviceId -> this.deviceRepository.find(dsl, deviceId)).filter(Objects::nonNull).toList());
		}
		catch (Exception e) {
			log.error("Error while checking whether the snapshot is needed or not.", e);
			return true;
		}
		if (devices.isEmpty()) {
			log.warn("No device with such IP address {} in the database.", address.getCanonicalIp());
			return false;
		}

		boolean scheduled = false;
		for (Device device : devices) {
			if (!drivers.contains(device.driver())) {
				log.warn("The driver {} of the device {} in database isn't in the list of drivers requesting a snapshot (address {}).",
					device.driver(), device.id(), device.mgmtAddress());
			}
			else if (TaskManager.Mode.CLUSTER_MEMBER.equals(this.taskManager.getMode())) {
				log.debug("The local instance is cluster member: sending notification to master for an auto snapshot of device ID {}", device.id());
				this.taskManager.cluster().requestAutoSnapshot(device.id());
				scheduled = true;
			}
			else {
				scheduled |= this.scheduleSnapshotIfNeeded(device);
			}
		}
		return scheduled;
	}

	/**
	 * Finds the devices in production a message may come from: the ones managed at its address (several ones if a device
	 * is known by its IP address and by its name), otherwise, if any IP address is accepted, the one with this address on
	 * an interface (none if there are several ones: an address which isn't unique doesn't identify a device).
	 * @param dsl the jOOQ context
	 * @param address the address the message comes from
	 * @return the device IDs
	 */
	private List<Long> findSenders(DSLContext dsl, NetworkAddress address) {
		Condition inProduction = DEVICE.STATUS.eq(Device.Status.INPRODUCTION.name());
		Condition managedAt = DEVICE.CACHED_IP_ADDRESS.eq(address.getInetAddress());
		List<Long> ids = dsl.select(DEVICE.ID).from(DEVICE).where(inProduction, managedAt).orderBy(DEVICE.ID).fetch(DEVICE.ID);
		if (ids.size() > 1 && address.getInetAddress().isLinkLocalAddress()) {
			// The same link-local address can be used on several links: the management address has the right zone
			String scoped = IpAddresses.formatScoped(address.getInetAddress());
			ids = dsl.select(DEVICE.ID).from(DEVICE).where(inProduction, managedAt, DSL.lower(DEVICE.MGMT_ADDRESS).eq(DSL.lower(DSL.val(scoped))))
				.orderBy(DEVICE.ID).fetch(DEVICE.ID);
		}
		if (!ids.isEmpty() || !this.settings.get().autoSnapshotAnyIp()) {
			return ids;
		}
		log.debug("No device with such management IP {} in the database. Looking for this address in the interface table.",
			address.getCanonicalIp());
		Select<Record1<Long>> interfaces = address instanceof Network6Address
			? DSL.select(NETWORK_INTERFACE_IP6ADDRESSES.NETWORK_INTERFACE).from(NETWORK_INTERFACE_IP6ADDRESSES)
				.where(NETWORK_INTERFACE_IP6ADDRESSES.ADDRESS.eq(address.getInetAddress()))
			: DSL.select(NETWORK_INTERFACE_IP4ADDRESSES.NETWORK_INTERFACE).from(NETWORK_INTERFACE_IP4ADDRESSES)
				.where(NETWORK_INTERFACE_IP4ADDRESSES.ADDRESS.eq(address.getInetAddress()));
		ids = dsl.selectDistinct(DEVICE.ID).from(DEVICE).join(NETWORK_INTERFACE).on(NETWORK_INTERFACE.DEVICE.eq(DEVICE.ID))
			.where(inProduction, NETWORK_INTERFACE.ID.in(interfaces)).limit(2).fetch(DEVICE.ID);
		if (ids.size() > 1) {
			log.warn("Several devices have an interface with the IP address {}: unable to tell which one sent the message.", address.getCanonicalIp());
			return List.of();
		}
		return ids;
	}

	public boolean scheduleSnapshotIfNeeded(long deviceId) {
		log.debug("Request to take a snapshot of device ID {}.", deviceId);
		Device device;
		try {
			log.trace("Retrieving the device.");
			device = this.taskManager.transactions().read(dsl -> this.deviceRepository.find(dsl, deviceId));
			if (device == null) {
				log.warn("No device with such ID {} in the database.", deviceId);
				return false;
			}
		}
		catch (Exception e) {
			log.error("Error while checking whether the snapshot is needed or not.", e);
			return true;
		}

		return this.scheduleSnapshotIfNeeded(device);
	}

	private boolean scheduleSnapshotIfNeeded(Device device) {
		if (!this.queue.markQueued(device.id())) {
			log.debug("A snapshot task is already scheduled.");
			return true;
		}
		try {
			Task snapshot = TakeSnapshotTask.of(device, "Automatic snapshot after config change", "Auto", true, false, false)
				.scheduledIn(this.settings.get().autoSnapshotInterval());
			this.taskSubmitter.submit(snapshot);
		}
		catch (Exception e) {
			log.error("Error while scheduling the automatic snapshot.", e);
		}
		return true;
	}

}
