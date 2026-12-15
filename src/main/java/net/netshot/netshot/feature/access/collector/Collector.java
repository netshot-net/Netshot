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
package net.netshot.netshot.feature.access.collector;

import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Stream;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.platform.config.Config;
import net.netshot.netshot.platform.config.Setting;
import net.netshot.netshot.platform.net.NetworkAddress;

/**
 * The common settings and helpers of the collectors (services receiving data from devices: Syslog server,
 * SNMP trap receiver, SSH server).
 */
@Slf4j
public final class Collector {

	private Collector() {
	}

	/**
	 * The settings of the collectors.
	 *
	 * @param clusterIpOverrides the local collector address to use instead of the global address of a domain,
	 *     by global IP address
	 */
	public record Settings(Map<InetAddress, NetworkAddress> clusterIpOverrides) {

		/** The overrides of the domain server addresses, as {@code global|local} pairs separated by spaces. */
		static final Setting<List<String>> DOMAIN_IP_OVERRIDE = Setting.list("netshot.cluster.domainipoverride", " +")
			.defaultValue(List.of()).live();

		/**
		 * Reads the settings.
		 * @param config the configuration
		 * @return the settings
		 */
		public static Settings from(Config config) {
			Map<InetAddress, NetworkAddress> ipOverrides = new HashMap<>();
			for (String override : config.get(DOMAIN_IP_OVERRIDE)) {
				String[] parts = override.split("\\|");
				if (parts.length != 2) {
					log.warn("Invalid netshot.cluster.domainipoverride format (check '{}')... ignoring", override);
					continue;
				}
				try {
					NetworkAddress global = NetworkAddress.getNetworkAddress(parts[0]);
					NetworkAddress local = NetworkAddress.getNetworkAddress(parts[1]);
					if (!local.isNormalUnicast()) {
						log.warn("Invalid IP address in netshot.cluster.domainipoverride ('{}' isn't a unicast address)... ignoring", parts[1]);
						continue;
					}
					ipOverrides.put(global.getInetAddress(), local);
				}
				catch (UnknownHostException e) {
					log.warn("Unable to parse IP address from netshot.cluster.domainipoverride", e);
				}
			}
			return new Settings(Map.copyOf(ipOverrides));
		}
	}

	/**
	 * Find the collector IP address to use for the given domain: the one of the same family (IPv4, IPv6) as the
	 * address the device is accessed at, otherwise the one of the other family. The overrides of the local cluster
	 * member apply first (an override may be of the other family).
	 * @param domain to look for
	 * @param settings the collector settings (the IP addresses overridden for the cluster members)
	 * @param deviceAddress the address the device is accessed at, or null if it isn't known (IPv4 is then preferred)
	 * @return the collector IP address to upload data to
	 * @throws IllegalArgumentException
	 */
	public static NetworkAddress getCollectorAddress(Domain domain, Settings settings, InetAddress deviceAddress)
		throws IllegalArgumentException {
		if (domain == null) {
			throw new IllegalArgumentException("Unable to find collector address be cause domain is null");
		}
		List<NetworkAddress> addresses = Stream.of(domain.server4Address(), domain.server6Address())
			.filter(Objects::nonNull)
			// By IP only: the prefix length of the domain address doesn't matter
			.map(address -> settings.clusterIpOverrides().getOrDefault(address.getInetAddress(), address))
			.toList();
		if (addresses.isEmpty()) {
			throw new IllegalArgumentException("Domain %s (%d) has no server address".formatted(domain.name(), domain.id()));
		}
		return addresses.stream().filter(address -> deviceAddress != null && sameFamily(address.getInetAddress(), deviceAddress))
			.findFirst().orElse(addresses.getFirst());
	}

	/**
	 * Tells whether two addresses are of the same family (IPv4, IPv6).
	 * @param a an address
	 * @param b the other address
	 * @return true if the family is the same
	 */
	public static boolean sameFamily(InetAddress a, InetAddress b) {
		return a instanceof Inet4Address == b instanceof Inet4Address;
	}

}
