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

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;

import io.swagger.v3.oas.annotations.media.Schema;
import net.netshot.netshot.api.rest.v1.ReadOnlyFrom;
import net.netshot.netshot.api.rest.v1.Secret;
import net.netshot.netshot.api.rest.v1.TextLimits;
import net.netshot.netshot.api.rest.v1.credentials.CredentialSetDto;
import net.netshot.netshot.api.rest.v1.credentials.VaultSecretRequest;
import net.netshot.netshot.feature.credentials.CredentialSetDefinition;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.AuthProtocol;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community.PrivProtocol;

/**
 * The credential set specific to one access of a device: like a global credential set, but with no name and no domain.
 * The secrets left out keep their current value (when the type doesn't change), {@code null} clears them.
 *
 * @param type the type of credential set
 * @param username the user name
 * @param usernameVault where to read the user name from, instead of {@code username}
 * @param password the password
 * @param passwordVault where to read the password from, instead of {@code password}
 * @param superPassword the super password (enable password)
 * @param superPasswordVault where to read the super password from
 * @param privateKey the private key
 * @param privateKeyVault where to read the private key from
 * @param community the SNMP community
 * @param communityVault where to read the SNMP community from
 * @param authType the SNMP v3 authentication protocol (NONE if absent)
 * @param authKey the SNMP v3 authentication key
 * @param authKeyVault where to read the SNMP v3 authentication key from
 * @param privType the SNMP v3 privacy protocol (NONE if absent)
 * @param privKey the SNMP v3 privacy key
 * @param privKeyVault where to read the SNMP v3 privacy key from
 */
@Schema(name = "DeviceCredentialSetRequest", description = "Credential set specific to one access of a device")
@ReadOnlyFrom(CredentialSetDto.class)
public record DeviceCredentialSetRequest(
	@JsonProperty(required = true) @Schema(description = "The type of credential set", implementation = CredentialSetDefinition.Kind.class) String type,
	@Schema(description = "The user name", maxLength = TextLimits.TEXT)
	String username,
	@Schema(description = "Where to read the user name from, instead of username")
	VaultSecretRequest usernameVault,
	@Schema(description = "The password", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret password,
	@Schema(description = "Where to read the password from, instead of password")
	VaultSecretRequest passwordVault,
	@Schema(description = "The super password (enable password)", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret superPassword,
	@Schema(description = "Where to read the super password from")
	VaultSecretRequest superPasswordVault,
	@Schema(description = "The private key", maxLength = TextLimits.PRIVATE_KEY)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret privateKey,
	@Schema(description = "Where to read the private key from")
	VaultSecretRequest privateKeyVault,
	@Schema(description = "The SNMP community", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret community,
	@Schema(description = "Where to read the SNMP community from")
	VaultSecretRequest communityVault,
	@Schema(description = "The SNMP v3 authentication protocol", defaultValue = "NONE")
	AuthProtocol authType,
	@Schema(description = "The SNMP v3 authentication key", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret authKey,
	@Schema(description = "Where to read the SNMP v3 authentication key from")
	VaultSecretRequest authKeyVault,
	@Schema(description = "The SNMP v3 privacy protocol", defaultValue = "NONE")
	PrivProtocol privType,
	@Schema(description = "The SNMP v3 privacy key", maxLength = TextLimits.SECRET)
	@JsonInclude(JsonInclude.Include.NON_NULL) Secret privKey,
	@Schema(description = "Where to read the SNMP v3 privacy key from")
	VaultSecretRequest privKeyVault) {
}
