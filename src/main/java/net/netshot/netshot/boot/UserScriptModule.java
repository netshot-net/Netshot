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

import net.netshot.netshot.feature.userscript.ScriptService;

/**
 * The user scripts: the use cases of the device scripts saved by the users (run on the devices by the tasks).
 *
 * @param scriptService the device script use cases
 */
public record UserScriptModule(
	ScriptService scriptService) {

	/**
	 * Builds the module.
	 *
	 * @param core the core module
	 * @return the module
	 */
	public static UserScriptModule create(CoreModule core) {
		return new UserScriptModule(new ScriptService(core.transactions(), core.repositories().script(), core.driverRegistry()));
	}
}
