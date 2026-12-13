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

import java.io.IOException;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.snmp4j.CommunityTarget;
import org.snmp4j.PDU;
import org.snmp4j.ScopedPDU;
import org.snmp4j.Target;
import org.snmp4j.TransportMapping;
import org.snmp4j.UserTarget;
import org.snmp4j.event.ResponseEvent;
import org.snmp4j.mp.MPv3;
import org.snmp4j.mp.SnmpConstants;
import org.snmp4j.security.AuthHMAC128SHA224;
import org.snmp4j.security.AuthHMAC192SHA256;
import org.snmp4j.security.AuthHMAC256SHA384;
import org.snmp4j.security.AuthHMAC384SHA512;
import org.snmp4j.security.AuthMD5;
import org.snmp4j.security.AuthSHA;
import org.snmp4j.security.Priv3DES;
import org.snmp4j.security.PrivAES128;
import org.snmp4j.security.PrivAES192;
import org.snmp4j.security.PrivAES256;
import org.snmp4j.security.PrivDES;
import org.snmp4j.security.SecurityLevel;
import org.snmp4j.security.USM;
import org.snmp4j.security.UsmUser;
import org.snmp4j.smi.OID;
import org.snmp4j.smi.OctetString;
import org.snmp4j.smi.UdpAddress;
import org.snmp4j.smi.Variable;
import org.snmp4j.smi.VariableBinding;
import org.snmp4j.transport.DefaultUdpTransportMapping;
import org.snmp4j.util.DefaultPDUFactory;
import org.snmp4j.util.TreeEvent;
import org.snmp4j.util.TreeUtils;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.credentials.DeviceSnmpCommunity;
import net.netshot.netshot.feature.credentials.DeviceSnmpv1Community;
import net.netshot.netshot.feature.credentials.DeviceSnmpv2cCommunity;
import net.netshot.netshot.feature.credentials.DeviceSnmpv3Community;
import net.netshot.netshot.feature.driver.DeviceDriver.DriverProtocol;
import net.netshot.netshot.feature.vault.SecretResolver;
import net.netshot.netshot.feature.vault.VaultException;
import net.netshot.netshot.platform.config.Config;
import net.netshot.netshot.platform.config.Setting;
import net.netshot.netshot.platform.net.NetworkAddress;
import net.netshot.netshot.platform.secret.Secret;


/**
 * A SNMP poller class, to poll data from a device via SNMP.
 */
@Slf4j
public class Snmp extends Poller implements Client {

	/** The port. */
	public static final int DEFAULT_PORT = DriverProtocol.SNMPV2C.defaultPort();

	/**
	 * The settings of the SNMP client.
	 *
	 * @param timeout the timeout of a request (ms)
	 * @param retries the number of retries of a request without response
	 */
	public record Settings(int timeout, int retries) {

		/** Timeout of a request (ms). */
		static final Setting<Integer> TIMEOUT = Setting.integer("netshot.snmp.timeout")
			.defaultValue(1500).range(1, Integer.MAX_VALUE).live();

		/** Number of retries of a request without response. */
		static final Setting<Integer> RETRIES = Setting.integer("netshot.snmp.retries")
			.defaultValue(2).range(0, 100).live();

		/**
		 * Reads the settings.
		 * @param config the configuration
		 * @return the settings
		 */
		public static Settings from(Config config) {
			return new Settings(config.get(TIMEOUT), config.get(RETRIES));
		}
	}

	/** The snmp. */
	private org.snmp4j.Snmp snmp;

	/** The target. */
	private Target<UdpAddress> target;

	/** SNMPv3 auth protocol. */
	private OID authProtocol;

	/** SNMPv3 priv protocol. */
	private OID privProtocol;

	/** The SNMPv3 users of this object (null for SNMPv1/v2c). */
	private USM usm;

	/** The settings (timeout, retries). */
	private final Settings settings;

