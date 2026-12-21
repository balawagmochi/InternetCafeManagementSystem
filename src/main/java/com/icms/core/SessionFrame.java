
package com.icms.core;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.*;
import javax.swing.border.*;
import javax.swing.table.*;

public class SessionFrame extends JFrame {

    // COLORS
    private final Color NAVY = new Color(24, 39, 62);
    private final Color BLUE = new Color(49, 105, 210);
    private final Color BLUE_LIGHT = new Color(235, 242, 255);
    private final Color BACKGROUND = new Color(245, 247, 251);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color MUTED = new Color(130, 140, 155);
    private final Color GREEN = new Color(22, 163, 74);
    private final Color RED = new Color(220, 65, 65);
    private final Color WHITE = Color.WHITE;
    private final Color BORDER = new Color(229, 233, 240);

    private final Font FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private final Font BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private final DateTimeFormatter dateFormat =
            DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

    // COMPONENTS
    private JComboBox<String> customerBox;
    private JComboBox<String> computerBox;

    private JLabel timerLabel;
    private JLabel timerStatusLabel;

    private JButton startButton;
    private JButton finishButton;

    private JTable sessionTable;
    private DefaultTableModel tableModel;

    private Timer timer;

    private final double HOURLY_RATE = 15.00;

    // CONSTRUCTOR
    public SessionFrame() {

        setTitle("ICMS | Session Management");
        setSize(1150, 730);
        setMinimumSize(new Dimension(950, 620));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        getContentPane().setBackground(BACKGROUND);
        setLayout(new BorderLayout());

        createHeader();
        createMainContent();

        loadCustomers();
        loadAvailableComputers();
        loadSessions();

        timer = new Timer(1000, e -> updateTimer());
        timer.start();

        updateTimer();
    }

