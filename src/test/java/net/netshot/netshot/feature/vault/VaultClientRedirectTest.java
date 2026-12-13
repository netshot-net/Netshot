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
package net.netshot.netshot.feature.vault;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import net.netshot.netshot.feature.vault.HashicorpVaultKv2Instance.AuthMethod;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.testing.UnitTest;

/**
 * The Vault client doesn't follow redirections: Vault redirects a request to an unclean path ({@code a/../b}) to the
 * clean one, which would read another secret than the one named.
 */
@UnitTest
@DisplayName("Vault client redirections")
class VaultClientRedirectTest {

	private static final VaultManager.Settings SETTINGS = new VaultManager.Settings(30000, 60000, 5000, 5000);

	private HttpServer server;

	/** The number of requests to the redirection targets. */
	private final AtomicInteger redirectedRequests = new AtomicInteger();

	private static void answer(HttpExchange exchange, int status, String location, String body) throws IOException {
		if (location != null) {
			exchange.getResponseHeaders().add("Location", location);
		}
		byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
		exchange.sendResponseHeaders(status, bytes.length == 0 ? -1 : bytes.length);
		if (bytes.length > 0) {
			exchange.getResponseBody().write(bytes);
		}
		exchange.close();
	}

	@BeforeEach
	void startServer() throws IOException {
		this.server = HttpServer.create(new InetSocketAddress("127.0.0.1", 0), 0);
		this.server.createContext("/v1/auth/approle/login", e -> answer(e, 307, "/v1/auth/other/login", ""));
		this.server.createContext("/v1/auth/other/login", e -> {
			this.redirectedRequests.incrementAndGet();
			answer(e, 200, null, "{\"auth\": {\"client_token\": \"token-1\", \"lease_duration\": 3600}}");
		});
		this.server.createContext("/v1/secret/data/netshot/creds", e -> answer(e, 307, "/v1/secret/data/admin/creds", ""));
		this.server.createContext("/v1/secret/data/admin/creds", e -> {
			this.redirectedRequests.incrementAndGet();
			answer(e, 200, null, "{\"data\": {\"data\": {\"password\": \"admin-password\"}}}");
		});
		this.server.start();
	}

	@AfterEach
	void stopServer() {
		this.server.stop(0);
	}

	private HashicorpVaultKv2Instance instance() {
		return HashicorpVaultKv2Instance.builder("Redirecting vault")
			.baseUrl("http://127.0.0.1:%d".formatted(this.server.getAddress().getPort()))
			.kvMountPath("secret")
			.authMethod(AuthMethod.APPROLE)
			.appRoleMountPath("approle")
			.appRoleId("role-1")
			.appRoleSecretId(Secret.local("secret-1"))
			.build();
	}

	@Test
	@DisplayName("A redirected secret read fails, and the redirection target is not requested")
	void secretReadNotRedirected() {
		VaultException e = Assertions.assertThrows(VaultException.class,
			() -> VaultClient.readKv2(this.instance(), "netshot/creds", "token-1", SETTINGS));
		Assertions.assertTrue(e.getMessage().contains("HTTP 307"), e.getMessage());
		Assertions.assertEquals(0, this.redirectedRequests.get());
	}

	@Test
	@DisplayName("A redirected login fails, and the redirection target is not requested")
	void loginNotRedirected() {
		Assertions.assertThrows(VaultException.class, () -> VaultClient.login(this.instance(), SETTINGS));
		Assertions.assertEquals(0, this.redirectedRequests.get());
	}

	@Test
	@DisplayName("An unsafe path is refused before any request")
	void unsafePathRefused() {
		Assertions.assertThrows(VaultException.class,
			() -> VaultClient.readKv2(this.instance(), "netshot/../admin/creds", "token-1", SETTINGS));
		Assertions.assertThrows(VaultException.class,
			() -> VaultClient.readKv2(this.instance().toBuilder().kvMountPath("../other").build(), "netshot/creds", "token-1", SETTINGS));
		Assertions.assertEquals(0, this.redirectedRequests.get());
	}
}
