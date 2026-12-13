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
package net.netshot.netshot.feature.compliance;

import java.time.Instant;

import lombok.Builder;

/**
 * A rule checking the devices with a Python script.
 *
 * @param id the ID (0 for a rule not stored yet)
 * @param version the version, incremented on each change
 * @param changeDate the date of the last change
 * @param name the name
 * @param enabled true if the rule is checked
 * @param policyId the ID of the policy
 * @param script the script
 */
@Builder(toBuilder = true)
public record PythonRule(long id, int version, Instant changeDate, String name, boolean enabled, long policyId, String script) implements Rule {

	/** The script of a new rule. */
	public static final String TEMPLATE = ""
		+ "# Script template - to be customized\n"
		+ "def check(device):\n"
		+ "  ## Grab some data:\n"
		+ "  #  config = device.get('running_config')\n"
		+ "  #  name = device.get('name')\n"
		+ "  ## Some additional checks here...\n"
		+ "  ## debug('device name = %s' % name)\n"
		+ "  return result_option.CONFORMING\n"
		+ "  # return {'result': result_option.NONCONFORMING, 'comment': 'Why it is not fine'}\n"
		+ "  # return result_option.NOTAPPLICABLE\n";

	/**
	 * Builds a new (disabled) rule, with the script template.
	 *
	 * @param name the name
	 * @param policyId the ID of the policy
	 * @return the rule
	 */
	public static PythonRule of(String name, long policyId) {
		return new PythonRule(0, 0, null, name, false, policyId, TEMPLATE);
	}

	@Override
	public PythonRule withId(long newId) {
		return new PythonRule(newId, this.version, this.changeDate, this.name, this.enabled, this.policyId, this.script);
	}

	@Override
	public String toString() {
		return "Compliance Python-based rule " + id + " (name '" + name + "')";
	}
}
