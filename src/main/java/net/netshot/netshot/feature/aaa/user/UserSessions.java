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

import java.util.concurrent.atomic.AtomicReference;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The web sessions of the users on this server, held by the web server, which attaches its session store when it
 * starts (no session before).
 */
public final class UserSessions {

	private static final Logger AAA_LOG = LoggerFactory.getLogger("AAA");

	/**
	 * The store of the web sessions.
	 */
	@FunctionalInterface
	public interface Store {

		/**
		 * Invalidates the sessions of a user, but the session making the current request (if any).
		 *
		 * @param username the name of the user
		 * @return the number of invalidated sessions
		 */
		int invalidate(String username);
	}

	/** The attached store, if any. */
	private final AtomicReference<Store> store = new AtomicReference<>();

	/**
	 * Attaches the store of the web sessions (when the web server starts).
	 *
	 * @param newStore the store
	 */
	public void attach(Store newStore) {
		this.store.set(newStore);
	}

	/**
	 * Detaches a store of the web sessions (when the web server stops), if it is the attached one.
	 *
	 * @param oldStore the store
	 */
	public void detach(Store oldStore) {
		this.store.compareAndSet(oldStore, null);
	}

	/**
	 * Invalidates the sessions of a user on this server, but the session making the current request (if any).
	 *
	 * @param username the name of the user
	 * @return the number of invalidated sessions
	 */
	public int invalidate(String username) {
		Store current = this.store.get();
		if (current == null || username == null) {
			return 0;
		}
		int count = current.invalidate(username);
		if (count > 0) {
			AAA_LOG.warn("{} session(s) of user {} invalidated.", count, username);
		}
		return count;
	}
}
