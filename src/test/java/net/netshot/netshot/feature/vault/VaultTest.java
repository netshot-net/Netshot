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
package net.netshot.netshot.feature.vault;

import java.util.Map;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.testcontainers.images.builder.Transferable;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.utility.DockerImageName;
import org.testcontainers.vault.VaultContainer;

import net.netshot.netshot.feature.credentials.DeviceSshAccount;
import net.netshot.netshot.platform.secret.LocalSecret;
import net.netshot.netshot.platform.secret.Secret;
import net.netshot.netshot.testing.DatabaseTest;
import net.netshot.netshot.testing.DatabaseTest.Boot;
import net.netshot.netshot.testing.TestDevices;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.feature.vault.HashicorpVaultKv2Instance.AuthMethod;
import net.netshot.netshot.testing.TestConfig;

@DatabaseTest(boot = Boot.MANUAL)
@Testcontainers
@DisplayName("Vault secrets")
class VaultTest {

	/**
	 * End-to-end resolution test against a real HashiCorp Vault instance
	 * (Testcontainers-managed): a secret is seeded in Vault, a
	 * {@link HashicorpVaultKv2Instance} and a Vault-backed
	 * {@link DeviceSshAccount} are persisted to the DB, then reloaded in a
	 * fresh session to prove the FK/path columns round-trip correctly, and
	 * finally resolved through {@link VaultManager#resolve} - the same call
	 * every device connection (SSH/HTTP/SNMP) makes to obtain a Vault-backed
	 * credential field.
	 */
	@DatabaseTest
	@Nested
	@DisplayName("Vault-backed secret resolution (real Vault container)")
	class SecretResolutionTest {

		private static final String ROOT_TOKEN = "netshot-test-root-token";
		private static final String APPROLE_NAME = "netshot-test";
		private static final String ROLE_ID = "11111111-1111-1111-1111-111111111111";
		private static final String SECRET_ID = "22222222-2222-2222-2222-222222222222";
		private static final String SECRET_PATH = "netshot-test/device1";
		private static final String LOCAL_SUPER_PASSWORD = "locally-stored-enable-secret";

		/** Grants the AppRole role read access to the seeded secret - the minimum a device connection needs. */
		private static final String POLICY_HCL = """
			path "secret/data/*" {
			  capabilities = ["read"]
			}
			""";

		@Container
		private static final VaultContainer<?> VAULT_CONTAINER = buildVaultContainer();

		/** The Vault client, reading the Vault instances from the database. */
		private final VaultManager vault = new VaultManager(TestWiring.get().core().transactions(), TestWiring.get().core().repositories().vaultInstance(), TestConfig.store());

		/**
		 * Builds (but does not start) the Vault container; {@code @Container} starts/stops it around this class.
		 * @return the container
		 */
		@SuppressWarnings("resource")
		private static VaultContainer<?> buildVaultContainer() {
			return new VaultContainer<>(DockerImageName.parse("hashicorp/vault:2.0.4"))
				.withVaultToken(ROOT_TOKEN)
				.withCopyToContainer(Transferable.of(POLICY_HCL), "/tmp/netshot-test-policy.hcl")
				.withInitCommand(
					"kv put secret/%s username=vaultadmin password=Sup3rS3cr3tPassword!".formatted(SECRET_PATH),
					"policy write %s /tmp/netshot-test-policy.hcl".formatted(APPROLE_NAME),
					"auth enable approle",
					"write auth/approle/role/%s token_policies=%s token_ttl=1h token_max_ttl=4h"
						.formatted(APPROLE_NAME, APPROLE_NAME),
					"write auth/approle/role/%s/role-id role_id=%s".formatted(APPROLE_NAME, ROLE_ID),
					"write auth/approle/role/%s/custom-secret-id secret_id=%s".formatted(APPROLE_NAME, SECRET_ID)
				);
		}

		private static long vaultInstanceId;
		private static long accountId;

		@BeforeAll
		static void initDatabaseAndVaultInstance() throws Exception {
			HashicorpVaultKv2Instance vaultInstance = HashicorpVaultKv2Instance.builder("test-vault")
				.baseUrl(VAULT_CONTAINER.getHttpHostAddress())
				.kvMountPath("secret")
				.authMethod(AuthMethod.APPROLE)
				.appRoleId(ROLE_ID)
				.appRoleSecretId(Secret.local(SECRET_ID))
				.build();
			vaultInstanceId = TestWiring.get().core().transactions().write(dsl -> TestWiring.get().core().repositories().vaultInstance().add(dsl, vaultInstance)).id();

			DeviceSshAccount account = DeviceSshAccount.builder().superPassword(Secret.local(LOCAL_SUPER_PASSWORD)).name("vault-test-account")
				.username(Secret.vault(vaultInstanceId, SECRET_PATH + "/username"))
				.password(Secret.vault(vaultInstanceId, SECRET_PATH + "/password"))
				.build();
			accountId = TestDevices.addCredentialSet(account).id();
		}

