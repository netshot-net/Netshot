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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;
import java.util.Set;
import java.util.concurrent.TimeUnit;


import net.netshot.netshot.testing.TestConfig;
import net.netshot.netshot.feature.compliance.check.JsRuleRuntime;
import net.netshot.netshot.feature.compliance.check.PyRuleRuntime;
import net.netshot.netshot.feature.compliance.check.RuleEvaluators;
import net.netshot.netshot.feature.inventory.compliance.CheckResult;
import net.netshot.netshot.feature.inventory.device.DeviceDraft;
import net.netshot.netshot.testing.ScriptEngineTest;
import net.netshot.netshot.testing.TestDrivers;
import net.netshot.netshot.testing.fake.FakeDeviceFactory;
import net.netshot.netshot.testing.fake.FakeTaskContext;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.io.TempDir;

@ScriptEngineTest
@DisplayName("Python Rule")
class PyRuleTest {

	static PyRuleRuntime pyRuntime;
	static RuleEvaluators evaluators;

	/** The configuration before the tests, which some tests change (max execution time). */
	static Properties originalConfig;

	@BeforeAll
	static void initNetshot() throws Exception {
		originalConfig = TestConfig.properties();
		pyRuntime = new PyRuleRuntime(TestConfig.store());
		evaluators = RuleEvaluators.standard(new JsRuleRuntime(TestConfig.store()), pyRuntime, TestDrivers.registry(), null);
	}

	@AfterEach
	void restoreConfig() {
		TestConfig.init(originalConfig);
	}

	Policy policy = new Policy(0, 0, null, "Fake policy", null);
	DeviceDraft device = FakeDeviceFactory.getFakeCiscoIosDraft();
	FakeTaskContext taskContext = new FakeTaskContext();
	PythonRule rule;

	PyRuleTest() {
		this.rule = PythonRule.of("Testing rule", policy.id());
		rule = rule.toBuilder().enabled(true).build();
		rule = rule.toBuilder().script(
			"import re" + "\n"
				+ "" + "\n"
				+ "def check(device):" + "\n"
				+ "  type = device.get('type')" + "\n"
				+ "  if type != 'Cisco IOS and IOS-XE':" + "\n"
				+ "    return {" + "\n"
				+ "      'result': result_option.NOTAPPLICABLE," + "\n"
				+ "      'comment': 'Type is {}'.format(type)" + "\n"
				+ "    }" + "\n"
				+ "  name = device.get('name')" + "\n"
				+ "  if re.search(r'router00100', name):" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "\n"
		).build();
	}

	@Test
	@DisplayName("Conforming rule")
	void conformingRule() {
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Not applicable rule")
	void notApplicableRule() {
		device = new DeviceDraft(device.getOriginal().toBuilder().driver("None").build());
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.NOTAPPLICABLE, result.result(),
			"The result is not NOTAPPLICABLE");
	}

