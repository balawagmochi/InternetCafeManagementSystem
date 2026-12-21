
package com.icms.billing;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.icms.core.DBConnection;

public class BillingDAO {

    // Retrieve all completed sessions with their payment information.
    public List<Billing> getCompletedBills() throws SQLException {

        List<Billing> bills = new ArrayList<>();

        String sql = """
            SELECT
                s.session_id,
                cu.full_name AS customer_name,
                c.computer_name,
                s.start_time,
                s.end_time,
                s.duration_minutes,
                s.hourly_rate,
                s.amount_due,
                COALESCE(p.total_paid, 0.00) AS amount_paid
            FROM sessions s
            INNER JOIN customers cu
                ON s.customer_id = cu.customer_id
            INNER JOIN computers c
                ON s.computer_id = c.computer_id
            LEFT JOIN (
                SELECT session_id, SUM(amount_paid) AS total_paid
                FROM payments
                GROUP BY session_id
            ) p ON s.session_id = p.session_id
            WHERE s.status = 'COMPLETED'
            ORDER BY s.end_time DESC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                BigDecimal amountDue = rs.getBigDecimal("amount_due");
                BigDecimal amountPaid = rs.getBigDecimal("amount_paid");

                BigDecimal balance = amountDue.subtract(amountPaid);

                if (balance.compareTo(BigDecimal.ZERO) < 0) {
                    balance = BigDecimal.ZERO;
                }

                String paymentStatus;

                if (amountPaid.compareTo(amountDue) >= 0) {
                    paymentStatus = "PAID";
                } else if (amountPaid.compareTo(BigDecimal.ZERO) > 0) {
                    paymentStatus = "PARTIAL";
                } else {
                    paymentStatus = "UNPAID";
                }

                Timestamp startTimestamp = rs.getTimestamp("start_time");
                Timestamp endTimestamp = rs.getTimestamp("end_time");

                LocalDateTime startTime =
                    startTimestamp != null
                    ? startTimestamp.toLocalDateTime() : null;

                LocalDateTime endTime =
                    endTimestamp != null
                    ? endTimestamp.toLocalDateTime() : null;

                Billing bill = new Billing(
                    rs.getInt("session_id"),
                    rs.getString("customer_name"),
                    rs.getString("computer_name"),
                    startTime,
                    endTime,
                    rs.getInt("duration_minutes"),
                    rs.getBigDecimal("hourly_rate"),
                    amountDue,
                    amountPaid,
                    balance,
                    paymentStatus
                );

                bills.add(bill);
            }
        }

        return bills;
    }

    // Record a full or partial payment.
    public boolean recordPayment(
            int sessionId,
            BigDecimal amount,
            String paymentMethod,
            Integer receivedBy) throws SQLException {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                "Payment amount must be greater than zero."
            );
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                "Please select a payment method."
            );
        }

        String method = paymentMethod.trim().toUpperCase(Locale.ROOT);

        if (!method.equals("CASH")
                && !method.equals("GCASH")
                && !method.equals("OTHER")) {
            throw new IllegalArgumentException(
                "Invalid payment method."
            );
        }

        try (Connection conn = DBConnection.getConnection()) {

            conn.setAutoCommit(false);

            try {
                BigDecimal amountDue;
                String sessionStatus;

                // Lock the session row to prevent simultaneous
                // payments from exceeding the remaining balance.
                String sessionSql = """
                    SELECT amount_due, status
                    FROM sessions
                    WHERE session_id = ?
                    FOR UPDATE
                    """;

                try (PreparedStatement stmt =
                         conn.prepareStatement(sessionSql)) {

                    stmt.setInt(1, sessionId);

                    try (ResultSet rs = stmt.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                "Session not found."
                            );
                        }

                        amountDue = rs.getBigDecimal("amount_due");
                        sessionStatus = rs.getString("status");
                    }
                }

                if (!"COMPLETED".equals(sessionStatus)) {
                    throw new SQLException(
                        "Only completed sessions can receive payments."
                    );
                }

                // Calculate the total amount already paid.
                String paidSql = """
                    SELECT COALESCE(SUM(amount_paid), 0.00)
                    FROM payments
                    WHERE session_id = ?
                    """;

                BigDecimal amountPaid;

                try (PreparedStatement stmt =
                         conn.prepareStatement(paidSql)) {

                    stmt.setInt(1, sessionId);

                    try (ResultSet rs = stmt.executeQuery()) {
                        rs.next();
                        amountPaid = rs.getBigDecimal(1);
                    }
                }

                BigDecimal remainingBalance =
                    amountDue.subtract(amountPaid);

                if (remainingBalance.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new SQLException(
                        "This bill has already been fully paid."
                    );
                }

                if (amount.compareTo(remainingBalance) > 0) {
                    throw new SQLException(
                        "Payment exceeds the remaining balance of ₱"
                        + remainingBalance.toPlainString()
                    );
                }

                // Insert the payment.
                String insertSql = """
                    INSERT INTO payments
                        (session_id, amount_paid, payment_method, received_by)
                    VALUES (?, ?, ?, ?)
                    """;

                try (PreparedStatement stmt =
                         conn.prepareStatement(insertSql)) {

                    stmt.setInt(1, sessionId);
                    stmt.setBigDecimal(2, amount);
                    stmt.setString(3, method);

                    if (receivedBy == null) {
                        stmt.setNull(4, Types.INTEGER);
                    } else {
                        stmt.setInt(4, receivedBy);
                    }

                    stmt.executeUpdate();
                }

                conn.commit();
                return true;

            } catch (SQLException | RuntimeException e) {

                conn.rollback();
                throw e;

            }
        }
    }
}
