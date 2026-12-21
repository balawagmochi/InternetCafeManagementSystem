
package com.icms.core;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.FlowLayout;
import java.awt.Cursor;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import org.kordamp.ikonli.swing.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

public class DashboardFrame extends JFrame {

    private final Color NAVY = new Color(27, 42, 65);
    private final Color SIDEBAR = new Color(22, 34, 52);
    private final Color BLUE = new Color(52, 120, 246);
    private final Color BACKGROUND = new Color(244, 247, 251);
    private final Color TEXT = new Color(45, 55, 72);
    private final Color MUTED = new Color(148, 163, 184);

    private final Font FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private JPanel contentPanel;
    private JPanel sidebar;

    private final Map<String, JButton> menuButtons =
            new LinkedHashMap<>();

    private JLabel totalComputersValue;
    private JLabel availableValue;
    private JLabel inUseValue;
    private JLabel activeSessionsValue;

    private DefaultTableModel sessionModel;
    private JTable sessionTable;

    public DashboardFrame(String username) {

        setTitle("ICMS | Internet Cafe Management System");
        setSize(1200, 750);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        createHeader(username);
        createSidebar();

        contentPanel = new JPanel(new BorderLayout());
        contentPanel.setBackground(BACKGROUND);

        add(contentPanel, BorderLayout.CENTER);

        showDashboard();
    }

