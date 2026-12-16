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
package net.netshot.netshot.feature.access;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.GeneralSecurityException;
import java.security.KeyPair;
import java.security.PublicKey;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.sshd.client.ClientBuilder;
import org.apache.sshd.client.ClientFactoryManager;
import org.apache.sshd.client.SshClient;
import org.apache.sshd.client.auth.keyboard.UserInteraction;
import org.apache.sshd.client.auth.password.PasswordAuthenticationReporter;
import org.apache.sshd.client.auth.pubkey.PublicKeyAuthenticationReporter;
import org.apache.sshd.client.future.AuthFuture;
import org.apache.sshd.client.channel.ChannelShell;
import org.apache.sshd.client.keyverifier.AcceptAllServerKeyVerifier;
import org.apache.sshd.client.keyverifier.ServerKeyVerifier;
import org.apache.sshd.client.session.ClientSession;
import org.apache.sshd.client.session.ClientSessionImpl;
import org.apache.sshd.common.AttributeRepository;
import org.apache.sshd.common.NamedFactory;
import org.apache.sshd.common.NamedResource;
import org.apache.sshd.common.PropertyResolverUtils;
import org.apache.sshd.common.SshConstants;
import org.apache.sshd.common.SshException;
import org.apache.sshd.common.channel.PtyChannelConfigurationHolder;
import org.apache.sshd.common.channel.PtyMode;
import org.apache.sshd.common.cipher.BuiltinCiphers;
import org.apache.sshd.common.compression.BuiltinCompressions;
import org.apache.sshd.common.config.keys.FilePasswordProvider;
import org.apache.sshd.common.config.keys.KeyUtils;
import org.apache.sshd.common.config.keys.loader.KeyPairResourceLoader;
import org.apache.sshd.common.io.IoSession;
import org.apache.sshd.common.kex.BuiltinDHFactories;
import org.apache.sshd.common.kex.KexProposalOption;
import org.apache.sshd.common.keyprovider.KeyPairProvider;
import org.apache.sshd.common.mac.BuiltinMacs;
import org.apache.sshd.common.session.SessionListener;
import org.apache.sshd.common.util.io.IoUtils;
import org.apache.sshd.common.util.security.SecurityUtils;
import org.apache.sshd.core.CoreModuleProperties;
import org.apache.sshd.scp.client.ScpClient;
import org.apache.sshd.scp.client.ScpClientCreator;
import org.apache.sshd.sftp.client.SftpClient;
import org.apache.sshd.sftp.client.SftpClientFactory;

import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.driver.DeviceDriver.DriverProtocol;
import net.netshot.netshot.feature.driver.DeviceDriver;
import net.netshot.netshot.feature.driver.protocol.SshConfig;
import net.netshot.netshot.feature.driver.protocol.SshInteractionInstruction;
import net.netshot.netshot.platform.config.Config;
import net.netshot.netshot.platform.config.Setting;
import net.netshot.netshot.platform.log.TaskContext;

/**
 * An SSH CLI access.
 */
@Slf4j
public class Ssh extends Cli {

	/** Default SSH TCP port. */
	public static final int DEFAULT_PORT = DriverProtocol.SSH.defaultPort();

