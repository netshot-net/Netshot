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
package net.netshot.netshot.api.rest.v1.diagnostic;

/**
 * The types of the results of a diagnostic, as the v1 API writes them (the values of the {@code resultType} of a
 * diagnostic and of the {@code type} of a result, for the OpenAPI document).
 */
public enum DiagnosticResultType {
	/** A short text. */
	TEXT,
	/** A long text. */
	LONGTEXT,
	/** A number. */
	NUMERIC,
	/** A boolean. */
	BINARY,
}
