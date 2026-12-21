
package com.icms.billing;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.icms.core.DBConnection;

public class PaymentHistoryDAO {

    public List<PaymentTransaction> getAllTransactions()
            throws SQLException {

        List<PaymentTransaction> transactions = new ArrayList<>();

        String sql = """
            SELECT
                p.payment_id,
                p.session_id,
                c.full_name AS customer_name,
                p.amount_paid,
                p.payment_method,
                p.payment_date,
                COALESCE(u.full_name, 'N/A') AS received_by
            FROM payments p
            INNER JOIN sessions s
                ON p.session_id = s.session_id
            INNER JOIN customers c
                ON s.customer_id = c.customer_id
            LEFT JOIN users u
                ON p.received_by = u.user_id
            ORDER BY p.payment_date DESC, p.payment_id DESC
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {

                Timestamp timestamp = rs.getTimestamp("payment_date");

                LocalDateTime paymentDate =
                    timestamp != null
                    ? timestamp.toLocalDateTime()
                    : null;

                PaymentTransaction transaction =
                    new PaymentTransaction(
                        rs.getInt("payment_id"),
                        rs.getInt("session_id"),
                        rs.getString("customer_name"),
                        rs.getBigDecimal("amount_paid"),
                        rs.getString("payment_method"),
                        paymentDate,
                        rs.getString("received_by")
                    );

                transactions.add(transaction);
            }
        }

        return transactions;
    }
}
