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
package net.netshot.netshot.feature.domain;

import java.net.Inet4Address;
import java.net.Inet6Address;
import java.net.InetAddress;
import java.util.function.Function;

import org.jooq.exception.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.platform.database.DatabaseErrors;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.database.Versions;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.net.IpAddresses;
import net.netshot.netshot.platform.net.Network4Address;
import net.netshot.netshot.platform.net.Network6Address;
import net.netshot.netshot.platform.net.NetworkAddress;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;
import net.netshot.netshot.platform.query.QuerySchema;

/**
 * The domain use cases: list, add, edit and delete the device domains.
 *
 * <p>The domains it returns are records: a domain has no association to load for its representation.</p>
 */
@Slf4j
public class DomainService {

	/** Authentication, Authorization, Accounting logger. */
	private static final Logger AAA_LOG = LoggerFactory.getLogger("AAA");

	private final Transactions transactions;
	private final DomainRepository repository;

	/**
	 * Instantiates the service.
	 *
	 * @param transactions the transaction support
	 * @param repository the domain repository
	 */
	public DomainService(Transactions transactions, DomainRepository repository) {
		this.transactions = transactions;
		this.repository = repository;
	}

	/**
	 * Gets what the domain lists can be filtered and sorted on.
	 *
	 * @return the schema of the list queries
	 */
	public static QuerySchema listSchema() {
		return DomainRepository.LIST.schema();
	}

	/**
	 * Lists the domains matching a query.
	 *
	 * @param query the query
	 * @return the domains of the window, with the total number of matching domains if the query asks for it
	 * @throws NetshotException if a filter is invalid, or the domains can't be read
	 */
	public ListResult<Domain> list(ListQuery query) {
		try {
			return this.transactions.read(dsl -> this.repository.findAll(dsl, query)
				.withCount(query.count() ? this.repository.count(dsl, query) : null));
		}
		catch (DataAccessException e) {
			log.error("Unable to fetch the domains.", e);
			throw DatabaseErrors.listFailure(e, "Unable to fetch the domains");
		}
	}

