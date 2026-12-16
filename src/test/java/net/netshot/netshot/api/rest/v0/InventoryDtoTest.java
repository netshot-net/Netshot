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
package net.netshot.netshot.api.rest.v0;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.RegisterExtension;

import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.dataformat.xml.XmlMapper;

import net.netshot.netshot.api.rest.v0.config.ConfigDiffDto;
import net.netshot.netshot.api.rest.v0.config.ConfigDto;
import net.netshot.netshot.api.rest.v0.config.ConfigMapper;
import net.netshot.netshot.api.rest.v0.device.DeviceCatalogMapper;
import net.netshot.netshot.api.rest.v0.device.DeviceTypeDto;
import net.netshot.netshot.api.rest.v0.device.NetworkInterfaceDto;
import net.netshot.netshot.api.rest.v0.device.SearchRequest;
import net.netshot.netshot.api.rest.v0.domain.DomainMapper;
import net.netshot.netshot.api.rest.v0.domain.DomainRequest;
import net.netshot.netshot.api.rest.v0.domain.DomainSummaryDto;
import net.netshot.netshot.api.rest.v0.group.DeviceGroupDto;
import net.netshot.netshot.api.rest.v0.group.GroupMapper;
import net.netshot.netshot.api.rest.v0.group.GroupRequest;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.inventory.config.Config;
import net.netshot.netshot.feature.inventory.config.ConfigDelta;
import net.netshot.netshot.feature.inventory.config.ConfigDiff;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigBinaryAttribute;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigBinaryFileAttribute;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigLongTextAttribute;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigNumericAttribute;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigTextAttribute;
import net.netshot.netshot.feature.inventory.device.NetworkInterface;
import net.netshot.netshot.feature.inventory.group.DeviceGroup;
import net.netshot.netshot.feature.inventory.group.DynamicDeviceGroup;
import net.netshot.netshot.feature.inventory.group.StaticDeviceGroup;
import net.netshot.netshot.platform.net.Network4Address;
import net.netshot.netshot.platform.net.Network6Address;
import net.netshot.netshot.platform.net.NetworkAddress.AddressUsage;
import net.netshot.netshot.testing.ScriptEngineTest;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.api.v0.V0ContractGolden;
import net.netshot.netshot.testing.contract.DtoContract;

/**
 * Checks that the inventory DTOs (groups, configurations, interfaces, device types...) and their
 * mappers are a faithful replacement of the entities the REST API used to serialize (same JSON and
 * XML with the same view), including the kinds of objects the API contract seed doesn't hold, and
 * that the requests are read like the former request classes were.
 */
@ScriptEngineTest
@DisplayName("v0 inventory DTOs")
class InventoryDtoTest {

	private static final JsonMapper JSON = JsonMapper.builder().build();
	private static final XmlMapper XML = XmlMapper.builder().build();

	@RegisterExtension
	private final DtoContract contract = new DtoContract(InventoryDtoTest.class);

	private static byte[] json(Object value) throws Exception {
		return JSON.writer().writeValueAsBytes(value);
	}

	private static byte[] xml(Object value) throws Exception {
		return XML.writer().writeValueAsBytes(value);
	}

	private void assertRepresentation(Object dto) throws Exception {
		this.contract.checkBoth(json(dto), xml(dto));
	}

	@Test
	@DisplayName("Both kinds of groups have the same JSON and XML representation as the entities, alone and in a list")
	void groups() throws Exception {
		DynamicDeviceGroup dynamic = DynamicDeviceGroup.builder().id(10).name("Dynamic").query("[Name] contains \"r\"")
			.folder("Production").hiddenFromReports(true).changeDate(Instant.ofEpochMilli(1_600_000_200_000L)).build();
		StaticDeviceGroup fixed = StaticDeviceGroup.builder().id(11).name("Static").folder("")
			.changeDate(Instant.ofEpochMilli(1_600_000_300_000L)).build();
		this.assertRepresentation(GroupMapper.toDto(dynamic));
		this.assertRepresentation(GroupMapper.toDto(fixed));
		List<DeviceGroup> entities = new ArrayList<>(List.of(dynamic, fixed));
		List<DeviceGroupDto> dtos = new ArrayList<>(GroupMapper.toDtos(entities));
		this.assertRepresentation(dtos);
		Assertions.assertTrue(new String(xml(GroupMapper.toDto(fixed))).startsWith("<StaticDeviceGroup type=\"StaticDeviceGroup\">"));
		Assertions.assertTrue(new String(xml(GroupMapper.toDto(dynamic))).startsWith("<DynamicDeviceGroup type=\"DynamicDeviceGroup\">"));
	}

	private static Config fullConfig() {
		return Config.builder()
			.id(7)
			.author("tester")
			.changeDate(Instant.ofEpochMilli(1_600_000_000_000L))
			.customHash("hash")
			.attributes(List.of(
				new ConfigTextAttribute("text", "some text"),
				new ConfigNumericAttribute("number", 12.5),
				new ConfigLongTextAttribute("long", "some very long text"),
				new ConfigBinaryAttribute("binary", true),
				ConfigBinaryFileAttribute.create("file", "backup.tar.gz").withFile(4096, "0123456789abcdef")))
			.build();
	}

