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
package net.netshot.netshot.feature.devicescript.helper;

import java.util.List;
import java.util.Map;

import org.graalvm.polyglot.HostAccess.Export;
import org.graalvm.polyglot.Value;
import org.graalvm.polyglot.proxy.ProxyObject;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.diagnostic.Diagnostic;
import net.netshot.netshot.feature.diagnostic.run.DiagnosticAdapters;
import net.netshot.netshot.feature.inventory.device.DeviceDraft;
import net.netshot.netshot.feature.inventory.diagnostic.DiagnosticResult;
import net.netshot.netshot.platform.log.TaskContext;

/**
 * This class is used to control the diagnostic results from JavaScript.
 * @author sylvain.cadilhac
 *
 */
@Slf4j
public class JsDiagnosticHelper {

	/** The device the diagnostic is running on. */
	public final DeviceDraft device;
	/** The list of diagnostics. */
	public List<Diagnostic> diagnostics;
	/** The diagnostic adapters, to build the results. */
	private DiagnosticAdapters adapters;
	/** The list of JS diagnostics. */
	public Map<String, Object> jsDiagnostics;
	/** The JS Logger. */
	private TaskContext taskContext;

	/**
	 * Instantiate a new JS diagnostic helper.
	 * @param device The device to run the diagnostics on
	 * @param diagnostics The list of diagnostics
	 * @param adapters The diagnostic adapters
	 * @param jsDiagnostics The set of JS diagnostics to run
	 * @param taskContext the JS logger
	 */
	public JsDiagnosticHelper(DeviceDraft device, List<Diagnostic> diagnostics, DiagnosticAdapters adapters,
		Map<String, Object> jsDiagnostics, TaskContext taskContext) {
		this.device = device;
		this.diagnostics = diagnostics;
		this.adapters = adapters;
		this.jsDiagnostics = jsDiagnostics;
		this.taskContext = taskContext;
	}

	/**
	 * Set a diagnostic result.
	 * @param key The key
	 * @param value The value
	 */
	@Export
	public void set(String key, Value value) {
		if (value == null) {
			this.taskContext.warn("Value for diagnostic key '{}' is null", key);
			return;
		}
		try {
			for (Diagnostic diagnostic : diagnostics) {
				if (diagnostic.name().equals(key)) {
					this.taskContext.warn("Setting value for diagnostic key '{}'", key);
					DiagnosticResult result = this.adapters.makeResult(diagnostic, value);
					if (result != null) {
						this.device.addDiagnosticResult(result);
					}
				}
			}
		}
		catch (Exception e) {
			log.warn("Error while setting the diagnostic result '{}'.", key, e);
			this.taskContext.error("Can't set diagnostic result {}: {}", key, e.toString());
		}
	}

	/**
	 * Get the diagnostics.
	 * @return the diagnostics
	 */
	@Export
	public ProxyObject getDiagnostics() {
		return ProxyObject.fromMap(this.jsDiagnostics);
	}

}
