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
package net.netshot.netshot.api.rest.v0.compliance;

import net.netshot.netshot.feature.compliance.HardwareRule;
import net.netshot.netshot.feature.inventory.group.DeviceGroup;

/**
 * a hardware rule with its target group, as the API publishes it.
 *
 * @param rule the rule
 * @param targetGroup the group the rule applies to (null for all the devices)
 */
public record HardwareRuleView(HardwareRule rule, DeviceGroup targetGroup) {
}
