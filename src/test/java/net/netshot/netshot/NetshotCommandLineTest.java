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
package net.netshot.netshot;

import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.Netshot.Command;
import net.netshot.netshot.Netshot.Invocation;
import net.netshot.netshot.boot.BootstrapException;
import net.netshot.netshot.boot.ConfigOption;
import net.netshot.netshot.testing.UnitTest;

@UnitTest
@DisplayName("Command line")
class NetshotCommandLineTest {

	@Test
	@DisplayName("Without command, the server starts, with the options as before the commands existed")
	void defaultCommand() throws Exception {
		Invocation none = Netshot.parse(new String[0]);
		Assertions.assertEquals(Command.START, none.command());
		Assertions.assertEquals(List.of("netshot.conf", "/etc/netshot.conf"), ConfigOption.files(none.commandLine()));

		Invocation config = Netshot.parse(new String[] { "-c", "/opt/netshot.conf" });
		Assertions.assertEquals(Command.START, config.command());
		Assertions.assertEquals(List.of("/opt/netshot.conf"), ConfigOption.files(config.commandLine()));

		Assertions.assertTrue(Netshot.parse(new String[] { "-v" }).commandLine().hasOption("v"));
		Assertions.assertTrue(Netshot.parse(new String[] { "--help" }).commandLine().hasOption("h"));
	}

	@Test
	@DisplayName("The command is the first argument, its options follow")
	void commands() throws Exception {
		Assertions.assertEquals(Command.START, Netshot.parse(new String[] { "start" }).command());

		Invocation demo = Netshot.parse(new String[] { "demo-data", "--config", "/opt/netshot.conf" });
		Assertions.assertEquals(Command.DEMO_DATA, demo.command());
		Assertions.assertEquals(List.of("/opt/netshot.conf"), ConfigOption.files(demo.commandLine()));

		Assertions.assertTrue(Netshot.parse(new String[] { "demo-data", "-h" }).commandLine().hasOption("h"));
	}

	@Test
	@DisplayName("An unknown command or option is an error which lists what's valid")
	void invalid() {
		BootstrapException unknown = Assertions.assertThrows(BootstrapException.class, () -> Netshot.parse(new String[] { "demo" }));
		Assertions.assertEquals("Unknown command 'demo' (the commands are: start, demo-data)", unknown.getMessage());

		// The version option is only the one of the server
		Assertions.assertThrows(BootstrapException.class, () -> Netshot.parse(new String[] { "demo-data", "-v" }));
		Assertions.assertThrows(BootstrapException.class, () -> Netshot.parse(new String[] { "-c" }));
	}
}