	/**
	 * The settings of the SSH client.
	 *
	 * @param connectionTimeout the connection timeout (ms)
	 * @param receiveTimeout the receive timeout (ms)
	 * @param commandTimeout the command timeout (ms)
	 * @param rekeyTimeLimit the rekey time limit (ms), i.e. maximum session duration before a rekey is triggered
	 * @param rekeyDataLimit the rekey data limit (bytes), i.e. maximum amount of data exchanged before a rekey is triggered
	 * @param rekeyBlocksLimit the rekey blocks limit (cipher blocks), i.e. maximum amount of cipher blocks processed
	 *        before a rekey is triggered. Note: unlike the time/data limits, a non-positive value does NOT disable this
	 *        trigger - it makes the SSH library fall back to its own RFC 4344-based automatic computation. To actually
	 *        disable it, this must be set to a very large positive value.
	 * @param rekeyPacketsLimit the rekey packets limit, i.e. maximum number of packets exchanged before a rekey is triggered
	 * @param kexAlgorithms the key exchange algorithms
	 * @param hostKeyAlgorithms the host key algorithms
	 * @param ciphers the ciphers
	 * @param macs the MACs
	 * @param compressionAlgorithms the compression algorithms
	 */
	public record Settings(int connectionTimeout, int receiveTimeout, int commandTimeout,
		long rekeyTimeLimit, long rekeyDataLimit, long rekeyBlocksLimit, long rekeyPacketsLimit,
		List<String> kexAlgorithms, List<String> hostKeyAlgorithms, List<String> ciphers, List<String> macs,
		List<String> compressionAlgorithms) implements SshConfig.Defaults {

		private static final List<String> DEFAULT_SSH_KEX_ALGORITHMS = List.of(
			BuiltinDHFactories.Constants.CURVE25519_SHA256,
			BuiltinDHFactories.Constants.CURVE25519_SHA256_LIBSSH,
			BuiltinDHFactories.Constants.ECDH_SHA2_NISTP256,
			BuiltinDHFactories.Constants.ECDH_SHA2_NISTP384,
			BuiltinDHFactories.Constants.ECDH_SHA2_NISTP521,
			BuiltinDHFactories.Constants.DIFFIE_HELLMAN_GROUP18_SHA512,
			BuiltinDHFactories.Constants.DIFFIE_HELLMAN_GROUP16_SHA512,
			BuiltinDHFactories.Constants.DIFFIE_HELLMAN_GROUP14_SHA256,
			BuiltinDHFactories.Constants.DIFFIE_HELLMAN_GROUP14_SHA1,
			BuiltinDHFactories.Constants.DIFFIE_HELLMAN_GROUP_EXCHANGE_SHA256,
			BuiltinDHFactories.Constants.DIFFIE_HELLMAN_GROUP_EXCHANGE_SHA1,
			BuiltinDHFactories.Constants.DIFFIE_HELLMAN_GROUP1_SHA1
		);

		private static final List<String> DEFAULT_SSH_HOST_KEY_ALGORITHMS = List.of(
			KeyPairProvider.SSH_ED25519,
			KeyPairProvider.ECDSA_SHA2_NISTP521,
			KeyPairProvider.ECDSA_SHA2_NISTP256,
			KeyUtils.RSA_SHA256_KEY_TYPE_ALIAS,
			KeyUtils.RSA_SHA512_KEY_TYPE_ALIAS,
			KeyPairProvider.SSH_RSA,
			KeyPairProvider.SSH_DSS
		);

		private static final List<String> DEFAULT_SSH_CIPHERS = List.of(
			BuiltinCiphers.Constants.AES256_GCM,
			BuiltinCiphers.Constants.AES128_GCM,
			BuiltinCiphers.Constants.AES256_CTR,
			BuiltinCiphers.Constants.AES256_CBC,
			BuiltinCiphers.Constants.AES192_CTR,
			BuiltinCiphers.Constants.AES192_CBC,
			BuiltinCiphers.Constants.AES128_CTR,
			BuiltinCiphers.Constants.AES128_CBC,
			BuiltinCiphers.Constants.TRIPLE_DES_CBC,
			BuiltinCiphers.Constants.BLOWFISH_CBC
		);

		private static final List<String> DEFAULT_SSH_MACS = List.of(
			BuiltinMacs.Constants.ETM_HMAC_SHA2_512,
			BuiltinMacs.Constants.ETM_HMAC_SHA2_256,
			BuiltinMacs.Constants.HMAC_SHA2_512,
			BuiltinMacs.Constants.HMAC_SHA2_256,
			BuiltinMacs.Constants.HMAC_SHA1,
			BuiltinMacs.Constants.HMAC_SHA1_96,
			BuiltinMacs.Constants.HMAC_MD5,
			BuiltinMacs.Constants.HMAC_MD5_96,
			BuiltinMacs.Constants.ETM_HMAC_SHA1
		);

		private static final List<String> DEFAULT_SSH_COMPRESSION_ALGORITHMS = List.of(
			BuiltinCompressions.Constants.NONE,
			BuiltinCompressions.Constants.ZLIB
		);

		/** Connection timeout (ms). */
		static final Setting<Integer> CONNECTION_TIMEOUT = Setting.integer("netshot.cli.ssh.connectiontimeout")
			.defaultValue(5000).range(1, Integer.MAX_VALUE).live();

		/** Receive timeout (ms). */
		static final Setting<Integer> RECEIVE_TIMEOUT = Setting.integer("netshot.cli.ssh.receivetimeout")
			.defaultValue(60000).range(1, Integer.MAX_VALUE).live();

		/** Command timeout (ms). */
		static final Setting<Integer> COMMAND_TIMEOUT = Setting.integer("netshot.cli.ssh.commandtimeout")
			.defaultValue(120000).range(1, Integer.MAX_VALUE).live();

		/** Rekey time limit (ms). */
		static final Setting<Long> REKEY_TIME_LIMIT = Setting.longInteger("netshot.cli.ssh.rekeytimelimit")
			.defaultValue(Duration.ofHours(1).toMillis()).live();

		/** Rekey data limit (bytes). */
		static final Setting<Long> REKEY_DATA_LIMIT = Setting.longInteger("netshot.cli.ssh.rekeydatalimit")
			.defaultValue(1024L * 1024L * 1024L).live();

		/** Rekey blocks limit. */
		static final Setting<Long> REKEY_BLOCKS_LIMIT = Setting.longInteger("netshot.cli.ssh.rekeyblockslimit")
			.defaultValue(0L).live();

		/** Rekey packets limit. */
		static final Setting<Long> REKEY_PACKETS_LIMIT = Setting.longInteger("netshot.cli.ssh.rekeypacketslimit")
			.defaultValue(1L << 31).live();

		/** Key exchange algorithms. */
		static final Setting<List<String>> KEX_ALGORITHMS = Setting.list("netshot.cli.ssh.kexalgorithms", ", *")
			.defaultValue(DEFAULT_SSH_KEX_ALGORITHMS).live();

		/** Host key algorithms. */
		static final Setting<List<String>> HOST_KEY_ALGORITHMS = Setting.list("netshot.cli.ssh.hostkeyalgorithms", ", *")
			.defaultValue(DEFAULT_SSH_HOST_KEY_ALGORITHMS).live();

		/** Ciphers. */
		static final Setting<List<String>> CIPHERS = Setting.list("netshot.cli.ssh.ciphers", ", *")
			.defaultValue(DEFAULT_SSH_CIPHERS).live();

		/** MACs. */
		static final Setting<List<String>> MACS = Setting.list("netshot.cli.ssh.macs", ", *")
			.defaultValue(DEFAULT_SSH_MACS).live();

		/** Compression algorithms. */
		static final Setting<List<String>> COMPRESSION_ALGORITHMS = Setting.list("netshot.cli.ssh.compressionalgorithms", ", *")
			.defaultValue(DEFAULT_SSH_COMPRESSION_ALGORITHMS).live();

		/**
		 * Reads the settings.
		 * @param config the configuration
		 * @return the settings
		 */
		public static Settings from(Config config) {
			Settings settings = new Settings(config.get(CONNECTION_TIMEOUT), config.get(RECEIVE_TIMEOUT),
				config.get(COMMAND_TIMEOUT), config.get(REKEY_TIME_LIMIT), config.get(REKEY_DATA_LIMIT),
				config.get(REKEY_BLOCKS_LIMIT), config.get(REKEY_PACKETS_LIMIT), config.get(KEX_ALGORITHMS),
				config.get(HOST_KEY_ALGORITHMS), config.get(CIPHERS), config.get(MACS), config.get(COMPRESSION_ALGORITHMS));
			log.debug("The default SSH settings are {}", settings);
			return settings;
		}
	}

