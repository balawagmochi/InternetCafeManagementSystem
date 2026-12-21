package com.icms.billing;

import com.icms.core.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

public class TransactionHistoryFrame extends JFrame {

    private JTable transactionTable;
    private DefaultTableModel tableModel;

    public TransactionHistoryFrame() {

        setTitle("Internet Cafe - Transaction History");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {
            "Payment ID",
            "Session ID",
            "Customer",
            "Computer",
            "Amount Paid",
            "Payment Method",
            "Payment Date"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(transactionTable);

        JButton refreshButton = new JButton("Refresh");

        refreshButton.addActionListener(e -> loadTransactions());

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(refreshButton);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadTransactions();
    }

    private void loadTransactions() {

        tableModel.setRowCount(0);

        String sql = """
            SELECT p.payment_id,
                   p.session_id,
                   c.full_name,
                   co.computer_name,
                   p.amount_paid,
                   p.payment_method,
                   p.payment_date
            FROM payments p
            JOIN sessions s ON p.session_id = s.session_id
            JOIN customers c ON s.customer_id = c.customer_id
            JOIN computers co ON s.computer_id = co.computer_id
            ORDER BY p.payment_date DESC
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                Object[] row = {
                    result.getInt("payment_id"),
                    result.getInt("session_id"),
                    result.getString("full_name"),
                    result.getString("computer_name"),
                    "₱" + result.getBigDecimal("amount_paid"),
                    result.getString("payment_method"),
                    result.getTimestamp("payment_date")
                };

                tableModel.addRow(row);
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load transactions: " + e.getMessage());
        }
    }
}