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
package net.netshot.netshot.feature.userscript;

/**
 * The properties of a command script, to create, edit or only validate it.
 *
 * @param name the name
 * @param deviceDriver the name of the device driver the script is written for
 * @param script the JavaScript code
 * @param author the name of the author (the user who creates or edits the script)
 * @param folder the folder the script is stored in (may be null, as it was posted)
 */
public record ScriptDefinition(
	String name,
	String deviceDriver,
	String script,
	String author,
	String folder) {
}
