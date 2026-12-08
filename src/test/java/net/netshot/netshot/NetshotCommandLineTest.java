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

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.List;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import net.netshot.netshot.Netshot.DemoGenerate;
import net.netshot.netshot.Netshot.Root;
import net.netshot.netshot.Netshot.Start;
import net.netshot.netshot.Netshot.Version;
import net.netshot.netshot.platform.runtime.BuildInfo;
import net.netshot.netshot.testing.UnitTest;
import picocli.CommandLine;
import picocli.CommandLine.ParseResult;

@UnitTest
@DisplayName("Command line")
class NetshotCommandLineTest {

	/**
	 * What a command line printed, with its exit code.
	 *
	 * @param exitCode the exit code
	 * @param out the standard output
	 * @param err the error output
	 */
	private record Execution(int exitCode, String out, String err) {
	}

	/**
	 * Parses a command line, without running it.
	 *
	 * @param args the arguments
	 * @return the command which would run (its options set)
	 */
	private static Object parse(String... args) {
		CommandLine commandLine = Netshot.commandLine();
		ParseResult result = commandLine.parseArgs(args);
		while (result.hasSubcommand()) {
			result = result.subcommand();
		}
		return result.commandSpec().userObject();
	}

	/**
	 * Runs a command line which doesn't start anything (help, version, errors).
	 *
	 * @param args the arguments
	 * @return what it printed
	 */
	private static Execution execute(String... args) {
		StringWriter out = new StringWriter();
		StringWriter err = new StringWriter();
		PrintWriter outWriter = new PrintWriter(out);
		PrintWriter errWriter = new PrintWriter(err);
		int exitCode = Netshot.commandLine().setOut(outWriter).setErr(errWriter).execute(args);
		outWriter.flush();
		errWriter.flush();
		return new Execution(exitCode, out.toString(), err.toString());
	}

	@Test
	@DisplayName("Without command, the server starts, with the options as before the commands existed")
	void defaultCommand() {
		Root none = (Root) parse();
		Assertions.assertEquals(List.of("netshot.conf", "/etc/netshot.conf"), none.configFiles());
		Assertions.assertEquals(List.of("/opt/netshot.conf"), ((Root) parse("-c", "/opt/netshot.conf")).configFiles());
		Assertions.assertEquals(List.of("/opt/netshot.conf"), ((Root) parse("--config", "/opt/netshot.conf")).configFiles());
	}

	@Test
	@DisplayName("The environment variables are read, unless ignored with the global -E (--ignore-env) option")
	void ignoreEnvironment() {
		Assertions.assertFalse(((Root) parse()).ignoreEnv);
		Assertions.assertTrue(((Root) parse("--ignore-env")).ignoreEnv);
		Assertions.assertTrue(((Root) parse("-E")).ignoreEnv);
		Assertions.assertTrue(((Root) parse("-E", "-c", "/opt/netshot.conf")).ignoreEnv);
		Assertions.assertTrue(((Start) parse("--ignore-env", "-c", "/opt/netshot.conf", "start")).root.ignoreEnv);
		Assertions.assertTrue(((DemoGenerate) parse("--ignore-env", "demo", "generate")).demo.root.ignoreEnv);
		Assertions.assertEquals(2, execute("start", "--ignore-env").exitCode(), "Global: before the command");
		Assertions.assertTrue(execute("--help").out().contains("--ignore-env"));
	}

	@Test
	@DisplayName("The configuration option is global: given before the command")
	void commands() {
		Start start = (Start) parse("-c", "/opt/netshot.conf", "start");
		Assertions.assertEquals(List.of("/opt/netshot.conf"), start.root.configFiles());
		Assertions.assertEquals(List.of("netshot.conf", "/etc/netshot.conf"), ((Start) parse("start")).root.configFiles());

		DemoGenerate demo = (DemoGenerate) parse("--config", "/opt/netshot.conf", "demo", "generate");
		Assertions.assertEquals(List.of("/opt/netshot.conf"), demo.demo.root.configFiles());
		Assertions.assertFalse(demo.force);
		Assertions.assertTrue(((DemoGenerate) parse("demo", "generate", "--force")).force);

		Assertions.assertInstanceOf(Version.class, parse("version"));
	}

	@Test
	@DisplayName("The help lists the commands, the version command prints the version")
	void helpAndVersion() {
		Execution help = execute("--help");
		Assertions.assertEquals(0, help.exitCode());
		Assertions.assertTrue(help.out().contains("Commands:"), help.out());
		Assertions.assertTrue(help.out().contains("version"), help.out());
		Assertions.assertTrue(help.out().contains("demo"), help.out());
		Assertions.assertTrue(help.out().contains("--config"), help.out());

		Execution demoHelp = execute("demo", "-h");
		Assertions.assertEquals(0, demoHelp.exitCode());
		Assertions.assertTrue(demoHelp.out().contains("generate"), demoHelp.out());

		Execution generateHelp = execute("demo", "generate", "-h");
		Assertions.assertEquals(0, generateHelp.exitCode());
		Assertions.assertTrue(generateHelp.out().contains("--force"), generateHelp.out());

		Execution version = execute("version");
		Assertions.assertEquals(0, version.exitCode());
		Assertions.assertEquals("Netshot version %s".formatted(BuildInfo.VERSION), version.out().strip());
	}

	@Test
	@DisplayName("An unknown command or option is an error, with the usage")
	void invalid() {
		Execution unknown = execute("demo-data");
		Assertions.assertEquals(2, unknown.exitCode());
		Assertions.assertTrue(unknown.err().contains("Unmatched argument at index 0: 'demo-data'"), unknown.err());

		// A group of commands needs a command
		Execution group = execute("demo");
		Assertions.assertEquals(2, group.exitCode());
		Assertions.assertTrue(group.err().contains("Missing required command"), group.err());
		Assertions.assertTrue(group.err().contains("Usage: netshot demo"), group.err());
		Assertions.assertEquals(2, execute("demo", "remove").exitCode());

		// The configuration option is global (before the command), the version is a command
		Execution after = execute("start", "-c", "/opt/netshot.conf");
		Assertions.assertEquals(2, after.exitCode());
		Assertions.assertTrue(after.err().contains("Unknown options: '-c', '/opt/netshot.conf'"), after.err());
		Assertions.assertTrue(after.err().contains("Usage: netshot start"), after.err());
		Assertions.assertEquals(2, execute("-v").exitCode());
		Assertions.assertEquals(2, execute("-c").exitCode());
		Assertions.assertEquals(2, execute("-x").exitCode());
	}
}