	@Test
	@DisplayName("A configuration with all the kinds of attributes has the same representation as the entity")
	void config() throws Exception {
		Config config = fullConfig();
		ConfigDto dto = ConfigMapper.toDto(config);
		this.assertRepresentation(dto);
		String json = new String(json(dto));
		Assertions.assertTrue(json.contains("\"type\":\"BINARYFILE\""), json);
		Assertions.assertTrue(json.contains("\"type\":\"LONGTEXT\""), json);
		Assertions.assertFalse(json.contains("some very long text"), "long texts are not part of the representation");
		this.assertRepresentation(new ArrayList<>(ConfigMapper.toDtos(new ArrayList<>(List.of(config)), false)));

		Config bare = Config.empty(config.deviceId());
		this.assertRepresentation(ConfigMapper.toDto(bare));
	}

	@Test
	@DisplayName("A page of configurations is published as a sub list, like the query result was")
	void configSubList() throws Exception {
		List<Config> sub = new ArrayList<>(List.of(fullConfig(), fullConfig())).subList(0, 1);
		this.assertRepresentation(ConfigMapper.toDtos(List.of(fullConfig()), true));
		Assertions.assertTrue(new String(xml(ConfigMapper.toDtos(List.of(fullConfig()), true))).contains("SubList"));
		Assertions.assertEquals(sub.getClass(), ConfigMapper.toDtos(List.of(fullConfig()), true).getClass());
	}

	@Test
	@DisplayName("An interface has the same representation as the entity, with IPv4 and IPv6 addresses of every usage")
	void networkInterface() throws Exception {
		Set<Network4Address> ip4 = new LinkedHashSet<>();
		Set<Network6Address> ip6 = new LinkedHashSet<>();
		Network4Address primary = new Network4Address("10.0.0.1", 24);
		Network4Address secondary = new Network4Address("10.0.1.1", 24);
		secondary.setAddressUsage(AddressUsage.SECONDARY);
		NetworkInterface.addIpAddress(ip4, ip6, primary);
		NetworkInterface.addIpAddress(ip4, ip6, secondary);
		Network6Address v6 = new Network6Address("2001:db8::1", 64);
		v6.setAddressUsage(AddressUsage.HSRP);
		NetworkInterface.addIpAddress(ip4, ip6, v6);
		NetworkInterface networkInterface = NetworkInterface.builder().id(3).interfaceName("Gi0/0").virtualDevice("vd").vrfInstance("VRF1")
			.enabled(true).level3(true).description("Uplink").ip4Addresses(ip4).ip6Addresses(ip6).build();
		NetworkInterface bare = NetworkInterface.builder().id(4).build();
		List<NetworkInterface> entities = new ArrayList<>(List.of(networkInterface, bare));
		List<NetworkInterfaceDto> dtos = DeviceCatalogMapper.toInterfaceDtos(entities, false);
		this.assertRepresentation(dtos);
		Assertions.assertEquals(2, dtos.get(0).ip4Addresses().size());
	}

	@Test
	@DisplayName("The device types have the same representation as the driver objects they replace")
	void deviceTypes() throws Exception {
		List<DeviceDriver> drivers = new ArrayList<>(TestDrivers.registry().getAllDrivers());
		Assertions.assertFalse(drivers.isEmpty());
		List<DeviceTypeDto> dtos = new ArrayList<>(DeviceCatalogMapper.toDeviceTypeDtos(drivers));
		this.contract.checkBoth(json(dtos), xml(dtos), V0ContractGolden.DEVICE_TYPES);
		Assertions.assertTrue(drivers.stream().anyMatch(d -> !d.getOptions().isEmpty()), "a driver with options is covered");
	}

	@Test
	@DisplayName("A domain is published with its IPv4 address only")
	void domain() throws Exception {
		Domain domain = Domain.builder().id(1).name("Paris DC").description("Paris data center")
			.server4Address(new Network4Address("10.255.0.1")).server6Address(new Network6Address("::")).build();
		DomainSummaryDto dto = DomainMapper.toSummaryDto(domain);
		Assertions.assertEquals(Map.of("description", "Paris data center", "id", 1, "ipAddress", "10.255.0.1", "name", "Paris DC"),
			JSON.readValue(json(dto), Map.class));
		Assertions.assertTrue(new String(xml(dto)).startsWith("<RsDomain>"));
		Domain withoutAddress = Domain.builder().name("No address").description("").build();
		Assertions.assertNull(DomainMapper.toSummaryDto(withoutAddress).ipAddress());
	}

	// ------------------------------------------------------------------
	// diff
	// ------------------------------------------------------------------

