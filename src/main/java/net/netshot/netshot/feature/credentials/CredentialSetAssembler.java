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
package net.netshot.netshot.feature.credentials;

import org.jooq.DSLContext;

import net.netshot.netshot.feature.credentials.CredentialSetDefinition.Kind;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.AuthProtocol;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.PrivProtocol;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.vault.SecretChange;
import net.netshot.netshot.feature.vault.VaultException;
import net.netshot.netshot.feature.vault.VaultInstance;
import net.netshot.netshot.feature.vault.VaultInstanceRepository;
import net.netshot.netshot.feature.vault.VaultKeyPath;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.secret.Secret;

/**
 * Builds a credential set from a {@link CredentialSetDefinition}, over the existing one (whose secrets are kept
 * unless the definition changes them), and checks that the result is complete: the secrets each kind needs are
 * set (locally or in a Vault instance), and the referenced Vault instances exist (with valid paths), and allow the
 * non-admin use for a credential set specific to a device.
 */
public final class CredentialSetAssembler {

	/** The Vault instances (to check the referenced ones exist). */
	private final VaultInstanceRepository vaultInstanceRepository;

	/**
	 * Instantiates the assembler.
	 *
	 * @param vaultInstanceRepository the Vault instance repository (to check the referenced Vault instances)
	 */
	public CredentialSetAssembler(VaultInstanceRepository vaultInstanceRepository) {
		this.vaultInstanceRepository = vaultInstanceRepository;
	}

	private static DeviceCredentialSet blank(Kind kind) {
		return switch (kind) {
			case SSH -> DeviceSshAccount.builder().build();
			case SSH_KEY -> DeviceSshKeyAccount.builder().build();
			case TELNET -> DeviceTelnetAccount.builder().build();
			case HTTP -> DeviceHttpAccount.builder().build();
			case SNMP_V1 -> DeviceSnmpv1Community.builder().build();
			case SNMP_V2C -> DeviceSnmpv2cCommunity.builder().build();
			case SNMP_V3 -> DeviceSnmpv3Community.builder().build();
		};
	}

	/**
	 * Applies the change of a field, checking the Vault instance it refers to.
	 *
	 * @param dsl the jOOQ context
	 * @param deviceSpecific whether the credential set is specific to a device (its Vault references are device-level
	 *        ones, which need a Vault instance allowing the non-admin use)
	 * @param property the name of the property (for the error)
	 * @param change what to do, null for unchanged
	 * @param current the current state of the field (null if not set)
	 * @param required whether the field must be set at the end
	 * @return the new state (null if not set)
	 * @throws NetshotException if the Vault instance doesn't exist (or doesn't allow the non-admin use, for a device-specific
	 *         credential set), the Vault path is invalid, or a required field is empty
	 */
	private Secret apply(DSLContext dsl, boolean deviceSpecific, String property, SecretChange change, Secret current, boolean required) {
		SecretChange effective = change == null ? SecretChange.UNCHANGED : change;
		if (effective instanceof SecretChange.Referenced r) {
			VaultInstance instance = this.vaultInstanceRepository.find(dsl, r.vaultInstanceId());
			if (instance == null) {
				throw NetshotException.invalidParameter(property + "Vault", "The Vault instance %d doesn't exist.".formatted(r.vaultInstanceId()));
			}
			if (deviceSpecific && !instance.nonAdminUse()) {
				// The message doesn't tell whether it exists: the users who aren't administrators don't see such instances
				throw NetshotException.invalidParameter(property + "Vault",
					"The Vault instance %d doesn't exist or can't be used in device-specific credentials.".formatted(r.vaultInstanceId()));
			}
			try {
				VaultKeyPath.parse(r.vaultPath());
			}
			catch (VaultException e) {
				throw NetshotException.invalidParameter(property + "Vault", e.getMessage());
			}
		}
		Secret result = effective.applyTo(current, deviceSpecific);
		if (required && result == null) {
			throw NetshotException.invalidParameter(property, "The property '%s' is required for this type of credential set.".formatted(property));
		}
		return result;
	}