    // HEADER
    private void createHeader(String username) {

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(
                BorderFactory.createEmptyBorder(18, 25, 18, 25)
        );

        JLabel title = new JLabel("INTERNET CAFE MANAGEMENT SYSTEM");
        title.setFont(new Font("Segoe UI", Font.BOLD, 19));
        title.setForeground(NAVY);

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        right.setBackground(Color.WHITE);

        String date = LocalDate.now().format(
                DateTimeFormatter.ofPattern("MMMM dd, yyyy")
        );

        JLabel dateLabel = new JLabel(date + "   |   ");
        dateLabel.setForeground(Color.GRAY);
        dateLabel.setFont(FONT);

        JLabel userLabel = new JLabel("Administrator: " + username);
        userLabel.setForeground(NAVY);
        userLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));

        right.add(dateLabel);
        right.add(userLabel);

        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // SIDEBAR
    private void createSidebar() {

        sidebar = new JPanel(new GridLayout(9, 1, 0, 8));
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setBackground(SIDEBAR);
        sidebar.setBorder(
                BorderFactory.createEmptyBorder(25, 12, 25, 12)
        );

        JLabel logo = new JLabel("  ICMS");
        logo.setForeground(Color.WHITE);
        logo.setFont(new Font("Segoe UI", Font.BOLD, 25));

        sidebar.add(logo);

        String[] items = {
                "Dashboard",
                "Computer Units",
                "Customers",
                "Sessions",
                "Billing",
                "Reports",
                "Logout"
        };

        for (String item : items) {

            JButton button = new JButton(item);

            button.setIcon(getMenuIcon(item, new Color(220, 226, 235)));
            button.setIconTextGap(14);

            button.setFont(FONT);
            button.setForeground(new Color(220, 226, 235));
            button.setBackground(SIDEBAR);
            button.setHorizontalAlignment(SwingConstants.LEFT);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setOpaque(true);
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));

            button.setBorder(
                    BorderFactory.createEmptyBorder(12, 15, 12, 10)
            );

            menuButtons.put(item, button);
            sidebar.add(button);

            button.addActionListener(e -> handleMenu(item));

            // Hover effect
            button.addMouseListener(new java.awt.event.MouseAdapter() {

                @Override
                public void mouseEntered(java.awt.event.MouseEvent e) {
                    if (!button.getBackground().equals(BLUE)) {
                        button.setBackground(new Color(39, 56, 80));
                    }
                }

                @Override
                public void mouseExited(java.awt.event.MouseEvent e) {
                    if (!button.getBackground().equals(BLUE)) {
                        button.setBackground(SIDEBAR);
                    }
                }
            });
        }

        add(sidebar, BorderLayout.WEST);
    }

    // FONT AWESOME MENU ICONS
    private FontIcon getMenuIcon(String item, Color color) {

        FontAwesomeSolid icon;

        switch (item) {

            case "Dashboard":
                icon = FontAwesomeSolid.HOME;
                break;

            case "Computer Units":
                icon = FontAwesomeSolid.DESKTOP;
                break;

            case "Customers":
                icon = FontAwesomeSolid.USERS;
                break;

            case "Sessions":
                icon = FontAwesomeSolid.CLOCK;
                break;

            case "Billing":
                icon = FontAwesomeSolid.MONEY_BILL_ALT;
                break;

            case "Reports":
                icon = FontAwesomeSolid.CHART_BAR;
                break;

            case "Logout":
                icon = FontAwesomeSolid.SIGN_OUT_ALT;
                break;

            default:
                icon = FontAwesomeSolid.CIRCLE;
        }

        return FontIcon.of(icon, 18, color);
    }

    // MENU ACTIONS
    private void handleMenu(String item) {

        if (item.equals("Logout")) {

            int choice = JOptionPane.showConfirmDialog(
                    this,
                    "Are you sure you want to logout?",
                    "Confirm Logout",
                    JOptionPane.YES_NO_OPTION
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame().setVisible(true);
            }

        } else if (item.equals("Dashboard")) {

            showDashboard();

        } else if (item.equals("Sessions")) {

            setActiveMenu("Sessions");
            new SessionFrame().setVisible(true);

        } else {

            setActiveMenu(item);

            JOptionPane.showMessageDialog(
                    this,
                    item + " module is not yet connected.",
                    "ICMS",
                    JOptionPane.INFORMATION_MESSAGE
            );
        }
    }

    // ACTIVE MENU
    private void setActiveMenu(String selected) {

        for (Map.Entry<String, JButton> entry : menuButtons.entrySet()) {

            JButton button = entry.getValue();
            String item = entry.getKey();

            if (item.equals(selected)) {

                button.setBackground(BLUE);
                button.setForeground(Color.WHITE);
                button.setFont(new Font("Segoe UI", Font.BOLD, 14));
                button.setIcon(getMenuIcon(item, Color.WHITE));

            } else {

                button.setBackground(SIDEBAR);
                button.setForeground(new Color(220, 226, 235));
                button.setFont(FONT);
                button.setIcon(
                        getMenuIcon(item, new Color(220, 226, 235))
                );
            }
        }
    }

    // DASHBOARD CONTENT
    private void showDashboard() {

        setActiveMenu("Dashboard");

        contentPanel.removeAll();
        contentPanel.setLayout(new BorderLayout(15, 15));
        contentPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        JPanel main = new JPanel(new BorderLayout(15, 20));
        main.setBackground(BACKGROUND);

        // Welcome section
        JPanel welcomePanel = new JPanel(new BorderLayout());
        welcomePanel.setBackground(BACKGROUND);

        JLabel welcome = new JLabel("Dashboard Overview");
        welcome.setFont(new Font("Segoe UI", Font.BOLD, 25));
        welcome.setForeground(NAVY);

        JLabel subtitle = new JLabel(
                "Monitor your internet cafe's daily operations."
        );
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        subtitle.setForeground(Color.GRAY);

        JPanel welcomeText = new JPanel(new GridLayout(2, 1, 0, 5));
        welcomeText.setBackground(BACKGROUND);
        welcomeText.add(welcome);
        welcomeText.add(subtitle);

        JButton refreshButton = new JButton("Refresh Data");
        refreshButton.setBackground(BLUE);
        refreshButton.setForeground(Color.WHITE);
        refreshButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshButton.setFocusPainted(false);
        refreshButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        refreshButton.addActionListener(e -> loadDashboardData());

        welcomePanel.add(welcomeText, BorderLayout.WEST);
        welcomePanel.add(refreshButton, BorderLayout.EAST);

        // Statistics cards
        JPanel cards = new JPanel(new GridLayout(1, 4, 15, 0));
        cards.setBackground(BACKGROUND);

        totalComputersValue = new JLabel("0");
        availableValue = new JLabel("0");
        inUseValue = new JLabel("0");
        activeSessionsValue = new JLabel("0");

        cards.add(createCard(
                "Total Computers",
                totalComputersValue,
                new Color(52, 120, 246)
        ));

        cards.add(createCard(
                "Available Computers",
                availableValue,
                new Color(34, 160, 100)
        ));

        cards.add(createCard(
                "Computers In Use",
                inUseValue,
                new Color(230, 145, 40)
        ));

        cards.add(createCard(
                "Active Sessions",
                activeSessionsValue,
                new Color(130, 90, 200)
        ));

        // Recent sessions
        JLabel recentTitle = new JLabel("Recent Sessions");
        recentTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        recentTitle.setForeground(NAVY);

        sessionModel = new DefaultTableModel(
                new String[]{
                        "Session ID",
                        "Customer",
                        "Computer",
                        "Start Time",
                        "Status"
                }, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sessionTable = new JTable(sessionModel);
        sessionTable.setRowHeight(32);
        sessionTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        sessionTable.setForeground(TEXT);
        sessionTable.setGridColor(new Color(235, 239, 245));
        sessionTable.setSelectionBackground(
                new Color(219, 234, 254)
        );
        sessionTable.setSelectionForeground(NAVY);

        sessionTable.getTableHeader().setFont(
                new Font("Segoe UI", Font.BOLD, 12)
        );
        sessionTable.getTableHeader().setBackground(
                new Color(241, 245, 249)
        );
        sessionTable.getTableHeader().setForeground(NAVY);
        sessionTable.getTableHeader().setPreferredSize(
                new Dimension(0, 38)
        );

        JScrollPane tableScroll = new JScrollPane(sessionTable);
        tableScroll.setBorder(
                BorderFactory.createLineBorder(
                        new Color(225, 230, 238)
                )
        );

        JPanel recentPanel = new JPanel(new BorderLayout(0, 12));
        recentPanel.setBackground(Color.WHITE);
        recentPanel.setBorder(
                BorderFactory.createEmptyBorder(18, 18, 18, 18)
        );

        recentPanel.add(recentTitle, BorderLayout.NORTH);
        recentPanel.add(tableScroll, BorderLayout.CENTER);

        JPanel upper = new JPanel(new BorderLayout(0, 20));
        upper.setBackground(BACKGROUND);
        upper.add(welcomePanel, BorderLayout.NORTH);
        upper.add(cards, BorderLayout.CENTER);

        main.add(upper, BorderLayout.NORTH);
        main.add(recentPanel, BorderLayout.CENTER);

        contentPanel.add(main, BorderLayout.CENTER);

        contentPanel.revalidate();
        contentPanel.repaint();

        loadDashboardData();
    }

    // STATISTICS CARDS
    private JPanel createCard(
            String title,
            JLabel value,
            Color accent
    ) {

        JPanel card = new JPanel(new BorderLayout(0, 12));
        card.setBackground(Color.WHITE);

        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(
                                0, 5, 0, 0, accent
                        ),
                        BorderFactory.createEmptyBorder(
                                18, 15, 18, 15
                        )
                )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
                new Font("Segoe UI", Font.PLAIN, 12)
        );
        titleLabel.setForeground(Color.GRAY);

        value.setFont(
                new Font("Segoe UI", Font.BOLD, 30)
        );
        value.setForeground(NAVY);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    // LOAD DASHBOARD DATA
    private void loadDashboardData() {

        String countSql =
                "SELECT COUNT(*) AS total, " +
                "COALESCE(SUM(status = 'AVAILABLE'), 0) AS available, " +
                "COALESCE(SUM(status = 'IN_USE'), 0) AS in_use " +
                "FROM computers";

        String activeSql =
                "SELECT COUNT(*) FROM sessions WHERE status = 'ACTIVE'";

        try (Connection con = DBConnection.getConnection()) {

            try (PreparedStatement ps =
                         con.prepareStatement(countSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    totalComputersValue.setText(
                            String.valueOf(rs.getInt("total"))
                    );

                    availableValue.setText(
                            String.valueOf(rs.getInt("available"))
                    );

                    inUseValue.setText(
                            String.valueOf(rs.getInt("in_use"))
                    );
                }
            }

            try (PreparedStatement ps =
                         con.prepareStatement(activeSql);
                 ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    activeSessionsValue.setText(
                            String.valueOf(rs.getInt(1))
                    );
                }
            }

            loadRecentSessions(con);

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Unable to load dashboard information:\n"
                            + e.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // RECENT SESSIONS
    private void loadRecentSessions(Connection con)
            throws SQLException {

        sessionModel.setRowCount(0);

        String sql =
                "SELECT s.session_id, c.full_name, " +
                "cp.computer_name, s.start_time, s.status " +
                "FROM sessions s " +
                "JOIN customers c ON s.customer_id = c.customer_id " +
                "JOIN computers cp ON s.computer_id = cp.computer_id " +
                "ORDER BY s.session_id DESC LIMIT 10";

        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {

                sessionModel.addRow(new Object[]{
                        rs.getInt("session_id"),
                        rs.getString("full_name"),
                        rs.getString("computer_name"),
                        rs.getTimestamp("start_time"),
                        rs.getString("status")
                });
            }
        }
    }
}
