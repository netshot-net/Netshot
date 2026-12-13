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
package net.netshot.netshot.feature.aaa.auth;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Properties;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import net.netshot.netshot.platform.config.Config;
import net.netshot.netshot.testing.UnitTest;

/**
 * The servers read from the numbered RADIUS and TACACS+ settings.
 */
@UnitTest
@DisplayName("RADIUS and TACACS+ server settings")
class RemoteServerSettingsTest {

	@TempDir
	Path tempDir;

	private static Config config(Map<String, String> file, Map<String, String> environment) {
		Properties properties = new Properties();
		properties.putAll(file);
		return Config.of(properties, environment);
	}

	@Test
	@DisplayName("The RADIUS servers are read in the order of their numbers, with gaps and without limit")
	void radiusServers() {
		Config config = config(Map.of(
			"netshot.aaa.radius5.ip", "192.0.2.5",
			"netshot.aaa.radius5.secret", "s5",
			"netshot.aaa.radius5.authport", "11812",
			"netshot.aaa.radius2.ip", "192.0.2.2",
			"netshot.aaa.radius2.secret", "s2",
			"netshot.aaa.radius3.ip", "  ",
			"netshot.aaa.radius3.secret", "s3",
			"netshot.aaa.radius4.ip", "192.0.2.4"),
			Map.of("NETSHOT_AAA_RADIUS11_IP", "192.0.2.11", "NETSHOT_AAA_RADIUS11_SECRET", "s11"));
		List<Radius.Settings.Server> servers = Radius.Settings.from(config).servers();
		Assertions.assertEquals(List.of(2, 5, 11), servers.stream().map(Radius.Settings.Server::id).toList(),
			"3: blank address, 4: no secret");
		Assertions.assertEquals(11812, servers.get(1).authPort());
		Assertions.assertEquals(1812, servers.get(0).authPort());
		Assertions.assertEquals("s11", servers.get(2).secret());
	}

	@Test
	@DisplayName("A RADIUS server whose secret is only given by a secret file")
	void radiusSecretFile() throws Exception {
		Path secretFile = this.tempDir.resolve("radius-secret");
		Files.writeString(secretFile, "fromfile\n", StandardCharsets.UTF_8);
		Config config = config(Map.of("netshot.aaa.radius2.ip", "192.0.2.2"),
			Map.of("NETSHOT_AAA_RADIUS2_SECRET_FILE", secretFile.toString()));
		List<Radius.Settings.Server> servers = Radius.Settings.from(config).servers();
		Assertions.assertEquals(1, servers.size());
		Assertions.assertEquals("fromfile", servers.get(0).secret());
	}

	@Test
	@DisplayName("The TACACS+ servers are read in the order of their numbers, with gaps and without limit")
	void tacacsServers() {
		Config config = config(Map.of(
			"netshot.aaa.tacacs9.ip", "192.0.2.9",
			"netshot.aaa.tacacs9.secret", "k9",
			"netshot.aaa.tacacs4.ip", "192.0.2.4",
			"netshot.aaa.tacacs4.port", "1049",
			"netshot.aaa.tacacs4.secret", "k4",
			"netshot.aaa.tacacs1.secret", "k1",
			"netshot.aaa.tacacs2.ip", "",
			"netshot.aaa.tacacs2.secret", "k2"),
			Map.of());
		Tacacs.Settings settings = Tacacs.Settings.from(config);
		Assertions.assertEquals(List.of("192.0.2.4:1049", "192.0.2.9:49"), settings.servers(), "1: no address, 2: empty address");
		Assertions.assertEquals(List.of("k4", "k9"), settings.keys());
	}
}
