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
package net.netshot.netshot.feature.access.collector;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.PublicKey;
import java.util.Set;

/**
 * Receives the files uploaded by the devices during the snapshots (the embedded SSH server, with SCP and SFTP), on
 * the upload tickets the device scripts request. {@link #NONE} stands for a disabled receiver.
 */
public interface FileUploadReceiver {

	/** No receiver (the SSH server is disabled): never running, an upload ticket can't be requested. */
	FileUploadReceiver NONE = new FileUploadReceiver() {
		@Override
		public boolean isRunning() {
			return false;
		}

		@Override
		public boolean isRunning(TransferProtocol protocol) {
			return false;
		}

		@Override
		public int externalTcpPort() {
			throw new IllegalStateException("No file upload receiver");
		}

		@Override
		public void registerUploadTicket(UploadTicket ticket) throws IOException {
			throw new IOException("No file upload receiver (the SSH server is disabled)");
		}

		@Override
		public void clearUploadTickets(UploadTicket.Owner owner) {
			// Nothing was registered
		}

		@Override
		public Set<PublicKey> getPublicHostKeys() {
			return Set.of();
		}
	};

	/**
	 * Whether the receiver is running (listening).
	 *
	 * @return true if running
	 */
	boolean isRunning();

	/**
	 * Whether the receiver is running, with the given transfer protocol enabled.
	 *
	 * @param protocol the transfer protocol
	 * @return true if running with the protocol enabled
	 */
	boolean isRunning(TransferProtocol protocol);

	/**
	 * Gets the TCP port the devices connect to (behind a NAT, it may differ from the listening port).
	 *
	 * @return the external TCP port
	 */
	int externalTcpPort();

	/**
	 * Registers a new upload ticket.
	 *
	 * @param ticket the ticket to register
	 * @throws IOException if the ticket can't be registered
	 */
	void registerUploadTicket(UploadTicket ticket) throws IOException;

	/**
	 * Clears the upload tickets of an owner.
	 *
	 * @param owner the owner
	 */
	void clearUploadTickets(UploadTicket.Owner owner);

	/**
	 * Gets the public host keys of the receiver (for the devices to check it).
	 *
	 * @return the public host keys
	 * @throws IOException if the keys can't be read
	 * @throws GeneralSecurityException if the keys can't be loaded
	 */
	Set<PublicKey> getPublicHostKeys() throws IOException, GeneralSecurityException;
}