	/**
	 * Attribute key carrying a per-access {@link DeviceHostKeyVerifier} into a session created by
	 * the shared SSH client (see the {@code sessionEstablished} listener of {@link SshClientService}). It can't
	 * be set on the client directly (shared across all connections), nor after {@code
	 * connect().verify()} returns (the key exchange may already be under way by then). Read from
	 * the raw {@code IoSession} attribute, not {@link ClientSession#getConnectionContext()}: the
	 * latter is only populated after the session's constructor returns, but {@code
	 * sessionEstablished} fires from inside it.
	 */
	static final AttributeRepository.AttributeKey<ServerKeyVerifier> HOST_KEY_VERIFIER_ATTRIBUTE =
		new AttributeRepository.AttributeKey<>();

	/**
	 * Same mechanism as {@link #HOST_KEY_VERIFIER_ATTRIBUTE} above, carrying the per-access
	 * {@link SshConfig} instead - but the rekey time/data/packets limits it carries are captured
	 * even earlier than {@code sessionEstablished}: by {@code refreshConfiguration()}, called from
	 * the session constructor before that listener ever fires. Only overriding {@code
	 * refreshConfiguration()} itself - see {@link NetshotClientSession} below - applies them in
	 * time. The rekey-blocks limit doesn't have this problem (recomputed at each actual key
	 * exchange from a live session property), so the plain post-{@code verify()} property set in
	 * {@link #connect(boolean)} already works for it. The algorithms (key exchange, host key, cipher,
	 * MAC, compression) it carries are set by the {@link NetshotClientSession} constructor, before the
	 * first key exchange.
	 */
	static final AttributeRepository.AttributeKey<SshConfig> SSH_CONFIG_ATTRIBUTE =
		new AttributeRepository.AttributeKey<>();

	/**
	 * Same mechanism as {@link #HOST_KEY_VERIFIER_ATTRIBUTE}, carrying the listener which traces the negotiation of the key
	 * exchanges: added by the {@link NetshotClientSession} constructor, as the first key exchange may be negotiated
	 * before {@code connect().verify()} returns.
	 */
	static final AttributeRepository.AttributeKey<SessionListener> NEGOTIATION_LISTENER_ATTRIBUTE =
		new AttributeRepository.AttributeKey<>();

	/**
	 * Applies {@link #SSH_CONFIG_ATTRIBUTE}'s algorithms when created, and its rekey time/data/packets limits during {@code
	 * refreshConfiguration()}, before the base implementation's one-shot capture of those limits
	 * (see that attribute's javadoc for why).
	 */
	static final class NetshotClientSession extends ClientSessionImpl {

		NetshotClientSession(ClientFactoryManager client, IoSession ioSession) throws Exception {
			super(client, ioSession);
			// The algorithms of the access, set before the first key exchange: once the session is returned by
			// connect(), the server's KEXINIT may already have been answered with the defaults of the client
			SessionListener negotiationListener = attributeOf(ioSession, Ssh.NEGOTIATION_LISTENER_ATTRIBUTE);
			if (negotiationListener != null) {
				this.addSessionListener(negotiationListener);
			}
			SshConfig config = sshConfigOf(ioSession);
			if (config != null) {
				this.setKeyExchangeFactories(NamedFactory.setUpTransformedFactories(true,
					BuiltinDHFactories.parseDHFactoriesList(config.getKexAlgorithms()).getParsedFactories(),
					ClientBuilder.DH2KEX));
				this.setSignatureFactoriesNames(config.getHostKeyAlgorithms());
				this.setCipherFactoriesNames(config.getCiphers());
				this.setMacFactoriesNames(config.getMacs());
				this.setCompressionFactoriesNames(config.getCompressionAlgorithms());
			}
		}

		/**
		 * Gets the configuration of the access a session is opened for.
		 *
		 * @param ioSession the I/O session
		 * @return the configuration, or null if the session isn't opened by an access
		 */
		private static SshConfig sshConfigOf(IoSession ioSession) {
			return attributeOf(ioSession, Ssh.SSH_CONFIG_ATTRIBUTE);
		}

		/**
		 * Gets an attribute of the context of the access a session is opened for.
		 *
		 * @param <T> the type of the attribute
		 * @param ioSession the I/O session
		 * @param key the key of the attribute
		 * @return the attribute, or null if not set or if the session isn't opened by an access
		 */
		private static <T> T attributeOf(IoSession ioSession, AttributeRepository.AttributeKey<T> key) {
			Object rawContext = ioSession.getAttribute(AttributeRepository.class);
			return rawContext instanceof AttributeRepository context ? context.getAttribute(key) : null;
		}

