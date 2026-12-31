package vn.edu.hcmute.englishweb.service;

import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.UUID;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.UserDB;

public final class UserService {
    public static final int MAX_NAME_LENGTH = 120;
    private final Transactions transactions;
    private final UserDB users = new UserDB();

    public UserService(DBUtil database) {
        transactions = new Transactions(database);
    }

    /** The caller must supply the ID from the authenticated session. */
    public Optional<ProfileView> getProfile(String sessionUserId) {
        return transactions.run(manager -> users.find(manager, sessionUserId).map(UserService::toView));
    }

    /** Only fullName is accepted; never merge a User populated from request parameters. */
    public Optional<ProfileView> updateFullName(String sessionUserId, String fullName) {
        String name = normalizeFullName(fullName);
        return transactions.run(manager -> {
            User user = manager.find(User.class, UUID.fromString(sessionUserId), LockModeType.PESSIMISTIC_WRITE);
            if (user == null) {
                return Optional.empty();
            }
            user.setFullName(name);
            // JPA dirty checking writes this managed entity when Transactions commits.
            return Optional.of(toView(user));
        });
    }

    static String normalizeFullName(String fullName) {
        // Check controls before trimming so a submitted newline/tab is not silently accepted.
        if (fullName == null || fullName.codePoints().anyMatch(Character::isISOControl)) {
            throw new IllegalArgumentException("Nhập họ tên từ 1 đến 120 ký tự, không chứa ký tự điều khiển.");
        }
        String name = fullName.strip();
        if (name.isBlank() || name.codePointCount(0, name.length()) > MAX_NAME_LENGTH) {
            throw new IllegalArgumentException("Nhập họ tên từ 1 đến 120 ký tự.");
        }
        return name;
    }

    private static ProfileView toView(User user) {
        return new ProfileView(user.getFullName(), user.getEmail(), user.getRole(), user.getCoins());
    }
}