		/**
		 * Reloads the test account in a fresh session, so its Vault references come from the DB, not from the object still held by {@code @BeforeAll}.
		 * @return the reloaded account
		 */
		private DeviceSshAccount reloadAccount() {
			return (DeviceSshAccount) TestDevices.findCredentialSet(accountId);
		}

		@Test
		@DisplayName("A Vault-backed username/password field resolves to the value seeded in Vault")
		void resolvesVaultBackedFields() throws VaultException {
			DeviceSshAccount account = this.reloadAccount();

			Assertions.assertEquals("vaultadmin", this.vault.resolve(account.username()));
			Assertions.assertEquals("Sup3rS3cr3tPassword!", this.vault.resolve(account.password()));
		}

		@Test
		@DisplayName("A local (non-Vault) field on the same entity still resolves to its stored local value")
		void resolvesLocalFieldUnaffected() throws VaultException {
			DeviceSshAccount account = this.reloadAccount();

			Assertions.assertInstanceOf(LocalSecret.class, account.superPassword());
			Assertions.assertEquals(LOCAL_SUPER_PASSWORD, this.vault.resolve(account.superPassword()));
		}

		@Test
		@DisplayName("Resolution fails fast when the key doesn't exist at the Vault path")
		void resolutionFailsForMissingKey() {
			Secret missingKeySecret = Secret.vault(vaultInstanceId, SECRET_PATH + "/no-such-key");

			Assertions.assertThrows(VaultException.class, () -> this.vault.resolve(missingKeySecret));
		}

		@Test
		@DisplayName("A path going up with '..' (which Vault redirects to the clean path) doesn't resolve")
		void resolutionFailsForDotDotPath() {
			for (String path : new String[] {"other/../%s/password", "other/%%2e%%2e/%s/password", "../secret/data/%s/password"}) {
				Secret secret = Secret.vault(vaultInstanceId, path.formatted(SECRET_PATH));
				Assertions.assertThrows(VaultException.class, () -> this.vault.resolve(secret), path);
			}
		}

		@Test
		@DisplayName("Resolution fails fast with wrong AppRole credentials")
		void resolutionFailsForWrongCredentials() {
			HashicorpVaultKv2Instance wrongInstance = HashicorpVaultKv2Instance.builder("test-vault-bad-creds")
				.baseUrl(VAULT_CONTAINER.getHttpHostAddress())
				.kvMountPath("secret")
				.authMethod(AuthMethod.APPROLE)
				.appRoleId(ROLE_ID)
				.appRoleSecretId(Secret.local("not-the-right-secret-id"))
				.build();
			long wrongInstanceId = TestWiring.get().core().transactions().write(dsl -> TestWiring.get().core().repositories().vaultInstance().add(dsl, wrongInstance)).id();

			Secret secret = Secret.vault(wrongInstanceId, SECRET_PATH + "/username");

			Assertions.assertThrows(VaultException.class, () -> this.vault.resolve(secret));
		}

		@Test
		@DisplayName("The token refresher logs in to each Vault instance ahead of the resolutions, and counts the failed logins")
		void tokenRefresher() throws Exception {
			HashicorpVaultKv2Instance wrongInstance = HashicorpVaultKv2Instance.builder("test-vault-refresher-bad-creds")
				.baseUrl(VAULT_CONTAINER.getHttpHostAddress())
				.kvMountPath("secret")
				.authMethod(AuthMethod.APPROLE)
				.appRoleId(ROLE_ID)
				.appRoleSecretId(Secret.local("not-the-right-secret-id"))
				.build();
			long wrongInstanceId = TestWiring.get().core().transactions().write(dsl -> TestWiring.get().core().repositories().vaultInstance().add(dsl, wrongInstance)).id();
			VaultTokenRefresher refresher = new VaultTokenRefresher(TestWiring.get().core().transactions(), this.vault,
				TestWiring.get().core().repositories().vaultInstance(), TestConfig.store());
			refresher.start();
			try {
				long end = System.currentTimeMillis() + 10000;
				while ((Long) refresher.stats().get("rounds") < 1 && System.currentTimeMillis() < end) {
					Thread.sleep(100);
				}
				Map<String, Object> stats = refresher.stats();
				Assertions.assertEquals(1L, stats.get("rounds"));
				Assertions.assertTrue((Long) stats.get("refreshFailures") >= 1, "No failure counted: " + stats);
				long logins = (Long) stats.get("logins");
				Assertions.assertTrue(logins >= 1, "No login: " + stats);

				// The token is already there: no login for the resolution
				Assertions.assertEquals("vaultadmin", this.vault.resolve(Secret.vault(vaultInstanceId, SECRET_PATH + "/username")));
				Assertions.assertEquals(logins, this.vault.stats().get("logins"));
			}
			finally {
				refresher.stop();
				TestWiring.get().core().transactions().write(dsl -> TestWiring.get().core().repositories().vaultInstance().remove(dsl, wrongInstanceId));
			}
			Assertions.assertFalse(refresher.isHealthy());
		}

	}

}