		@Override
		protected void refreshConfiguration() {
			super.refreshConfiguration();
			SshConfig config = sshConfigOf(getIoSession());
			if (config == null) {
				return;
			}
			if (config.getRekeyTimeLimit() != null) {
				this.maxRekeyInterval = Duration.ofMillis(config.getRekeyTimeLimit());
			}
			if (config.getRekeyDataLimit() != null) {
				this.maxRekeyBytes = config.getRekeyDataLimit();
			}
			if (config.getRekeyPacketsLimit() != null) {
				this.maxRekyPackets = config.getRekeyPacketsLimit();
			}
		}
	}

	/** The shared SSH client, which opens the sessions. */
	private final SshClient client;

	/** The port. */
	private int port = DEFAULT_PORT;

	/** The SSH client session. */
	private ClientSession session;

	/** The SSH channel. */
	private ChannelShell channel;

	/** The username. */
	private String username;

	/** The password or passphrase. */
	private String password;

	/** The private key. */
	private String privateKey;

	/** The SSH connection config. */
	private SshConfig sshConfig;

	/** Per-access host key verifier (trust any/on first use/manual), set via {@link #setHostKeyVerifier}. */
	@Setter
	private DeviceHostKeyVerifier hostKeyVerifier;

	/**
	 * @return the host key(s) learned during the last {@link #connect()} call (TRUST_ON_FIRST_USE
	 *         mode only), to be persisted by the caller - or null if nothing new was learned.
	 */
	public String getLearnedSshHostKeys() {
		return this.hostKeyVerifier == null ? null : this.hostKeyVerifier.getLearnedKeysUpdate();
	}

	/**
	 * Instantiates a new SSH connection (password authentication).
	 *
	 * @param client the shared SSH client
	 * @param settings the SSH settings (timeouts, algorithms)
	 * @param host the host
	 * @param port the port
	 * @param username the username
	 * @param password the password
	 * @param taskContext the current task context
	 */
	public Ssh(SshClient client, Settings settings, String host, int port, String username, String password, TaskContext taskContext) {
		super(host, taskContext);
		this.client = client;
		this.port = port;
		this.username = username;
		this.password = password;
		this.privateKey = null;
		this.connectionTimeout = settings.connectionTimeout();
		this.commandTimeout = settings.commandTimeout();
		this.receiveTimeout = settings.receiveTimeout();
		this.sshConfig = new SshConfig(settings);
	}

	/**
	 * Instantiates a new SSH connection (private key authentication).
	 *
	 * @param client the shared SSH client
	 * @param settings the SSH settings (timeouts, algorithms)
	 * @param host the host
	 * @param port the port
	 * @param username the SSH username
	 * @param privateKey the RSA/DSA/... private key
	 * @param passphrase the passphrase which protects the private key
	 * @param taskContext the current task context
	 */
	public Ssh(SshClient client, Settings settings, String host, int port, String username, String privateKey,
		String passphrase, TaskContext taskContext) {
		super(host, taskContext);
		this.client = client;
		this.port = port;
		this.username = username;
		this.privateKey = privateKey;
		this.password = passphrase;
		this.connectionTimeout = settings.connectionTimeout();
		this.commandTimeout = settings.commandTimeout();
		this.receiveTimeout = settings.receiveTimeout();
		this.sshConfig = new SshConfig(settings);
	}

	/**
	 * Gives the reason of a refused host key to an exception of the SSH library, if that is why it was raised.
	 *
	 * @param e the exception of the SSH library
	 * @return the exception to throw: an explicit one for a refused host key, the given one otherwise
	 */
	private IOException hostKeyFailure(SshException e) {
		if (e.getDisconnectCode() != SshConstants.SSH2_DISCONNECT_HOST_KEY_NOT_VERIFIABLE) {
			return e;
		}
		String reason = this.hostKeyVerifier == null ? null : this.hostKeyVerifier.getLastRejectionReason();
		return new IOException("SSH host key verification failed" + (reason == null ? "." : ": " + reason), e);
	}

	/**
	 * Create a SSH object by duplicating another one (to open another session to the same device, with the same
	 * credentials, timeouts and host key verification).
	 *
	 * @param other the other SSH object
	 */
	public Ssh(Ssh other) {
		super(other.host, other.taskContext);
		this.client = other.client;
		this.port = other.port;
		this.username = other.username;
		this.password = other.password;
		this.privateKey = other.privateKey;
		this.sshConfig = other.sshConfig;
		this.hostKeyVerifier = other.hostKeyVerifier;
		this.connectionTimeout = other.connectionTimeout;
		this.receiveTimeout = other.receiveTimeout;
		this.commandTimeout = other.commandTimeout;
	}

	/*(non-Javadoc)
	 * @see net.netshot.netshot.feature.access.Cli#connect()
	 */
	@Override
	public void connect() throws IOException {
		this.connect(true);
	}