	/**
	 * Gets a domain.
	 *
	 * @param id the domain ID
	 * @return the domain
	 * @throws NetshotException if there is no such domain, or it can't be read
	 */
	public Domain get(long id) {
		Domain domain;
		try {
			domain = this.transactions.read(dsl -> this.repository.find(dsl, id));
		}
		catch (DataAccessException e) {
			log.error("Unable to fetch the domain {}.", id, e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to fetch the domain");
		}
		if (domain == null) {
			throw new NetshotException(ErrorCode.NETSHOT_DOMAIN_NOT_FOUND, "The domain doesn't exist.");
		}
		return domain;
	}

	/**
	 * Adds a domain.
	 *
	 * @param definition the domain to add
	 * @return the new domain
	 * @throws NetshotException if the name or the address is invalid, the name is already used,
	 *         or the domain can't be stored
	 */
	public Domain create(DomainDefinition definition) {
		Domain definedDomain = validate(definition);
		Domain domain;
		try {
			domain = this.transactions.write(dsl -> this.repository.add(dsl, definedDomain));
		}
		catch (DataAccessException e) {
			log.error("Error while adding a domain.", e);
			if (DatabaseErrors.isUniqueViolation(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_DUPLICATE_DOMAIN, "A domain with this name already exists.");
			}
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to add the domain to the database");
		}
		AAA_LOG.info("{} has been created.", domain);
		return domain;
	}

	/**
	 * Edits a domain, if it is still at a given version: the new definition is computed from the domain as it is,
	 * which can't change meanwhile (to apply a patch).
	 *
	 * @param id the domain ID
	 * @param change gives the new definition from the current domain
	 * @param expectedVersion the version the domain must be at, or null for any
	 * @return the edited domain
	 * @throws NetshotException if the name or the address is invalid, the domain doesn't exist, isn't at the
	 *         expected version, the name is already used, or the domain can't be stored
	 */
	public Domain update(long id, Function<Domain, DomainDefinition> change, Long expectedVersion) {
		Domain domain;
		try {
			domain = this.transactions.write(dsl -> {
				Integer version = this.repository.lock(dsl, id);
				if (version == null) {
					log.error("The domain of ID {} doesn't exist.", id);
					throw new NetshotException(ErrorCode.NETSHOT_DOMAIN_NOT_FOUND, "The domain doesn't exist.");
				}
				Domain existing = this.repository.find(dsl, id);
				Domain valid = validate(change.apply(existing));
				Versions.check("domain", version, expectedVersion);
				return this.repository.save(dsl, existing.toBuilder()
					.name(valid.name())
					.description(valid.description())
					.server4Address(valid.server4Address())
					.server6Address(valid.server6Address())
					.build());
			});
		}
		catch (NetshotException e) {
			log.error("Cannot edit the domain.", e);
			throw e;
		}
		catch (DataAccessException e) {
			log.error("Error while editing the domain.", e);
			if (DatabaseErrors.isUniqueViolation(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_DUPLICATE_DOMAIN, "A domain with this name already exists.");
			}
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to save the domain... is the name already in use?");
		}
		AAA_LOG.info("{} has been edited.", domain);
		return domain;
	}

	/**
	 * Deletes a domain, if it is at a given version.
	 *
	 * @param id the domain ID
	 * @param expectedVersion the version the domain must be at, or null for any
	 * @throws NetshotException if the domain doesn't exist, isn't at the expected version, is used by devices or
	 *         credential sets, or can't be deleted
	 */
	public void delete(long id, Long expectedVersion) {
		try {
			this.transactions.run(dsl -> {
				Integer version = this.repository.lock(dsl, id);
				if (version == null) {
					log.error("The domain of ID {} doesn't exist.", id);
					throw new NetshotException(ErrorCode.NETSHOT_DOMAIN_NOT_FOUND, "The domain doesn't exist.");
				}
				Versions.check("domain", version, expectedVersion);
				this.repository.remove(dsl, id);
			});
		}
		catch (DataAccessException e) {
			if (DatabaseErrors.isForeignKeyViolation(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_DOMAIN_IN_USE,
					"Unable to delete the domain, there must be devices or credential sets using it.");
			}
			log.error("Unable to delete the domain {}", id, e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to delete the domain");
		}
		AAA_LOG.info("Domain of ID {} has been deleted.", id);
	}

	/**
	 * Parses an address of the server of a domain, which must be a literal and normal unicast address.
	 *
	 * @param address the address, as posted
	 * @return the address, or null if there is none
	 * @throws NetshotException if the address is malformed, or isn't a normal unicast one
	 */
	private static InetAddress parseServerAddress(String address) {
		if (address == null) {
			return null;
		}
		if (address.isBlank()) {
			log.warn("User posted an empty IP address.");
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, "Invalid IP address");
		}
		InetAddress ip = IpAddresses.parse(address.trim());
		// A zone only means something to a given host
		if (ip == null || IpAddresses.zone(address.trim()) != null) {
			log.warn("User posted a malformed IP address.");
			throw new NetshotException(ErrorCode.NETSHOT_MALFORMED_IP_ADDRESS, "Malformed IP address");
		}
		if (!NetworkAddress.hostAddress(ip).isNormalUnicast()) {
			log.warn("User posted an invalid IP address.");
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, "Invalid IP address");
		}
		return ip;
	}

	private static NetshotException wrongFamily(String family) {
		log.warn("User posted an IP address which isn't an {} one.", family);
		return new NetshotException(ErrorCode.NETSHOT_MALFORMED_IP_ADDRESS, "Malformed IP address: an %s address is expected".formatted(family));
	}

	/**
	 * Checks the definition of a domain.
	 *
	 * @param definition the definition
	 * @return the name, description and server addresses it gives (trimmed), as a domain
	 * @throws NetshotException if the name is empty, an address is invalid, or there is no address
	 */
	private static Domain validate(DomainDefinition definition) {
		String name = definition.name() == null ? "" : definition.name().trim();
		if (name.isEmpty()) {
			log.warn("User posted an invalid domain name.");
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_DOMAIN_NAME, "Invalid domain name.");
		}
		InetAddress v4Address = parseServerAddress(definition.server4Address());
		InetAddress v6Address = parseServerAddress(definition.server6Address());
		if (v4Address == null && v6Address == null) {
			log.warn("User posted no IP address.");
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_IP_ADDRESS, "Invalid IP address: the domain needs an IPv4 or an IPv6 server address");
		}
		if (v4Address instanceof Inet6Address) {
			throw wrongFamily("IPv4");
		}
		if (v6Address instanceof Inet4Address) {
			throw wrongFamily("IPv6");
		}
		return Domain.builder()
			.name(name)
			.description(definition.description() == null ? "" : definition.description().trim())
			.server4Address((Network4Address) NetworkAddress.hostAddress(v4Address))
			.server6Address((Network6Address) NetworkAddress.hostAddress(v6Address))
			.build();
	}
}
