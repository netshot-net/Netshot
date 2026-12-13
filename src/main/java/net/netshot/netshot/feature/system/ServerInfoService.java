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
package net.netshot.netshot.feature.system;

import net.netshot.netshot.feature.aaa.auth.LoginService;
import net.netshot.netshot.platform.runtime.BuildInfo;

/**
 * Gives the general information about the running server. The values are read on each call,
 * as the configuration is loaded after the wiring is built.
 */
public class ServerInfoService {

	/** The login use cases (the max idle time of the sessions). */
	private final LoginService loginService;

	/**
	 * Instantiates the service.
	 *
	 * @param loginService the login use cases (the max idle time of the sessions)
	 */
	public ServerInfoService(LoginService loginService) {
		this.loginService = loginService;
	}

	/**
	 * Gets the server information.
	 *
	 * @return the server information
	 */
	public ServerInfo get() {
		return new ServerInfo(BuildInfo.VERSION, this.loginService.sessionMaxIdleTime());
	}
}
