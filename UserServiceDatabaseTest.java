package vn.edu.hcmute.englishweb.service;

import static org.junit.jupiter.api.Assertions.*;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.DBUtil;

/** Opt-in acceptance test against an existing local PostgreSQL schema; removes only its own fixtures. */
@EnabledIfEnvironmentVariable(named = "PROFILE_DB_TESTS", matches = "true")
class UserServiceDatabaseTest {
    @Test
    void onlyNameChangesAndItSurvivesReopeningTheDatabaseFactory() {
        String firstId = UUID.randomUUID().toString();
        String otherId = UUID.randomUUID().toString();
        try {
            try (DBUtil database = DBUtil.start()) {
                new Transactions(database).run(manager -> {
                    manager.persist(user(firstId, "First", "profile-first-" + firstId + "@example.test"));
                    manager.persist(user(otherId, "Other", "profile-other-" + otherId + "@example.test"));
                    return null;
                });
                UserService service = new UserService(database);
                assertEquals("First", service.getProfile(firstId).orElseThrow().getFullName());
                assertEquals("Nguyễn Quân", service.updateFullName(firstId, " Nguyễn Quân ").orElseThrow().getFullName());
                assertThrows(IllegalArgumentException.class, () -> service.updateFullName(firstId, " "));
                assertTrue(service.getProfile(UUID.randomUUID().toString()).isEmpty());
                assertTrue(service.updateFullName(UUID.randomUUID().toString(), "Missing").isEmpty());
            }
            try (DBUtil reopened = DBUtil.start()) {
                UserService service = new UserService(reopened);
                assertEquals("Nguyễn Quân", service.getProfile(firstId).orElseThrow().getFullName());
                assertEquals("Other", service.getProfile(otherId).orElseThrow().getFullName());
                new Transactions(reopened).run(manager -> {
                    User stored = manager.find(User.class, UUID.fromString(firstId));
                    assertEquals("profile-first-" + firstId + "@example.test", stored.getEmail());
                    assertEquals("USER", stored.getRole());
                    assertEquals(7, stored.getCoins());
                    assertEquals("PROFILE_TEST_HASH", stored.getPasswordHash());
                    return null;
                });
            }
        } finally {
            try (DBUtil cleanup = DBUtil.start()) {
                new Transactions(cleanup).run(manager -> {
                    for (String id : new String[] {firstId, otherId}) {
                        User fixture = manager.find(User.class, UUID.fromString(id));
                        if (fixture != null) manager.remove(fixture);
                    }
                    return null;
                });
            }
        }
    }

    private static User user(String id, String name, String email) {
        User user = new User();
        user.setId(id);
        user.setFullName(name);
        user.setEmail(email);
        user.setPasswordHash("PROFILE_TEST_HASH");
        user.setCoins(7);
        return user;
    }
}