	/**
	 * Instantiates a new SNMP object based on a target address and a Netshot community,
	 * using the default SNMP port ({@link #DEFAULT_PORT}).
	 * @param address The target
	 * @param community The SNMP credentials
	 * @param settings the settings of the SNMP client
	 * @param secrets resolves the secrets of the credentials (local or Vault-backed)
	 * @throws IOException it can happen
	 */
	public Snmp(NetworkAddress address, DeviceSnmpCommunity community, Settings settings, SecretResolver secrets) throws IOException {
		this(address, DEFAULT_PORT, community, settings, secrets);
	}

	/**
	 * Instantiates a new SNMP object based on a target address/port and a Netshot community.
	 * @param address The target
	 * @param port The target UDP port
	 * @param community The SNMP credentials
	 * @param settings the settings of the SNMP client
	 * @param secrets resolves the secrets of the credentials (local or Vault-backed)
	 * @throws IOException it can happen
	 */
	public Snmp(NetworkAddress address, int port, DeviceSnmpCommunity community, Settings settings, SecretResolver secrets) throws IOException {
		this.settings = settings;
		if (community instanceof DeviceSnmpv1Community) {
			this.target = new CommunityTarget<>(new UdpAddress(address.getInetAddress(), port),
				new OctetString(resolveSecret(secrets, community.community())));
			this.target.setVersion(SnmpConstants.version1);
			start();
		}
		else if (community instanceof DeviceSnmpv2cCommunity) {
			this.target = new CommunityTarget<>(new UdpAddress(address.getInetAddress(), port),
				new OctetString(resolveSecret(secrets, community.community())));
			this.target.setVersion(SnmpConstants.version2c);
			start();
		}
		else if (community instanceof DeviceSnmpv3Community v3Credentials) {
			// Prepare target
			log.debug("Prepare SNMPv3 context");
			this.target = new UserTarget<>();
			this.target.setVersion(SnmpConstants.version3);
			this.target.setAddress(new UdpAddress(address.getInetAddress(), port));

			final DeviceSnmpv3Community.AuthProtocol authType = v3Credentials.authType();
			final DeviceSnmpv3Community.PrivProtocol privType = v3Credentials.privType();
			final boolean hasAuth = authType != null && authType != DeviceSnmpv3Community.AuthProtocol.NONE;
			final boolean hasPriv = hasAuth && privType != null && privType != DeviceSnmpv3Community.PrivProtocol.NONE;

			if (!hasAuth) {
				this.target.setSecurityLevel(SecurityLevel.NOAUTH_NOPRIV);
			}
			else if (!hasPriv) {
				this.target.setSecurityLevel(SecurityLevel.AUTH_NOPRIV);
			}
			else {
				this.target.setSecurityLevel(SecurityLevel.AUTH_PRIV);
			}
			String v3Username = resolveSecret(secrets, v3Credentials.username());
			this.target.setSecurityName(new OctetString(v3Username));

			// Prepare transport
			log.debug("Auth Protocol called: {}", authType);
			if (hasAuth) {
				this.authProtocol = switch (authType) {
					case SHA -> AuthSHA.ID;
					case HMAC128SHA224 -> AuthHMAC128SHA224.ID;
					case HMAC192SHA256 -> AuthHMAC192SHA256.ID;
					case HMAC256SHA384 -> AuthHMAC256SHA384.ID;
					case HMAC384SHA512 -> AuthHMAC384SHA512.ID;
					default -> AuthMD5.ID;
				};
			}

			if (hasPriv) {
				this.privProtocol = switch (privType) {
					case DES -> PrivDES.ID;
					case DES3 -> Priv3DES.ID;
					case AES128 -> PrivAES128.ID;
					case AES192 -> PrivAES192.ID;
					case AES256 -> PrivAES256.ID;
					default -> Priv3DES.ID;
				};
			}

			this.usm = SnmpSecurity.usm(new OctetString(MPv3.createLocalEngineID()));
			this.usm.addUser(
				new UsmUser(
					new OctetString(v3Username),
					hasAuth ? this.authProtocol : null,
					hasAuth ? new OctetString(resolveSecret(secrets, v3Credentials.authKey())) : null,
					hasPriv ? this.privProtocol : null,
					hasPriv ? new OctetString(resolveSecret(secrets, v3Credentials.privKey())) : null));

			start();
		}
	}

