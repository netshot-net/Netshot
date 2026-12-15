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

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.RefId;
import net.netshot.netshot.api.rest.v1.Secret;
import net.netshot.netshot.api.rest.v1.TextLimits;
import net.netshot.netshot.feature.credentials.CredentialSetDefinition;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.AuthProtocol;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.PrivProtocol;

/**
 * The definition of a global credential set, to create one ({@code POST}) or replace one ({@code PUT}, and the
 * result of a {@code PATCH}). One record serves every type: the properties which don't apply to the type are
 * refused. The read-only properties of the representation ({@link CredentialSetDto}) are ignored.
 *
 * <p>Each vaultable field (username, password, ...) is either given by value ({@code password}, or
 * {@code username}) or read from a Vault instance ({@code passwordVault}), not both. A field which is left out
 * is unchanged (a secret can't be read back, so a {@code PUT} doesn't have to repeat it); a secret set to
 * {@code null} is cleared, which the secrets a type needs refuse.</p>
 *
 * @param name the name
 * @param type the type (it can't change)
 * @param mgmtDomain the domain the credential set is restricted to (its ID, or an object with its ID); none if absent
 * @param username the user name (SSH, SSH_KEY, TELNET, HTTP, SNMP_V3)
 * @param usernameVault where to read the user name from
 * @param password the password (SSH, TELNET, HTTP: required; the optional passphrase of the key for SSH_KEY)
 * @param passwordVault where to read the password from
 * @param superPassword the super (enable) password (SSH, SSH_KEY, TELNET: optional)
 * @param superPasswordVault where to read the super password from
 * @param privateKey the PEM private key (SSH_KEY: required)
 * @param privateKeyVault where to read the private key from
 * @param community the community (SNMP_V1, SNMP_V2C: required)
 * @param communityVault where to read the community from
 * @param authType the authentication protocol (SNMP_V3; NONE if absent)
 * @param authKey the authentication key (SNMP_V3: required unless authType is NONE)
 * @param authKeyVault where to read the authentication key from
 * @param privType the privacy protocol (SNMP_V3; NONE if absent)
 * @param privKey the privacy key (SNMP_V3: required unless privType is NONE)
 * @param privKeyVault where to read the privacy key from
 */
@Schema(name = "CredentialSetRequest", description = "Definition of a global credential set")
@ReadOnlyFrom(CredentialSetDto.class)
public record CredentialSetRequest(
	@Schema(description = "The name", maxLength = TextLimits.TEXT)
	@JsonProperty(required = true) String name,
	@JsonProperty(required = true) @Schema(description = "The type (it can't change)", implementation = CredentialSetDefinition.Kind.class) String type,
	@Schema(description = "The domain the credential set is restricted to (its ID, or an object with its ID); null: none")
	RefId mgmtDomain,
	@Schema(description = "The user name (SSH, SSH_KEY, TELNET, HTTP, SNMP_V3)", maxLength = TextLimits.TEXT)
	String username,
	@Schema(description = "Where to read the user name from")
	VaultSecretRequest usernameVault,
	@Schema(description = "The password (SSH, TELNET, HTTP: required; the optional passphrase of the key for SSH_KEY)", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret password,
	@Schema(description = "Where to read the password from")
	VaultSecretRequest passwordVault,
	@Schema(description = "The super (enable) password (SSH, SSH_KEY, TELNET: optional)", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret superPassword,
	@Schema(description = "Where to read the super password from")
	VaultSecretRequest superPasswordVault,
	@Schema(description = "The PEM private key (SSH_KEY: required)", maxLength = TextLimits.PRIVATE_KEY)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret privateKey,
	@Schema(description = "Where to read the private key from")
	VaultSecretRequest privateKeyVault,
	@Schema(description = "The community (SNMP_V1, SNMP_V2C: required)", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret community,
	@Schema(description = "Where to read the community from")
	VaultSecretRequest communityVault,
	@Schema(description = "The authentication protocol (SNMP_V3)", defaultValue = "NONE")
	AuthProtocol authType,
	@Schema(description = "The authentication key (SNMP_V3: required unless authType is NONE)", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret authKey,
	@Schema(description = "Where to read the authentication key from")
	VaultSecretRequest authKeyVault,
	@Schema(description = "The privacy protocol (SNMP_V3)", defaultValue = "NONE")
	PrivProtocol privType,
	@Schema(description = "The privacy key (SNMP_V3: required unless privType is NONE)", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret privKey,
	@Schema(description = "Where to read the privacy key from")
	VaultSecretRequest privKeyVault) {
}
