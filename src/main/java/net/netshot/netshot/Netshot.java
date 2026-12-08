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

import java.lang.instrument.Instrumentation;
import java.util.List;
import java.util.concurrent.Callable;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.boot.Application;
import net.netshot.netshot.boot.Bootstrap;
import net.netshot.netshot.boot.BootstrapException;
import net.netshot.netshot.boot.FatalErrorReporter;
import net.netshot.netshot.boot.Signals;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.runtime.AgentInstrumentation;
import net.netshot.netshot.platform.runtime.BuildInfo;
import net.netshot.netshot.tools.DemoDataCreator;
import picocli.CommandLine;
import picocli.CommandLine.Command;
import picocli.CommandLine.Model.CommandSpec;
import picocli.CommandLine.Option;
import picocli.CommandLine.ParameterException;
import picocli.CommandLine.ParentCommand;
import picocli.CommandLine.Spec;

/**
 * The entry points of Netshot: {@link #main} runs a command of the command line,
 * {@code netshot [-c <file>] [command] [options]}, parsed by picocli: {@link Start} (the default command, which starts
 * the server), {@link Version}, {@link DemoGenerate}. The global options, given before the command, are the ones of
 * {@link Root}: the configuration store, with the configuration files as source, is loaded and the process is
 * initialized by {@code Bootstrap}, the application runs through {@code Application}. {@link #agentmain} receives
 * the instrumentation of the JVM.
 */
@Slf4j
public final class Netshot {

	/** The exit code of a command which failed (picocli uses 2 for an invalid command line). */
	static final int FAILURE = 1;

	/** The configuration files to look at, in sequence, when none is given. */
	static final List<String> DEFAULT_CONFIG_FILES = List.of("netshot.conf", "/etc/netshot.conf");

	private Netshot() {
	}

	/**
	 * The command line without command, with the global options: starts the server, as {@code start} (so the
	 * command lines from before the commands, {@code netshot -c <file>}, are unchanged).
	 */
	@Command(name = "netshot", sortOptions = false,
		description = "Network configuration and compliance management. Without command, starts the server (same as 'start').",
		subcommands = { Start.class, Version.class, Demo.class })
	static final class Root implements Callable<Integer> {

		/** The configuration file given on the command line (null if none). */
		@Option(names = { "-c", "--config" }, paramLabel = "<file>",
			description = "path to the configuration file (default: netshot.conf, then /etc/netshot.conf)")
		String configFile;

		/** Whether to ignore the environment variables as configuration items. */
		@Option(names = { "-E", "--ignore-env" },
			description = "ignore the NETSHOT_* environment variables: the configuration comes from the file only")
		boolean ignoreEnv;

		/** The help option. */
		@Option(names = { "-h", "--help" }, usageHelp = true, description = "print this help and exit")
		boolean help;

		/**
		 * Gets the configuration files to look at, in sequence: the given one, or the default ones.
		 *
		 * @return the files
		 */
		List<String> configFiles() {
			return this.configFile == null ? DEFAULT_CONFIG_FILES : List.of(this.configFile);
		}

		/**
		 * Creates the configuration store, from the configuration files and (unless ignored) the environment variables.
		 *
		 * @return the store, empty until the configuration is loaded
		 */
		ConfigStore configStore() {
			return ConfigStore.ofFiles(this.configFiles(), this.ignoreEnv);
		}

		@Override
		public Integer call() throws Exception {
			start(this);
			return 0;
		}
	}

	/**
	 * Starts the server.
	 */
	@Command(name = "start", description = "Start the Netshot server (default command).")
	static final class Start implements Callable<Integer> {

		/** The help option. */
		@Option(names = { "-h", "--help" }, usageHelp = true, description = "print this help and exit")
		boolean help;

		/** The command line, with the global options. */
		@ParentCommand
		Root root;

		@Override
		public Integer call() throws Exception {
			start(this.root);
			return 0;
		}
	}

	/**
	 * Prints the version.
	 */
	@Command(name = "version", description = "Print the version of Netshot, then exit.")
	static final class Version implements Callable<Integer> {

		/** The specification of the command (for its output). */
		@Spec
		CommandSpec spec;

		/** The help option. */
		@Option(names = { "-h", "--help" }, usageHelp = true, description = "print this help and exit")
		boolean help;

