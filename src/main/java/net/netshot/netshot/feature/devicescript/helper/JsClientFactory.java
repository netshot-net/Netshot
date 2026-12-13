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

import org.graalvm.polyglot.HostAccess.Export;
import org.graalvm.polyglot.Value;

import net.netshot.netshot.feature.access.AccessManager;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.driver.DeviceDriver.AccessDefinition;
import net.netshot.netshot.feature.driver.DriverConfigParser;
import net.netshot.netshot.feature.driver.protocol.AuthScheme;
import net.netshot.netshot.feature.driver.protocol.SshConfig;
import net.netshot.netshot.feature.driver.protocol.TelnetConfig;

/**
 * The Java-side backing of the JS {@code client.create(...)} factory.
 * Access-name resolution (literal key vs. family alias, e.g. "ssh" vs
 * "snmp") is done in {@code driver-loader.js}, since it needs to read the
 * driver's own {@code CLI}/{@code SNMP}/{@code HTTP} globals; by the time
 * this class is called, {@code accessNames} are already concrete, literal
 * keys of {@link DeviceDriver#getAccessDefinitions()}.
 */
public class JsClientFactory {

	private final AccessManager accessManager;
	private final DeviceDriver driver;

	/**
	 * The current script's options, set once available (see {@link #setOptions}) -
	 * needed so {@link #createHttp} can hand the current {@link JsConfigHelper}
	 * (if any) to the {@link JsHttpHelper} it builds, letting {@code http.download(...)}
	 * land a downloaded file straight into a config attribute. Not passed at
	 * construction time: this factory is built before the {@code JsDeviceScriptOptions}
	 * that references it back.
	 */
	private JsDeviceScriptOptions options;

	public JsClientFactory(AccessManager accessManager, DeviceDriver driver) {
		this.accessManager = accessManager;
		this.driver = driver;
	}

	/**
	 * @param options the current script's options, once built
	 */
	public void setOptions(JsDeviceScriptOptions options) {
		this.options = options;
	}

	/**
	 * @param accessNames the resolved, literal access names to try
	 * @param autoTryCredentials the {@code autoTryCredentials} advanced option
	 * @param ssh the {@code ssh} advanced option: a JS object shaped like a CLI SSH access's own
	 *        {@code config} block (may be null/undefined)
	 * @param telnet the {@code telnet} advanced option: shaped like a CLI Telnet access's own
	 *        {@code config} block (may be null/undefined)
	 * @return the new CLI client helper
	 */
	@Export
	public JsCliHelper createCli(List<String> accessNames, boolean autoTryCredentials, Value ssh, Value telnet) {
		List<AccessDefinition> defs = this.driver.getAccessDefinitions(accessNames);
		SshConfig sshConfigOverride = (ssh != null && ssh.hasMembers()) ? DriverConfigParser.parseSshConfig(ssh) : null;
		TelnetConfig telnetConfigOverride = (telnet != null && telnet.hasMembers())
			? DriverConfigParser.parseTelnetConfig(telnet) : null;
		return new JsCliHelper(this.accessManager, defs, autoTryCredentials, this.accessManager.getTaskContext(),
			sshConfigOverride, telnetConfigOverride);
	}

	/**
	 * @param accessNames the resolved, literal access names to try
	 * @param autoTryCredentials the {@code autoTryCredentials} advanced option
	 * @return the new SNMP client helper
	 */
	@Export
	public JsSnmpHelper createSnmp(List<String> accessNames, boolean autoTryCredentials) {
		List<AccessDefinition> defs = this.driver.getAccessDefinitions(accessNames);
		return new JsSnmpHelper(this.accessManager, defs, autoTryCredentials, this.accessManager.getTaskContext());
	}

	/**
	 * @param accessNames the resolved, literal access names to try
	 * @param autoTryCredentials the {@code autoTryCredentials} advanced option
	 * @param http the {@code http} advanced option: an optional {@code basePath} and/or {@code auth}
	 *        (shaped like an HTTP access's own {@code auth} block, replacing the declared one
	 *        entirely) - may be null/undefined
	 * @return the new HTTP client helper
	 */
	@Export
	public JsHttpHelper createHttp(List<String> accessNames, boolean autoTryCredentials, Value http) {
		List<AccessDefinition> defs = this.driver.getAccessDefinitions(accessNames);
		JsConfigHelper configHelper = this.options == null ? null : this.options.getConfigHelper();
		String basePath = null;
		AuthScheme authOverride = null;
		if (http != null && http.hasMembers()) {
			Value basePathValue = http.getMember("basePath");
			if (basePathValue != null && basePathValue.isString()) {
				basePath = basePathValue.asString();
			}
			Value authValue = http.getMember("auth");
			if (authValue != null && authValue.hasMembers()) {
				authOverride = DriverConfigParser.parseHttpAuthScheme(authValue, "client.create() override");
			}
		}
		return new JsHttpHelper(this.accessManager, defs, autoTryCredentials, basePath, authOverride,
			this.accessManager.getTaskContext(), configHelper);
	}

}
