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
package net.netshot.netshot.testing.api.v1;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * The OpenAPI document of the v1 API, as the snapshot of the web UI has it (kept current by
 * {@code V1OpenApiSnapshotTest}), to check that every answer of the tests has a status the document declares for
 * its operation: the declared statuses are then the real ones.
 */
final class V1Spec {

	/** The snapshot of the document. */
	private static final Path SNAPSHOT = Path.of("src/main/resources/webui/src/api/openapi.json");

	/** The statuses of the protocol, which no operation declares (unsupported method, format or body type). */
	private static final Set<Integer> PROTOCOL_STATUSES = Set.of(405, 406, 415);

	/**
	 * An operation of the document.
	 *
	 * @param method the HTTP method
	 * @param template the path of the operation
	 * @param pattern the pattern of the request paths of the operation
	 * @param parameters the number of path parameters (a literal path is preferred)
	 * @param statuses the declared statuses
	 */
	private record Op(String method, String template, Pattern pattern, int parameters, Set<String> statuses) {
	}

	/** The operations, loaded on first use. */
	private static volatile List<Op> operations;

	private V1Spec() {
	}

	private static List<Op> operations() {
		List<Op> current = operations;
		if (current == null) {
			try {
				JsonNode document = new ObjectMapper().readTree(Files.readString(SNAPSHOT));
				List<Op> loaded = new ArrayList<>();
				for (Map.Entry<String, JsonNode> path : document.get("paths").properties()) {
					for (Map.Entry<String, JsonNode> method : path.getValue().properties()) {
						List<String> statuses = new ArrayList<>();
						method.getValue().get("responses").fieldNames().forEachRemaining(statuses::add);
						loaded.add(new Op(method.getKey().toUpperCase(), path.getKey(), V1EndpointsExtension.pattern(path.getKey()),
							path.getKey().split("\\{", -1).length - 1, Set.copyOf(statuses)));
					}
				}
				loaded.sort(Comparator.comparingInt(Op::parameters));
				current = List.copyOf(loaded);
				operations = current;
			}
			catch (IOException e) {
				throw new UncheckedIOException(e);
			}
		}
		return current;
	}

	/**
	 * Checks that the status of an answer is declared by the document for the operation of the request.
	 *
	 * @param method the HTTP method of the request
	 * @param path the path of the request, under {@code /api/v1}, without the query
	 * @param status the status of the answer
	 * @throws AssertionError if the operation doesn't declare the status
	 */
	static void check(String method, String path, int status) {
		if (PROTOCOL_STATUSES.contains(status)) {
			return;
		}
		for (Op op : operations()) {
			if (op.method().equals(method) && op.pattern().matcher(path).matches()) {
				if (!op.statuses().contains(Integer.toString(status))) {
					throw new AssertionError("The OpenAPI document doesn't declare the status " + status + " of " + method + " " + path
						+ " (operation " + op.method() + " " + op.template() + ": " + op.statuses() + ")");
				}
				return;
			}
		}
	}
}
