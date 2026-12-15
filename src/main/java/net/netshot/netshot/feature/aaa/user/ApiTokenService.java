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
package net.netshot.netshot.feature.aaa.user;


import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.jooq.exception.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.platform.database.DatabaseErrors;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;
import net.netshot.netshot.platform.query.QuerySchema;

/**
 * The use cases on the API tokens: list, create and delete them. Only the hash of a token is
 * stored: the clear value is given by the administrator at creation and never read back.
 */
@Slf4j
public class ApiTokenService {

	private static final Logger AAA_LOG = LoggerFactory.getLogger("AAA");

	private final Transactions transactions;
	private final ApiTokenRepository repository;

	/**
	 * Instantiates the service.
	 *
	 * @param transactions the transaction support
	 * @param repository the API token queries
	 */
	public ApiTokenService(Transactions transactions, ApiTokenRepository repository) {
		this.transactions = transactions;
		this.repository = repository;
	}

	/**
	 * Gets what the API token lists can be filtered and sorted on.
	 *
	 * @return the schema of the list queries
	 */
	public static QuerySchema listSchema() {
		return ApiTokenRepository.LIST.schema();
	}

	/**
	 * Lists the API tokens matching a query.
	 *
	 * @param query the query
	 * @return the API tokens of the window, with the total number of matching tokens if the query asks for it
	 * @throws NetshotException if a filter is invalid, or the API tokens can't be read
	 */
	public ListResult<ApiToken> list(ListQuery query) {
		try {
			return this.transactions.read(dsl -> this.repository.findAll(dsl, query)
				.withCount(query.count() ? this.repository.count(dsl, query) : null));
		}
		catch (DataAccessException e) {
			log.error("Unable to retrieve the API tokens.", e);
			throw DatabaseErrors.listFailure(e, "Unable to retrieve the API tokens.");
		}
	}

	/**
	 * Gets an API token.
	 *
	 * @param id the API token ID
	 * @return the API token
	 * @throws NetshotException if there is no such API token, or it can't be read
	 */
	public ApiToken get(long id) {
		ApiToken apiToken;
		try {
			apiToken = this.transactions.read(dsl -> this.repository.find(dsl, id));
		}
		catch (DataAccessException e) {
			log.error("Unable to retrieve the API token {}.", id, e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to retrieve the API token.");
		}
		if (apiToken == null) {
			throw new NetshotException(ErrorCode.NETSHOT_API_TOKEN_NOT_FOUND, "The API token doesn't exist.");
		}
		return apiToken;
	}

	/**
	 * Authenticates the bearer of an API token: looks for the API token matching a token value.
	 *
	 * @param token the clear token value, as received
	 * @param remoteAddress the address of the client (for the audit log)
	 * @return the API token, or null if the value is unknown or the token has expired
	 * @throws NetshotException if the database can't be accessed
	 */
	public ApiToken authenticate(String token, String remoteAddress) {
		String hash = ApiToken.hashToken(token.trim());
		ApiToken apiToken;
		try {
			// Read-write pool, as before: a token just created must work even with a lagging read database
			apiToken = this.transactions.write(dsl -> this.repository.findByHash(dsl, hash));
		}
		catch (DataAccessException e) {
			log.error("Database error while looking for API token", e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to check the API token.");
		}
		if (apiToken == null) {
			AAA_LOG.warn("API token authentication failure from {}.", remoteAddress);
		}
		else if (apiToken.isExpired()) {
			AAA_LOG.warn("API token authentication failure from {}: {} expired on {}.", remoteAddress, apiToken, apiToken.expirationDate());
			return null;
		}
		else {
			AAA_LOG.info("Successful API token usage {} from {}.", apiToken, remoteAddress);
		}
		return apiToken;
	}

	/**
	 * Creates an API token. A token value can be registered only once (it identifies the token).
	 *
	 * @param description the description (a blank one is stored as empty)
	 * @param token the clear token value (32 alphanumeric characters)
	 * @param level the authorization level
	 * @param expirationDate the date from which the token isn't accepted anymore (null: it never expires)
	 * @return the new API token
	 * @throws NetshotException if the token has an invalid format, or is already registered, or the expiration date is past
	 */
	public ApiToken create(String description, String token, int level, Instant expirationDate) {
		if (description == null || description.trim().isEmpty()) {
			description = "";
		}
		description = description.trim();

		if (!ApiToken.isValidToken(token)) {
			log.warn("The passed token is not valid");
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_API_TOKEN_FORMAT, "Invalid token format.");
		}

		Instant expiration = expirationDate == null ? null : expirationDate.truncatedTo(ChronoUnit.MILLIS);
		if (expiration != null && !expiration.isAfter(Instant.now())) {
			throw NetshotException.invalidParameter("expirationDate", "The expiration date must be in the future.");
		}

		ApiToken valid = ApiToken.of(description, token, level, expiration);

		ApiToken apiToken;
		try {
			apiToken = this.transactions.write(dsl -> {
				if (this.repository.existsByHash(dsl, valid.hashedToken())) {
					log.warn("The passed token is already registered");
					throw new NetshotException(ErrorCode.NETSHOT_DUPLICATE_API_TOKEN, "This token is already registered.");
				}
				return this.repository.find(dsl, this.repository.add(dsl, valid));
			});
		}
		catch (DataAccessException e) {
			log.error("Error while saving the new API token.", e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to add the API token to the database");
		}
		AAA_LOG.info("{} has been created", apiToken);
		return apiToken;
	}

	/**
	 * Deletes an API token.
	 *
	 * @param id the ID of the API token
	 * @throws NetshotException if the API token doesn't exist, or can't be deleted
	 */
	public void delete(long id) {
		ApiToken apiToken;
		try {
			apiToken = this.transactions.write(dsl -> {
				ApiToken existing = this.repository.find(dsl, id);
				if (existing == null) {
					throw new NetshotException(ErrorCode.NETSHOT_API_TOKEN_NOT_FOUND, "The API token doesn't exist.");
				}
				this.repository.remove(dsl, existing.id());
				return existing;
			});
		}
		catch (DataAccessException e) {
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to delete the API token.");
		}
		AAA_LOG.info("API token of ID {} has been deleted", apiToken);
	}
}
