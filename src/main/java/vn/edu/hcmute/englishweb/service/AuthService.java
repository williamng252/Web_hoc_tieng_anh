package vn.edu.hcmute.englishweb.service;

import java.util.Locale;
import java.util.Optional;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.UserDB;

public final class AuthService {
    private final Transactions transactions;
    private final UserDB users;

    public AuthService(DBUtil database) {
        this.transactions = new Transactions(database);
        this.users = new UserDB();
    }

    public Optional<AuthenticatedUser> login(String email, String rawPassword) {
        if (email == null || email.isBlank() || rawPassword == null || rawPassword.isEmpty()) {
            return Optional.empty();
        }
        String normalizedEmail = email.strip().toLowerCase(Locale.ROOT);
        return transactions.run(manager -> users.findByEmail(manager, normalizedEmail)
                .filter(user -> PasswordHasher.verify(rawPassword, user.getPasswordHash()))
                .map(AuthService::toAuthenticatedUser));
    }

    private static AuthenticatedUser toAuthenticatedUser(User user) {
        return new AuthenticatedUser(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }
}
