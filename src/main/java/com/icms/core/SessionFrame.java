
package com.icms.core;

import java.awt.BorderLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.Duration;
import java.time.LocalDateTime;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

public class SessionFrame extends JFrame {

    private JComboBox<String> customerBox;
    private JComboBox<String> computerBox;
    private JLabel timerLabel;
    private JTable sessionTable;
    private DefaultTableModel tableModel;
    private Timer timer;

    private int activeSessionId = -1;
    private LocalDateTime startTime;

    public SessionFrame() {
        setTitle("ICMS - Session Management");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel main = new JPanel(new BorderLayout(10, 10));
        main.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel top = new JPanel(new GridLayout(2, 2, 10, 10));

        customerBox = new JComboBox<>();
        computerBox = new JComboBox<>();

        top.add(new JLabel("Select Customer:"));
        top.add(customerBox);
        top.add(new JLabel("Available Computer:"));
        top.add(computerBox);

        JButton startButton = new JButton("Start Session");
        JButton finishButton = new JButton("Finish Session");

        JPanel controls = new JPanel();
        controls.add(startButton);
        controls.add(finishButton);

        timerLabel = new JLabel("Elapsed Time: 00:00:00");
        timerLabel.setFont(new Font("Arial", Font.BOLD, 22));

        tableModel = new DefaultTableModel(
            new String[]{"Session ID", "Customer ID", "Computer ID",
                         "Start Time", "Status"}, 0
        );

        sessionTable = new JTable(tableModel);

        JPanel center = new JPanel(new BorderLayout(10, 10));
        center.add(timerLabel, BorderLayout.NORTH);
        center.add(new JScrollPane(sessionTable), BorderLayout.CENTER);

        main.add(top, BorderLayout.NORTH);
        main.add(center, BorderLayout.CENTER);
        main.add(controls, BorderLayout.SOUTH);

        add(main);

        startButton.addActionListener(e -> startSession());
        finishButton.addActionListener(e -> finishSession());

        timer = new Timer(1000, e -> updateTimer());

        loadCustomers();
        loadAvailableComputers();
        loadSessions();
    }

    private void loadCustomers() {
        customerBox.removeAllItems();

        String sql = "SELECT customer_id, full_name FROM customers";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                customerBox.addItem(
                    rs.getInt("customer_id") + " - " +
                    rs.getString("full_name")
                );
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void loadAvailableComputers() {
        computerBox.removeAllItems();

        String sql = "SELECT computer_id, computer_name " +
                     "FROM computers WHERE status = 'AVAILABLE'";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                computerBox.addItem(
                    rs.getInt("computer_id") + " - " +
                    rs.getString("computer_name")
                );
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void startSession() {

        if (customerBox.getSelectedItem() == null ||
            computerBox.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this,
                "Please select a customer and computer.");
            return;
        }

        int customerId = Integer.parseInt(
            customerBox.getSelectedItem().toString().split(" - ")[0]);

        int computerId = Integer.parseInt(
            computerBox.getSelectedItem().toString().split(" - ")[0]);

        String insertSession =
            "INSERT INTO sessions " +
            "(customer_id, computer_id, start_time, hourly_rate, status) " +
            "VALUES (?, ?, NOW(), 15.00, 'ACTIVE')";

        String updateComputer =
            "UPDATE computers SET status = 'IN_USE' " +
            "WHERE computer_id = ? AND status = 'AVAILABLE'";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps =
                         con.prepareStatement(updateComputer)) {
                    ps.setInt(1, computerId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Computer is no longer available.");
                    }
                }

                try (PreparedStatement ps = con.prepareStatement(
                        insertSession, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, customerId);
                    ps.setInt(2, computerId);
                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {
                        if (keys.next()) {
                            activeSessionId = keys.getInt(1);
                        } else {
                            throw new SQLException(
                                "Could not retrieve session ID.");
                        }
                    }
                }

                con.commit();

                startTime = LocalDateTime.now();
                timer.start();

                loadAvailableComputers();
                loadSessions();

                JOptionPane.showMessageDialog(this,
                    "Session started successfully!");

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void updateTimer() {
        if (startTime == null) return;

        long seconds = Duration.between(
            startTime, LocalDateTime.now()).getSeconds();

        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainingSeconds = seconds % 60;

        timerLabel.setText(String.format(
            "Elapsed Time: %02d:%02d:%02d",
            hours, minutes, remainingSeconds));
    }

    private void finishSession() {

        int row = sessionTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                "Please select a session from the table.");
            return;
        }

        int sessionId = (int) tableModel.getValueAt(row, 0);

        String sql =
            "UPDATE sessions SET " +
            "end_time = NOW(), " +
            "duration_minutes = TIMESTAMPDIFF(MINUTE, start_time, NOW()), " +
            "amount_due = ROUND(" +
            "TIMESTAMPDIFF(SECOND, start_time, NOW()) / 3600.0 " +
            "* hourly_rate, 2), " +
            "status = 'COMPLETED' " +
            "WHERE session_id = ? AND status = 'ACTIVE'";

        String updateComputer =
            "UPDATE computers SET status = 'AVAILABLE' " +
            "WHERE computer_id = (SELECT computer_id FROM sessions " +
            "WHERE session_id = ?)";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {
                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, sessionId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                            "Session is not active.");
                    }
                }

                try (PreparedStatement ps =
                         con.prepareStatement(updateComputer)) {
                    ps.setInt(1, sessionId);
                    ps.executeUpdate();
                }

                con.commit();

                if (sessionId == activeSessionId) {
                    timer.stop();
                    activeSessionId = -1;
                    startTime = null;
                    timerLabel.setText("Elapsed Time: 00:00:00");
                }

                loadAvailableComputers();
                loadSessions();

                JOptionPane.showMessageDialog(this,
                    "Session completed successfully!");

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void loadSessions() {
        tableModel.setRowCount(0);

        String sql =
            "SELECT session_id, customer_id, computer_id, " +
            "start_time, status FROM sessions ORDER BY session_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                tableModel.addRow(new Object[]{
                    rs.getInt("session_id"),
                    rs.getInt("customer_id"),
                    rs.getInt("computer_id"),
                    rs.getTimestamp("start_time"),
                    rs.getString("status")
                });
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    private void showError(Exception e) {
        JOptionPane.showMessageDialog(this,
            e.getMessage(), "Database Error",
            JOptionPane.ERROR_MESSAGE);
    }
}
