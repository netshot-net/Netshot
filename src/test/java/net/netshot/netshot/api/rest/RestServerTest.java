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
package net.netshot.netshot.api.rest;

import java.net.InetAddress;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Properties;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import io.undertow.servlet.Servlets;

import net.netshot.netshot.testing.TestConfig;
import net.netshot.netshot.testing.DatabaseTest;
import net.netshot.netshot.testing.TestNetwork;
import net.netshot.netshot.testing.TestWiring;

@DatabaseTest
@DisplayName("Web/REST server service")
class RestServerTest {

	@Test
	@DisplayName("Listens once started, counts the requests by status class, and releases the port when stopped")
	void startCountStop() throws Exception {
		int port = TestNetwork.freeTcpPort();
		Properties config = TestConfig.properties();
		config.setProperty("netshot.http.ssl.enabled", "false");
		config.setProperty("netshot.http.baseurl", "http://127.0.0.1:%d".formatted(port));
		TestConfig.init(config);
		RestServer server = new RestServer(TestWiring.get().api().restDependencies(), TestConfig.store());
		Assertions.assertFalse(server.isHealthy());
		server.start();
		try {
			Assertions.assertTrue(server.isHealthy());
			HttpClient client = HttpClient.newHttpClient();
			// Paths served by no API version
			for (String path : new String[] { "/api/nothing", "/api/nothing/else" }) {
				HttpResponse<String> response = client.send(
					HttpRequest.newBuilder(URI.create("http://127.0.0.1:%d%s".formatted(port, path))).build(),
					HttpResponse.BodyHandlers.ofString());
				Assertions.assertEquals(404, response.statusCode(), path);
			}
			// Counted once the exchange is complete, possibly just after the client got the response
			long deadline = System.currentTimeMillis() + 5000;
			while ((Long) server.stats().get("requests") < 2L && System.currentTimeMillis() < deadline) {
				Thread.sleep(20);
			}
			Assertions.assertEquals(2L, server.stats().get("requests"));
			Assertions.assertEquals(2L, server.stats().get("status4xx"));
			Assertions.assertEquals(0L, server.stats().get("status2xx"));
			Assertions.assertEquals(0, server.stats().get("sessions"));
		}
		finally {
			server.stop();
		}
		Assertions.assertFalse(server.isHealthy());
		try (ServerSocket socket = new ServerSocket(port)) {
			Assertions.assertTrue(socket.isBound(), "The port wasn't released");
		}
	}

	@Test
	@DisplayName("A start failure (port in use) leaves nothing deployed once stopped")
	void portUsed() throws Exception {
		try (ServerSocket used = new ServerSocket(0, 50, InetAddress.getLoopbackAddress())) {
			Properties config = TestConfig.properties();
			config.setProperty("netshot.http.ssl.enabled", "false");
			config.setProperty("netshot.http.baseurl", "http://127.0.0.1:%d".formatted(used.getLocalPort()));
			TestConfig.init(config);
			RestServer server = new RestServer(TestWiring.get().api().restDependencies(), TestConfig.store());
			Assertions.assertThrows(Exception.class, server::start);
			// As the service manager does after a failed start
			server.stop();
			Assertions.assertFalse(server.isHealthy());
			Assertions.assertNull(Servlets.defaultContainer().getDeployment("NetshotREST"), "The deployment is still registered");
		}
	}
}