	@Test
	@DisplayName("A comparison is published with its deltas (or without), and its configurations on demand")
	void configDiff() throws Exception {
		ConfigDelta delta = new ConfigDelta(ConfigDelta.Type.DELETE, 4, 3, List.of("a"), List.of(), List.of("x"), List.of("y"),
			List.of(new ConfigDelta.LineWithPosition("interface Gi0/0", 2)));
		ConfigDiff diff = new ConfigDiff(new Date(1), new Date(2), 5, 6, null, fullConfig(), Map.of("Running configuration", List.of(delta)));
		ConfigDiffDto dto = ConfigMapper.toDto(diff);
		String json = new String(json(dto));
		Assertions.assertTrue(json.contains("\"diffType\":\"DELETE\""), json);
		Assertions.assertTrue(json.contains("\"item\":null"), json);
		Assertions.assertTrue(json.contains("\"hierarchy\":[{\"line\":\"interface Gi0/0\",\"position\":2}]"), json);
		Assertions.assertTrue(json.contains("\"originalConfig\":null"), json);
		Assertions.assertTrue(json.contains("\"revisedConfig\":{"), json);
		Assertions.assertTrue(json.contains("\"originalConfigId\":5"), json);

		ConfigDiff noDeltas = new ConfigDiff(new Date(1), new Date(2), 5, 6, null, null, null);
		Assertions.assertFalse(new String(json(ConfigMapper.toDto(noDeltas))).contains("deltas"));
		ConfigDiff emptyDeltas = new ConfigDiff(new Date(1), new Date(2), 5, 6, null, null, Map.of());
		Assertions.assertTrue(new String(json(ConfigMapper.toDto(emptyDeltas))).contains("\"deltas\":{}"));
	}

	// ------------------------------------------------------------------
	// Requests
	// ------------------------------------------------------------------

	private static <T> T read(Class<T> type, String content) throws Exception {
		return JSON.readerFor(type).readValue(content);
	}

	@Test
	@DisplayName("A domain request has the default values of the former request, and an explicit null stays null")
	void domainRequest() throws Exception {
		DomainRequest empty = read(DomainRequest.class, "{}");
		Assertions.assertEquals("", empty.getName());
		Assertions.assertEquals("", empty.getDescription());
		Assertions.assertEquals(-1L, empty.getId());
		Assertions.assertNull(empty.getIpAddress());
		DomainRequest explicitNull = read(DomainRequest.class, "{\"name\": null, \"description\": null}");
		Assertions.assertNull(explicitNull.getName());
		Assertions.assertNull(explicitNull.getDescription());
		DomainRequest full = read(DomainRequest.class, "{\"id\": 4, \"name\": \"n\", \"description\": \"d\", \"ipAddress\": \"10.0.0.1\"}");
		Assertions.assertEquals("10.0.0.1", DomainMapper.toDefinition(full, null).server4Address());
		Assertions.assertEquals("n", DomainMapper.toDefinition(full, null).name());
		Assertions.assertThrows(JsonMappingException.class, () -> read(DomainRequest.class, "{\"unknown\": 1}"));
		// The address is parsed by the service, which reports a malformed one
		Assertions.assertEquals("not an address", read(DomainRequest.class, "{\"ipAddress\": \"not an address\"}").getIpAddress());
	}

	@Test
	@DisplayName("A group request has the default values of the former request, and an explicit null stays null")
	void groupRequest() throws Exception {
		GroupRequest empty = read(GroupRequest.class, "{}");
		Assertions.assertEquals(List.of(), empty.getStaticDevices());
		Assertions.assertEquals("", empty.getFolder());
		Assertions.assertFalse(empty.isHiddenFromReports());
		Assertions.assertNull(empty.getName());
		Assertions.assertNull(empty.getType());
		Assertions.assertNull(empty.getQuery());
		GroupRequest explicitNull = read(GroupRequest.class, "{\"staticDevices\": null, \"folder\": null}");
		Assertions.assertNull(explicitNull.getStaticDevices());
		Assertions.assertNull(explicitNull.getFolder());
		GroupRequest full = read(GroupRequest.class, """
			{"id": 3, "name": "n", "type": "StaticDeviceGroup", "staticDevices": [2, 1], "query": "q", "folder": "f", "hiddenFromReports": true}""");
		var definition = GroupMapper.toDefinition(full);
		Assertions.assertEquals("StaticDeviceGroup", definition.type());
		Assertions.assertEquals(List.of(2L, 1L), definition.staticDevices());
		Assertions.assertEquals("q", definition.query());
		Assertions.assertEquals("f", definition.folder());
		Assertions.assertTrue(definition.hiddenFromReports());
		Assertions.assertThrows(JsonMappingException.class, () -> read(GroupRequest.class, "{\"unknown\": 1}"));
	}

	@Test
	@DisplayName("A search request reads its query, and refuses unknown properties")
	void searchRequest() throws Exception {
		Assertions.assertEquals("[Name] is \"a\"", read(SearchRequest.class, "{\"query\": \"[Name] is \\\"a\\\"\"}").query());
		Assertions.assertNull(read(SearchRequest.class, "{}").query());
		Assertions.assertThrows(JsonMappingException.class, () -> read(SearchRequest.class, "{\"unknown\": 1}"));
	}
}
