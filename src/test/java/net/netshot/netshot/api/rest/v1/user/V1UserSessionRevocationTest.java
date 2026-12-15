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
package net.netshot.netshot.api.rest.v1.user;

import static net.netshot.netshot.testing.api.v1.V1Json.object;
import static net.netshot.netshot.testing.api.v1.V1Json.textOf;

import java.io.IOException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.HashSet;
import java.util.Properties;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.api.parallel.ResourceLock;
import com.fasterxml.jackson.databind.node.ObjectNode;
import net.netshot.netshot.feature.aaa.user.UiUser;
import net.netshot.netshot.feature.aaa.user.UserRepository;
import net.netshot.netshot.testing.ApiTest;
import net.netshot.netshot.testing.ClusterPeer;
import net.netshot.netshot.testing.TestConfig;
import net.netshot.netshot.testing.TestProperty;
import net.netshot.netshot.testing.TestServer;
import net.netshot.netshot.testing.TestWiring;
import net.netshot.netshot.testing.api.v1.V1Client;
import net.netshot.netshot.testing.api.v1.V1Client.Answer;
import net.netshot.netshot.testing.api.v1.V1Endpoints;

/**
 * The sessions of a user end when the user is changed or deleted: on this server, and on the other members of the
 * cluster, through the cluster messages (exchanged here with a fake member, master of the cluster).
 */
@ApiTest
@TestProperty(name = "netshot.cluster.enabled", value = "true")
@V1Endpoints({
	"POST /auth/session",
	"GET /auth/me",
	"POST /auth/me/password",
	"GET /users",
	"POST /users",
	"PUT /users/{id}",
	"DELETE /users/{id}"
})
@DisplayName("v1 sessions of the changed users")
@ResourceLock("DB")
@Timeout(120)
class V1UserSessionRevocationTest {

	private static final String USERNAME = "revoked";
	private static final String PASSWORD = "Revokedpassword1";

	/** The fake member of the cluster, master. */
	private static ClusterPeer peer;

	private V1Client admin;
	private V1Client anonymous;
	private long userId;
	private Properties originalConfig;

	@BeforeAll
	static void joinCluster() throws Exception {
		peer = new ClusterPeer("00000000000000000009", 100);
		peer.announce("MASTER");
		TestWiring.application().start("cluster-manager");
		// The cluster manager listens to the messages once it sends its hello messages
		peer.await("Hello", _ -> true);
	}

	@AfterAll
	static void leaveCluster() throws Exception {
		peer.close();
	}

	@BeforeEach
	void setUp(TestServer server) {
		this.admin = new V1Client(server, UiUser.LEVEL_ADMIN);
		this.anonymous = new V1Client(server, null);
		this.originalConfig = TestConfig.properties();
		this.userId = createUser(USERNAME, PASSWORD, UiUser.LEVEL_ADMIN, null);
	}

	@AfterEach
	void restoreConfig() {
		TestConfig.init(this.originalConfig);
	}

	private static long createUser(String username, String password, int level, Instant passwordDate) {
		UiUser user = UiUser.withPassword(username, true, level, password);
		UiUser stored = passwordDate == null ? user : user.withLastPasswordChangeDate(passwordDate);
		return TestWiring.get().core().transactions().write(dsl -> new UserRepository().add(dsl, stored));
	}

	private static ObjectNode credentials(String username, String password) {
		return object("username", username, "password", password);
	}

	/**
	 * Gives the JSON of a local user.
	 *
	 * @param username the user name
	 * @param password the password, null to keep the current one (in an update)
	 * @param level the level
	 * @return the JSON object
	 */
	private static ObjectNode localUser(String username, String password, int level) {
		ObjectNode user = object("username", username, "local", true, "level", level);
		if (password != null) {
			user.put("password", password);
		}
		return user;
	}

	/**
	 * Logs in.
	 *
	 * @param username the user name
	 * @param password the password
	 * @return the session cookie ("name=value")
	 */
	private String logIn(String username, String password) throws IOException, InterruptedException {
		Answer answer = this.anonymous.post("/auth/session", credentials(username, password));
		Assertions.assertEquals(201, answer.status(), answer.toString());
		return sessionCookie(answer);
	}

	private static String sessionCookie(Answer answer) {
		return answer.headers().allValues("Set-Cookie").stream()
			.filter(c -> c.startsWith("NetshotSessionID=")).map(c -> c.substring(0, c.indexOf(';'))).findFirst().orElse(null);
	}

	private int status(String path, String cookie) throws IOException, InterruptedException {
		return this.anonymous.get(path, "Cookie", cookie).status();
	}

	/**
	 * Checks that a session is ended: the user and the admin endpoints answer 401.
	 *
	 * @param cookie the session cookie
	 */
	private void assertEnded(String cookie) throws IOException, InterruptedException {
		Assertions.assertEquals(401, this.status("/auth/me", cookie), "The session survived");
		Assertions.assertEquals(401, this.status("/users", cookie), "The session survived");
	}

	@Nested
	@DisplayName("On this server")
	class Local {

		@Test
		@DisplayName("A deleted user is logged out, and can't create another admin with the old session")
		void deleted() throws Exception {
			String cookie = logIn(USERNAME, PASSWORD);
			Assertions.assertEquals(200, status("/users", cookie));
			Assertions.assertEquals(204, admin.delete("/users/" + userId).status());
			assertEnded(cookie);
			Answer ghost = anonymous.post("/users", localUser("ghost", "Ghostpassword1", UiUser.LEVEL_ADMIN), "Cookie", cookie);
			Assertions.assertEquals(401, ghost.status(), ghost.toString());
		}

