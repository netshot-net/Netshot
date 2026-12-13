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
package net.netshot.netshot.feature.devicescript;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;
import org.graalvm.polyglot.Value;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.access.AccessManager;
import net.netshot.netshot.feature.access.Connectors;
import net.netshot.netshot.feature.access.InvalidCredentialsException;
import net.netshot.netshot.feature.devicescript.helper.JsCliHelper;
import net.netshot.netshot.feature.devicescript.helper.JsClientFactory;
import net.netshot.netshot.feature.devicescript.helper.JsDeviceHelper;
import net.netshot.netshot.feature.devicescript.helper.JsDeviceScriptOptions;
import net.netshot.netshot.feature.devicescript.helper.JsDiagnosticHelper;
import net.netshot.netshot.feature.devicescript.helper.JsSnmpHelper;
import net.netshot.netshot.feature.diagnostic.Diagnostic;
import net.netshot.netshot.feature.diagnostic.run.DiagnosticAdapters;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.driver.DriverRegistry;
import net.netshot.netshot.feature.driver.MissingDeviceDriverException;
import net.netshot.netshot.feature.inventory.device.DeviceDraft;
import net.netshot.netshot.platform.log.TaskContext;
import net.netshot.netshot.platform.script.JsUtils;

@Slf4j
public final class RunDiagnosticDeviceScript extends DeviceScript {

	/** The diagnostics to execute. */
	private List<Diagnostic> diagnostics;

	/** The adapters of the diagnostics to this script. */
	private DiagnosticAdapters adapters;

	/**
	 * Instantiates a diagnostic CLI script.
	 * @param driverRegistry = the loaded device drivers
	 * @param connectors the secret resolver and the SSH client of the device accesses
	 * @param diagnostics = the list of diagnostics
	 * @param adapters = the diagnostic adapters
	 * @param logger = the task context
	 */
	public RunDiagnosticDeviceScript(DriverRegistry driverRegistry, Connectors connectors, List<Diagnostic> diagnostics, DiagnosticAdapters adapters,
		TaskContext logger) {
		super(driverRegistry, connectors, logger);
		this.diagnostics = diagnostics;
		this.adapters = adapters;
	}

	@Override
	protected void run(DeviceDraft device, AccessManager accessManager)
		throws InvalidCredentialsException, IOException, UnsupportedOperationException, MissingDeviceDriverException {
		DeviceDriver driver = this.driverRegistry.forDevice(device);
		JsCliHelper jsCliHelper = new JsCliHelper(accessManager, driver.getDefaultCliAccessDefinitions(), true, this.taskContext);
		JsSnmpHelper jsSnmpHelper = new JsSnmpHelper(accessManager, driver.getDefaultSnmpAccessDefinitions(), true, this.taskContext);
		JsClientFactory clientFactory = new JsClientFactory(accessManager, driver);
		// Filter on the device driver
		try (Context context = driver.getContext()) {
			driver.loadCode(context);
			JsDeviceScriptOptions options = new JsDeviceScriptOptions(jsCliHelper, jsSnmpHelper, this.taskContext);
			options.setClientFactory(clientFactory);
			clientFactory.setOptions(options);
			options.setDeviceHelper(new JsDeviceHelper(this.driverRegistry, this.connectors.reads(), device, jsCliHelper, this.taskContext, false));

			Map<String, Object> jsDiagnostics = new HashMap<String, Object>();
			for (Diagnostic diagnostic : this.diagnostics) {
				try {
					Value jsObject = this.adapters.toJsObject(diagnostic, device.getOriginal(), context);
					if (jsObject == null) {
						continue;
					}
					jsDiagnostics.put(diagnostic.name(), jsObject);
				}
				catch (Exception e1) {
					log.error("Error while preparing the diagnostic {} for JS", diagnostic.name(), e1);
					this.taskContext.error("Error while preparing the diagnostic {} for JS: '{}'.",
						diagnostic.name(), e1.getMessage());
				}
			}
			options.setDiagnosticHelper(new JsDiagnosticHelper(device, diagnostics, this.adapters, jsDiagnostics, this.taskContext));

			if (jsDiagnostics.size() > 0) {
				context.getBindings("js")
					.getMember("_connect")
					.execute("diagnostics", options);
			}

		}
		catch (PolyglotException e) {
			log.error("Error while running script using driver {}.", driver.getName(), e);
			this.taskContext.error("Error while running script using driver {}: '{}'.",
				driver.getName(), JsUtils.jsErrorToMessage(e));
			if (e.getMessage().contains("Authentication failed")) {
				throw new InvalidCredentialsException("Authentication failed");
			}
			else {
				throw e;
			}
		}
		catch (UnsupportedOperationException e) {
			log.error("No such method while using driver {}.", driver.getName(), e);
			this.taskContext.error("No such method while using driver {} to execute script: '{}'.",
				driver.getName(), e.getMessage());
			throw e;
		}
	}

}
