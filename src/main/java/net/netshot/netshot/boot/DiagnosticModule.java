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
package net.netshot.netshot.boot;

import net.netshot.netshot.feature.diagnostic.DiagnosticService;

/**
 * The diagnostics: the use cases of the definitions of the diagnostics (run on the devices by the tasks).
 *
 * @param diagnosticService the diagnostic use cases
 */
public record DiagnosticModule(
	DiagnosticService diagnosticService) {

	/**
	 * Builds the module.
	 *
	 * @param core the core module
	 * @return the module
	 */
	public static DiagnosticModule create(CoreModule core) {
		Repositories r = core.repositories();
		return new DiagnosticModule(new DiagnosticService(core.transactions(), r.diagnostic(), r.diagnosticResult(), r.group()));
	}
}
