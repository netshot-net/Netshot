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
package net.netshot.netshot.feature.vault;

/**
 * What a client defines of a Vault instance with the v1 API: its definition, and whether the users who are not
 * administrators can use it (a setting the legacy API doesn't know).
 *
 * @param definition the definition of the instance
 * @param nonAdminUse whether the users who are not administrators can use the instance, to declare secrets on the
 *        devices (credentials specific to a device), null to keep the current setting (off for a new instance)
 */
public record VaultInstanceChange(VaultInstanceDefinition definition, Boolean nonAdminUse) {
}
