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
package net.netshot.netshot.api.rest.v1.credentials;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.api.rest.v1.Ref;
import net.netshot.netshot.api.rest.v1.domain.DomainDto;
import net.netshot.netshot.feature.credentials.CredentialSetDefinition;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.AuthProtocol;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.PrivProtocol;

/**
 * A credential set. The secrets are never returned, not even masked: the {@code hasXxx} properties tell whether
 * they are set (locally or in a Vault instance), and the {@code xxxVault} ones where a Vault-backed value is read
 * from. The properties which don't apply to the type are null.
 *
 * @param id the ID
 * @param url the path of the credential set (null for a set specific to a device)
 * @param display the display name
 * @param revision the revision, incremented on each change (the ETag)
 * @param changeDate the date of the last change
 * @param name the name
 * @param type the type (SSH, SSH_KEY, TELNET, HTTP, SNMP_V1, SNMP_V2C, SNMP_V3)
 * @param mgmtDomain the domain the set is restricted to (null for all)
 * @param deviceSpecific whether the set is specific to a device access
 * @param username the local user name (CLI, HTTP and SNMPv3 sets; null if read from a Vault instance)
 * @param usernameVault where the user name is read from, if it is Vault-backed
 * @param hasPassword whether a password is set (SSH, Telnet, HTTP; the passphrase of the key for SSH_KEY)
 * @param passwordVault where the password is read from, if it is Vault-backed
 * @param hasSuperPassword whether a super (enable) password is set (SSH, SSH_KEY, Telnet)
 * @param superPasswordVault where the super password is read from, if it is Vault-backed
 * @param hasPrivateKey whether a private key is set (SSH_KEY)
 * @param privateKeyVault where the private key is read from, if it is Vault-backed
 * @param hasCommunity whether a community is set (SNMP_V1, SNMP_V2C)
 * @param communityVault where the community is read from, if it is Vault-backed
 * @param authType the SNMPv3 authentication protocol
 * @param hasAuthKey whether an SNMPv3 authentication key is set
 * @param authKeyVault where the authentication key is read from, if it is Vault-backed
 * @param privType the SNMPv3 privacy protocol
 * @param hasPrivKey whether an SNMPv3 privacy key is set
 * @param privKeyVault where the privacy key is read from, if it is Vault-backed
 */
@Schema(name = "CredentialSet", description = "Device credential set (secrets are never returned)")
public record CredentialSetDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the credential set (null for a set specific to a device)")
	String url,
	@Schema(description = "The display name")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag)")
	long revision,
	@Schema(description = "The date of the last change")
	Instant changeDate,
	@Schema(description = "The name")
	@Brief @Nonnull String name,
	@Brief @Schema(description = "The type (SSH, SSH_KEY, TELNET, HTTP, SNMP_V1, SNMP_V2C, SNMP_V3)", implementation = CredentialSetDefinition.Kind.class) @Nonnull String type,
	@Schema(description = "The domain the set is restricted to (null for all)")
	@Brief @Ref DomainDto mgmtDomain,
	@Schema(description = "Whether the set is specific to a device access")
	boolean deviceSpecific,
	@Schema(description = "The local user name (CLI, HTTP and SNMPv3 sets; null if read from a Vault instance)")
	String username,
	@Schema(description = "Where the user name is read from, if it is Vault-backed")
	VaultSecretDto usernameVault,
	@Schema(description = "Whether a password is set (SSH, Telnet, HTTP; the passphrase of the key for SSH_KEY)")
	Boolean hasPassword,
	@Schema(description = "Where the password is read from, if it is Vault-backed")
	VaultSecretDto passwordVault,
	@Schema(description = "Whether a super (enable) password is set (SSH, SSH_KEY, Telnet)")
	Boolean hasSuperPassword,
	@Schema(description = "Where the super password is read from, if it is Vault-backed")
	VaultSecretDto superPasswordVault,
	@Schema(description = "Whether a private key is set (SSH_KEY)")
	Boolean hasPrivateKey,
	@Schema(description = "Where the private key is read from, if it is Vault-backed")
	VaultSecretDto privateKeyVault,
	@Schema(description = "Whether a community is set (SNMP_V1, SNMP_V2C)")
	Boolean hasCommunity,
	@Schema(description = "Where the community is read from, if it is Vault-backed")
	VaultSecretDto communityVault,
	@Schema(description = "The SNMPv3 authentication protocol")
	AuthProtocol authType,
	@Schema(description = "Whether an SNMPv3 authentication key is set")
	Boolean hasAuthKey,
	@Schema(description = "Where the authentication key is read from, if it is Vault-backed")
	VaultSecretDto authKeyVault,
	@Schema(description = "The SNMPv3 privacy protocol")
	PrivProtocol privType,
	@Schema(description = "Whether an SNMPv3 privacy key is set")
	Boolean hasPrivKey,
	@Schema(description = "Where the privacy key is read from, if it is Vault-backed")
	VaultSecretDto privKeyVault) {
}
