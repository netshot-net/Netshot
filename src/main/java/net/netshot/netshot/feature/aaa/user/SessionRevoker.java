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
package net.netshot.netshot.feature.aaa.user;

/**
 * Ends the web sessions of a user after a change of that user (deleted, new level, name or password...), so that the
 * user must log in again: on this server (but the session making the current request) and on the other members of the
 * cluster. The users can't edit nor delete themselves: the kept session matters to a user changing their own password.
 */
@FunctionalInterface
public interface SessionRevoker {

	/** Ends no session. */
	SessionRevoker NONE = _ -> {
	};

	/**
	 * Ends the web sessions of a user.
	 *
	 * @param username the name of the user
	 */
	void revoke(String username);
}