    // HEADER
    private void createHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(WHITE);
        header.setBorder(
                new CompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 0, 1, 0, BORDER),
                        new EmptyBorder(22, 30, 22, 30)
                )
        );

        JLabel title = new JLabel("Session Management");
        title.setFont(new Font("Segoe UI", Font.BOLD, 25));
        title.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Manage customer sessions and monitor computer usage."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(MUTED);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JLabel moduleLabel = new JLabel("SESSION MODULE");
        moduleLabel.setFont(new Font("Segoe UI", Font.BOLD, 11));
        moduleLabel.setForeground(BLUE);
        moduleLabel.setOpaque(true);
        moduleLabel.setBackground(BLUE_LIGHT);
        moduleLabel.setBorder(
                new EmptyBorder(9, 13, 9, 13));

        header.add(titlePanel, BorderLayout.WEST);
        header.add(moduleLabel, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // MAIN CONTENT
    private void createMainContent() {

        JPanel main = new JPanel(new BorderLayout(18, 18));
        main.setBackground(BACKGROUND);
        main.setBorder(
                new EmptyBorder(25, 30, 25, 30));

        // UPPER SECTION
        JPanel upper = new JPanel(new GridLayout(1, 2, 18, 0));
        upper.setBackground(BACKGROUND);

        upper.add(createSelectionPanel());
        upper.add(createTimerPanel());

        // HISTORY SECTION
        JPanel historyPanel = createHistoryPanel();

        main.add(upper, BorderLayout.NORTH);
        main.add(historyPanel, BorderLayout.CENTER);

        add(main, BorderLayout.CENTER);
    }

    // CARD BORDER
    private Border createCardBorder() {

        return new CompoundBorder(
                new LineBorder(BORDER, 1, true),
                new EmptyBorder(20, 22, 20, 22)
        );
    }

    // SECTION TITLE
    private JLabel createSectionTitle(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 17));
        label.setForeground(NAVY);

        return label;
    }

    // SELECTION PANEL
    private JPanel createSelectionPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 20));
        panel.setBackground(WHITE);
        panel.setBorder(createCardBorder());

        JLabel title = createSectionTitle("Start a New Session");

        JLabel description = new JLabel(
                "Assign a customer to an available computer."
        );
        description.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        description.setForeground(MUTED);

        JPanel heading = new JPanel();
        heading.setOpaque(false);
        heading.setLayout(
                new BoxLayout(heading, BoxLayout.Y_AXIS));

        heading.add(title);
        heading.add(Box.createVerticalStrut(5));
        heading.add(description);

        customerBox = new JComboBox<>();
        computerBox = new JComboBox<>();

        styleComboBox(customerBox);
        styleComboBox(computerBox);

        JLabel customerLabel = createFieldLabel("CUSTOMER");
        JLabel computerLabel = createFieldLabel("AVAILABLE COMPUTER");

        JPanel fields = new JPanel(new GridLayout(2, 2, 14, 9));
        fields.setOpaque(false);

        fields.add(customerLabel);
        fields.add(computerLabel);
        fields.add(customerBox);
        fields.add(computerBox);

        startButton = new JButton("＋  Start Session");
        styleButton(startButton, BLUE);
        startButton.addActionListener(e -> startSession());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.add(startButton);

        JPanel content = new JPanel(new BorderLayout(0, 20));
        content.setOpaque(false);
        content.add(fields, BorderLayout.CENTER);
        content.add(buttonPanel, BorderLayout.SOUTH);

        panel.add(heading, BorderLayout.NORTH);
        panel.add(content, BorderLayout.CENTER);

        return panel;
    }

    // TIMER PANEL
    private JPanel createTimerPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 15));
        panel.setBackground(NAVY);
        panel.setBorder(
                new CompoundBorder(
                        new LineBorder(NAVY, 1, true),
                        new EmptyBorder(20, 24, 20, 24)
                )
        );

        JLabel title = new JLabel("SESSION TIMER");
        title.setFont(new Font("Segoe UI", Font.BOLD, 11));
        title.setForeground(new Color(180, 195, 215));
        title.setHorizontalAlignment(SwingConstants.CENTER);

        timerLabel = new JLabel("00:00:00");
        timerLabel.setFont(new Font("Segoe UI", Font.BOLD, 42));
        timerLabel.setForeground(WHITE);
        timerLabel.setHorizontalAlignment(SwingConstants.CENTER);

        timerStatusLabel = new JLabel("Select an active session.");
        timerStatusLabel.setFont(FONT);
        timerStatusLabel.setForeground(
                new Color(190, 205, 225));
        timerStatusLabel.setHorizontalAlignment(SwingConstants.CENTER);

        JPanel timerContent = new JPanel();
        timerContent.setOpaque(false);
        timerContent.setLayout(
                new BoxLayout(timerContent, BoxLayout.Y_AXIS));

        title.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        timerStatusLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        timerContent.add(title);
        timerContent.add(Box.createVerticalStrut(15));
        timerContent.add(timerLabel);
        timerContent.add(Box.createVerticalStrut(8));
        timerContent.add(timerStatusLabel);

        finishButton = new JButton("Finish Selected Session");
        styleButton(finishButton, RED);
        finishButton.setEnabled(false);
        finishButton.addActionListener(e -> finishSession());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(finishButton);

        panel.add(timerContent, BorderLayout.CENTER);
        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // HISTORY PANEL
    private JPanel createHistoryPanel() {

        JPanel panel = new JPanel(new BorderLayout(0, 17));
        panel.setBackground(WHITE);
        panel.setBorder(createCardBorder());

        JLabel title = createSectionTitle("Session History");

        JLabel subtitle = new JLabel(
                "View and monitor all recorded customer sessions."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subtitle.setForeground(MUTED);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(
                new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("↻  Refresh");
        styleOutlineButton(refreshButton);
        refreshButton.addActionListener(e -> refreshData());

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);
        heading.add(titlePanel, BorderLayout.WEST);
        heading.add(refreshButton, BorderLayout.EAST);

        tableModel = new DefaultTableModel(
                new String[]{
                        "Session ID",
                        "Customer",
                        "Computer",
                        "Start Time",
                        "Duration",
                        "Amount Due",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sessionTable = new JTable(tableModel);

        sessionTable.setRowHeight(39);
        sessionTable.setFont(FONT);
        sessionTable.setForeground(TEXT);
        sessionTable.setBackground(WHITE);
        sessionTable.setGridColor(
                new Color(239, 242, 247));
        sessionTable.setShowVerticalLines(false);
        sessionTable.setShowHorizontalLines(true);
        sessionTable.setIntercellSpacing(new Dimension(0, 1));

        sessionTable.setSelectionBackground(
                new Color(232, 240, 255));
        sessionTable.setSelectionForeground(NAVY);

        sessionTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION);

        sessionTable.setAutoCreateRowSorter(true);

        JTableHeader tableHeader = sessionTable.getTableHeader();
        tableHeader.setFont(
                new Font("Segoe UI", Font.BOLD, 11));
        tableHeader.setForeground(NAVY);
        tableHeader.setBackground(
                new Color(242, 245, 250));
        tableHeader.setPreferredSize(new Dimension(0, 42));
        tableHeader.setReorderingAllowed(false);

        // Default cell alignment
        DefaultTableCellRenderer centerRenderer =
                new DefaultTableCellRenderer();

        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);

        sessionTable.getColumnModel().getColumn(0)
                .setCellRenderer(centerRenderer);

        sessionTable.getColumnModel().getColumn(4)
                .setCellRenderer(centerRenderer);

        sessionTable.getColumnModel().getColumn(6)
                .setCellRenderer(new StatusRenderer());

        // Date formatting
        sessionTable.getColumnModel().getColumn(3)
                .setCellRenderer(new DefaultTableCellRenderer() {

            @Override
            public Component getTableCellRendererComponent(
                    JTable table,
                    Object value,
                    boolean selected,
                    boolean focused,
                    int row,
                    int column) {

                JLabel label = (JLabel)
                        super.getTableCellRendererComponent(
                                table, value, selected,
                                focused, row, column);

                if (value instanceof Timestamp) {
                    label.setText(
                            ((Timestamp) value)
                                    .toLocalDateTime()
                                    .format(dateFormat)
                    );
                }

                return label;
            }
        });

        // Amount alignment
        DefaultTableCellRenderer amountRenderer =
                new DefaultTableCellRenderer();

        amountRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
        amountRenderer.setBorder(
                new EmptyBorder(0, 0, 0, 12));

        sessionTable.getColumnModel().getColumn(5)
                .setCellRenderer(amountRenderer);

        sessionTable.getColumnModel().getColumn(0).setPreferredWidth(75);
        sessionTable.getColumnModel().getColumn(1).setPreferredWidth(145);
        sessionTable.getColumnModel().getColumn(2).setPreferredWidth(115);
        sessionTable.getColumnModel().getColumn(3).setPreferredWidth(160);
        sessionTable.getColumnModel().getColumn(4).setPreferredWidth(100);
        sessionTable.getColumnModel().getColumn(5).setPreferredWidth(110);
        sessionTable.getColumnModel().getColumn(6).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(sessionTable);
        scrollPane.setBorder(
                new LineBorder(BORDER, 1, true));
        scrollPane.getViewport().setBackground(WHITE);
        scrollPane.setBackground(WHITE);

        sessionTable.getSelectionModel()
                .addListSelectionListener(e -> {
                    if (!e.getValueIsAdjusting()) {
                        updateTimer();
                    }
                });

        panel.add(heading, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // STATUS RENDERER
    private class StatusRenderer extends DefaultTableCellRenderer {

        @Override
        public Component getTableCellRendererComponent(
                JTable table,
                Object value,
                boolean selected,
                boolean focused,
                int row,
                int column) {

            JLabel label = (JLabel)
                    super.getTableCellRendererComponent(
                            table, value, selected,
                            focused, row, column);

            label.setHorizontalAlignment(SwingConstants.CENTER);
            label.setFont(new Font("Segoe UI", Font.BOLD, 11));

            if (!selected && value != null) {

                if ("ACTIVE".equalsIgnoreCase(value.toString())) {
                    label.setForeground(GREEN);
                } else {
                    label.setForeground(MUTED);
                }
            }

            return label;
        }
    }

    // FIELD LABEL
    private JLabel createFieldLabel(String text) {

        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 10));
        label.setForeground(MUTED);

        return label;
    }

    // COMBO BOX DESIGN
    private void styleComboBox(JComboBox<String> combo) {

        combo.setFont(FONT);
        combo.setBackground(WHITE);
        combo.setForeground(TEXT);
        combo.setPreferredSize(new Dimension(200, 39));
        combo.setBorder(
                new LineBorder(BORDER, 1, true));
    }

    // BUTTON DESIGN
    private void styleButton(JButton button, Color color) {

        button.setFont(BOLD);
        button.setBackground(color);
        button.setForeground(WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(true);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                new EmptyBorder(11, 18, 11, 18));

        button.addMouseListener(new MouseAdapter() {

            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(color.darker());
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(color);
            }
        });
    }

    // OUTLINE BUTTON
    private void styleOutlineButton(JButton button) {

        button.setFont(BOLD);
        button.setForeground(BLUE);
        button.setBackground(WHITE);
        button.setFocusPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        button.setBorder(
                new CompoundBorder(
                        new LineBorder(
                                new Color(205, 218, 240), 1, true),
                        new EmptyBorder(8, 13, 8, 13)
                )
        );
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        customerBox.removeAllItems();

        String sql =
                "SELECT customer_id, full_name " +
                "FROM customers ORDER BY full_name";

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

    // LOAD AVAILABLE COMPUTERS
    private void loadAvailableComputers() {

        computerBox.removeAllItems();

        String sql =
                "SELECT computer_id, computer_name " +
                "FROM computers " +
                "WHERE status = 'AVAILABLE' " +
                "ORDER BY computer_name";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                computerBox.addItem(
                        rs.getInt("computer_id") + " - " +
                        rs.getString("computer_name")
                );
            }

            boolean hasComputers =
                    computerBox.getItemCount() > 0;

            startButton.setEnabled(hasComputers);

            if (!hasComputers) {
                computerBox.addItem("No available computers");
                computerBox.setEnabled(false);
            } else {
                computerBox.setEnabled(true);
            }

        } catch (SQLException e) {
            showError(e);
            startButton.setEnabled(false);
        }
    }

    // GET ID FROM COMBO BOX
    private int getSelectedId(JComboBox<String> combo) {

        Object selected = combo.getSelectedItem();

        if (selected == null) {
            return -1;
        }

        String value = selected.toString();

        if (!value.contains(" - ")) {
            return -1;
        }

        try {
            return Integer.parseInt(
                    value.split(" - ", 2)[0]);
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    // START SESSION
    private void startSession() {

        int customerId = getSelectedId(customerBox);
        int computerId = getSelectedId(computerBox);

        if (customerId == -1 || computerId == -1) {

            CustomDialog.showWarning(
                    this,
                    "Missing Information",
                    "Please select a valid customer and available computer."
            );

            return;
        }

        String checkComputer =
                "SELECT status FROM computers " +
                "WHERE computer_id = ? FOR UPDATE";

        String updateComputer =
                "UPDATE computers SET status = 'IN_USE' " +
                "WHERE computer_id = ? AND status = 'AVAILABLE'";

        String insertSession =
                "INSERT INTO sessions " +
                "(customer_id, computer_id, start_time, " +
                "hourly_rate, status) " +
                "VALUES (?, ?, NOW(), ?, 'ACTIVE')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                try (PreparedStatement ps =
                             con.prepareStatement(checkComputer)) {

                    ps.setInt(1, computerId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next() ||
                                !"AVAILABLE".equals(
                                        rs.getString("status"))) {

                            throw new SQLException(
                                    "This computer is no longer available. " +
                                    "Please refresh the list."
                            );
                        }
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(updateComputer)) {

                    ps.setInt(1, computerId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to reserve this computer.");
                    }
                }

                int newSessionId;

                try (PreparedStatement ps = con.prepareStatement(
                        insertSession,
                        Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, customerId);
                    ps.setInt(2, computerId);
                    ps.setDouble(3, HOURLY_RATE);

                    ps.executeUpdate();

                    try (ResultSet keys = ps.getGeneratedKeys()) {

                        if (!keys.next()) {
                            throw new SQLException(
                                    "Could not retrieve the new session ID.");
                        }

                        newSessionId = keys.getInt(1);
                    }
                }

                con.commit();

                refreshData(newSessionId);

                CustomDialog.showSuccess(
                        this,
                        "Session Started",
                        "The customer session has started successfully."
                );

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // GET SELECTED SESSION ID
    private int getSelectedSessionId() {

        int row = sessionTable.getSelectedRow();

        if (row == -1) {
            return -1;
        }

        int modelRow =
                sessionTable.convertRowIndexToModel(row);

        return Integer.parseInt(
                tableModel.getValueAt(modelRow, 0).toString());
    }

    // FORMAT DURATION
    private String formatDuration(long totalSeconds) {

        totalSeconds = Math.max(0, totalSeconds);

        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;

        return String.format(
                "%02d:%02d:%02d",
                hours, minutes, seconds);
    }

    // UPDATE LIVE TIMER
    private void updateTimer() {

        int row = sessionTable.getSelectedRow();

        if (row == -1) {

            timerLabel.setText("00:00:00");
            timerStatusLabel.setText(
                    "Select an active session.");
            finishButton.setEnabled(false);

            return;
        }

        int modelRow =
                sessionTable.convertRowIndexToModel(row);

        String status = tableModel.getValueAt(
                modelRow, 6).toString();

        Object value = tableModel.getValueAt(modelRow, 3);

        if (!(value instanceof Timestamp)) {
            return;
        }

        Timestamp timestamp = (Timestamp) value;

        if ("ACTIVE".equalsIgnoreCase(status)) {

            long seconds = Duration.between(
                    timestamp.toLocalDateTime(),
                    LocalDateTime.now()
            ).getSeconds();

            seconds = Math.max(0, seconds);

            String durationText = formatDuration(seconds);

            timerLabel.setText(durationText);

            timerStatusLabel.setText(
                    "Session ID: " +
                    tableModel.getValueAt(modelRow, 0) +
                    " | Currently Active"
            );

            finishButton.setEnabled(true);

            tableModel.setValueAt(
                    durationText, modelRow, 4);

            double amountDue =
                    seconds / 3600.0 * HOURLY_RATE;

            tableModel.setValueAt(
                    String.format("₱%.2f", amountDue),
                    modelRow, 5);

        } else {

            timerLabel.setText(
                    tableModel.getValueAt(modelRow, 4).toString());

            timerStatusLabel.setText(
                    "This session has been completed.");

            finishButton.setEnabled(false);
        }
    }

    // FINISH SESSION
    private void finishSession() {

        int sessionId = getSelectedSessionId();

        if (sessionId == -1) {

            CustomDialog.showWarning(
                    this,
                    "No Session Selected",
                    "Please select an active session."
            );

            return;
        }

        int row = sessionTable.getSelectedRow();
        int modelRow =
                sessionTable.convertRowIndexToModel(row);

        String status = tableModel.getValueAt(
                modelRow, 6).toString();

        if (!"ACTIVE".equalsIgnoreCase(status)) {

            CustomDialog.showWarning(
                    this,
                    "Session Already Completed",
                    "This session is already completed."
            );

            return;
        }

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to finish this session?",
                "Confirm Session Completion",
                JOptionPane.YES_NO_OPTION
        );

        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        String getComputer =
                "SELECT computer_id FROM sessions " +
                "WHERE session_id = ? AND status = 'ACTIVE' FOR UPDATE";

        String finishSql =
                "UPDATE sessions SET " +
                "end_time = NOW(), " +
                "duration_minutes = TIMESTAMPDIFF(" +
                "MINUTE, start_time, NOW()), " +
                "amount_due = ROUND(" +
                "TIMESTAMPDIFF(SECOND, start_time, NOW()) " +
                "/ 3600.0 * hourly_rate, 2), " +
                "status = 'COMPLETED' " +
                "WHERE session_id = ? AND status = 'ACTIVE'";

        String releaseComputer =
                "UPDATE computers SET status = 'AVAILABLE' " +
                "WHERE computer_id = ? " +
                "AND NOT EXISTS (" +
                "SELECT 1 FROM sessions " +
                "WHERE computer_id = ? AND status = 'ACTIVE')";

        try (Connection con = DBConnection.getConnection()) {

            con.setAutoCommit(false);

            try {

                int computerId;

                try (PreparedStatement ps =
                             con.prepareStatement(getComputer)) {

                    ps.setInt(1, sessionId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException(
                                    "Session is no longer active.");
                        }

                        computerId = rs.getInt("computer_id");
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(finishSql)) {

                    ps.setInt(1, sessionId);

                    if (ps.executeUpdate() != 1) {
                        throw new SQLException(
                                "Unable to complete this session.");
                    }
                }

                try (PreparedStatement ps =
                             con.prepareStatement(releaseComputer)) {

                    ps.setInt(1, computerId);
                    ps.setInt(2, computerId);
                    ps.executeUpdate();
                }

                con.commit();

                refreshData(sessionId);

                CustomDialog.showSuccess(
                        this,
                        "Session Completed",
                        "The session has been completed successfully."
                );

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // LOAD SESSION HISTORY
    private void loadSessions() {

        tableModel.setRowCount(0);

        String sql =
                "SELECT s.session_id, c.full_name, " +
                "cp.computer_name, s.start_time, " +

                "CASE " +
                "WHEN s.status = 'ACTIVE' " +
                "THEN TIMESTAMPDIFF(SECOND, s.start_time, NOW()) " +
                "ELSE TIMESTAMPDIFF(SECOND, s.start_time, s.end_time) " +
                "END AS duration_seconds, " +

                "CASE " +
                "WHEN s.status = 'ACTIVE' " +
                "THEN ROUND(" +
                "TIMESTAMPDIFF(SECOND, s.start_time, NOW()) " +
                "/ 3600.0 * s.hourly_rate, 2) " +
                "ELSE COALESCE(s.amount_due, 0) " +
                "END AS display_amount, " +

                "s.status " +

                "FROM sessions s " +
                "JOIN customers c ON s.customer_id = c.customer_id " +
                "JOIN computers cp ON s.computer_id = cp.computer_id " +
                "ORDER BY s.session_id DESC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                long durationSeconds =
                        rs.getLong("duration_seconds");

                tableModel.addRow(new Object[]{
                        rs.getInt("session_id"),
                        rs.getString("full_name"),
                        rs.getString("computer_name"),
                        rs.getTimestamp("start_time"),
                        formatDuration(durationSeconds),
                        String.format(
                                "₱%.2f",
                                rs.getDouble("display_amount")),
                        rs.getString("status")
                });
            }

        } catch (SQLException e) {
            showError(e);
        }
    }

    // REFRESH DATA
    private void refreshData() {

        int selectedId = getSelectedSessionId();

        refreshData(selectedId);
    }

    private void refreshData(int selectedId) {

        loadCustomers();
        loadAvailableComputers();
        loadSessions();

        if (selectedId != -1) {

            for (int i = 0; i < tableModel.getRowCount(); i++) {

                int currentId = Integer.parseInt(
                        tableModel.getValueAt(i, 0).toString());

                if (currentId == selectedId) {

                    int viewRow =
                            sessionTable.convertRowIndexToView(i);

                    if (viewRow >= 0) {
                        sessionTable.setRowSelectionInterval(
                                viewRow, viewRow);
                    }

                    break;
                }
            }
        }

        updateTimer();
    }

    // ERROR MESSAGE
    private void showError(Exception e) {

        CustomDialog.showError(
                this,
                "Session Management Error",
                e.getMessage() == null
                        ? "An unexpected error occurred."
                        : e.getMessage()
        );
    }

    // STOP TIMER WHEN WINDOW CLOSES
    @Override
    public void dispose() {

        if (timer != null) {
            timer.stop();
        }

        super.dispose();
    }
}
