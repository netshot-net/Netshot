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

import java.io.IOException;
import java.lang.instrument.Instrumentation;
import java.util.Arrays;
import java.util.stream.Collectors;

import org.apache.commons.cli.CommandLine;
import org.apache.commons.cli.DefaultParser;
import org.apache.commons.cli.Options;
import org.apache.commons.cli.ParseException;
import org.apache.commons.cli.help.HelpFormatter;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.boot.Application;
import net.netshot.netshot.boot.Bootstrap;
import net.netshot.netshot.boot.BootstrapException;
import net.netshot.netshot.boot.ConfigOption;
import net.netshot.netshot.boot.FatalErrorReporter;
import net.netshot.netshot.boot.Signals;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.runtime.AgentInstrumentation;
import net.netshot.netshot.platform.runtime.BuildInfo;
import net.netshot.netshot.tools.DemoDataCreator;

/**
 * The entry points of Netshot: {@link #main} runs a command of the command line, {@code netshot [command] [options]}
 * ({@link Command}, by default {@code start}, which starts the server); the configuration store, with the
 * configuration files as source, is loaded and the process is initialized by {@code Bootstrap}, the application runs
 * through {@code Application}. {@link #agentmain} receives the instrumentation of the JVM.
 */
@Slf4j
public final class Netshot {

	/**
	 * A command of the command line.
	 */
	enum Command {
		/** Starts the server. */
		START("start", "Start the Netshot server (default command).", Netshot::start),
		/** Fills an empty database with demo data. */
		DEMO_DATA("demo-data", "Fill an empty database with demo data, then exit.",
			commandLine -> DemoDataCreator.run(loadConfig(commandLine)));

		/** The name, on the command line. */
		private final String name;

		/** The description, for the help. */
		private final String description;

		/** What the command does. */
		private final Action action;

		Command(String name, String description, Action action) {
			this.name = name;
			this.description = description;
			this.action = action;
		}

		/**
		 * Gets the options of the command.
		 *
		 * @return the options
		 */
		Options options() {
			Options options = new Options();
			options.addOption("h", "help", false, "print this help and exit");
			options.addOption(ConfigOption.option());
			if (this == START) {
				options.addOption("v", "version", false, "print the current version and exit");
			}
			return options;
		}
	}

	/**
	 * What a command does.
	 */
	@FunctionalInterface
	private interface Action {

		/**
		 * Runs the command.
		 *
		 * @param commandLine the options of the command
		 * @throws Exception if the command fails
		 */
		void run(CommandLine commandLine) throws Exception;
	}

	/**
	 * A parsed command line.
	 *
	 * @param command the command
	 * @param commandLine the options of the command
	 */
	record Invocation(Command command, CommandLine commandLine) {
	}

	private Netshot() {
	}

	/**
	 * Parses the command line: the first argument is the command, unless it's an option (the command is then
	 * {@code start}, so the server starts as before the commands existed).
	 *
	 * @param args the arguments
	 * @return the command and its options
	 * @throws BootstrapException if the command is unknown or the options are invalid
	 */
	static Invocation parse(String[] args) throws BootstrapException {
		Command command = Command.START;
		String[] options = args;
		if (args.length > 0 && !args[0].startsWith("-")) {
			command = Arrays.stream(Command.values())
				.filter(c -> c.name.equals(args[0]))
				.findFirst()
				.orElseThrow(() -> new BootstrapException(String.format("Unknown command '%s' (the commands are: %s)", args[0],
					Arrays.stream(Command.values()).map(c -> c.name).collect(Collectors.joining(", ")))));
			options = Arrays.copyOfRange(args, 1, args.length);
		}
		try {
			return new Invocation(command, new DefaultParser().parse(command.options(), options));
		}
		catch (ParseException e) {
			throw ConfigOption.invalidArguments(e);
		}
	}

	/**
	 * Prints the help of a command, with the list of the commands.
	 *
	 * @param command the command
	 */
	private static void printHelp(Command command) {
		StringBuilder footer = new StringBuilder("Commands:");
		for (Command c : Command.values()) {
			footer.append(String.format("%n  %-16s %s", c.name, c.description));
		}
		HelpFormatter formatter = HelpFormatter.builder()
			.setShowSince(false)
			.get();
		try {
			formatter.printHelp("netshot " + command.name, command.description, command.options(), footer.toString(), true);
		}
		catch (IOException e) {
			// Ignore
		}
	}

	/**
	 * The main method.
	 *
	 * @param args the arguments: the command (by default {@code start}) then its options
	 */
	public static void main(String[] args) {
		Invocation invocation;
		try {
			invocation = parse(args);
		}
		catch (BootstrapException e) {
			FatalErrorReporter.report(e);
			System.exit(1);
			return;
		}
		CommandLine commandLine = invocation.commandLine();
		if (commandLine.hasOption("h")) {
			printHelp(invocation.command());
			return;
		}
		if (commandLine.hasOption("v")) {
			System.out.println(String.format("Netshot version %s", BuildInfo.VERSION));
			return;
		}

		try {
			invocation.command().action.run(commandLine);
		}
		catch (Exception e) {
			FatalErrorReporter.report(e);
			System.exit(1);
		}
	}

	/**
	 * Loads the configuration and initializes the process (the logging is set up from there).
	 *
	 * @param commandLine the options of the command
	 * @return the configuration store
	 * @throws BootstrapException if the configuration can't be loaded or the process initialized
	 */
	private static ConfigStore loadConfig(CommandLine commandLine) throws BootstrapException {
		ConfigStore config = ConfigStore.ofFiles(ConfigOption.files(commandLine));
		Bootstrap.initialize(config);
		return config;
	}

	/**
	 * Starts the server.
	 *
	 * @param commandLine the options of the command
	 * @throws Exception if the server can't start
	 */
	private static void start(CommandLine commandLine) throws Exception {
		System.out.println(String.format("Starting Netshot version %s.", BuildInfo.VERSION));
		// Sets the logging up: nothing is logged before
		ConfigStore config = loadConfig(commandLine);
		// The lifecycle milestones are warnings, logged at the default level
		log.warn("Starting Netshot version {}.", BuildInfo.VERSION);
		System.out.println(String.format("Configuration file %s read.", config.current().fileName()));
		log.info("Configuration file {} read.", config.current().fileName());

		Application application = Application.create(config);
		// Stops the services on SIGTERM/SIGINT (or if the startup fails), reloads the configuration on HUP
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
