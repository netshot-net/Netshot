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
package net.netshot.netshot.feature.task.handler;

import static net.netshot.netshot.platform.database.schema.Tables.DEVICE;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.jooq.exception.DataAccessException;
import org.jooq.impl.DSL;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.credentials.CredentialSetRepository;
import net.netshot.netshot.feature.credentials.DeviceCredentialSet;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.net.IpAddresses;
import net.netshot.netshot.platform.net.NetworkAddress;
import net.netshot.netshot.feature.task.Task.Status;
import net.netshot.netshot.feature.task.Task;
import net.netshot.netshot.feature.task.TaskHandler;
import net.netshot.netshot.feature.task.TaskRun;
import net.netshot.netshot.feature.task.engine.ChildTaskOrchestrator;
import net.netshot.netshot.feature.task.type.DiscoverDeviceTypeTask;
import net.netshot.netshot.feature.task.type.ScanSubnetsTask;

/**
 * Schedules the discovery of every unknown address of some subnets.
 */
@Slf4j
public class ScanSubnetsHandler implements TaskHandler<ScanSubnetsTask> {

	private final ChildTaskOrchestrator childTaskOrchestrator;

	/** The transaction support. */
	private final Transactions transactions;
	private final CredentialSetRepository credentialSetRepository;

	/**
	 * Creates the handler.
	 * @param transactions the transaction support
	 * @param childTaskOrchestrator the child task orchestrator
	 * @param credentialSetRepository the credential set repository (the known SNMP communities)
	 */
	public ScanSubnetsHandler(Transactions transactions, ChildTaskOrchestrator childTaskOrchestrator,
		CredentialSetRepository credentialSetRepository) {
		this.transactions = transactions;
		this.childTaskOrchestrator = childTaskOrchestrator;
		this.credentialSetRepository = credentialSetRepository;
	}

	@Override
	public Class<ScanSubnetsTask> taskType() {
		return ScanSubnetsTask.class;
	}

	@Override
	public void run(Task task, ScanSubnetsTask spec, TaskRun run) {
		log.debug("Task {}. Starting scan subnet process.", task.id());

		List<Task> children = this.childTaskOrchestrator.reloadExistingChildren(run);
		if (children.isEmpty()) {
			Set<InetAddress> toScan = new LinkedHashSet<>();
			List<DeviceCredentialSet> knownCommunities;
			try {
				for (NetworkAddress subnet : spec.subnets()) {
					List<InetAddress> addresses = subnet.listAddresses();
					log.trace("Task {}. Will scan {}.", task.id(), subnet.getCanonicalPrefix());
					run.logger.info("Will scan {} (from {} to {})", subnet.getCanonicalPrefix(),
						IpAddresses.format(addresses.getFirst()), IpAddresses.format(addresses.getLast()));
					toScan.addAll(addresses);
					toScan.removeAll(new HashSet<>(this.transactions.read(dsl -> dsl.select(DEVICE.CACHED_IP_ADDRESS)
						.from(DEVICE)
						.where(DSL.condition("{0} <<= cast({1} as inet)", DEVICE.CACHED_IP_ADDRESS, DSL.val(subnet.getPrefix())))
						.fetch(DEVICE.CACHED_IP_ADDRESS))));
				}
			}
			catch (DataAccessException e) {
				log.error("Task {}. Error while retrieving the existing devices in the scope.",
					task.id(), e);
				run.logger.error("Error while checking the existing devices.");
				run.setStatus(Status.FAILURE);
				return;
			}

			try {
				knownCommunities = this.transactions.read(dsl -> this.credentialSetRepository.findAllSnmpCommunities(dsl, spec.domainId()));
			}
			catch (Exception e) {
				log.error("Task {}. Error while retrieving the communities.", task.id(), e);
				run.logger.error("Error while getting the communities.");
				run.setStatus(Status.FAILURE);
				return;
			}
			if (knownCommunities.size() == 0) {
				log.error("Task {}. No available SNMP community to scan devices.", task.id());
				run.logger.error("No available SNMP community to scan devices.");
				run.setStatus(Status.FAILURE);
				return;
			}
			log.trace("Task {}. Will try {} SNMP communities.", task.id(), knownCommunities.size());

			children = new ArrayList<>();
			for (InetAddress ip : toScan) {
				try {
					NetworkAddress address = NetworkAddress.hostAddress(ip);
					if (!address.isNormalUnicast()) {
						log.trace("Task {}. Bad address {} skipped.", task.id(), address.getCanonicalIp());
						run.logger.info("Skipping {}.", address.getCanonicalIp());
						continue;
					}
					run.logger.info("Adding a task to scan {}", address.getCanonicalIp());
					log.trace("Task {}. Will add a discovery task for device with IP {}.",
						task.id(), address.getCanonicalIp());
					Set<Long> credentialSetIds = new HashSet<>();
					for (DeviceCredentialSet credentialSet : knownCommunities) {
						credentialSetIds.add(credentialSet.id());
					}
					children.add(DiscoverDeviceTypeTask.of(address.getCanonicalIp(), spec.domainId(), credentialSetIds, task.comments(), task.author()));
				}
				catch (Exception e) {
					log.error("Task {}. Error while adding discovery task.", task.id(), e);
					run.logger.error("Error while adding discover device type: {}", e.getMessage());
				}
			}
			children = this.childTaskOrchestrator.preCreateChildren(run, children);
		}

		run.setStatus(this.childTaskOrchestrator.orchestrateChildren(run, children));
	}

}
