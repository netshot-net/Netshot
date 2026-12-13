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
package net.netshot.netshot.api.rest.v0.vault;

import java.util.List;


import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.ws.rs.BeanParam;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.aaa.user.User;
import net.netshot.netshot.api.rest.v0.PaginationParams;
import net.netshot.netshot.api.rest.v0.ResponseCodeFilter;
import net.netshot.netshot.api.rest.v0.V0Lists;
import net.netshot.netshot.api.rest.v0.V0Errors;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.feature.vault.VaultConnectionTestResult;
import net.netshot.netshot.feature.vault.VaultInstanceChange;
import net.netshot.netshot.feature.vault.VaultInstanceDefinition;
import net.netshot.netshot.feature.vault.VaultInstanceService;

/**
 * The REST resource of the Vault instances: list, add, edit, delete and test the connection.
 *
 * <p>It only translates between HTTP and the {@link VaultInstanceService}. The class is mounted on
 * {@code /} with the full path on each method, like the other resources. The secrets are never
 * written by the representation (see {@link VaultInstanceDto}).</p>
 */
@Path("/")
@Slf4j
public class VaultInstanceResource {

	private final VaultInstanceService vaultInstanceService;

	/** An unknown Vault instance, as v0 always reported it. */
	private static final V0Errors.Translation NOT_FOUND = V0Errors.code(ErrorCode.NETSHOT_VAULT_INSTANCE_NOT_FOUND,
		ErrorCode.NETSHOT_VAULT_INSTANCE_NOT_FOUND, "Unable to find the Vault instance.");

	@Context
	private HttpServletRequest request;

	/**
	 * Instantiates the resource.
	 *
	 * @param vaultInstanceService the Vault instance use cases
	 */
	@Inject
	public VaultInstanceResource(VaultInstanceService vaultInstanceService) {
		this.vaultInstanceService = vaultInstanceService;
	}

	/**
	 * Gets the Vault instances.
	 *
	 * @param paginationParams = the pagination parameters
	 * @return the Vault instances
	 * @throws WebApplicationException the web application exception
	 */
	@GET
	@Path("/vaultinstances")
	@RolesAllowed(User.ROLE_READONLY)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Operation(
		summary = "Get the Vault instances",
		description = "Returns the list of configured Vault instances, used to resolve Vault-backed device credential fields."
	)
	@Tag(name = "Admin", description = "Administrative actions")
	public List<VaultInstanceDto> getVaultInstances(@BeanParam PaginationParams paginationParams)
		throws WebApplicationException {
		log.debug("REST request, get Vault instances.");
		return VaultInstanceMapper.toDtos(this.vaultInstanceService.list(V0Lists.query(paginationParams.toPage())).items());
	}

	/**
	 * Delete a Vault instance.
	 *
	 * @param id the id
	 * @throws WebApplicationException the web application exception
	 */
	@DELETE
	@Path("/vaultinstances/{id}")
	@RolesAllowed(User.ROLE_ADMIN)
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Operation(
		summary = "Remove a Vault instance",
		description = "Removes the given Vault instance, by ID."
	)
	@Tag(name = "Admin", description = "Administrative actions")
	public void deleteVaultInstance(@PathParam("id") @Parameter(description = "Vault instance ID") Long id)
		throws WebApplicationException {
		log.debug("REST request, delete Vault instance {}", id);
		if (V0Errors.found(() -> this.vaultInstanceService.delete(id, null), ErrorCode.NETSHOT_VAULT_INSTANCE_NOT_FOUND)) {
			ResponseCodeFilter.suggest(this.request, Response.Status.NO_CONTENT);
		}
		else {
			ResponseCodeFilter.suggest(this.request, Response.Status.NOT_FOUND);
		}
	}

	/**
	 * Adds a Vault instance.
	 *
	 * @param vaultInstance the Vault instance
	 * @return the Vault instance
	 * @throws WebApplicationException the web application exception
	 */
	@POST
	@Path("/vaultinstances")
	@RolesAllowed(User.ROLE_ADMIN)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Operation(
		summary = "Add a Vault instance",
		description = "Creates a Vault instance, which can then be used to resolve Vault-backed device credential fields."
	)
	@Tag(name = "Admin", description = "Administrative actions")
	public VaultInstanceDto addVaultInstance(VaultInstanceRequest vaultInstance)
		throws WebApplicationException {
		log.debug("REST request, add Vault instance.");
		VaultInstanceDto created = VaultInstanceMapper.toDto(this.vaultInstanceService.create(
			new VaultInstanceChange(VaultInstanceMapper.toDefinition(vaultInstance), null)));
		ResponseCodeFilter.suggest(this.request, Response.Status.CREATED);
		return created;
	}

	/**
	 * Sets/edits a Vault instance.
	 *
	 * @param id the id
	 * @param rsVaultInstance the posted Vault instance
	 * @return the Vault instance
	 * @throws WebApplicationException the web application exception
	 */
	@PUT
	@Path("/vaultinstances/{id}")
	@RolesAllowed(User.ROLE_ADMIN)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Produces({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Operation(
		summary = "Update a Vault instance",
		description = "Edits a Vault instance, by ID."
	)
	@Tag(name = "Admin", description = "Administrative actions")
	public VaultInstanceDto setVaultInstance(@PathParam("id") @Parameter(description = "Vault instance ID") Long id,
			VaultInstanceRequest rsVaultInstance) throws WebApplicationException {
		log.debug("REST request, edit Vault instance {}", id);
		VaultInstanceDefinition definition = VaultInstanceMapper.toDefinition(rsVaultInstance);
		return VaultInstanceMapper.toDto(V0Errors.translate(() -> this.vaultInstanceService.update(id,
			_ -> new VaultInstanceChange(definition, null), null), NOT_FOUND));
	}

	/**
	 * Tests connectivity/authentication to a Vault instance, used by the
	 * Admin UI's "Test connection" action. Works both for a brand-new,
	 * not-yet-saved instance (no {@code id}) and for re-testing an existing
	 * one without having to re-enter an unchanged secret (masked "="
	 * secret fields fall back to the value currently stored for that ID).
	 *
	 * @param id the ID of the existing Vault instance being tested, or null when testing a new one
	 * @param rsVaultInstance the Vault instance configuration to test
	 * @throws WebApplicationException the web application exception
	 */
	@POST
	@Path("/vaultinstances/test")
	@RolesAllowed(User.ROLE_ADMIN)
	@Consumes({MediaType.APPLICATION_JSON, MediaType.APPLICATION_XML})
	@Operation(
		summary = "Test a Vault instance connection",
		description = "Attempts to log in to the given Vault instance to validate reachability and authentication, without persisting anything."
	)
	@Tag(name = "Admin", description = "Administrative actions")
	public void testVaultInstance(@QueryParam("id") @Parameter(description = "Existing Vault instance ID, if any") Long id,
			VaultInstanceRequest rsVaultInstance) throws WebApplicationException {
		log.debug("REST request, test Vault instance '{}'.", rsVaultInstance.getName());
		VaultConnectionTestResult result = V0Errors.translate(
			() -> this.vaultInstanceService.test(id, VaultInstanceMapper.toDefinition(rsVaultInstance)), NOT_FOUND);
		if (!result.success()) {
			throw new NetshotException(ErrorCode.NETSHOT_VAULT_CONNECTION_FAILED, "Vault connection test failed: " + result.message());
		}
		ResponseCodeFilter.suggest(this.request, Response.Status.NO_CONTENT);
	}
}
