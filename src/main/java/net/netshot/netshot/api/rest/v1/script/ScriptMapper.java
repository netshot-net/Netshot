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

import net.netshot.netshot.api.rest.v1.DriverRef;
import net.netshot.netshot.api.rest.v1.V1Component;
import net.netshot.netshot.api.rest.v1.V1Links;
import net.netshot.netshot.api.rest.v1.device.DriverRefs;
import net.netshot.netshot.feature.devicescript.UserDeviceScript.UserInputDefinition;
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

	/** Gives the device drivers the objects refer to. */
	private final DriverRefs driverRefs;

	/**
	 * Instantiates the mapper.
	 *
	 * @param links the paths of the v1 objects
	 * @param driverRefs gives the device drivers the objects refer to
	 */
	@Inject
	public ScriptMapper(V1Links links, DriverRefs driverRefs) {
		this.links = links;
		this.driverRefs = driverRefs;
	}

	/**
	 * Maps a script.
	 *
	 * @param script the script (its user input definitions are written if it has them)
	 * @return the representation (without url for a script not stored)
	 */
	public ScriptDto toDto(DeviceJsScript script) {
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
			script.folder(), this.driverRefs.byName(script.deviceDriver()), script.author(),
			script.script(), definitions);
	}

	/**
	 * Maps a script to the request which would define it as it is (the base of a merge patch).
	 *
	 * @param script the script
	 * @return the request
	 */
	public ScriptRequest toRequest(DeviceJsScript script) {
		return new ScriptRequest(script.name(), script.folder(), DriverRef.of(script.deviceDriver()), script.script());
	}

	/**
	 * Maps a request to the command of the service.
	 *
	 * @param request the request
	 * @param author the user creating the script (ignored on a change: the author is kept)
	 * @return the command
	 */
	public ScriptDefinition toDefinition(ScriptRequest request, String author) {
		return new ScriptDefinition(request.name(), DriverRef.nameOf(request.driver()), request.script(), author,
			request.folder() == null ? "" : request.folder());
	}
}