	/**
	 * Builds a credential set.
	 *
	 * @param dsl the jOOQ context
	 * @param existing the stored credential set to change, or null for a new one
	 * @param definition the definition
	 * @param domain the domain the credential set is restricted to, or null
	 * @param deviceSpecific whether the credential set is specific to a device (it can then only refer to the Vault
	 *        instances which allow the non-admin use)
	 * @return the credential set, to store
	 * @throws NetshotException if the definition is invalid or incomplete
	 */
	public DeviceCredentialSet assemble(DSLContext dsl, DeviceCredentialSet existing, CredentialSetDefinition definition, Domain domain,
			boolean deviceSpecific) {
		String name = definition.name() == null ? "" : definition.name().trim();
		if (name.isEmpty()) {
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_CREDENTIALS_NAME, "Invalid name for the credential set");
		}
		DeviceCredentialSet base = existing != null ? existing : blank(definition.kind());
		DeviceCredentialSet result = switch (base) {
			case DeviceSshAccount b -> b.toBuilder()
				.username(apply(dsl, deviceSpecific, "username", definition.username(), b.username(), true))
				.password(apply(dsl, deviceSpecific, "password", definition.password(), b.password(), true))
				.superPassword(apply(dsl, deviceSpecific, "superPassword", definition.superPassword(), b.superPassword(), false))
				.build();
			case DeviceSshKeyAccount b -> b.toBuilder()
				.username(apply(dsl, deviceSpecific, "username", definition.username(), b.username(), true))
				.password(apply(dsl, deviceSpecific, "password", definition.password(), b.password(), false))
				.superPassword(apply(dsl, deviceSpecific, "superPassword", definition.superPassword(), b.superPassword(), false))
				.privateKey(apply(dsl, deviceSpecific, "privateKey", definition.privateKey(), b.privateKey(), true))
				.build();
			case DeviceTelnetAccount b -> b.toBuilder()
				.username(apply(dsl, deviceSpecific, "username", definition.username(), b.username(), true))
				.password(apply(dsl, deviceSpecific, "password", definition.password(), b.password(), true))
				.superPassword(apply(dsl, deviceSpecific, "superPassword", definition.superPassword(), b.superPassword(), false))
				.build();
			case DeviceHttpAccount b -> b.toBuilder()
				.username(apply(dsl, deviceSpecific, "username", definition.username(), b.username(), true))
				.password(apply(dsl, deviceSpecific, "password", definition.password(), b.password(), true))
				.build();
			case DeviceSnmpv1Community b -> b.toBuilder()
				.community(apply(dsl, deviceSpecific, "community", definition.community(), b.community(), true))
				.build();
			case DeviceSnmpv2cCommunity b -> b.toBuilder()
				.community(apply(dsl, deviceSpecific, "community", definition.community(), b.community(), true))
				.build();
			case DeviceSnmpv3Community b -> {
				AuthProtocol authType = definition.authType() == null ? AuthProtocol.NONE : definition.authType();
				PrivProtocol privType = definition.privType() == null ? PrivProtocol.NONE : definition.privType();
				if (authType == AuthProtocol.NONE && privType != PrivProtocol.NONE) {
					throw NetshotException.invalidParameter("privType", "Privacy requires authentication: authType can't be NONE.");
				}
				// The keys of a protocol which is not used are dropped
				yield b.toBuilder()
					.username(apply(dsl, deviceSpecific, "username", definition.username(), b.username(), true))
					.authType(authType)
					.authKey(authType == AuthProtocol.NONE ? null : apply(dsl, deviceSpecific, "authKey", definition.authKey(), b.authKey(), true))
					.privType(privType)
					.privKey(privType == PrivProtocol.NONE ? null : apply(dsl, deviceSpecific, "privKey", definition.privKey(), b.privKey(), true))
					.build();
			}
		};
		return result.withIdentity(existing == null ? 0 : existing.id(), name, existing != null && existing.deviceSpecific())
			.withMgmtDomain(domain);
	}
}
