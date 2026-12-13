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

import java.util.List;
import java.util.function.Function;

import org.jooq.exception.DataAccessException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import lombok.extern.slf4j.Slf4j;
import net.netshot.netshot.feature.aaa.user.PasswordPolicy.PasswordPolicyException;
import net.netshot.netshot.feature.aaa.user.UiUser.WrongPasswordException;
import net.netshot.netshot.platform.config.ConfigStore;
import net.netshot.netshot.platform.database.DatabaseErrors;
import net.netshot.netshot.platform.database.Transactions;
import net.netshot.netshot.platform.database.Versions;
import net.netshot.netshot.platform.error.ErrorCode;
import net.netshot.netshot.platform.error.NetshotException;
import net.netshot.netshot.platform.query.ListQuery;
import net.netshot.netshot.platform.query.ListResult;
import net.netshot.netshot.platform.query.QuerySchema;

/**
 * The use cases on the users: list, create, edit and delete them (administrators), and
 * change the own password of the current user.
 *
 * <p>The service knows nothing of the HTTP session: the name of the user making the request is
 * given by the caller. A user who is created, edited or deleted, or changes their password, is logged out by the
 * {@link SessionRevoker} (their other sessions only, for a password change).</p>
 */
@Slf4j
public class UserService {

	private static final Logger AAA_LOG = LoggerFactory.getLogger("AAA");

	private final Transactions transactions;
	private final UserRepository repository;
	/** The password policy of the local users, from the configuration. */
	private final ConfigStore.Binding<PasswordPolicy> passwordPolicy;
	/** Ends the sessions of the changed users. */
	private final SessionRevoker sessionRevoker;

	/**
	 * Instantiates the service.
	 *
	 * @param transactions the transaction support
	 * @param repository the user queries
	 * @param config the configuration store (the password policy)
	 * @param sessionRevoker ends the sessions of the users who are changed
	 */
	public UserService(Transactions transactions, UserRepository repository, ConfigStore config, SessionRevoker sessionRevoker) {
		this.transactions = transactions;
		this.repository = repository;
		this.passwordPolicy = config.bind(PasswordPolicy::from);
		this.sessionRevoker = sessionRevoker;
	}

	/**
	 * Gets what the user lists can be filtered and sorted on.
	 *
	 * @return the schema of the list queries
	 */
	public static QuerySchema listSchema() {
		return UserRepository.LIST.schema();
	}

	/**
	 * Lists the users matching a query.
	 *
	 * @param query the query
	 * @return the users of the window, with the total number of matching users if the query asks for it
	 * @throws NetshotException if a filter is invalid, or the users can't be read
	 */
	public ListResult<UiUser> list(ListQuery query) {
		try {
			return this.transactions.read(dsl -> new ListResult<>(this.repository.findAll(dsl, query),
				query.count() ? this.repository.count(dsl, query) : null));
		}
		catch (DataAccessException e) {
			log.error("Unable to retrieve the users.", e);
			throw DatabaseErrors.listFailure(e, "Unable to retrieve the users.");
		}
	}

