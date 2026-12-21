
package com.icms.billing;

import com.icms.core.DBConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.math.BigDecimal;
import javax.swing.*;
import java.awt.*;

public class BillingFrame extends JFrame {

    private JTextField paymentField;

    public BillingFrame() {

        setTitle("Internet Cafe - Billing");
        setSize(650, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(9, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JComboBox<String> sessionComboBox = new JComboBox<>();
        JTextField computerField = new JTextField();
        JTextField durationField = new JTextField();
        JTextField amountField = new JTextField();
        paymentField = new JTextField();

        JComboBox<String> paymentMethodComboBox =
                new JComboBox<>(new String[]{"CASH", "GCASH", "OTHER"});

        amountField.setEditable(false);
        computerField.setEditable(false);

        panel.add(new JLabel("Select Session:"));
        panel.add(sessionComboBox);

        panel.add(new JLabel("Computer:"));
        panel.add(computerField);

        panel.add(new JLabel("Duration (minutes):"));
        panel.add(durationField);

        panel.add(new JLabel("Total Bill:"));
        panel.add(amountField);

        panel.add(new JLabel("Amount Paid:"));
        panel.add(paymentField);

        panel.add(new JLabel("Payment Method:"));
        panel.add(paymentMethodComboBox);

        JButton recordPaymentButton = new JButton("Record Payment");
        panel.add(recordPaymentButton);

        JButton calculateButton = new JButton("Calculate Bill");
        panel.add(calculateButton);

        JButton historyButton = new JButton("Transaction History");
        panel.add(historyButton);

        JButton reportButton = new JButton("Daily Sales Report");
        panel.add(reportButton);

        JButton statusButton = new JButton("Payment Status");
        panel.add(statusButton);

        calculateButton.addActionListener(e -> {
            try {
                int minutes = Integer.parseInt(durationField.getText());

                if (minutes <= 0) {
                    JOptionPane.showMessageDialog(this,
                            "Duration must be greater than zero.");
                    return;
                }

                BillingService service = new BillingService();
                amountField.setText(
                        "₱" + service.calculateCharge(minutes)
                );

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this,
                        "Please enter a valid duration.");
            }
        });

        recordPaymentButton.addActionListener(e -> {
            String selectedSession =
                    (String) sessionComboBox.getSelectedItem();

            String amountPaid = paymentField.getText();

            String paymentMethod =
                    (String) paymentMethodComboBox.getSelectedItem();

            recordPayment(selectedSession, amountPaid, paymentMethod);
        });

        historyButton.addActionListener(e ->
                new TransactionHistoryFrame().setVisible(true));

        reportButton.addActionListener(e ->
                new DailySalesReportFrame().setVisible(true));

        statusButton.addActionListener(e ->
                new PaymentStatusFrame().setVisible(true));

        sessionComboBox.addActionListener(e -> {
            String selectedSession =
                    (String) sessionComboBox.getSelectedItem();

            if (selectedSession != null) {
                loadSessionDetails(selectedSession,
                        computerField, durationField, amountField);
            }
        });

        add(panel);
        loadSessions(sessionComboBox);
    }

    private void loadSessions(JComboBox<String> sessionComboBox) {

        String sql = """
            SELECT s.session_id, c.full_name, co.computer_name
            FROM sessions s
            JOIN customers c ON s.customer_id = c.customer_id
            JOIN computers co ON s.computer_id = co.computer_id
            WHERE s.status = 'COMPLETED'
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                String session = "Session #" + result.getInt("session_id")
                        + " - " + result.getString("full_name")
                        + " - " + result.getString("computer_name");

                sessionComboBox.addItem(session);
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load sessions: " + e.getMessage());
        }
    }

    private void loadSessionDetails(String selectedSession,
                                    JTextField computerField,
                                    JTextField durationField,
                                    JTextField amountField) {

        int sessionId = Integer.parseInt(
                selectedSession.split(" - ")[0].replace("Session #", "")
        );

        String sql = """
            SELECT computer_name, duration_minutes, amount_due
            FROM sessions
            JOIN computers USING (computer_id)
            WHERE session_id = ?
            """;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, sessionId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    computerField.setText(result.getString("computer_name"));
                    durationField.setText(
                            String.valueOf(result.getInt("duration_minutes"))
                    );
                    amountField.setText(
                            "₱" + result.getBigDecimal("amount_due")
                    );
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Unable to load session details: " + e.getMessage());
        }
    }

    private void recordPayment(String selectedSession,
                               String amountPaid,
                               String paymentMethod) {

        if (selectedSession == null || amountPaid.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Please select a session and enter the amount paid.");
            return;
        }

        try {
            int sessionId = Integer.parseInt(
                    selectedSession.split(" - ")[0].replace("Session #", "")
            );

            BigDecimal payment = new BigDecimal(amountPaid);

            if (payment.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this,
                        "Payment must be greater than zero.");
                return;
            }

            try (Connection connection = DBConnection.getConnection()) {

                connection.setAutoCommit(false);

                try {
                    String checkSql = """
                        SELECT amount_due,
                        (SELECT COALESCE(SUM(amount_paid), 0)
                         FROM payments
                         WHERE session_id = sessions.session_id) AS total_paid
                        FROM sessions
                        WHERE session_id = ?
                        FOR UPDATE
                        """;

                    BigDecimal amountDue;
                    BigDecimal totalPaid;

                    try (PreparedStatement checkStatement =
                            connection.prepareStatement(checkSql)) {

                        checkStatement.setInt(1, sessionId);

                        try (ResultSet result =
                                checkStatement.executeQuery()) {

                            if (!result.next()) {
                                throw new SQLException("Session not found.");
                            }

                            amountDue = result.getBigDecimal("amount_due");
                            totalPaid = result.getBigDecimal("total_paid");
                        }
                    }

                    BigDecimal remaining = amountDue.subtract(totalPaid);

                    if (amountDue.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new SQLException(
                                "The session has no valid bill amount yet.");
                    }

                    if (payment.compareTo(remaining) > 0) {
                        throw new SQLException(
                                "Payment exceeds remaining balance: ₱"
                                + remaining);
                    }

                    String insertSql = """
                        INSERT INTO payments
                        (session_id, amount_paid, payment_method)
                        VALUES (?, ?, ?)
                        """;

                    try (PreparedStatement statement =
                            connection.prepareStatement(insertSql)) {

                        statement.setInt(1, sessionId);
                        statement.setBigDecimal(2, payment);
                        statement.setString(3, paymentMethod);

                        statement.executeUpdate();
                    }

                    connection.commit();

                    JOptionPane.showMessageDialog(this,
                            "Payment recorded successfully!");

                    paymentField.setText("");

                } catch (SQLException e) {
                    connection.rollback();
                    throw e;
                } finally {
                    connection.setAutoCommit(true);
                }
            }

        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid payment amount.");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                    "Payment error: " + e.getMessage());
        }
    }
}
