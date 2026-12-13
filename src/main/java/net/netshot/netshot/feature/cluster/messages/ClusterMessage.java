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

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.function.Function;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonSubTypes.Type;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.annotation.JsonView;

import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.Getter;
import lombok.Setter;
import net.netshot.netshot.platform.rest.RestViews.ClusteringView;

/**
 * HA-related message to be be exchanged with other Netshot instances
 * in a serialized form.
 */
@XmlAccessorType(XmlAccessType.NONE)
@XmlRootElement()
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.PROPERTY, property = "type")
@JsonSubTypes({
	@Type(value = HelloClusterMessage.class, name = "Hello"),
	@Type(value = ReloadDriversMessage.class, name = "ReloadDrivers"),
	@Type(value = LoadTasksMessage.class, name = "LoadTasks"),
	@Type(value = AssignTasksMessage.class, name = "AssignTasks"),
	@Type(value = AutoSnapshotMessage.class, name = "AutoSnapshot"),
	@Type(value = VaultInstanceChangedMessage.class, name = "VaultInstanceChanged"),
	@Type(value = UserSessionsRevokedMessage.class, name = "UserSessionsRevoked"),
})
public abstract class ClusterMessage {

	@Getter(onMethod = @__({
		@XmlElement, @JsonView(ClusteringView.class)
	}))
	@Setter
	private String instanceId;

	/** Current system time. */
	@Getter(onMethod = @__({
		@XmlElement, @JsonView(ClusteringView.class)
	}))
	@Setter
	private long currentTime;

	/** Current Netshot uptime. */
	@Getter(onMethod = @__({
		@XmlElement, @JsonView(ClusteringView.class)
	}))
	@Setter
	private long upTime;

	/** Message ID (set by the cluster manager when it sends the message, increasing for each sending instance). */
	@Getter(onMethod = @__({
		@XmlElement, @JsonView(ClusteringView.class)
	}))
	@Setter
	private long messageId;

	/**
	 * Default constructor.
	 * @param instanceId = ID of the instance
	 */
	public ClusterMessage(String instanceId) {
		this.instanceId = instanceId;
		this.currentTime = System.currentTimeMillis();
		this.upTime = ManagementFactory.getRuntimeMXBean().getUptime();
	}

	/**
	 * Hidden constructor.
	 */
	protected ClusterMessage() {
	}

	/**
	 * Splits the message into two smaller ones (when it is too long to be sent).
	 * @return the two messages, or an empty list when the message can't be split
	 */
	public List<ClusterMessage> split() {
		return List.of();
	}

	/**
	 * Splits a collection of items into two messages, with the header of this message.
	 * @param <T> the type of the items
	 * @param items the items
	 * @param factory builds a message (with an empty header) holding some items
	 * @return the two messages, or an empty list when there are less than two items
	 */
	protected <T> List<ClusterMessage> split(Collection<T> items, Function<List<T>, ClusterMessage> factory) {
		if (items.size() < 2) {
			return List.of();
		}
		List<T> list = new ArrayList<>(items);
		int half = list.size() / 2;
		List<ClusterMessage> messages = List.of(factory.apply(list.subList(0, half)), factory.apply(list.subList(half, list.size())));
		for (ClusterMessage message : messages) {
			message.instanceId = this.instanceId;
			message.currentTime = this.currentTime;
			message.upTime = this.upTime;
		}
		return messages;
	}

	@Override
	public String toString() {
		return "ClusterMessage [currentTime=" + currentTime + ", instanceId=" + instanceId + ", messageId=" + messageId
			+ ", upTime=" + upTime + "]";
	}
}
