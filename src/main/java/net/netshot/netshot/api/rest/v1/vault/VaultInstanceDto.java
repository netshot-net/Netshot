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
package net.netshot.netshot.api.rest.v1.vault;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Nonnull;
import net.netshot.netshot.api.rest.v1.Brief;
import net.netshot.netshot.feature.vault.HashicorpVaultKv2Instance.AuthMethod;
import net.netshot.netshot.platform.tls.HttpsCaTrustMode;

/**
 * A Vault instance (an external secret store), without its secrets.
 *
 * @param id the ID
 * @param url the path of the Vault instance
 * @param display the name
 * @param revision the revision, incremented on each change (the ETag)
 * @param changeDate the date of the last change
 * @param name the name
 * @param type the type of Vault instance (HASHICORP_KV2)
 * @param baseUrl the base URL of the server
 * @param namespace the namespace (Vault Enterprise)
 * @param httpsCaTrustMode how the HTTPS certificate of the server is trusted
 * @param httpsCustomCaCertificate the PEM CA certificate trusted in CUSTOM_CA mode
 * @param kvMountPath the mount path of the KV v2 secrets engine
 * @param authMethod the authentication method (APPROLE or JWT)
 * @param appRoleMountPath the mount path of the AppRole authentication
 * @param appRoleId the AppRole role ID
 * @param hasAppRoleSecretId whether an AppRole secret ID is set (the secret is never returned)
 * @param jwtMountPath the mount path of the JWT authentication
 * @param jwtIdpTokenEndpoint the token endpoint of the identity provider issuing the JWT
 * @param jwtClientId the client ID at the identity provider
 * @param hasJwtClientSecret whether a client secret is set (the secret is never returned)
 * @param jwtVaultRole the Vault role to log in with
 * @param jwtScope the scope to request
 * @param nonAdminUse whether the users who are not administrators can use the instance to declare secrets on the devices
 *        (credentials specific to a device); they only see these instances
 */
@Schema(name = "VaultInstance", description = "Vault instance, an external secret store (secrets are never returned)")
public record VaultInstanceDto(
	@Schema(description = "The ID")
	long id,
	@Schema(description = "The path of the Vault instance")
	@Nonnull String url,
	@Schema(description = "The name")
	@Nonnull String display,
	@Schema(description = "The revision, incremented on each change (the ETag)")
	long revision,
	@Schema(description = "The date of the last change")
	Instant changeDate,
	@Schema(description = "The name")
	@Brief @Nonnull String name,
	@Brief @Schema(description = "The type of Vault instance (HASHICORP_KV2)", allowableValues = {"HASHICORP_KV2"}) @Nonnull String type,
	@Schema(description = "The base URL of the server (null, as the other settings, in a reference to an instance the user can't see)")
	@Brief String baseUrl,
	@Schema(description = "The namespace (Vault Enterprise)")
	String namespace,
	@Schema(description = "How the HTTPS certificate of the server is trusted")
	@Brief HttpsCaTrustMode httpsCaTrustMode,
	@Schema(description = "The PEM CA certificate trusted in CUSTOM_CA mode")
	String httpsCustomCaCertificate,
	@Schema(description = "The mount path of the KV v2 secrets engine")
	String kvMountPath,
	@Schema(description = "The authentication method (APPROLE or JWT)")
	@Brief AuthMethod authMethod,
	@Schema(description = "The mount path of the AppRole authentication")
	String appRoleMountPath,
	@Schema(description = "The AppRole role ID")
	String appRoleId,
	@Schema(description = "Whether an AppRole secret ID is set (the secret is never returned)")
	boolean hasAppRoleSecretId,
	@Schema(description = "The mount path of the JWT authentication")
	String jwtMountPath,
	@Schema(description = "The token endpoint of the identity provider issuing the JWT")
	String jwtIdpTokenEndpoint,
	@Schema(description = "The client ID at the identity provider")
	String jwtClientId,
	@Schema(description = "Whether a client secret is set (the secret is never returned)")
	boolean hasJwtClientSecret,
	@Schema(description = "The Vault role to log in with")
	String jwtVaultRole,
	@Schema(description = "The scope to request")
	String jwtScope,
	@Schema(description = "Whether the users who are not administrators can use the instance to declare secrets on the devices (credentials specific to a device); they only see these instances")
	@Brief boolean nonAdminUse) {
}
