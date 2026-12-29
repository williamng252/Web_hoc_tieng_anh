package vn.edu.hcmute.englishweb.service;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;
import org.postgresql.util.PSQLException;
import vn.edu.hcmute.englishweb.business.Pet;
import vn.edu.hcmute.englishweb.business.StudyStreak;
import java.util.Map;
import vn.edu.hcmute.englishweb.business.User;
import vn.edu.hcmute.englishweb.data.DBUtil;
import vn.edu.hcmute.englishweb.data.RegistrationDB;
import vn.edu.hcmute.englishweb.data.UserDB;

public final class AuthService {
    public static final int MIN_PASSWORD_LENGTH = 15;
    public static final int MAX_PASSWORD_LENGTH = 128;
    private static final int MAX_NAME_LENGTH = 120;
    private static final int MAX_EMAIL_LENGTH = 254;
    private static final String EMAIL_EXISTS = "Email này đã được sử dụng.";
    private static final Pattern EMAIL = Pattern.compile(
            "^[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[A-Za-z0-9!#$%&'*+/=?^_`{|}~-]+)*@"
                    + "[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?"
                    + "(?:\\.[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)+$");

    private final Transactions transactions;
    private final UserDB users;

    private final RegistrationDB registration = new RegistrationDB();
    public AuthService(DBUtil database) {
        this.transactions = new Transactions(database);
        this.users = new UserDB();
    }
    public AuthService(DBUtil database, UserDB users) {
        this.transactions = new Transactions(database);
        this.users = users;
    }

    private static AuthenticatedUser toAuthenticatedUser(User user) {
        return new AuthenticatedUser(user.getId(), user.getFullName(), user.getEmail(), user.getRole());
    }

    private static Map<String, String> validate(String name, String email,
                                                String password, String confirmPassword) {
        Map<String, String> errors = new LinkedHashMap<>();
        if (name.isBlank() || name.codePointCount(0, name.length()) > MAX_NAME_LENGTH
                || name.codePoints().anyMatch(Character::isISOControl)) {
            errors.put("fullName", "Nhập họ tên hợp lệ, tối đa 120 ký tự.");
        }
        if (email.length() > MAX_EMAIL_LENGTH || !EMAIL.matcher(email).matches()
                || email.indexOf('@') > 64) {
            errors.put("email", "Nhập địa chỉ email hợp lệ.");
        }
        if (password == null || password.isBlank()
                || password.codePointCount(0, password.length()) < MIN_PASSWORD_LENGTH
                || password.codePointCount(0, password.length()) > MAX_PASSWORD_LENGTH) {
            errors.put("password", "Mật khẩu phải có từ 15 đến 128 ký tự.");
        }
        if (confirmPassword == null || confirmPassword.isEmpty()) {
            errors.put("confirmPassword", "Vui lòng xác nhận mật khẩu.");
        } else if (!confirmPassword.equals(password)) {
            errors.put("confirmPassword", "Mật khẩu xác nhận không khớp.");
        }
        return errors;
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

    /**
     * Map rỗng khi thành công; các khóa lỗi khớp tên trường trong form.
     */
    public Map<String, String> register(String fullName, String email,
                                        String password, String confirmPassword) {
        String name = fullName == null ? "" : fullName.strip();
        String normalizedEmail = email == null ? "" : email.strip().toLowerCase(Locale.ROOT);
        Map<String, String> errors = validate(name, normalizedEmail, password, confirmPassword);
        if (!errors.isEmpty()) {
            return Map.copyOf(errors);
        }

        // Băm ngoài transaction để không giữ kết nối DB khi xử lý Argon2.
        String hash = PasswordHasher.hash(password);
        try {
            return transactions.run(manager -> {
                if (users.findByEmail(manager, normalizedEmail).isPresent()) {
                    return Map.of("email", EMAIL_EXISTS);
                }
                User user = new User();
                user.setFullName(name);
                user.setEmail(normalizedEmail);
                user.setPasswordHash(hash);
                user.setRole("USER");
                user.setCoins(0);
                users.insert(manager, user);
                // Bảo đảm User đã được insert trước các khóa ngoại; vẫn chưa commit.
                manager.flush();

                Pet pet = new Pet();
                pet.setUserId(user.getId());
                pet.setName("Bee");
                pet.setLevel(1);
                pet.setXp(0);
                pet.setEvolutionStage(0);
                StudyStreak streak = new StudyStreak();
                streak.setUserId(user.getId());
                streak.setCurrentStreak(0);
                streak.setLongestStreak(0);
                streak.setShieldCount(0);
                streak.setDaysTowardNextShield(0);
                registration.insertInitialState(manager, pet, streak);
                return Map.<String, String>of();
            });
        } catch (RuntimeException failure) {
            // Hai request đồng thời có thể cùng vượt qua findByEmail.
            // Chỉ chuyển lỗi UNIQUE của email thành lỗi trường email.
            if (isDuplicateEmail(failure)) {
                return Map.of("email", EMAIL_EXISTS);
            }
            throw failure;
        }
    }
        private static boolean isDuplicateEmail(Throwable failure){
            for (Throwable cause = failure; cause != null; cause = cause.getCause()) {
                if (cause instanceof PSQLException sql
                        && "23505".equals(sql.getSQLState())
                        && sql.getServerErrorMessage() != null
                        && "users_email_ci_uq".equals(sql.getServerErrorMessage().getConstraint())) {
                    return true;
                }
            }
            return false;
        }
}
