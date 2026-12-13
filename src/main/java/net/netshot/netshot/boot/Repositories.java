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

import net.netshot.netshot.feature.aaa.user.ApiTokenRepository;
import net.netshot.netshot.feature.aaa.user.UserRepository;
import net.netshot.netshot.feature.compliance.HardwareRuleRepository;
import net.netshot.netshot.feature.compliance.PolicyRepository;
import net.netshot.netshot.feature.compliance.RuleRepository;
import net.netshot.netshot.feature.compliance.SoftwareRuleRepository;
import net.netshot.netshot.feature.credentials.CredentialSetRepository;
import net.netshot.netshot.feature.diagnostic.DiagnosticRepository;
import net.netshot.netshot.feature.domain.DomainRepository;
import net.netshot.netshot.feature.hook.HookRepository;
import net.netshot.netshot.feature.inventory.config.ConfigRepository;
import net.netshot.netshot.feature.inventory.device.DeviceInventoryRepository;
import net.netshot.netshot.feature.inventory.device.DeviceRepository;
import net.netshot.netshot.feature.inventory.diagnostic.DiagnosticResultRepository;
import net.netshot.netshot.feature.inventory.group.GroupRepository;
import net.netshot.netshot.feature.report.ReportRepository;
import net.netshot.netshot.feature.task.TaskRepository;
import net.netshot.netshot.feature.userscript.ScriptRepository;
import net.netshot.netshot.feature.vault.VaultInstanceRepository;
import net.netshot.netshot.platform.database.LocalSecretConverter;

/**
 * The repositories of the application, one of each (they are stateless, and shared by the features). The objects
 * built on them which the features share (the assembler of the credential sets, the storage of the binary files, the
 * reads of the device accesses) are components of the {@link CoreModule}.
 *
 * @param config the configurations
 * @param diagnosticResult the diagnostic results
 * @param credentialSet the credential sets
 * @param device the devices
 * @param deviceInventory the inventory of the devices (families, modules, interfaces...)
 * @param domain the domains
 * @param group the device groups
 * @param policy the compliance policies
 * @param rule the compliance rules and their results
 * @param softwareRule the software rules
 * @param hardwareRule the hardware rules
 * @param task the tasks
 * @param diagnostic the diagnostics
 * @param vaultInstance the Vault instances
 * @param user the users
 * @param apiToken the API tokens
 * @param report the reports
 * @param script the device scripts
 * @param hook the hooks
 */
public record Repositories(
	ConfigRepository config,
	DiagnosticResultRepository diagnosticResult,
	CredentialSetRepository credentialSet,
	DeviceRepository device,
	DeviceInventoryRepository deviceInventory,
	DomainRepository domain,
	GroupRepository group,
	PolicyRepository policy,
	RuleRepository rule,
	SoftwareRuleRepository softwareRule,
	HardwareRuleRepository hardwareRule,
	TaskRepository task,
	DiagnosticRepository diagnostic,
	VaultInstanceRepository vaultInstance,
	UserRepository user,
	ApiTokenRepository apiToken,
	ReportRepository report,
	ScriptRepository script,
	HookRepository hook) {

	/**
	 * Builds the repositories.
	 *
	 * @param secrets the converter of the encrypted columns
	 * @return the repositories
	 */
	public static Repositories create(LocalSecretConverter secrets) {
		ConfigRepository configs = new ConfigRepository();
		DiagnosticResultRepository diagnosticResult = new DiagnosticResultRepository();
		CredentialSetRepository credentialSet = new CredentialSetRepository(secrets);
		DeviceRepository device = new DeviceRepository(configs, diagnosticResult, credentialSet);
		VaultInstanceRepository vaultInstance = new VaultInstanceRepository(secrets);
		return new Repositories(configs, diagnosticResult, credentialSet, device, new DeviceInventoryRepository(),
			new DomainRepository(), new GroupRepository(), new PolicyRepository(), new RuleRepository(), new SoftwareRuleRepository(),
			new HardwareRuleRepository(), new TaskRepository(secrets), new DiagnosticRepository(), vaultInstance, new UserRepository(),
			new ApiTokenRepository(), new ReportRepository(), new ScriptRepository(), new HookRepository());
	}
}