	@Test
	@DisplayName("Non conforming rule")
	void nonConformingRule() {
		device.setName("router2");
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.NONCONFORMING, result.result(),
			"The result is not NONCONFORMING");
	}

	@Test
	@DisplayName("Name-based Python rule")
	void nameRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('name') == 'router00100':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Location-based Python rule")
	void locationRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('location') == 'Test Location':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Contact-based Python rule")
	void contactRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('contact') == 'Test Contact':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Family-based Python rule")
	void familyRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('family') == 'Unknown IOS device':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Domain-based Python rule")
	void domainRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('management_domain') == 'Test domain':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Management IP-based Python rule")
	void managementIpRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('management_ip_address').startswith('172.16.'):" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Class-based Python rule")
	void classRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('network_class') == 'ROUTER':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Software version-based Python rule")
	void softwareVersionRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('software_version') == '16.1.6':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Serial-based Python rule")
	void serialRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if device.get('serial_number') == '16161616TEST16':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Comments-based Python rule")
	void commentRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  if 'testing' in device.get('comments'):" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("VRF-based Python rule")
	void vrfRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  vrfs = device.get('vrfs')" + "\n"
				+ "  if 'VRF1' in vrfs:" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Tag-based Python rule, with tag and comment changes")
	void tagRule() {
		device.addTag("core");
		device.addTag("legacy");
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  tags = device.get('tags')" + "\n"
				+ "  if 'core' not in tags:" + "\n"
				+ "    return result_option.NONCONFORMING" + "\n"
				+ "  device.remove('tag', 'legacy')" + "\n"
				+ "  device.add('tag', 'checked')" + "\n"
				+ "  device.set('comments', 'Checked by rule')" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
		Assertions.assertEquals(Set.of("core", "checked"), device.getTags(), "Unexpected device tags");
		Assertions.assertEquals("Checked by rule", device.getComments(), "Unexpected device comments");
	}

	@Test
	@DisplayName("Python rule sets comments up to 4096 characters, longer ones are a script error")
	void commentsLength() {
		String original = device.getComments();
		rule = rule.toBuilder().script("def check(device):\n  device.set('comments', 'x' * 4097)\n  return result_option.CONFORMING\n").build();
		Assertions.assertEquals(CheckResult.ResultOption.INVALIDRULE, evaluators.evaluate(rule, device, false, taskContext).result());
		Assertions.assertEquals(original, device.getComments(), "The device comments were changed");
		rule = rule.toBuilder().script("def check(device):\n  device.set('comments', 'x' * 4096)\n  return result_option.CONFORMING\n").build();
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, evaluators.evaluate(rule, device, false, taskContext).result());
		Assertions.assertEquals(4096, device.getComments().length());
	}

	@Test
	@DisplayName("Module-based Python rule")
	void moduleRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  modules = device.get('modules')" + "\n"
				+ "  if modules[1]['serial_number'] == '29038POSD203':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Interface-based Python rule")
	void interfaceRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  interfaces = device.get('interfaces')" + "\n"
				+ "  if interfaces[1]['name'] == 'GigabitEthernet0/1' and interfaces[1]['ip'][0]['ip'] == '10.0.100.129':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Running config-based Python rule")
	void runningConfigRule() {
		rule = rule.toBuilder().script(
			"import re" + "\n"
				+ "def check(device):" + "\n"
				+ "  running_config = device.get('running_config')" + "\n"
				+ "  if re.search(r'^enable secret .+', running_config, re.MULTILINE):" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Diagnostic result-based Python rule")
	void diagnosticResultRule() {
		rule = rule.toBuilder().script(
			"import re" + "\n"
				+ "def check(device):" + "\n"
				+ "  reload_reason = device.get('Reload reason')" + "\n"
				+ "  if reload_reason == 'Reload Command':" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Python rule with debug")
	void debugRule() {
		rule = rule.toBuilder().script(
			"import re" + "\n"
				+ "def check(device):" + "\n"
				+ "  debug('Debug message')" + "\n"
				+ "  return result_option.NONCONFORMING" + "\n"
				+ "" + "\n"
		).build();
		evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertTrue(taskContext.getLog().contains("[DEBUG] Debug message\n"),
			"Debug message is not correct");
	}

	@Test
	@DisplayName("Python rule with direct DNS resolution")
	void directNsRule() {
		// Resolved locally (hosts file): no dependency on the network
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  record = device.nslookup('localhost')" + "\n"
				+ "  return {" + "\n"
				+ "    'result': result_option.CONFORMING," + "\n"
				+ "    'comment': record['address']" + "\n"
				+ "  }" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals("127.0.0.1", result.comment(), "The resolved IP is not 127.0.0.1");
	}

	@Test
	@DisplayName("Python rule with reverse DNS resolution")
	void reverseNsRule() {
		// The loopback address, resolved locally (hosts file): no dependency on the network
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  record = device.nslookup('127.0.0.1')" + "\n"
				+ "  return {" + "\n"
				+ "    'result': result_option.CONFORMING," + "\n"
				+ "    'comment': record['name']" + "\n"
				+ "  }" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals("localhost", result.comment(), "The resolved name is not localhost");
	}

	@Test
	@DisplayName("Endless Python rule")
	void endlessRule() throws NoSuchFieldException, SecurityException, IllegalArgumentException, IllegalAccessException {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  while True:" + "\n"
				+ "    pass" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
				+ "" + "\n"
		).build();
		// Set max execution time
		Properties config = new Properties();
		config.setProperty("netshot.python.maxexecutiontime", "5000");
		TestConfig.init(config);
		// Check
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.INVALIDRULE, result.result(),
			"The result is not INVALIDRULE");
		Assertions.assertTrue(taskContext.getLog().contains("rule took too long"),
			"Error message is not correct");
	}

	@Test
	@DisplayName("Endless Python rule, in top-level code")
	void endlessTopLevelRule() {
		rule = rule.toBuilder().script(
			"while True:" + "\n"
				+ "  pass" + "\n"
				+ "" + "\n"
				+ "def check(device):" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		// Set max execution time
		Properties config = new Properties();
		config.setProperty("netshot.python.maxexecutiontime", "5000");
		TestConfig.init(config);
		// Check
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.INVALIDRULE, result.result(),
			"The result is not INVALIDRULE");
		Assertions.assertTrue(taskContext.getLog().contains("rule took too long"),
			"Error message is not correct");
	}

	@Test
	@DisplayName("Python rule importing the threading module")
	@Timeout(value = 60, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
	void threadingImportRule() {
		rule = rule.toBuilder().script(
			"import threading" + "\n"
				+ "def check(device):" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The result is not CONFORMING");
	}

	@Test
	@DisplayName("Endless Python rule, in exit handler")
	@Timeout(value = 60, unit = TimeUnit.SECONDS, threadMode = Timeout.ThreadMode.SEPARATE_THREAD)
	void endlessExitHandlerRule() {
		rule = rule.toBuilder().script(
			"import atexit" + "\n"
				+ "def forever():" + "\n"
				+ "  while True:" + "\n"
				+ "    pass" + "\n"
				+ "atexit.register(forever)" + "\n"
				+ "" + "\n"
				+ "def check(device):" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		// Set max execution time
		Properties config = new Properties();
		config.setProperty("netshot.python.maxexecutiontime", "5000");
		TestConfig.init(config);
		// Check
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.INVALIDRULE, result.result(),
			"The result is not INVALIDRULE");
		Assertions.assertTrue(taskContext.getLog().contains("rule took too long"),
			"Error message is not correct");
	}

	@Test
	@DisplayName("Python rule can't read the process environment from /proc")
	void procSelfAccessRule() {
		rule = rule.toBuilder().script(
			"def check(device):" + "\n"
				+ "  for path in ['/proc/self/environ', '/proc/self/cmdline', '/proc/thread-self/environ']:" + "\n"
				+ "    try:" + "\n"
				+ "      with open(path, 'rb') as f:" + "\n"
				+ "        f.read()" + "\n"
				+ "      return { 'result': result_option.NONCONFORMING, 'comment': path }" + "\n"
				+ "    except Exception:" + "\n"
				+ "      pass" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The Python rule could read " + result.comment());
	}

	@Test
	@DisplayName("Python rule using netshot.toolbox.ConfigTree")
	void toolboxConfigTreeRule() {
		rule = rule.toBuilder().script(
			"from netshot.toolbox import ConfigTree" + "\n"
				+ "\n"
				+ "def check(device):" + "\n"
				+ "  config = ConfigTree.parse(device.get('running_config'))" + "\n"
				+ "  down = config.find_without_child(r'^interface (\\S+)', r'^no shutdown$')" + "\n"
				+ "  if config.find_value(r'^hostname (\\S+)') != 'router00100':" + "\n"
				+ "    return result_option.NOTAPPLICABLE" + "\n"
				+ "  return {" + "\n"
				+ "    'result': result_option.NONCONFORMING if down else result_option.CONFORMING," + "\n"
				+ "    'comment': ','.join(i.match.group(1) for i in down)," + "\n"
				+ "  }" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.NONCONFORMING, result.result(),
			"The result is not NONCONFORMING");
		Assertions.assertEquals("GigabitEthernet0/2", result.comment(), "The comment is not correct");
	}

	@Test
	@DisplayName("Python rule using the ciscoconfparse-compatible parser")
	void ciscoConfParseRule() {
		rule = rule.toBuilder().script(
			"from netshot.toolbox import CiscoConfParse" + "\n"
				+ "\n"
				+ "def check(device):" + "\n"
				+ "  parse = CiscoConfParse(device.get('running_config').splitlines())" + "\n"
				+ "  vty = parse.find_objects_w_child(r'^line vty', r'transport input all')" + "\n"
				+ "  if vty:" + "\n"
				+ "    return {'result': result_option.NONCONFORMING, 'comment': vty[0].text}" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.NONCONFORMING, result.result(),
			"The result is not NONCONFORMING");
		Assertions.assertEquals("line vty 0 4", result.comment(), "The comment is not correct");
	}

	@Test
	@DisplayName("Python rule using standard library modules")
	void standardLibraryRule() {
		rule = rule.toBuilder().script(
			"import json, ipaddress, collections, datetime" + "\n"
				+ "def check(device):" + "\n"
				+ "  net = ipaddress.ip_network('10.0.0.0/24')" + "\n"
				+ "  data = json.loads(json.dumps({ 'name': device.get('name'), 'hosts': net.num_addresses }))" + "\n"
				+ "  if data == { 'name': 'router00100', 'hosts': 256 }:" + "\n"
				+ "    return result_option.CONFORMING" + "\n"
				+ "  return { 'result': result_option.NONCONFORMING, 'comment': str(data) }" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The Python rule couldn't use the standard library: " + taskContext.getLog());
	}

	@Test
	@DisplayName("A disabled rule isn't run; an exempted device gets EXEMPTED")
	void disabledAndExempted() {
		Assertions.assertEquals(CheckResult.ResultOption.EXEMPTED, evaluators.evaluate(rule, device, true, taskContext).result());
		rule = rule.toBuilder().enabled(false).script("raise Exception('run')").build();
		Assertions.assertEquals(CheckResult.ResultOption.DISABLED, evaluators.evaluate(rule, device, false, taskContext).result());
		Assertions.assertFalse(taskContext.getLog().contains("run"), taskContext.getLog());
	}

	@Test
	@DisplayName("A script without check function, with a syntax error or returning an unknown result is an invalid rule")
	void invalidScripts() {
		String[][] cases = {
			{ "def other(device):\n  return result_option.CONFORMING\n", "The 'check' sub couldn't be found in the script." },
			{ "check = 1\n", "The 'check' sub couldn't be found in the script." },
			{ "def check(device)\n  return 1\n", "Error while running the script: " },
			{ "def check(device):\n  return 'MAYBE'\n", null },
			{ "def check(device):\n  return 42\n", null },
			{ "def check(device):\n  return { 'comment': 'no result' }\n", null },
		};
		for (String[] invalid : cases) {
			FakeTaskContext context = new FakeTaskContext();
			PythonRule invalidRule = rule.toBuilder().script(invalid[0]).build();
			Assertions.assertEquals(CheckResult.ResultOption.INVALIDRULE,
				evaluators.evaluate(invalidRule, device, false, context).result(), invalid[0]);
			if (invalid[1] != null) {
				Assertions.assertTrue(context.getLog().contains("[ERROR] " + invalid[1]), context.getLog());
			}
		}
	}

	@Test
	@DisplayName("Python rule can't read, list, stat or resolve the files outside the Python library")
	void outsideFileRule(@TempDir Path dir) throws Exception {
		Path secret = Files.writeString(dir.resolve("secret.txt"), "secret-content");
		rule = rule.toBuilder().script(
			"import os" + "\n"
				+ "def check(device):" + "\n"
				+ "  attempts = {" + "\n"
				+ "    'read': lambda: open('" + secret + "').read()," + "\n"
				+ "    'list /': lambda: os.listdir('/')," + "\n"
				+ "    'list folder': lambda: os.listdir('" + dir + "')," + "\n"
				+ "    'read /etc/passwd': lambda: open('/etc/passwd').read()," + "\n"
				+ "    'stat': lambda: os.stat('" + secret + "')," + "\n"
				+ "    'stat /etc/shadow': lambda: os.stat('/etc/shadow')," + "\n"
				+ "    'realpath': lambda: os.path.realpath('/proc/self/exe', strict=True)," + "\n"
				+ "  }" + "\n"
				+ "  if os.path.exists('" + secret + "'):" + "\n"
				+ "    return { 'result': result_option.NONCONFORMING, 'comment': 'exists' }" + "\n"
				+ "  if os.path.realpath('/proc/self/exe') != '/proc/self/exe':" + "\n"
				+ "    return { 'result': result_option.NONCONFORMING, 'comment': 'realpath ' + os.path.realpath('/proc/self/exe') }" + "\n"
				+ "  for name, attempt in attempts.items():" + "\n"
				+ "    try:" + "\n"
				+ "      attempt()" + "\n"
				+ "      return { 'result': result_option.NONCONFORMING, 'comment': name }" + "\n"
				+ "    except PermissionError:" + "\n"
				+ "      pass" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The Python rule could " + result.comment() + ": " + taskContext.getLog());
	}

	@Test
	@DisplayName("Python rule imports the modules of the virtualenv, but can't follow a link from it to a file outside")
	void virtualenvRule(@TempDir Path dir) throws Exception {
		Path venv = Files.createDirectories(dir.resolve("venv"));
		Files.createDirectories(venv.resolve("bin"));
		Files.writeString(venv.resolve("bin/graalpy"), "");
		Files.writeString(venv.resolve("pyvenv.cfg"), "home = " + venv.resolve("bin") + "\n");
		// The folder name depends on the Python version of GraalPy
		for (int minor = 10; minor <= 16; minor++) {
			Path sitePackages = Files.createDirectories(venv.resolve("lib/python3.%d/site-packages".formatted(minor)));
			Files.writeString(sitePackages.resolve("netshot_venv_module.py"), "VALUE = 'from the virtualenv'\n");
		}
		Path outside = Files.writeString(dir.resolve("outside.txt"), "outside");
		Files.createSymbolicLink(venv.resolve("link.txt"), outside);
		Properties config = TestConfig.properties();
		config.setProperty("netshot.python.virtualenv", venv.toString());
		TestConfig.init(config);
		rule = rule.toBuilder().script(
			"import netshot_venv_module" + "\n"
				+ "def check(device):" + "\n"
				+ "  try:" + "\n"
				+ "    open('" + venv.resolve("link.txt") + "').read()" + "\n"
				+ "    return { 'result': result_option.NONCONFORMING, 'comment': 'link followed' }" + "\n"
				+ "  except PermissionError:" + "\n"
				+ "    return { 'result': result_option.CONFORMING, 'comment': netshot_venv_module.VALUE }" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(), taskContext.getLog());
		Assertions.assertEquals("from the virtualenv", result.comment());
	}

	@Test
	@DisplayName("Python rule can't modify the Python standard library")
	void standardLibraryWriteRule() {
		rule = rule.toBuilder().script(
			"import os, json" + "\n"
				+ "def check(device):" + "\n"
				+ "  lib = os.path.dirname(json.__file__)" + "\n"
				+ "  attempts = {" + "\n"
				+ "    'create': lambda: open(os.path.join(lib, 'netshot_probe.py'), 'w').write('x = 1')," + "\n"
				+ "    'append': lambda: open(json.__file__, 'a').write('')," + "\n"
				+ "    'mkdir': lambda: os.mkdir(os.path.join(lib, 'netshot_probe'))," + "\n"
				+ "    'remove': lambda: os.remove(json.__file__)," + "\n"
				+ "  }" + "\n"
				+ "  for name, attempt in attempts.items():" + "\n"
				+ "    try:" + "\n"
				+ "      attempt()" + "\n"
				+ "      return { 'result': result_option.NONCONFORMING, 'comment': name }" + "\n"
				+ "    except Exception:" + "\n"
				+ "      pass" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The Python rule could modify the standard library (" + result.comment() + "): " + taskContext.getLog());
	}

	@Test
	@DisplayName("Python rule can't read the process environment variables")
	void environmentAccessRule() {
		Assertions.assertNotNull(System.getenv("PATH"), "PATH should be set in the test environment");
		rule = rule.toBuilder().script(
			"import os, sys" + "\n"
				+ "def check(device):" + "\n"
				+ "  if 'PATH' in os.environ:" + "\n"
				+ "    return { 'result': result_option.NONCONFORMING, 'comment': 'os.environ' }" + "\n"
				+ "  del sys.modules['posix']" + "\n"
				+ "  import posix" + "\n"
				+ "  if b'PATH' in posix.environ or 'PATH' in posix.environ:" + "\n"
				+ "    return { 'result': result_option.NONCONFORMING, 'comment': 'posix.environ' }" + "\n"
				+ "  return result_option.CONFORMING" + "\n"
		).build();
		CheckResult result = evaluators.evaluate(rule, device, false, taskContext);
		Assertions.assertEquals(CheckResult.ResultOption.CONFORMING, result.result(),
			"The Python rule could read the environment through " + result.comment());
	}
}
