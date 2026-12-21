
package com.icms.reports;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import com.icms.core.DBConnection;

public class DailyReportDAO {

    public DailyReport getDailyReport(LocalDate reportDate)
            throws SQLException {

        if (reportDate == null) {
            throw new IllegalArgumentException(
                "Please select a report date."
            );
        }

        String sql = """
            SELECT
                COUNT(*) AS transaction_count,

                COALESCE(SUM(amount_paid), 0.00)
                    AS total_sales,

                COALESCE(SUM(
                    CASE
                        WHEN payment_method = 'CASH'
                        THEN amount_paid
                        ELSE 0
                    END
                ), 0.00) AS cash_total,

                COALESCE(SUM(
                    CASE
                        WHEN payment_method = 'GCASH'
                        THEN amount_paid
                        ELSE 0
                    END
                ), 0.00) AS gcash_total,

                COALESCE(SUM(
                    CASE
                        WHEN payment_method = 'OTHER'
                        THEN amount_paid
                        ELSE 0
                    END
                ), 0.00) AS other_total

            FROM payments

            WHERE payment_date >= ?
              AND payment_date < ?
            """;

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setTimestamp(
                1,
                java.sql.Timestamp.valueOf(
                    reportDate.atStartOfDay()
                )
            );

            stmt.setTimestamp(
                2,
                java.sql.Timestamp.valueOf(
                    reportDate.plusDays(1).atStartOfDay()
                )
            );

            try (ResultSet rs = stmt.executeQuery()) {

                if (rs.next()) {

                    return new DailyReport(
                        reportDate,
                        rs.getInt("transaction_count"),
                        rs.getBigDecimal("total_sales"),
                        rs.getBigDecimal("cash_total"),
                        rs.getBigDecimal("gcash_total"),
                        rs.getBigDecimal("other_total")
                    );
                }
            }
        }

        return new DailyReport(
            reportDate,
            0,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO,
            BigDecimal.ZERO
        );
    }
}