		@Override
		public Integer call() {
			this.spec.commandLine().getOut().println("Netshot version %s".formatted(BuildInfo.VERSION));
			return 0;
		}
	}

	/**
	 * The commands of the demo data (a group: a command is required).
	 */
	@Command(name = "demo", synopsisSubcommandLabel = "COMMAND",
		description = "Manage the demo data (for tests and demos only).",
		subcommands = { DemoGenerate.class })
	static final class Demo implements Runnable {

		/** The specification of the command (for the usage error). */
		@Spec
		CommandSpec spec;

		/** The help option. */
		@Option(names = { "-h", "--help" }, usageHelp = true, description = "print this help and exit")
		boolean help;

		/** The command line, with the global options. */
		@ParentCommand
		Root root;

		@Override
		public void run() {
			throw new ParameterException(this.spec.commandLine(), "Missing required command");
		}
	}

	/**
	 * Fills the database with the demo data.
	 */
	@Command(name = "generate", sortOptions = false,
		description = "Fill the database with demo data, then exit. Refused if the database already has a domain, unless --force.")
	static final class DemoGenerate implements Callable<Integer> {

		/** Whether the data are created even if the database isn't empty. */
		@Option(names = "--force", description = "create the demo data even if the database already has domains")
		boolean force;

		/** The help option. */
		@Option(names = { "-h", "--help" }, usageHelp = true, description = "print this help and exit")
		boolean help;

		/** The demo command. */
		@ParentCommand
		Demo demo;

		@Override
		public Integer call() throws Exception {
			DemoDataCreator.run(loadConfig(this.demo.root), this.force);
			return 0;
		}
	}

	/**
	 * Builds the command line of Netshot: the commands, and the report of the error of a failed command.
	 *
	 * @return the command line
	 */
	static CommandLine commandLine() {
		return new CommandLine(new Root())
			.setExecutionExceptionHandler((e, _, _) -> {
				FatalErrorReporter.report(e);
				return FAILURE;
			});
	}

	/**
	 * The main method.
	 *
	 * @param args the arguments: the global options, then the command (by default {@code start}) and its options
	 */
	public static void main(String[] args) {
		int exitCode = commandLine().execute(args);
		// The server goes on running in its threads: the JVM exits on its own once a command is done
		if (exitCode != 0) {
			System.exit(exitCode);
		}
	}

	/**
	 * Loads the configuration and initializes the process (the logging is set up from there).
	 *
	 * @param root the global options (configuration file, environment variables)
	 * @return the configuration store
	 * @throws BootstrapException if the configuration can't be loaded or the process initialized
	 */
	private static ConfigStore loadConfig(Root root) throws BootstrapException {
		ConfigStore config = root.configStore();
		Bootstrap.initialize(config);
		return config;
	}

	/**
	 * Starts the server.
	 *
	 * @param root the global options (configuration file, environment variables)
	 * @throws Exception if the server can't start
	 */
	private static void start(Root root) throws Exception {
		System.out.println(String.format("Starting Netshot version %s.", BuildInfo.VERSION));
		// Sets the logging up: nothing is logged before
		ConfigStore config = loadConfig(root);
		// The lifecycle milestones are warnings, logged at the default level
		log.warn("Starting Netshot version {}.", BuildInfo.VERSION);
		System.out.println(String.format("Configuration file %s read.", config.current().fileName()));
		log.info("Configuration file {} read.", config.current().fileName());
		if (root.ignoreEnv) {
			System.out.println("The NETSHOT_* environment variables are ignored (--ignore-env).");
			log.info("The NETSHOT_* environment variables are ignored (--ignore-env).");
		}

		Application application = Application.create(config);
		// Stops the services on SIGTERM/SIGINT (or if the startup fails, after the schema update if it runs), reloads the configuration on HUP
		Signals.register(application);
		application.migrate();
		application.start();
		if (!application.isClosed()) {
			// Not when stopped while it started: the stop is logged
			log.warn("Netshot is started.");
		}
	}

	/**
	 * The agentmain entry point.
	 *
	 * @param agentArgs the agent arguments
	 * @param inst the instrumentation
	 */
	public static void agentmain(String agentArgs, Instrumentation inst) {
		AgentInstrumentation.set(inst);
	}

}
