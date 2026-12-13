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
package net.netshot.netshot.feature.cluster.messages;

import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;
import net.netshot.netshot.feature.cluster.ClusterMember;

/**
 * Cluster message requesting the other servers to end the web sessions of the given users
 * (e.g. after an admin changed or deleted these users).
 */
@XmlRootElement
public class UserSessionsRevokedMessage extends ClusterMessage {

	/** Names of the users whose sessions should be ended. */
	@Getter(onMethod = @__({
		@XmlElement
	}))
	@Setter
	Set<String> usernames = new HashSet<>();

	/**
	 * Constructor.
	 * @param memberInfo = info about the cluster member
	 */
	public UserSessionsRevokedMessage(ClusterMember memberInfo) {
		super(memberInfo.getInstanceId());
	}

	/**
	 * Hidden constructor.
	 */
	protected UserSessionsRevokedMessage() {
	}

	public void addUsernames(Collection<String> newUsernames) {
		this.usernames.addAll(newUsernames);
	}

	@Override
	public List<ClusterMessage> split() {
		return this.split(this.usernames, names -> {
			UserSessionsRevokedMessage message = new UserSessionsRevokedMessage();
			message.addUsernames(names);
			return message;
		});
	}
}
