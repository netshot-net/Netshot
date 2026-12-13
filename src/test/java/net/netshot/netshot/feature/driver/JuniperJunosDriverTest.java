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
package net.netshot.netshot.feature.driver;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.junit.jupiter.Container;

import net.netshot.netshot.feature.access.AccessManager;
import net.netshot.netshot.feature.credentials.DeviceSshAccount;
import net.netshot.netshot.feature.devicescript.SnapshotDeviceScript;
import net.netshot.netshot.feature.domain.Domain;
import net.netshot.netshot.feature.inventory.config.Config;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigLongTextAttribute;
import net.netshot.netshot.feature.inventory.device.Device.NetworkClass;
import net.netshot.netshot.feature.inventory.device.Device;
import net.netshot.netshot.feature.inventory.device.DeviceAccess;
import net.netshot.netshot.feature.inventory.device.DeviceDraft;
import net.netshot.netshot.platform.log.TaskContext;
import net.netshot.netshot.platform.net.Network4Address;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.testing.DeviceSimulators;
import net.netshot.netshot.testing.SimulatorTest;
import net.netshot.netshot.testing.TestConnectors;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.fake.FakeTaskContext;
import net.netshot.netshot.feature.inventory.config.attribute.BinaryFileStorage;
import net.netshot.netshot.testing.TestConfig;

@SimulatorTest
@DisplayName("JuniperJunos driver test")
class JuniperJunosDriverTest {

	TaskContext taskContext = new FakeTaskContext();

	@Container
	private static final GenericContainer<?> CONTAINER = DeviceSimulators.ssh("Juniper_Junos");

	@Test
	@DisplayName("JuniperJunos Snapshot")
	void snapshot() throws NoSuchMethodException, SecurityException, IOException,
		IllegalAccessException, IllegalArgumentException, InvocationTargetException {
		DeviceSshAccount credentials = DeviceSshAccount.builder().username(Secret.local("admin")).password(Secret.local("admin")).superPassword(Secret.local("admin")).name("admin/admin")
			.build();
		Domain domain = Domain.builder().name("Test domain").description("Fake domain for tests").build();
		Device.DeviceBuilder deviceBuilder = Device.create("JuniperJunos", null, domain, "test").toBuilder();
		List<DeviceAccess> deviceAccesses = new ArrayList<>();
		Set<String> deviceTags = new HashSet<>();
		DeviceAccess.DeviceAccessBuilder sshAccess = DeviceAccess.of("ssh").toBuilder();
		sshAccess.address(CONTAINER.getHost());
		sshAccess.port(CONTAINER.getMappedPort(22));
		deviceAccesses.add(sshAccess.build());
		DeviceDraft device = new DeviceDraft(deviceBuilder.accesses(deviceAccesses).tags(deviceTags).build());
		SnapshotDeviceScript script = new SnapshotDeviceScript(TestDrivers.registry(), TestConnectors.local(), null, this.taskContext, null, new BinaryFileStorage(TestConfig.store()));
		AccessManager accessManager = new AccessManager(TestDrivers.registry(), TestConnectors.local(), null, device, null, this.taskContext, Set.of(credentials));
		Method runMethod = SnapshotDeviceScript.class.getDeclaredMethod("run", DeviceDraft.class, AccessManager.class);
		runMethod.setAccessible(true);
		try {
			runMethod.invoke(script, device, accessManager);
			Assertions.assertEquals("mx1", device.getName(), "The device name is incorrect");
			Assertions.assertEquals("21.4R3.15", device.getSoftwareVersion(), "The software version is incorrect");
			Assertions.assertEquals("Juniper MX240", device.getFamily(), "The device family is incorrect");
			Assertions.assertEquals("Room 42", device.getLocation(), "The location is incorrect");
			Assertions.assertEquals("netshot@example.com", device.getContact(), "The contact is incorrect");
			Assertions.assertEquals(NetworkClass.ROUTER, device.getNetworkClass(), "The network class is incorrect");
			Config config = device.getNewConfig();
			Assertions.assertNotNull(config, "The config doesn't exist");
			Assertions.assertEquals("admin", config.author(), "The config author is incorrect");
			Assertions.assertTrue(((ConfigLongTextAttribute) config.getAttribute("configuration"))
				.text().contains("host-name mx1"), "The configuration is not correct");
			Assertions.assertEquals(2, device.getModules().size(), "The number of modules is incorrect");
			Assertions.assertEquals("JN123F456789", device.getModules().get(0).serialNumber(),
				"The chassis module serial number is incorrect");
			Assertions.assertEquals(Network4Address.getNetworkAddress("10.0.0.1", 30),
				device.getNetworkInterface("ge-0/0/0.0").ip4Addresses().iterator().next(),
				"The ge-0/0/0.0 interface IP address is incorrect");
		}
		finally {
			accessManager.disconnectAll();
		}
	}
}
