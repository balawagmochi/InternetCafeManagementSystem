
package com.icms.sessions;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.icms.computers.Computer;
import com.icms.core.DBConnection;

public class SessionDAO {

    private static final BigDecimal HOURLY_RATE =
            new BigDecimal("15.00");

    // GET AVAILABLE COMPUTERS
    public List<Computer> getAvailableComputers() {

        List<Computer> computers = new ArrayList<>();

        String sql = "SELECT computer_id, computer_name, "
                + "specifications, status FROM computers "
                + "WHERE status = 'AVAILABLE' "
                + "ORDER BY computer_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                computers.add(new Computer(
                        rs.getInt("computer_id"),
                        rs.getString("computer_name"),
                        rs.getString("specifications"),
                        rs.getString("status")
                ));
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error retrieving available computers: "
                    + e.getMessage()
            );
        }

        return computers;
    }

    // START SESSION
    public boolean startSession(int customerId, int computerId) {

        String checkSql =
                "SELECT status FROM computers "
                + "WHERE computer_id = ? FOR UPDATE";

        String updateComputerSql =
                "UPDATE computers SET status = 'IN_USE' "
                + "WHERE computer_id = ? AND status = 'AVAILABLE'";

        String insertSessionSql =
                "INSERT INTO sessions "
                + "(customer_id, computer_id, start_time, "
                + "hourly_rate, amount_due, status) "
                + "VALUES (?, ?, NOW(), ?, 0.00, 'ACTIVE')";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                // Verify computer availability
                try (PreparedStatement check =
                             conn.prepareStatement(checkSql)) {

                    check.setInt(1, computerId);

                    try (ResultSet rs = check.executeQuery()) {

                        if (!rs.next()
                                || !"AVAILABLE".equals(
                                        rs.getString("status"))) {

                            conn.rollback();
                            return false;
                        }
                    }
                }

                // Reserve computer
                try (PreparedStatement update =
                             conn.prepareStatement(updateComputerSql)) {

                    update.setInt(1, computerId);

                    if (update.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                // Create session record
                try (PreparedStatement insert =
                             conn.prepareStatement(insertSessionSql)) {

                    insert.setInt(1, customerId);
                    insert.setInt(2, computerId);
                    insert.setBigDecimal(3, HOURLY_RATE);

                    insert.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error starting session: " + e.getMessage()
            );
            return false;
        }
    }

    // GET ALL ACTIVE SESSIONS
    public List<Session> getActiveSessions() {

        List<Session> sessions = new ArrayList<>();

        String sql =
                "SELECT s.*, c.full_name, "
                + "pc.computer_name "
                + "FROM sessions s "
                + "JOIN customers c "
                + "ON s.customer_id = c.customer_id "
                + "JOIN computers pc "
                + "ON s.computer_id = pc.computer_id "
                + "WHERE s.status = 'ACTIVE' "
                + "ORDER BY s.start_time ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Timestamp start = rs.getTimestamp("start_time");
                Timestamp end = rs.getTimestamp("end_time");

                Session session = new Session(
                        rs.getInt("session_id"),
                        rs.getInt("customer_id"),
                        rs.getInt("computer_id"),
                        start.toLocalDateTime(),
                        end == null ? null : end.toLocalDateTime(),
                        rs.getInt("duration_minutes"),
                        rs.getBigDecimal("hourly_rate"),
                        rs.getBigDecimal("amount_due"),
                        rs.getString("status")
                );

                session.setCustomerName(
                        rs.getString("full_name")
                );

                session.setComputerName(
                        rs.getString("computer_name")
                );

                sessions.add(session);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error retrieving active sessions: "
                    + e.getMessage()
            );
        }

        return sessions;
    }

    // END SESSION
    public boolean endSession(int sessionId) {
        return finishSession(sessionId, false);
    }

    // CANCEL SESSION
    public boolean cancelSession(int sessionId) {
        return finishSession(sessionId, true);
    }

    // COMPLETE OR CANCEL SESSION
    private boolean finishSession(
            int sessionId, boolean cancelled) {

        String findSql =
                "SELECT computer_id, start_time, hourly_rate, status "
                + "FROM sessions WHERE session_id = ? FOR UPDATE";

        String updateSessionSql =
                "UPDATE sessions SET end_time = ?, "
                + "duration_minutes = ?, amount_due = ?, status = ? "
                + "WHERE session_id = ? AND status = 'ACTIVE'";

        String updateComputerSql =
                "UPDATE computers SET status = 'AVAILABLE' "
                + "WHERE computer_id = ? AND status = 'IN_USE'";

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {

                int computerId;
                LocalDateTime startTime;
                BigDecimal hourlyRate;

                // Get session details
                try (PreparedStatement find =
                             conn.prepareStatement(findSql)) {

                    find.setInt(1, sessionId);

                    try (ResultSet rs = find.executeQuery()) {

                        if (!rs.next()
                                || !"ACTIVE".equals(
                                        rs.getString("status"))) {

                            conn.rollback();
                            return false;
                        }

                        computerId = rs.getInt("computer_id");

                        startTime = rs.getTimestamp("start_time")
                                .toLocalDateTime();

                        hourlyRate = rs.getBigDecimal("hourly_rate");
                    }
                }

                LocalDateTime endTime = LocalDateTime.now();

                long elapsedSeconds = Math.max(
                        0,
                        Duration.between(
                                startTime, endTime
                        ).getSeconds()
                );

                // Charge per started minute
                int durationMinutes =
                        (int) Math.ceil(elapsedSeconds / 60.0);

                BigDecimal amountDue;

                if (cancelled) {
                    amountDue = BigDecimal.ZERO.setScale(2);
                } else {
                    amountDue = hourlyRate
                            .multiply(BigDecimal.valueOf(durationMinutes))
                            .divide(
                                    BigDecimal.valueOf(60),
                                    2,
                                    RoundingMode.HALF_UP
                            );
                }

                String newStatus =
                        cancelled ? "CANCELLED" : "COMPLETED";

                // Save finished session
                try (PreparedStatement update =
                             conn.prepareStatement(updateSessionSql)) {

                    update.setTimestamp(
                            1, Timestamp.valueOf(endTime)
                    );

                    update.setInt(2, durationMinutes);
                    update.setBigDecimal(3, amountDue);
                    update.setString(4, newStatus);
                    update.setInt(5, sessionId);

                    if (update.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                // Release the computer
                try (PreparedStatement update =
                             conn.prepareStatement(updateComputerSql)) {

                    update.setInt(1, computerId);

                    if (update.executeUpdate() != 1) {
                        conn.rollback();
                        return false;
                    }
                }

                conn.commit();
                return true;

            } catch (SQLException e) {
                conn.rollback();
                throw e;

            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error finishing session: " + e.getMessage()
            );
            return false;
        }
    }
}
