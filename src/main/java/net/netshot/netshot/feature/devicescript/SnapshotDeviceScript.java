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
package net.netshot.netshot.feature.devicescript;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Date;
import java.util.Map;
import java.util.Objects;
import java.util.regex.Matcher;

import org.apache.poi.openxml4j.exceptions.InvalidOperationException;
import org.graalvm.polyglot.Context;
import org.graalvm.polyglot.PolyglotException;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.access.AccessManager;
import net.netshot.netshot.feature.access.Connectors;
import net.netshot.netshot.feature.access.InvalidCredentialsException;
import net.netshot.netshot.feature.access.collector.FileUploadReceiver;
import net.netshot.netshot.feature.devicescript.helper.JsCliHelper;
import net.netshot.netshot.feature.devicescript.helper.JsClientFactory;
import net.netshot.netshot.feature.devicescript.helper.JsConfigHelper;
import net.netshot.netshot.feature.devicescript.helper.JsDeviceHelper;
import net.netshot.netshot.feature.devicescript.helper.JsDeviceScriptOptions;
import net.netshot.netshot.feature.devicescript.helper.JsSnmpHelper;
import net.netshot.netshot.feature.driver.AttributeDefinition.AttributeLevel;
import net.netshot.netshot.feature.driver.AttributeDefinition;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.driver.DriverRegistry;
import net.netshot.netshot.feature.driver.MissingDeviceDriverException;
import net.netshot.netshot.feature.inventory.config.Config;
import net.netshot.netshot.feature.inventory.config.ConfigDraft;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigAttribute;
import net.netshot.netshot.feature.inventory.config.attribute.ConfigBinaryFileAttribute;
import net.netshot.netshot.feature.inventory.device.DeviceDraft;
import net.netshot.netshot.platform.log.TaskContext;
import net.netshot.netshot.platform.runtime.BuildInfo;
import net.netshot.netshot.platform.script.JsUtils;
import net.netshot.netshot.feature.inventory.config.attribute.BinaryFileStorage;

@Slf4j
public final class SnapshotDeviceScript extends DeviceScript {

	/** The receiver of the files the devices upload (the embedded SSH server, or none). */
	private final FileUploadReceiver uploadReceiver;

	/** The folder to write the configurations to (null for none). */
	private final String dumpFolder;

	/** The storage of the binary file attributes. */
	private final BinaryFileStorage binaryFiles;

	/**
	 * Creates the snapshot script.
	 *
	 * @param driverRegistry the loaded device drivers
	 * @param connectors the secret resolver and the SSH client of the device accesses
	 * @param uploadReceiver the receiver of the files the devices upload (the embedded SSH server, {@link FileUploadReceiver#NONE} if disabled)
	 * @param logger the task logger
	 * @param dumpFolder the folder to write the configurations to, null to write them nowhere
	 *        ({@code netshot.snapshots.dump})
	 * @param binaryFiles the storage of the binary file attributes
	 */
	public SnapshotDeviceScript(DriverRegistry driverRegistry, Connectors connectors, FileUploadReceiver uploadReceiver, TaskContext logger,
		String dumpFolder, BinaryFileStorage binaryFiles) {
		this.binaryFiles = binaryFiles;
		super(driverRegistry, connectors, logger);
		this.uploadReceiver = uploadReceiver;
		this.dumpFolder = dumpFolder;
	}

	/**
	 * Dump the new configuration into dump folder.
	 * @param device = the device
	 * @param config = the config
	 */
	protected void dumpConfig(DeviceDraft device, ConfigDraft config) {
		String path = this.dumpFolder;
		if (path != null) {
			// The device name is reported by the device itself, it must not be able to escape the dump folder
			Path folder = Paths.get(path).toAbsolutePath().normalize();
			String fileName = Objects.toString(device.getName(), "").replaceAll("[/\\\\\\x00]", "_");
			Path dumpFile = folder.resolve(fileName).normalize();
			if (fileName.isEmpty() || !folder.equals(dumpFile.getParent())) {
				log.warn("Invalid device name '{}' to dump the configuration into the dump folder.", device.getName());
				this.taskContext.warn("Unable to write the configuration to a file: invalid device name.");
				return;
			}
			try {
				BufferedWriter output = new BufferedWriter(new FileWriter(dumpFile.toFile()));
				Map<String, ConfigAttribute> newAttributes = config.getAttributeMap();
				for (AttributeDefinition definition : this.driverRegistry.forDevice(device).getAttributes()) {
					if (!definition.isDump()) {
						continue;
					}
					String preText = definition.getPreDump();
					if (preText != null) {
						preText = preText.replaceAll("%when%",
							Matcher.quoteReplacement(new Date().toString()));
						output.write(preText);
						output.write("\r\n");
					}
					ConfigAttribute newAttribute = newAttributes.get(definition.getName());
					if (newAttribute != null) {
						String text = newAttribute.getAsText();
						if (text != null) {
							if (definition.getPreLineDump() != null || definition.getPostLineDump() != null) {
								String[] lines = text.split("\\r?\\n");
								for (String line : lines) {
									if (definition.getPreLineDump() != null) {
										output.write(definition.getPreLineDump());
									}
									output.write(line);
									if (definition.getPostLineDump() != null) {
										output.write(definition.getPostLineDump());
									}
									output.write("\r\n");
								}
							}
							else {
								output.write(text);
							}
						}
					}
					String postText = definition.getPostDump();
					if (postText != null) {
						postText = postText.replaceAll("%when%",
							Matcher.quoteReplacement(new Date().toString()));
						output.write(postText);
						output.write("\r\n");
					}
				}
				output.close();
				this.taskContext.info("The configuration has been saved as a file in the dump folder.");
			}
			catch (Exception e) {
				log.warn("Couldn't write the configuration into file.", e);
				this.taskContext.warn("Unable to write the configuration to a file.");
			}
		}
	}

