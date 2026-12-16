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
package net.netshot.netshot.testing;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.ServerSocket;

import org.junit.jupiter.api.Assumptions;

/**
 * Network helpers for the tests starting a server.
 */
public final class TestNetwork {

	private TestNetwork() {
	}

	/**
	 * Finds a free local TCP port, so that test runs in parallel (several worktrees)
	 * don't compete for a fixed port.
	 * @return a TCP port which was free when checked
	 */
	public static int freeTcpPort() {
		try (ServerSocket socket = new ServerSocket(0, 1, InetAddress.getLoopbackAddress())) {
			socket.setReuseAddress(true);
			return socket.getLocalPort();
		}
		catch (IOException e) {
			throw new UncheckedIOException("Unable to find a free TCP port", e);
		}
	}

	/**
	 * Finds a free local UDP port (a port which is free in TCP may be used in UDP).
	 * @return a UDP port which was free, on every local address, when checked
	 */
	public static int freeUdpPort() {
		try (DatagramSocket socket = new DatagramSocket(0)) {
			return socket.getLocalPort();
		}
		catch (IOException e) {
			throw new UncheckedIOException("Unable to find a free UDP port", e);
		}
	}

	/**
	 * Skips the test if the host has no IPv6 loopback address (a container without IPv6).
	 */
	public static void assumeIpv6() {
		try (ServerSocket _ = new ServerSocket(0, 1, InetAddress.getByName("::1"))) {
			// The address can be used
		}
		catch (IOException e) {
			Assumptions.abort("No IPv6 on this host: " + e.getMessage());
		}
	}

	/**
	 * Builds the URL of the REST API served on a free local port.
	 * @return the API URL
	 */
	public static String freeLocalApiUrl() {
		return "http://localhost:" + freeTcpPort() + "/api";
	}
}
