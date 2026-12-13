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
package net.netshot.netshot.api.rest.v1.script;

import java.util.LinkedHashMap;
import java.util.Map;

import jakarta.inject.Inject;

import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.feature.devicescript.UserDeviceScript.UserInputDefinition;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.driver.DriverRegistry;
import net.netshot.netshot.feature.userscript.DeviceJsScript;
import net.netshot.netshot.feature.userscript.ScriptDefinition;

/**
 * Maps the command scripts to their v1 representation, and the requests to the commands the service takes.
 */
@V1Component
public class ScriptMapper {

	/** The path of the scripts. */
	public static final String PATH = "scripts";

	/** The paths of the v1 objects. */
	private final V1Links links;

	/**
	 * Instantiates the mapper.
	 *
	 * @param links the paths of the v1 objects
	 */
	@Inject
	public ScriptMapper(V1Links links) {
		this.links = links;
	}

	private String driverDescription(DriverRegistry driverRegistry, String driverName) {
		DeviceDriver driver = driverRegistry.getDriverByName(driverName);
		return driver == null ? "Unknown driver" : driver.getDescription();
	}

	/**
	 * Maps a script.
	 *
	 * @param driverRegistry the loaded device drivers
	 * @param script the script (its user input definitions are written if it has them)
	 * @return the representation (without url for a script not stored)
	 */
	public ScriptDto toDto(DriverRegistry driverRegistry, DeviceJsScript script) {
		Map<String, UserInputDefinitionDto> definitions = null;
		if (script.userInputDefinitions() != null) {
			definitions = new LinkedHashMap<>();
			for (Map.Entry<String, UserInputDefinition> entry : script.userInputDefinitions().entrySet()) {
				UserInputDefinition d = entry.getValue();
				definitions.put(entry.getKey(), new UserInputDefinitionDto(d.getName(), d.getType(), d.getLabel(), d.getDescription(),
					d.getChoices(), d.getDefaultValue(), d.isOptional(), d.isSecret()));
			}
		}
		return new ScriptDto(script.id(), script.id() == 0 ? null : this.links.of(PATH, script.id()), script.name(),
			script.version(), script.changeDate(), script.name(),
			script.folder(), script.deviceDriver(), driverDescription(driverRegistry, script.deviceDriver()), script.author(),
			script.script(), definitions);
	}

	/**
	 * Maps a script to the request which would define it as it is (the base of a merge patch).
	 *
	 * @param script the script
	 * @return the request
	 */
	public ScriptRequest toRequest(DeviceJsScript script) {
		return new ScriptRequest(script.name(), script.folder(), script.deviceDriver(), script.script());
	}

	/**
	 * Maps a request to the command of the service.
	 *
	 * @param request the request
	 * @param author the user creating the script (ignored on a change: the author is kept)
	 * @return the command
	 */
	public ScriptDefinition toDefinition(ScriptRequest request, String author) {
		return new ScriptDefinition(request.name(), request.deviceDriver(), request.script(), author,
			request.folder() == null ? "" : request.folder());
	}
}
