package vn.edu.hcmute.englishweb.auth;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

/** Removes only the randomly named disposable accounts created by auth02-integration.py. */
public final class Auth02Cleanup {
    public static void main(String[] emails) throws Exception {
        if (emails.length != 2) {
            throw new IllegalArgumentException("Exactly two test emails are required");
        }
        for (String email : emails) {
            if (!email.matches("auth02-integration-[0-9a-f]{12}-[01]@example\\.test")) {
                throw new IllegalArgumentException("Not an AUTH02 integration test email");
            }
        }
        try (Connection connection = DriverManager.getConnection(System.getenv("DB_URL"),
                System.getenv("DB_USER"), System.getenv("DB_PASSWORD"))) {
            connection.setAutoCommit(false);
            try {
                for (String email : emails) {
                    for (String table : new String[]{"pets", "study_streaks"}) {
                        try (PreparedStatement statement = connection.prepareStatement("delete from " + table
                                + " where user_id in (select id from users where email = ?)")) {
                            statement.setString(1, email);
                            statement.executeUpdate();
                        }
                    }
                    try (PreparedStatement statement = connection.prepareStatement("delete from users where email = ?")) {
                        statement.setString(1, email);
                        if (statement.executeUpdate() != 1) {
                            throw new IllegalStateException("Unexpected test user count");
                        }
                    }
                }
                connection.commit();
                System.out.println("Removed exactly two AUTH02 test users and their pet/streak states");
            } catch (Exception failure) {
                connection.rollback();
                throw failure;
            }
        }
    }
}