	/**
	 * Loads the last configuration of a device (with its long texts), to compare the new one with.
	 *
	 * @param device the device
	 * @return the last configuration, or null if the device has none
	 */
	private Config loadLastConfig(DeviceDraft device) {
		Long lastConfigId = device.getOriginal().lastConfigId();
		if (lastConfigId == null) {
			return null;
		}
		return this.connectors.reads().findConfig(lastConfigId);
	}

	@Override
	protected void run(DeviceDraft device, AccessManager accessManager)
		throws InvalidCredentialsException, IOException, InvalidOperationException, MissingDeviceDriverException {

		DeviceDriver driver = this.driverRegistry.forDevice(device);
		JsCliHelper jsCliHelper = new JsCliHelper(accessManager, driver.getDefaultCliAccessDefinitions(), true, this.taskContext);
		JsSnmpHelper jsSnmpHelper = new JsSnmpHelper(accessManager, driver.getDefaultSnmpAccessDefinitions(), true, this.taskContext);
		JsClientFactory clientFactory = new JsClientFactory(accessManager, driver);
		JsDeviceScriptOptions options = new JsDeviceScriptOptions(jsCliHelper, jsSnmpHelper, this.taskContext);
		options.setClientFactory(clientFactory);
		clientFactory.setOptions(options);

		try (Context context = driver.getContext()) {
			this.taskContext.info("Starting snapshot of device {} using Netshot version {}, driver {} version {}",
				device.getId(), BuildInfo.VERSION, driver.getName(), driver.getVersion());
			driver.loadCode(context);
			JsDeviceHelper deviceHelper = new JsDeviceHelper(this.driverRegistry, this.connectors.reads(), device, jsCliHelper, this.taskContext, false);
			options.setDeviceHelper(deviceHelper);
			if (this.taskContext.isTracing()) {
				this.taskContext.trace("Device {} options: {}", device.getId(), deviceHelper.resolveOptionValues());
			}
			ConfigDraft config = new ConfigDraft(device.getId());
			Config lastConfig = device.getLastConfig() != null ? device.getLastConfig() : loadLastConfig(device);
			device.setLastConfig(lastConfig);
			JsConfigHelper configHelper = new JsConfigHelper(this.driverRegistry, device, config, lastConfig, jsCliHelper,
				accessManager::getConnectedAddress, this.uploadReceiver, this.connectors.settings().collector(), this.binaryFiles, this.taskContext);
			options.setConfigHelper(configHelper);
			context.getBindings("js").getMember("_connect")
				.execute("snapshot", options);

			// Check whether the config has actually changed
			boolean different = false;
			if (lastConfig == null) {
				different = true;
			}
			else if (lastConfig.customHash() == null && config.getCustomHash() == null) {
				Map<String, ConfigAttribute> oldAttributes = lastConfig.getAttributeMap();
				Map<String, ConfigAttribute> newAttributes = config.getAttributeMap();
				for (AttributeDefinition definition : driver.getAttributes()) {
					if (definition.getLevel() != AttributeLevel.CONFIG) {
						continue;
					}
					ConfigAttribute oldAttribute = oldAttributes.get(definition.getName());
					ConfigAttribute newAttribute = newAttributes.get(definition.getName());
					if (oldAttribute != null) {
						if (!oldAttribute.valueEquals(newAttribute)) {
							different = true;
							break;
						}
					}
					else if (newAttribute != null) {
						different = true;
						break;
					}
				}
			}
			else {
				different = !Objects.equals(lastConfig.customHash(), config.getCustomHash());
			}
			if (different) {
				device.setNewConfig(config.toConfig());
			}
			else {
				this.taskContext.info("The configuration hasn't changed. Not storing a new one in the DB.");
				for (ConfigAttribute ca : config.getAttributes()) {
					if (ca instanceof ConfigBinaryFileAttribute cbfa) {
						Path pendingPath = this.binaryFiles.pendingFilePath(cbfa, device.getId());
						try {
							log.debug("Removing useless file {}", pendingPath);
							Files.deleteIfExists(pendingPath);
						}
						catch (IOException e) {
							log.warn("Unable to delete binary file attribute {}", pendingPath, e);
							this.taskContext.warn("Unable to delete binary file attribute {}", pendingPath, e);
						}
					}
				}
			}
			this.dumpConfig(device, config);

		}
		catch (PolyglotException e) {
			log.error("Error while running snapshot using driver {}.", driver.getName(), e);
			this.taskContext.error("Error while running snapshot using driver {}: '{}'.",
				driver.getName(), JsUtils.jsErrorToMessage(e));
			if (e.getMessage() != null && e.getMessage().contains("Authentication failed")) {
				throw new InvalidCredentialsException("Authentication failed");
			}
			else {
				throw e;
			}
		}
		catch (InvalidOperationException e) {
			log.error("No such method 'snapshot' while using driver {}.", driver.getName(), e);
			this.taskContext.error("No such method 'snapshot' while using driver {} to take snapshot: '{}'.",
				driver.getName(), e.getMessage());
			throw e;
		}
		finally {
			if (options.getConfigHelper() != null) {
				options.getConfigHelper().release();
			}
		}
	}

}