		@Test
		@DisplayName("A disabled (level 0) user is logged out")
		void disabled() throws Exception {
			String cookie = logIn(USERNAME, PASSWORD);
			Assertions.assertEquals(200, admin.put("/users/" + userId, localUser(USERNAME, null, 0)).status());
			assertEnded(cookie);
		}

		@Test
		@DisplayName("A downgraded user is logged out, and gets the new level at the next login")
		void downgraded() throws Exception {
			String cookie = logIn(USERNAME, PASSWORD);
			Assertions.assertEquals(200, admin.put("/users/" + userId, localUser(USERNAME, null, UiUser.LEVEL_READONLY)).status());
			assertEnded(cookie);
			String newCookie = logIn(USERNAME, PASSWORD);
			Assertions.assertEquals(403, status("/users", newCookie));
		}

		@Test
		@DisplayName("A user whose password is reset is logged out")
		void passwordReset() throws Exception {
			String cookie = logIn(USERNAME, PASSWORD);
			Assertions.assertEquals(200, admin.put("/users/" + userId, localUser(USERNAME, "Resetpassword2", UiUser.LEVEL_ADMIN)).status());
			assertEnded(cookie);
		}

		@Test
		@DisplayName("A renamed user is logged out")
		void renamed() throws Exception {
			String cookie = logIn(USERNAME, PASSWORD);
			Assertions.assertEquals(200, admin.put("/users/" + userId, localUser("renamed", null, UiUser.LEVEL_ADMIN)).status());
			assertEnded(cookie);
		}

		@Test
		@DisplayName("A logged in user named as a new user is logged out (as a remote user, whose level is now overridden)")
		void created() throws Exception {
			String cookie = logIn(USERNAME, PASSWORD);
			// Removed without the API: the session survives, as the one of a remote user unknown to the database
			TestWiring.get().core().transactions().run(dsl -> new UserRepository().remove(dsl, userId));
			Assertions.assertEquals(200, status("/auth/me", cookie));
			Answer created = admin.post("/users", object("username", USERNAME, "local", false, "level", 0));
			Assertions.assertEquals(201, created.status(), created.toString());
			assertEnded(cookie);
		}

		@Test
		@DisplayName("The sessions of the other users are kept")
		void otherUsersKept() throws Exception {
			createUser("bystander", PASSWORD, UiUser.LEVEL_READONLY, null);
			String bystander = logIn("bystander", PASSWORD);
			Assertions.assertEquals(200, admin.put("/users/" + userId, localUser(USERNAME, null, UiUser.LEVEL_READONLY)).status());
			Assertions.assertEquals(200, status("/auth/me", bystander));
		}

		@Test
		@DisplayName("A user changing their own password keeps the current session, the other ones end")
		void ownPassword() throws Exception {
			String current = logIn(USERNAME, PASSWORD);
			String other = logIn(USERNAME, PASSWORD);
			Answer changed = anonymous.send("POST", "/auth/me/password",
				object("currentPassword", PASSWORD, "newPassword", "Changedpassword3"), "Cookie", current);
			Assertions.assertEquals(204, changed.status(), changed.toString());
			Assertions.assertEquals(200, status("/auth/me", current), "The session changing the password ended");
			assertEnded(other);
		}

		@Test
		@DisplayName("A user changing an expired password while logging in ends the other sessions")
		void expiredPassword() throws Exception {
			String other = logIn(USERNAME, PASSWORD);
			Properties config = TestConfig.properties();
			config.setProperty("netshot.aaa.passwordpolicy.maxduration", "90");
			TestConfig.init(config);
			TestWiring.get().core().transactions().run(dsl -> {
				UserRepository users = new UserRepository();
				users.save(dsl, users.find(dsl, userId).withLastPasswordChangeDate(Instant.now().minus(365, ChronoUnit.DAYS)));
			});
			Answer renewed = anonymous.post("/auth/session",
				object("username", USERNAME, "password", PASSWORD, "newPassword", "Renewedpassword4"));
			Assertions.assertEquals(201, renewed.status(), renewed.toString());
			Assertions.assertEquals(200, status("/auth/me", sessionCookie(renewed)));
			assertEnded(other);
		}
	}

	@Nested
	@DisplayName("Through the cluster")
	class Cluster {

		@Test
		@DisplayName("The sessions of the users named by another member are ended")
		void revokedByMember() throws Exception {
			createUser("bystander", PASSWORD, UiUser.LEVEL_READONLY, null);
			String cookie = logIn(USERNAME, PASSWORD);
			String bystander = logIn("bystander", PASSWORD);
			ObjectNode message = peer.message("UserSessionsRevoked");
			message.putArray("usernames").add(USERNAME).add("unknown");
			peer.send(message);
			long deadline = System.currentTimeMillis() + 10_000;
			while (status("/auth/me", cookie) != 401) {
				Assertions.assertTrue(System.currentTimeMillis() < deadline, "The session wasn't ended");
				Thread.sleep(50);
			}
			assertEnded(cookie);
			Assertions.assertEquals(200, status("/auth/me", bystander), "The session of another user ended");
		}

		@Test
		@DisplayName("The other members are asked to end the sessions of a changed or deleted user")
		void revocationSent() throws Exception {
			long otherId = createUser("other", PASSWORD, UiUser.LEVEL_READONLY, null);
			Assertions.assertEquals(200, admin.put("/users/" + otherId, localUser("other2", null, UiUser.LEVEL_OPERATOR)).status());
			Assertions.assertEquals(204, admin.delete("/users/" + userId).status());
			Set<String> usernames = new HashSet<>();
			peer.await("UserSessionsRevoked", m -> {
				m.path("usernames").forEach(name -> usernames.add(textOf(name)));
				return usernames.containsAll(Set.of("other", "other2", USERNAME));
			});
		}
	}
}
