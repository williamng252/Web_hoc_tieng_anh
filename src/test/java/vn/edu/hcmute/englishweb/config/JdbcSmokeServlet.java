package vn.edu.hcmute.englishweb.config;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Runs only when added to an isolated Tomcat deployment for the DB-02 smoke test. */
@WebServlet("/jdbc-smoke")
public class JdbcSmokeServlet extends HttpServlet {
    private static final UUID LESSON_ID = UUID.fromString("20000000-0000-0000-0000-000000000001");

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws IOException, ServletException {
        try {
            String title = lessonTitle();
            List<Integer> positions = segmentPositions();
            if (!positions.equals(List.of(0, 1, 2))) {
                throw new IllegalStateException("Unexpected fixture segment positions");
            }
            verifyRollback(title, positions);
            response.setContentType("text/plain; charset=UTF-8");
            response.getWriter().println("JDBC fixture positions 0, 1, 2; UTC timestamp; rollback verified.");
        } catch (SQLException failure) {
            throw new ServletException(failure);
        }
    }

    private String lessonTitle() throws SQLException {
        String sql = "SELECT title, created_at FROM lessons WHERE id = ?";
        try (Connection connection = ConnectionFactory.open();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setObject(1, LESSON_ID);
            try (ResultSet rows = statement.executeQuery()) {
                if (!rows.next()) {
                    throw new IllegalStateException("Development lesson is missing");
                }
                if (!ZoneOffset.UTC.equals(rows.getObject("created_at", OffsetDateTime.class).getOffset())) {
                    throw new IllegalStateException("Expected UTC timestamp from JDBC");
                }
                return rows.getString("title");
            }
        }
    }

    private List<Integer> segmentPositions() throws SQLException {
        List<Integer> positions = new ArrayList<>();
        try (Connection connection = ConnectionFactory.open();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT position FROM listening_segments WHERE lesson_id = ? ORDER BY position")) {
            statement.setObject(1, LESSON_ID);
            try (ResultSet rows = statement.executeQuery()) {
                while (rows.next()) {
                    positions.add(rows.getInt("position"));
                }
            }
        }
        return positions;
    }

    private void verifyRollback(String title, List<Integer> positions) throws SQLException {
        try {
            Transactions.run(connection -> {
                try (PreparedStatement rename = connection.prepareStatement("UPDATE lessons SET title = ? WHERE id = ?")) {
                    rename.setString(1, title + " [rollback test]");
                    rename.setObject(2, LESSON_ID);
                    if (rename.executeUpdate() != 1) {
                        throw new IllegalStateException("Expected one lesson update");
                    }
                }
                try (PreparedStatement move = connection.prepareStatement(
                        "UPDATE listening_segments SET position = 0 WHERE lesson_id = ? AND position = 1")) {
                    move.setObject(1, LESSON_ID);
                    move.executeUpdate();
                }
                throw new IllegalStateException("Duplicate segment unexpectedly accepted");
            });
        } catch (SQLException failure) {
            if (!"23505".equals(failure.getSQLState())) {
                throw failure;
            }
        }
        if (!title.equals(lessonTitle()) || !positions.equals(segmentPositions())) {
            throw new IllegalStateException("Connection opened after rollback observed a partial write");
        }
    }
}
