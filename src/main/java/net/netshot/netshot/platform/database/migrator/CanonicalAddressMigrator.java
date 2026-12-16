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
package net.netshot.netshot.platform.database.migrator;

import net.netshot.netshot.platform.net.InetAddresses;

import java.net.InetAddress;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import liquibase.change.custom.CustomSqlChange;
import liquibase.database.Database;
import liquibase.database.jvm.JdbcConnection;
import liquibase.exception.CustomChangeException;
import liquibase.exception.DatabaseException;
import liquibase.exception.SetupException;
import liquibase.exception.ValidationErrors;
import liquibase.resource.ResourceAccessor;
import liquibase.statement.SqlStatement;
import liquibase.statement.core.UpdateStatement;
import lombok.extern.slf4j.Slf4j;

/**
 * Rewrites the IPv6 management addresses of the devices, and the specific
 * addresses of their accesses, in their canonical form (RFC 5952). An address
 * in brackets, which the previous versions let pass, loses them. Host names are
 * left as they are.
 */
@Slf4j
public class CanonicalAddressMigrator implements CustomSqlChange {

	@Override
	public String getConfirmationMessage() {
		return null;
	}

	@Override
	public void setUp() throws SetupException {
		// Nothing to do
	}

	@Override
	public void setFileOpener(ResourceAccessor resourceAccessor) {
		// Nothing to do
	}

	@Override
	public ValidationErrors validate(Database database) {
		return null;
	}

	/**
	 * Gives the canonical form of a stored address.
	 *
	 * @param address the address
	 * @return the canonical form (the address itself if it isn't a literal IP address)
	 */
	static String canonical(String address) {
		String text = address.trim();
		if (text.startsWith("[") && text.endsWith("]")) {
			text = text.substring(1, text.length() - 1);
		}
		InetAddress ip = InetAddresses.parse(text);
		return ip == null ? address : InetAddresses.format(ip);
	}

	private static List<SqlStatement> updates(Database database, String table, String column) throws DatabaseException, SQLException {
		List<SqlStatement> statements = new ArrayList<>();
		JdbcConnection connection = (JdbcConnection) database.getConnection();
		try (Statement query = connection.createStatement();
			ResultSet rows = query.executeQuery("select distinct %2$s from %1$s where %2$s like '%%:%%'".formatted(table, column))) {
			while (rows.next()) {
				String address = rows.getString(column);
				String canonical = canonical(address);
				if (!canonical.equals(address)) {
					UpdateStatement update = new UpdateStatement(database.getDefaultCatalogName(), database.getDefaultSchemaName(), table)
						.setWhereClause("%s = ?".formatted(column)).addWhereParameter(address);
					update.addNewColumnValue(column, canonical);
					statements.add(update);
				}
			}
		}
		log.info("Rewriting {} distinct IPv6 address(es) of the table {} in their canonical form.", statements.size(), table);
		return statements;
	}

	@Override
	public SqlStatement[] generateStatements(Database database) throws CustomChangeException {
		try {
			List<SqlStatement> statements = new ArrayList<>(updates(database, "device", "mgmt_address"));
			statements.addAll(updates(database, "device_access", "address"));
			return statements.toArray(new SqlStatement[0]);
		}
		catch (DatabaseException | SQLException e) {
			throw new CustomChangeException("Database error while rewriting the IPv6 addresses", e);
		}
	}
}
