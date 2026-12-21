
package com.icms.billing;

import com.icms.core.DBConnection;
import java.sql.*;
import java.math.BigDecimal;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class PaymentStatusFrame extends JFrame {

    private DefaultTableModel tableModel;

    public PaymentStatusFrame() {

        setTitle("Internet Cafe - Payment Status");
        setSize(850, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {
            "Session ID",
            "Customer",
            "Total Bill",
            "Amount Paid",
            "Remaining Balance",
            "Payment Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        JTable statusTable = new JTable(tableModel);
        statusTable.setRowHeight(25);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadPaymentStatus());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(new JScrollPane(statusTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadPaymentStatus();
    }

    private void loadPaymentStatus() {

        tableModel.setRowCount(0);

        String sql = """
            SELECT s.session_id,
                   c.full_name,
                   s.amount_due,
                   COALESCE(SUM(p.amount_paid), 0) AS total_paid
            FROM sessions s
            JOIN customers c ON s.customer_id = c.customer_id
            LEFT JOIN payments p ON s.session_id = p.session_id
            WHERE s.status = 'COMPLETED'
            GROUP BY s.session_id, c.full_name, s.amount_due
            ORDER BY s.session_id DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                BigDecimal amountDue = result.getBigDecimal("amount_due");
                BigDecimal amountPaid = result.getBigDecimal("total_paid");
                BigDecimal remaining = amountDue.subtract(amountPaid);

                String status;

                if (amountPaid.compareTo(BigDecimal.ZERO) == 0) {
                    status = "UNPAID";
                } else if (amountPaid.compareTo(amountDue) >= 0) {
                    status = "PAID";
                } else {
                    status = "PARTIAL";
                }

                Object[] row = {
                    result.getInt("session_id"),
                    result.getString("full_name"),
                    "₱" + amountDue,
                    "₱" + amountPaid,
                    "₱" + remaining,
                    status
                };

                tableModel.addRow(row);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load payment status: " + e.getMessage());
        }
    }
}