	/**
	 * Gets a user.
	 *
	 * @param id the user ID
	 * @return the user
	 * @throws NetshotException if there is no such user, or it can't be read
	 */
	public UiUser get(long id) {
		UiUser user;
		try {
			user = this.transactions.read(dsl -> this.repository.find(dsl, id));
		}
		catch (DataAccessException e) {
			log.error("Unable to retrieve the user {}.", id, e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to retrieve the user.");
		}
		if (user == null) {
			throw new NetshotException(ErrorCode.NETSHOT_USER_NOT_FOUND, "The user doesn't exist.");
		}
		return user;
	}

	/**
	 * Creates a user. The password of a local user must comply with the password policy. A remote user of that name
	 * is logged out (the level of the new user overrides the one given by the remote authentication).
	 *
	 * @param creation the user to create
	 * @return the new user
	 * @throws NetshotException if the name is empty, a local user has no password or one which doesn't
	 *         comply with the password policy, the name is taken
	 */
	public UiUser create(UserDefinition creation) {
		String username = creation.username();
		if (username == null || username.trim().isEmpty()) {
			log.warn("User posted an empty user name.");
			throw new NetshotException(ErrorCode.NETSHOT_INVALID_USER_NAME, "Invalid user name.");
		}
		username = username.trim();

		String password = creation.password();
		if (creation.local()) {
			if (password == null || "".equals(password)) {
				log.warn("User tries to create a local account without password.");
				throw new NetshotException(ErrorCode.NETSHOT_INVALID_PASSWORD, "Please set a password.");
			}
		}
		else {
			password = "";
		}

		UiUser valid;
		if (creation.local()) {
			try {
				valid = new UiUser(0, 0, null, username, true, creation.level(), null, List.of(), null)
					.withPassword(password, this.passwordPolicy.get());
			}
			catch (PasswordPolicyException e) {
				log.warn("New user password doesn't comply with password policy.", e);
				throw new NetshotException(ErrorCode.NETSHOT_INVALID_PASSWORD, e.getMessage());
			}
		}
		else {
			valid = UiUser.withPassword(username, false, creation.level(), password);
		}

		UiUser user;
		try {
			user = this.transactions.write(dsl -> this.repository.find(dsl, this.repository.add(dsl, valid)));
		}
		catch (DataAccessException e) {
			log.error("Error while saving the new user.", e);
			if (DatabaseErrors.isUniqueViolation(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_DUPLICATE_USER, "A user with this name already exists.");
			}
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to add the user to the database");
		}
		AAA_LOG.info("{} has been created", user);
		this.sessionRevoker.revoke(user.username());
		return user;
	}

	/**
	 * Edits a user, if it is at a given version: the new settings are computed from the user as it is, which can't
	 * change meanwhile (to apply a patch). The user making the request cannot edit itself. The edited user is logged
	 * out (under the old and the new name), to get the new settings at the next login.
	 *
	 * @param id the ID of the user to edit
	 * @param currentUsername the name of the user making the request
	 * @param change gives the new settings from the current user
	 * @param expectedVersion the version the user must be at, or null for any
	 * @return the user
	 * @throws NetshotException if the user doesn't exist, isn't at the expected version, is the current one, or the
	 *         new settings are invalid
	 */
	public UiUser update(long id, String currentUsername, Function<UiUser, UserDefinition> change, Long expectedVersion) {
		/**
		 * The result of the edition.
		 *
		 * @param oldUsername the name of the user before the edition
		 * @param user the edited user
		 */
		record Edition(String oldUsername, UiUser user) {
		}
		Edition edition;
		try {
			edition = this.transactions.write(dsl -> {
				Integer version = this.repository.lock(dsl, id);
				if (version == null) {
					log.error("Unable to find the user {} to be edited.", id);
					throw new NetshotException(ErrorCode.NETSHOT_USER_NOT_FOUND, "The user doesn't exist.");
				}
				UiUser existing = this.repository.find(dsl, id);
				if (existing.username().equals(currentUsername)) {
					throw new NetshotException(ErrorCode.NETSHOT_LOCKED_USER, "Cannot edit the user who is making the request.");
				}
				Versions.check("user", version, expectedVersion);
				UserDefinition update = change.apply(existing);

				String username = update.username();
				if (username == null || username.trim().isEmpty()) {
					log.warn("User posted an empty user name.");
					throw new NetshotException(ErrorCode.NETSHOT_INVALID_USER_NAME, "Invalid user name.");
				}
				username = username.trim();

				UiUser edited = existing.withSettings(username, update.local(), update.level());
				if (update.local()) {
					if (update.password() == null) {
						if (!existing.local()) {
							log.error("The password cannot be empty for user {}.", id);
							throw new NetshotException(ErrorCode.NETSHOT_INVALID_PASSWORD, "You must set a password.");
						}
					}
					else {
						try {
							edited = edited.withPassword(update.password(), this.passwordPolicy.get());
						}
						catch (PasswordPolicyException e) {
							log.error("New user password doesn't comply with password policy.", e);
							throw new NetshotException(ErrorCode.NETSHOT_INVALID_PASSWORD, e.getMessage());
						}
					}
				}
				else {
					edited = edited.withHashedPassword("");
				}
				this.repository.save(dsl, edited);
				return new Edition(existing.username(), this.repository.find(dsl, id));
			});
		}
		catch (DataAccessException e) {
			log.error("Unable to save the user {}.", id, e);
			if (DatabaseErrors.isUniqueViolation(e)) {
				throw new NetshotException(ErrorCode.NETSHOT_DUPLICATE_USER, "A user with this name already exists.");
			}
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to save the user.");
		}
		UiUser user = edition.user();
		AAA_LOG.info("{} has been edited", user);
		this.sessionRevoker.revoke(edition.oldUsername());
		if (!edition.oldUsername().equals(user.username())) {
			this.sessionRevoker.revoke(user.username());
		}
		return user;
	}

	/**
	 * Deletes a user, if it is at a given version. The user making the request cannot delete itself. The deleted
	 * user is logged out.
	 *
	 * @param id the ID of the user to delete
	 * @param currentUsername the name of the user making the request
	 * @param expectedVersion the version the user must be at, or null for any
	 * @throws NetshotException if the user doesn't exist, is the current one, or isn't at the expected version
	 */
	public void delete(long id, String currentUsername, Long expectedVersion) {
		UiUser user;
		try {
			user = this.transactions.write(dsl -> {
				Integer version = this.repository.lock(dsl, id);
				if (version == null) {
					throw new NetshotException(ErrorCode.NETSHOT_USER_NOT_FOUND, "The user doesn't exist.");
				}
				UiUser existing = this.repository.find(dsl, id);
				if (existing.username().equals(currentUsername)) {
					throw new NetshotException(ErrorCode.NETSHOT_LOCKED_USER, "Cannot delete the user who is making the request.");
				}
				Versions.check("user", version, expectedVersion);
				this.repository.remove(dsl, existing.id());
				return existing;
			});
		}
		catch (DataAccessException e) {
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to delete the user.");
		}
		AAA_LOG.info("User {} of ID {} has been deleted", user.username(), user.id());
		this.sessionRevoker.revoke(user.username());
	}

	/**
	 * Changes the password of the current user, who must be a local user. The current password
	 * is checked (an expired password is accepted), the new one must comply with the password policy. The other
	 * sessions of the user are ended (not the one making the request).
	 *
	 * @param currentUsername the name of the user making the request
	 * @param username the name of the user the request is for (must be the current user)
	 * @param password the current clear password
	 * @param newPassword the new clear password
	 * @return the user
	 * @throws NetshotException if the user is invalid, the current password wrong, or the new one invalid
	 */
	public UiUser changeOwnPassword(String currentUsername, String username, String password, String newPassword) {
		AAA_LOG.warn("Password change request via REST by user {} for user {}.", currentUsername, username);
		UiUser user;
		try {
			user = this.transactions.write(dsl -> {
				UiUser found = this.repository.findByUsername(dsl, currentUsername);
				if (found == null || !found.username().equals(username) || !found.local()) {
					throw new NetshotException(ErrorCode.NETSHOT_INVALID_USER, "Invalid user.");
				}
				this.repository.lock(dsl, found.id());
				UiUser existing = this.repository.find(dsl, found.id());

				try {
					existing.checkPassword(password, this.passwordPolicy.get());
				}
				catch (WrongPasswordException e) {
					throw new NetshotException(ErrorCode.NETSHOT_INVALID_PASSWORD, "Invalid current password.");
				}
				catch (PasswordPolicyException e) {
					// Ignore to let user update the password
				}

				if (newPassword == null || "".equals(newPassword)) {
					throw new NetshotException(ErrorCode.NETSHOT_INVALID_PASSWORD, "The password cannot be empty.");
				}

				UiUser changed;
				try {
					changed = existing.withPassword(newPassword, this.passwordPolicy.get());
				}
				catch (PasswordPolicyException e) {
					log.error("New user password doesn't comply with password policy.", e);
					throw new NetshotException(ErrorCode.NETSHOT_FAILED_PASSWORD_POLICY, e.getMessage());
				}
				this.repository.save(dsl, changed);
				return this.repository.find(dsl, changed.id());
			});
		}
		catch (DataAccessException e) {
			log.error("Unable to retrieve the user {}.", username, e);
			throw new NetshotException(ErrorCode.NETSHOT_DATABASE_ACCESS_ERROR, "Unable to retrieve the user.");
		}
		AAA_LOG.warn("Password successfully changed by user {} for user {}.", currentUsername, username);
		this.sessionRevoker.revoke(user.username());
		return user;
	}
}