	/**
	 * Resolves a credential field's actual value (local, or from Vault),
	 * wrapping a Vault failure as an {@link IOException} so it's handled the
	 * same way as any other connection failure by callers.
	 * @param secrets the resolver
	 * @param secret the vaultable secret to resolve
	 * @return the resolved value
	 */
	private static String resolveSecret(SecretResolver secrets, Secret secret) throws IOException {
		try {
			return secrets.resolve(secret);
		}
		catch (VaultException e) {
			throw new IOException("Unable to resolve a Vault-backed credential: " + e.getMessage(), e);
		}
	}

	/**
	 * Connect. A no-op: the UDP transport is already opened by the constructor
	 * (via {@link #start()}), so there is nothing left to do lazily here.
	 */
	@Override
	public void connect() throws IOException {
		// Nothing to do: the transport is already listening.
	}

	/**
	 * Disconnect, i.e. release the underlying UDP transport.
	 */
	@Override
	public void disconnect() {
		try {
			this.stop();
		}
		catch (IOException e) {
			log.warn("Error while closing the SNMP transport.", e);
		}
	}

	/**
	 * Start.
	 *
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	private void start() throws IOException {
		this.target.setTimeout(this.settings.timeout());
		this.target.setRetries(this.settings.retries());
		TransportMapping<UdpAddress> transport = new DefaultUdpTransportMapping();
		this.snmp = new org.snmp4j.Snmp(SnmpSecurity.dispatcher(this.usm), transport);
		transport.listen();
	}

	/**
	 * Stop.
	 *
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	public void stop() throws IOException {
		snmp.close();
	}

	/**
	 * Converts a variable to string.
	 * By default, snmp4j renders an OctetString as text when all its bytes are printable,
	 * and as colon-separated hex otherwise; with hex = true, OctetStrings are always
	 * rendered as hex (useful for binary values such as MAC addresses).
	 *
	 * @param variable the variable to convert
	 * @param hex whether to always render OctetStrings as hex
	 * @return the string value
	 */
	private static String variableToString(Variable variable, boolean hex) {
		if (hex && variable instanceof OctetString octetString) {
			return octetString.toHexString();
		}
		return variable.toString();
	}

	/**
	 * SNMP GET of a single OID, returning the value as a string
	 * (OctetStrings are rendered as text if printable, as hex otherwise).
	 *
	 * @param oid the OID to get
	 * @return the value, as a string
	 * @throws IOException in case of SNMP error or missing response
	 */
	public String getAsString(OID oid) throws IOException {
		return getAsString(oid, false);
	}

	/**
	 * SNMP GET of a single OID, returning the value as a string.
	 *
	 * @param oid the OID to get
	 * @param hex whether to always render OctetStrings as hex
	 * @return the value, as a string
	 * @throws IOException in case of SNMP error or missing response
	 */
	public String getAsString(OID oid, boolean hex) throws IOException {
		ResponseEvent<UdpAddress> event = this.get(new OID[] { oid });
		PDU response = event.getResponse();
		if (response == null || response.size() == 0) {
			throw new IOException("No SNMP response.");
		}
		if (response.size() < 1) {
			throw new IOException("Empty SNMP response");
		}
		if (response.get(0).isException()) {
			throw new IOException("SNMP error: " + response.get(0).toValueString());
		}
		if ("1.3.6.1.6.3.15.1.1.3.0".equals(response.get(0).getOid().toString())) {
			throw new IOException("SNMP error: invalid username");
		}
		return variableToString(response.get(0).getVariable(), hex);
	}