	/**
	 * Builds the listener which traces the negotiation of the key exchanges (algorithms proposed and chosen) in the task
	 * log. It's added to the session when the session is created (see {@link #NEGOTIATION_LISTENER_ATTRIBUTE}).
	 *
	 * @return the listener
	 */
	private SessionListener negotiationTracer() {
		return new SessionListener() {
			@Override
			public void sessionNegotiationEnd(
					org.apache.sshd.common.session.Session sshSession,
					Map<KexProposalOption, String> clientProposal,
					Map<KexProposalOption, String> serverProposal,
					Map<KexProposalOption, String> negotiatedOptions,
					Throwable reason) {
				if (!Ssh.this.taskContext.isTracing()) {
					return;
				}
				if (reason != null) {
					Ssh.this.taskContext.trace("SSH Protocol Negotiation ended with error: {}", reason.getMessage());
				}

				Ssh.this.taskContext.trace("SSH Protocol Negotiation {}:",
					reason == null ? "Results" : "Proposals (Failed)");

				// Log KEX algorithms
				String kexClient = clientProposal.get(KexProposalOption.ALGORITHMS);
				String kexServer = serverProposal.get(KexProposalOption.ALGORITHMS);
				String kexNegotiated = negotiatedOptions.get(KexProposalOption.ALGORITHMS);
				Ssh.this.taskContext.trace("  Key Exchange:");
				Ssh.this.taskContext.trace("    Client proposed: {}", kexClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", kexServer);
				if (kexNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", kexNegotiated);
				}

				// Log Server Host Key algorithms
				String hostKeyClient = clientProposal.get(KexProposalOption.SERVERKEYS);
				String hostKeyServer = serverProposal.get(KexProposalOption.SERVERKEYS);
				String hostKeyNegotiated = negotiatedOptions.get(KexProposalOption.SERVERKEYS);
				Ssh.this.taskContext.trace("  Server Host Key:");
				Ssh.this.taskContext.trace("    Client proposed: {}", hostKeyClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", hostKeyServer);
				if (hostKeyNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", hostKeyNegotiated);
				}

				// Log Cipher algorithms (client-to-server)
				String cipherC2SClient = clientProposal.get(KexProposalOption.C2SENC);
				String cipherC2SServer = serverProposal.get(KexProposalOption.C2SENC);
				String cipherC2SNegotiated = negotiatedOptions.get(KexProposalOption.C2SENC);
				Ssh.this.taskContext.trace("  Cipher (Client-to-Server):");
				Ssh.this.taskContext.trace("    Client proposed: {}", cipherC2SClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", cipherC2SServer);
				if (cipherC2SNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", cipherC2SNegotiated);
				}

				// Log Cipher algorithms (server-to-client)
				String cipherS2CClient = clientProposal.get(KexProposalOption.S2CENC);
				String cipherS2CServer = serverProposal.get(KexProposalOption.S2CENC);
				String cipherS2CNegotiated = negotiatedOptions.get(KexProposalOption.S2CENC);
				Ssh.this.taskContext.trace("  Cipher (Server-to-Client):");
				Ssh.this.taskContext.trace("    Client proposed: {}", cipherS2CClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", cipherS2CServer);
				if (cipherS2CNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", cipherS2CNegotiated);
				}

				// Log MAC algorithms (client-to-server)
				String macC2SClient = clientProposal.get(KexProposalOption.C2SMAC);
				String macC2SServer = serverProposal.get(KexProposalOption.C2SMAC);
				String macC2SNegotiated = negotiatedOptions.get(KexProposalOption.C2SMAC);
				Ssh.this.taskContext.trace("  MAC (Client-to-Server):");
				Ssh.this.taskContext.trace("    Client proposed: {}", macC2SClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", macC2SServer);
				if (macC2SNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", macC2SNegotiated);
				}

				// Log MAC algorithms (server-to-client)
				String macS2CClient = clientProposal.get(KexProposalOption.S2CMAC);
				String macS2CServer = serverProposal.get(KexProposalOption.S2CMAC);
				String macS2CNegotiated = negotiatedOptions.get(KexProposalOption.S2CMAC);
				Ssh.this.taskContext.trace("  MAC (Server-to-Client):");
				Ssh.this.taskContext.trace("    Client proposed: {}", macS2CClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", macS2CServer);
				if (macS2CNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", macS2CNegotiated);
				}

				// Log Compression algorithms (client-to-server)
				String compC2SClient = clientProposal.get(KexProposalOption.C2SCOMP);
				String compC2SServer = serverProposal.get(KexProposalOption.C2SCOMP);
				String compC2SNegotiated = negotiatedOptions.get(KexProposalOption.C2SCOMP);
				Ssh.this.taskContext.trace("  Compression (Client-to-Server):");
				Ssh.this.taskContext.trace("    Client proposed: {}", compC2SClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", compC2SServer);
				if (compC2SNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", compC2SNegotiated);
				}

				// Log Compression algorithms (server-to-client)
				String compS2CClient = clientProposal.get(KexProposalOption.S2CCOMP);
				String compS2CServer = serverProposal.get(KexProposalOption.S2CCOMP);
				String compS2CNegotiated = negotiatedOptions.get(KexProposalOption.S2CCOMP);
				Ssh.this.taskContext.trace("  Compression (Server-to-Client):");
				Ssh.this.taskContext.trace("    Client proposed: {}", compS2CClient);
				Ssh.this.taskContext.trace("    Server proposed: {}", compS2CServer);
				if (compS2CNegotiated != null) {
					Ssh.this.taskContext.trace("    Negotiated: {}", compS2CNegotiated);
				}
			}
		};
	}

	/**
	 * Create the SSH session and open the channel (if openChannel is true).
	 *
	 * @param openChannel Whether to open the channel
	 * @throws IOException in case of I/O error
	 */
	public void connect(boolean openChannel) throws IOException {
		try {
			ServerKeyVerifier verifier = this.hostKeyVerifier == null
				? AcceptAllServerKeyVerifier.INSTANCE : this.hostKeyVerifier;
			Map<AttributeRepository.AttributeKey<?>, Object> contextAttributes = new HashMap<>();
			contextAttributes.put(Ssh.HOST_KEY_VERIFIER_ATTRIBUTE, verifier);
			contextAttributes.put(Ssh.SSH_CONFIG_ATTRIBUTE, this.sshConfig);
			contextAttributes.put(Ssh.NEGOTIATION_LISTENER_ATTRIBUTE, this.negotiationTracer());
			AttributeRepository connectContext = AttributeRepository.ofAttributesMap(contextAttributes);
			try {
				this.session = this.client
					.connect(this.username, this.host, this.port, connectContext, null)
					.verify(this.connectionTimeout)
					.getSession();
			}
			catch (SshException e) {
				throw this.hostKeyFailure(e);
			}

			CoreModuleProperties.REKEY_TIME_LIMIT.set(this.session, Duration.ofMillis(this.sshConfig.getRekeyTimeLimit()));
			CoreModuleProperties.REKEY_BYTES_LIMIT.set(this.session, this.sshConfig.getRekeyDataLimit());
			CoreModuleProperties.REKEY_BLOCKS_LIMIT.set(this.session, this.sshConfig.getRekeyBlocksLimit());
			CoreModuleProperties.REKEY_PACKETS_LIMIT.set(this.session, this.sshConfig.getRekeyPacketsLimit());
			if (privateKey == null) {
				this.session.addPasswordIdentity(this.password);
				// Our interaction answers the password prompts too, and logs them (MINA's detection doesn't)
				PropertyResolverUtils.updateProperty(
					this.session, UserInteraction.AUTO_DETECT_PASSWORD_PROMPT, false);
				this.session.setUserInteraction(new UserInteraction() {
					@Override
					public String[] interactive(ClientSession sshSession, String name, String instruction, String lang,
							String[] prompts, boolean[] echos) {
						if (Ssh.this.taskContext.isTracing()) {
							List<String> promptEchoes = new ArrayList<>();
							for (int p = 0; p < Math.min(prompts.length, echos.length); p++) {
								promptEchoes.add("%s (%s)".formatted(prompts[p], echos[p] ? "echo" : "no echo"));
							}
							Ssh.this.taskContext.trace(
								"SSH user interactive authentication, name '{}', instruction '{}', lang '{}', prompts {}",
								name, instruction, lang, String.join(", ", promptEchoes));
						}
						if (Ssh.this.sshConfig.getInteractionInstructions() == null) {
							if (prompts.length == 1 && echos.length == 1 && !echos[0]) {
								Ssh.this.taskContext.debug("Password requested in user interactive mode (prompt '{}')",
									prompts[0]);
								return new String[] { Ssh.this.password };
							}
							Ssh.this.taskContext.error("Multiple prompts returned by device in SSH user interactive "
								+
								"mode while the driver doesn't provide user interaction instructions.");
							throw new RuntimeException("Cannot reply to multiple SSH user interaction prompts");
						}
						List<String> responses = new ArrayList<>();
						for (int p = 0; p < Math.min(prompts.length, echos.length); p++) {
							for (SshInteractionInstruction configInstruction : Ssh.this.sshConfig.getInteractionInstructions()) {
								if (configInstruction.getPromptPattern() != null) {
									Matcher matcher = configInstruction.getPromptPattern().matcher(prompts[p]);
									if (!matcher.matches()) {
										continue;
									}
								}
								if (configInstruction.getEcho() != null && !configInstruction.getEcho().equals(echos[p])) {
									continue;
								}
								Ssh.this.taskContext.trace(
									"Found matching instruction for SSH user interaction, prompt '{}'", prompts[p]);
								if (configInstruction.getResponse() == null) {
									Ssh.this.taskContext.trace("Will send device password");
									responses.add(Ssh.this.password);
								}
								else {
									String response = configInstruction.getResponse();
									Ssh.this.taskContext.trace("Will send planned response '{}'", response);
									response = response.replaceAll(Pattern.quote(DeviceDriver.PLACEHOLDER_USERNAME),
										Matcher.quoteReplacement(Ssh.this.username));
									response = response.replaceAll(Pattern.quote(DeviceDriver.PLACEHOLDER_PASSWORD),
										Matcher.quoteReplacement(Ssh.this.password));
									responses.add(response);
								}
								break;
							}
							if (responses.size() < p + 1) {
								Ssh.this.taskContext.warn(
									"No driver instruction for SSH user interaction prompt '{}'", prompts[p]);
								responses.add("");
							}
						}
						return responses.toArray(new String[0]);
					}
					@Override
					public String getUpdatedPassword(ClientSession sshSession, String prompt, String lang) {
						Ssh.this.taskContext.warn("SSH password update requested by the device: '{}'", prompt);
						return null;
					}
					@Override
					public void serverVersionInfo(ClientSession sshSession, List<String> lines) {
						Ssh.this.taskContext.debug("SSH version info: {}", String.join("\n", lines));
					}
					@Override
					public void welcome(ClientSession sshSession, String banner, String lang) {
						Ssh.this.taskContext.debug("Welcome banner: {}", banner);
					}
				});
			}
			else {
				KeyPairResourceLoader loader = SecurityUtils.getKeyPairResourceParser();
				FilePasswordProvider passwordProvider = this.password == null ? null : FilePasswordProvider.of(password);
				Collection<KeyPair> keys = loader.loadKeyPairs(this.session, NamedResource.ofName("Specific"), passwordProvider, this.privateKey);
				for (KeyPair key : keys) {
					this.session.addPublicKeyIdentity(key);
				}
			}
			this.session.setPasswordAuthenticationReporter(new PasswordAuthenticationReporter() {
				@Override
				public void signalAuthenticationAttempt(ClientSession sshSession, String service, String oldPassword,
						boolean modified, String newPassword) throws Exception {
					Ssh.this.taskContext.trace("SSH password authentication attempt (service {}){}",
						service, modified ? ", following a password change request" : "");
				}
				@Override
				public void signalAuthenticationSuccess(ClientSession sshSession, String service, String givenPassword) throws Exception {
					Ssh.this.taskContext.debug("SSH password authentication succeeded (service {})", service);
				}
				@Override
				public void signalAuthenticationFailure(ClientSession sshSession, String service, String givenPassword,
					boolean partial, List<String> serverMethods) throws Exception {
					// Don't throw here: this is called once per failed attempt, and throwing would
					// prevent the SSH library from falling back to another offered authentication
					// method (e.g. keyboard-interactive). The definitive failure, if any, is reported
					// once all methods/algorithms are exhausted (see connect()'s auth().verify() below).
					Ssh.this.taskContext.warn("SSH password authentication failed (service {}); other methods offered by server: {}",
						service, serverMethods == null || serverMethods.isEmpty() ? "none" : String.join(", ", serverMethods));
				}
				@Override
				public void signalAuthenticationExhausted(ClientSession sshSession, String service) throws Exception {
					Ssh.this.taskContext.trace("SSH password authentication exhausted, no more attempts (service {})", service);
				}
			});
			this.session.setPublicKeyAuthenticationReporter(new PublicKeyAuthenticationReporter() {
				@Override
				public void signalAuthenticationAttempt(ClientSession sshSession, String service, KeyPair identity, String signature)
						throws Exception {
					PublicKey publicKey = identity == null ? null : identity.getPublic();
					Ssh.this.taskContext.trace(
						"SSH public key authentication attempt (service {}), key type {}, fingerprint {}, signature algorithm '{}'",
						service,
						publicKey == null ? "unknown" : KeyUtils.getKeyType(publicKey),
						publicKey == null ? "unknown" : KeyUtils.getFingerPrint(publicKey),
						signature);
				}
				@Override
				public void signalIdentitySkipped(ClientSession sshSession, String service, KeyPair identity) throws Exception {
					PublicKey publicKey = identity == null ? null : identity.getPublic();
					Ssh.this.taskContext.trace(
						"SSH public key identity skipped (service {}), key type {}, fingerprint {}: no matching signature algorithm",
						service,
						publicKey == null ? "unknown" : KeyUtils.getKeyType(publicKey),
						publicKey == null ? "unknown" : KeyUtils.getFingerPrint(publicKey));
				}
				@Override
				public void signalAuthenticationSuccess(ClientSession sshSession, String service, KeyPair identity) throws Exception {
					Ssh.this.taskContext.debug("SSH public key authentication succeeded (service {})", service);
				}
				@Override
				public void signalAuthenticationFailure(
								ClientSession sshSession, String service, KeyPair identity, boolean partial, List<String> serverMethods)
								throws Exception {
					// Don't throw here: this is called once per rejected (key, signature algorithm)
					// pair, and throwing would prevent the SSH library from retrying with the other
					// signature algorithms configured for this key type (e.g. falling back from
					// 'rsa-sha2-256' to 'ssh-rsa' for devices which don't support RFC 8332), or from
					// falling back to another offered authentication method. The definitive failure,
					// if any, is reported once all methods/algorithms are exhausted (see connect()'s
					// auth().verify() below).
					PublicKey publicKey = identity == null ? null : identity.getPublic();
					Ssh.this.taskContext.warn(
						"SSH public key authentication failed (service {}), key type {}, fingerprint {}; other methods offered by server: {}",
						service,
						publicKey == null ? "unknown" : KeyUtils.getKeyType(publicKey),
						publicKey == null ? "unknown" : KeyUtils.getFingerPrint(publicKey),
						serverMethods == null || serverMethods.isEmpty() ? "none" : String.join(", ", serverMethods));
				}
				@Override
				public void signalAuthenticationExhausted(ClientSession sshSession, String service) throws Exception {
					Ssh.this.taskContext.trace(
						"SSH public key authentication exhausted, no more keys/algorithms to try (service {})", service);
				}
			});

			AuthFuture authentication = this.session.auth();
			try {
				authentication.verify(Duration.ofMillis(this.connectionTimeout));
			}
			catch (SshException e) {
				if (!authentication.isDone()) {
					// No answer of the server in time (e.g. loaded): not a rejection of the credentials
					throw new SshException("The SSH server didn't complete the authentication within %d ms.".formatted(this.connectionTimeout), e);
				}
				if (e.getCause() != null && e.getCause() instanceof InvalidCredentialsException credException) {
					// Already intercepted by *AuthenticationReporter
					throw credException;
				}
				if (e.getDisconnectCode() == SshConstants.SSH2_DISCONNECT_HOST_KEY_NOT_VERIFIABLE) {
					// The key exchange ends while the authentication is already under way
					throw this.hostKeyFailure(e);
				}
				if (e.getDisconnectCode() == 0
						|| e.getDisconnectCode() == SshConstants.SSH2_DISCONNECT_NO_MORE_AUTH_METHODS_AVAILABLE) {
					// No specific message in case of simple password authentication,
					// or all offered authentication methods/algorithms have been exhausted
					// (each individual attempt was already logged by the *AuthenticationReporter above)
					throw new InvalidCredentialsException("Authentication error: " + e.getMessage());
				}
				throw e;
			}

			if (openChannel) {
				PtyChannelConfigurationHolder ptyConfig = null;
				if (this.sshConfig.getUsePty()) {
					ptyConfig = new PtyChannelConfigurationHolder() {
						@Override
						public String getPtyType() {
							return Ssh.this.sshConfig.getTerminalType();
						}

						@Override
						public int getPtyColumns() {
							return Ssh.this.sshConfig.getTerminalCols();
						}

						@Override
						public int getPtyLines() {
							return Ssh.this.sshConfig.getTerminalRows();
						}

						@Override
						public int getPtyWidth() {
							return Ssh.this.sshConfig.getTerminalWidth();
						}

						@Override
						public int getPtyHeight() {
							return Ssh.this.sshConfig.getTerminalHeight();
						}

						@Override
						public Map<PtyMode, Integer> getPtyModes() {
							return DEFAULT_PTY_MODES;
						}
					};
				}
				this.channel = this.session.createShellChannel(ptyConfig, Collections.emptyMap());
				this.channel.setUsePty(this.sshConfig.getUsePty());
				this.channel.setRedirectErrorStream(true);
				this.channel.open().verify(Duration.ofMillis(this.connectionTimeout));
				this.inStream = this.channel.getInvertedOut();
				this.outStream = new PrintStream(this.channel.getInvertedIn());
			}
		}
		catch (GeneralSecurityException e) {
			throw new IOException(e);
		}

	}

	@Override
	public InetAddress getRemoteAddress() {
		return this.session != null && this.session.getRemoteAddress() instanceof InetSocketAddress remote ? remote.getAddress() : null;
	}

	/*(non-Javadoc)
	 * @see net.netshot.netshot.feature.access.Cli#disconnect()
	 */
	@Override
	public void disconnect() {
		try {
			if (this.channel != null) {
				// Closed at once (cleanly): the drivers don't end the session, waiting for the device to close it was lost time
				this.channel.close();
				this.channel = null;
			}
			if (this.session != null) {
				this.session.close();
				this.session = null;
			}
		}
		catch (Exception e) {
			log.warn("Error on SSH disconnect.", e);
		}
	}

	/**
	 * Download a file using SCP.
	 *
	 * @param remoteFileName The file to download (name with full path) from the device
	 * @param localFilePath  The local file path (name with full path) where to write
	 * @param newSession True to download through a new SSH session
	 * @throws IOException in case of I/O error
	 */
	public void scpDownload(String remoteFileName, Path localFilePath, boolean newSession) throws IOException {
		if (localFilePath == null) {
			throw new FileNotFoundException("Invalid destination file name for SCP copy operation. "
				+ "Have you defined 'netshot.snapshots.binary.path'?");
		}
		try (OutputStream localStream = Files.newOutputStream(localFilePath)) {
			this.scpDownload(remoteFileName, localStream, newSession);
		}
	}

	/**
	 * Download a file using SCP.
	 *
	 * @param remoteFileName The file to download (name with full path) from the device
	 * @param localStream  Output stream
	 * @param newSession True to download through a new SSH session
	 * @throws IOException in case of I/O error
	 */
	public void scpDownload(String remoteFileName, OutputStream localStream, boolean newSession) throws IOException {
		if (newSession) {
			Ssh newSsh = new Ssh(this);
			try {
				newSsh.connect(false);
				newSsh.scpDownload(remoteFileName, localStream, false);
			}
			finally {
				newSsh.disconnect();
			}
			return;
		}
		if (remoteFileName == null) {
			throw new FileNotFoundException("Invalid source file name for SCP copy operation");
		}
		if (!session.isOpen()) {
			throw new IOException("The SSH session is not connected, can't start the SCP transfer");
		}
		this.taskContext.info("Downloading '{}' using SCP.", remoteFileName);

		// The reads of the SCP channel time out after the receive timeout (they wait forever by default, e.g. when the
		// device doesn't run the scp command): the property is read when the channel opens, the CLI channel isn't affected
		CoreModuleProperties.WINDOW_TIMEOUT.set(this.session, Duration.ofMillis(this.receiveTimeout));
		try {
			ScpClient scpClient = ScpClientCreator.instance().createScpClient(session);
			scpClient.download(remoteFileName, localStream);
		}
		finally {
			CoreModuleProperties.WINDOW_TIMEOUT.remove(this.session);
		}
	}

	/**
	 * Download a file using SFTP.
	 *
	 * @param remoteFileName The file to download (name with full path) from the device
	 * @param localFilePath  The local file path (name with full path) where to write
	 * @param newSession True to download through a new SSH session
	 * @throws IOException in case of I/O error
	 */
	public void sftpDownload(String remoteFileName, Path localFilePath, boolean newSession) throws IOException {
		if (localFilePath == null) {
			throw new FileNotFoundException("Invalid destination file name for SFTP copy operation. "
				+ "Have you defined 'netshot.snapshots.binary.path'?");
		}

		try (OutputStream localStream = Files.newOutputStream(localFilePath)) {
			this.sftpDownload(remoteFileName, localStream, newSession);
		}
	}

	/**
	 * Download a file using SFTP.
	 *
	 * @param remoteFileName The file to download (name with full path) from the device
	 * @param localStream  Output stream
	 * @param newSession True to download through a new SSH session
	 * @throws IOException in case of I/O error
	 */
	public void sftpDownload(String remoteFileName, OutputStream localStream, boolean newSession) throws IOException {
		if (newSession) {
			Ssh newSsh = new Ssh(this);
			try {
				newSsh.connect(false);
				newSsh.sftpDownload(remoteFileName, localStream, false);
			}
			finally {
				newSsh.disconnect();
			}
			return;
		}
		if (remoteFileName == null) {
			throw new FileNotFoundException("Invalid source file name for SFTP copy operation");
		}
		if (!session.isOpen()) {
			throw new IOException("The SSH session is not connected, can't start the SFTP transfer");
		}
		this.taskContext.info("Downloading '{}' using SFTP.", remoteFileName);

		try (SftpClient sftpClient = SftpClientFactory.instance().createSftpClient(session)) {
			try (InputStream remoteStream = sftpClient.read(remoteFileName)) {
				IoUtils.copy(remoteStream, localStream);
			}
		}
	}

	public void applySshConfig(SshConfig other) {
		this.sshConfig.apply(other);
	}

}
