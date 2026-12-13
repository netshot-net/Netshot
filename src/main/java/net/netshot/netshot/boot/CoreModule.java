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
package net.netshot.netshot.boot;

import net.netshot.netshot.feature.aaa.user.UserSessions;
import net.netshot.netshot.feature.access.DeviceReads;
import net.netshot.netshot.feature.credentials.CredentialSetAssembler;
import net.netshot.netshot.feature.driver.DriverRegistry;
import net.netshot.netshot.feature.inventory.config.attribute.BinaryFileStorage;
import net.netshot.netshot.feature.inventory.group.DynamicGroups;
import net.netshot.netshot.feature.vault.VaultManager;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.database.DatabaseService;
import net.netshot.netshot.platform.database.LocalSecretConverter;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.event.DomainEvents;

/**
 * The objects every feature uses: the configuration, the database access, the repositories and the data access
 * components built on them, the secrets, the domain events, the device drivers, the refresher of the dynamic groups, the Vault manager and the web sessions of the
 * users.
 *
 * @param config the configuration store
 * @param database the database access (the connection pools, a service)
 * @param transactions the transaction support
 * @param secretConverter the converter of the encrypted columns
 * @param repositories the repositories
 * @param credentialSetAssembler assembles the credential sets with their Vault instances
 * @param binaryFiles the storage of the binary file attributes
 * @param deviceReads the reads of the device accesses and the device scripts
 * @param domainEvents the domain events
 * @param driverRegistry the device drivers (a service)
 * @param dynamicGroups the refresher of the dynamic groups
 * @param vaultManager the Vault manager (the secret resolver of the device accesses)
 * @param userSessions the web sessions of the users (held by the REST server, ended on user changes)
 */
public record CoreModule(
	ConfigStore config,
	DatabaseService database,
	Transactions transactions,
	LocalSecretConverter secretConverter,
	Repositories repositories,
	CredentialSetAssembler credentialSetAssembler,
	BinaryFileStorage binaryFiles,
	DeviceReads deviceReads,
	DomainEvents domainEvents,
	DriverRegistry driverRegistry,
	DynamicGroups dynamicGroups,
	VaultManager vaultManager,
	UserSessions userSessions) {

	/**
	 * Builds the module.
	 *
	 * @param config the configuration store
	 * @param driverRegistry the device drivers
	 * @return the module
	 */
	public static CoreModule create(ConfigStore config, DriverRegistry driverRegistry) {
		DatabaseService database = new DatabaseService(config);
		Transactions transactions = new Transactions(database);
		LocalSecretConverter secretConverter = new LocalSecretConverter(database.encryptionPassword());
		Repositories repositories = Repositories.create(secretConverter);
		DeviceReads deviceReads = new DeviceReads(transactions, repositories.device(), repositories.config(), repositories.diagnosticResult(),
			repositories.credentialSet());
		return new CoreModule(config, database, transactions, secretConverter, repositories,
			new CredentialSetAssembler(repositories.vaultInstance()), new BinaryFileStorage(config), deviceReads, new DomainEvents(), driverRegistry,
			new DynamicGroups(transactions, driverRegistry, repositories.group()),
			new VaultManager(transactions, repositories.vaultInstance(), config), new UserSessions());
	}
}