	/**
	 * SNMP GET of a single OID, returning the value as a string
	 * (OctetStrings are rendered as text if printable, as hex otherwise).
	 *
	 * @param oid the OID to get, in dotted notation
	 * @return the value, as a string
	 * @throws IOException in case of SNMP error or missing response
	 */
	public String getAsString(String oid) throws IOException {
		return getAsString(new OID(oid), false);
	}

	/**
	 * SNMP GET of a single OID, returning the value as a string.
	 *
	 * @param oid the OID to get, in dotted notation
	 * @param hex whether to always render OctetStrings as hex
	 * @return the value, as a string
	 * @throws IOException in case of SNMP error or missing response
	 */
	public String getAsString(String oid, boolean hex) throws IOException {
		return getAsString(new OID(oid), hex);
	}


	/**
	 * Gets the pdu.
	 *
	 * @param oids the oids
	 * @return the pdu
	 */
	private PDU getPDU(OID[] oids) {
		PDU pdu = new PDU();
		for (OID oid : oids) {
			pdu.add(new VariableBinding(oid));
		}
		pdu.setType(PDU.GET);
		return pdu;
	}

	/**
	 * Gets the scoped pdu.
	 * 
	 * @param oids the oids
	 * @return the scoped pdu
	 */

	private ScopedPDU getScopedPDU(OID[] oids) {
		ScopedPDU scopedPdu = new ScopedPDU();
		for (OID oid : oids) {
			scopedPdu.add(new VariableBinding(oid));
		}
		scopedPdu.setType(PDU.GET);
		return scopedPdu;
	}

	/**
	 * Gets the a response.
	 *
	 * @param oids the oids
	 * @return the response event
	 * @throws IOException Signals that an I/O exception has occurred.
	 */
	public ResponseEvent<UdpAddress> get(OID[] oids) throws IOException {
		ResponseEvent<UdpAddress> event;
		if (this.target.getVersion() == SnmpConstants.version3) {
			event = snmp.send(getScopedPDU(oids), target, null);
		}
		else {
			event = snmp.send(getPDU(oids), target, null);
		}
		if (event != null) {
			return event;
		}
		throw new RuntimeException("SNMP Get timed out");
	}


	/**
	 * Walk over a subtree
	 * (OctetStrings are rendered as text if printable, as hex otherwise).
	 * @param oid The base OID
	 * @return a map of OIDs -> values
	 * @throws IOException when the walk fails, see {@link #walkAsString(String, boolean)}
	 */
	public Map<String, String> walkAsString(String oid) throws IOException {
		return walkAsString(oid, false);
	}

	/**
	 * Walk over a subtree.
	 * @param oid The base OID
	 * @param hex whether to always render OctetStrings as hex
	 * @return a map of OIDs -> values
	 * @throws IOException when the device doesn't answer (even after a part of the subtree), refuses the request (report)
	 *     or answers with an SNMP error; an agent returning the OIDs out of order only cuts the walk short
	 */
	public Map<String, String> walkAsString(String oid, boolean hex) throws IOException {
		Map<String, String> results = new TreeMap<String, String>();
		TreeUtils treeUtils = new TreeUtils(snmp, new DefaultPDUFactory(PDU.GETBULK));
		List<TreeEvent> events = treeUtils.getSubtree(target, new OID(oid));
		if (events != null) {
			for (TreeEvent event : events) {
				if (event == null) {
					continue;
				}
				if (event.isError()) {
					if (event.getStatus() == TreeEvent.STATUS_WRONG_ORDER || event.getStatus() == PDU.noSuchName) {
						// Broken agent (OIDs out of order, or SNMPv1-style end of the MIB): keep what was received so far
						continue;
					}
					throw new IOException("SNMP walk of %s failed: %s".formatted(oid, event.getErrorMessage()));
				}
				VariableBinding[] varBindings = event.getVariableBindings();
				if (varBindings != null) {
					for (VariableBinding varBinding : varBindings) {
						if (varBinding != null) {
							results.put(varBinding.getOid().toString(), variableToString(varBinding.getVariable(), hex));
						}
					}
				}
			}
		}
		return results;
	}

}
