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
package net.netshot.netshot.api.rest.v1;

import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import io.swagger.v3.core.util.Json;
import io.swagger.v3.core.util.Yaml;
import io.swagger.v3.jaxrs2.Reader;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.integration.SwaggerConfiguration;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.servers.Server;
import jakarta.inject.Inject;
import jakarta.inject.Singleton;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.Application;
import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import net.netshot.netshot.api.rest.ApiEndpoint;
import net.netshot.netshot.api.rest.ApiTokenAuthenticator;
import net.netshot.netshot.feature.aaa.user.User;

/**
 * The OpenAPI document of the v1 API ({@code /api/v1/openapi.json} and {@code .yaml}), built once from the v1
 * resources, with the schemas of the representations. It is public, like the v0 one.
 */
@Path("/")
@Hidden
@Singleton
public class V1OpenApiResource {

	/** The document, built on the first request. */
	private volatile OpenAPI document;

	@Context
	private Application application;

	/** Where the API is served (the name of the session cookie). */
	private final ApiEndpoint api;
	private final V1Links links;

	/**
	 * Creates the resource.
	 *
	 * @param api the path the API is served on and the name of the session cookie
	 * @param links the paths of the v1 objects
	 */
	@Inject
	public V1OpenApiResource(ApiEndpoint api, V1Links links) {
		this.api = api;
		this.links = links;
	}

	private OpenAPI document() {
		OpenAPI current = this.document;
		if (current == null) {
			synchronized (this) {
				current = this.document;
				if (current == null) {
					current = build(this.application, this.api, this.links);
					this.document = current;
				}
			}
		}
		return current;
	}

	/**
	 * Builds the document.
	 *
	 * @param application the v1 application
	 * @param api the path the API is served on and the name of the session cookie
	 * @param links the paths of the v1 objects (the base path of the API)
	 * @return the document
	 */
	static OpenAPI build(Application application, ApiEndpoint api, V1Links links) {
		OpenAPI base = new OpenAPI()
			.info(new Info()
				.title("Netshot API")
				.version("v1")
				.description("Network Infrastructure Configuration and Compliance Management Software.\n\n"
					+ "The errors are problem details (RFC 9457). Besides the ones each operation declares, any request can be answered "
					+ "405 (method not supported by the path), 406 (no supported format in Accept), 415 (unsupported format of the body) "
					+ "or 500 (internal error). An unknown query parameter or property is refused (400).\n\n"
					+ "Permission levels, each one including the previous ones: " + Arrays.stream(User.Role.values())
						.map(role -> "%s (%d)".formatted(role.getName(), role.getLevel())).collect(Collectors.joining(", ")) + ".")
				.contact(new Contact().email("contact@netshot.net"))
				.license(new License().name("GPLv3").url("https://www.gnu.org/licenses/gpl-3.0.txt")))
			.servers(List.of(new Server().url(links.base())))
			.components(new Components()
				.addSecuritySchemes("ApiTokenAuth", new SecurityScheme()
					.name(ApiTokenAuthenticator.HTTP_API_TOKEN_HEADER)
					.type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.HEADER)
					.description("An API token (created by an administrator, see /api-tokens), in its own header"))
				.addSecuritySchemes("BearerAuth", new SecurityScheme()
					.type(SecurityScheme.Type.HTTP).scheme("bearer")
					.description("An API token, or a JWT access token of the trusted identity provider (when it is configured)"))
				.addSecuritySchemes("CookieAuth", new SecurityScheme()
					.name(api.sessionCookieName())
					.type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE)
					.description("The session cookie given by the login (POST /auth/session)")))
			.addSecurityItem(new SecurityRequirement().addList("ApiTokenAuth"))
			.addSecurityItem(new SecurityRequirement().addList("BearerAuth"))
			.addSecurityItem(new SecurityRequirement().addList("CookieAuth"));
		Set<Class<?>> resources = application.getClasses().stream()
			.filter(c -> c.isAnnotationPresent(Path.class) && !c.isAnnotationPresent(Hidden.class))
			.collect(Collectors.toSet());
		Reader reader = new Reader(new SwaggerConfiguration().openAPI(base).prettyPrint(true));
		OpenAPI document = reader.read(resources);
		V1OpenApiEnhancer.enhance(document, resources);
		return document;
	}

	/**
	 * Gets the OpenAPI document in JSON.
	 *
	 * @return the document
	 * @throws Exception if the document can't be written
	 */
	@GET
	@Path("/openapi.json")
	@Produces(MediaType.APPLICATION_JSON)
	public String getJson() throws Exception {
		return Json.pretty().writeValueAsString(this.document());
	}

	/**
	 * Gets the OpenAPI document in YAML.
	 *
	 * @return the document
	 * @throws Exception if the document can't be written
	 */
	@GET
	@Path("/openapi.yaml")
	@Produces(V1Mappers.APPLICATION_YAML)
	public String getYaml() throws Exception {
		return Yaml.pretty().writeValueAsString(this.document());
	}
}
