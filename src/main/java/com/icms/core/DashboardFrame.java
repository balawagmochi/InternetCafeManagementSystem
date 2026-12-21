
package com.icms.core;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import com.icms.billing.BillingPanel;
import com.icms.billing.PaymentHistoryPanel;
import com.icms.computers.ComputerPanel;
import com.icms.customers.CustomerPanel;
import com.icms.reports.DailyReportPanel;

public class DashboardFrame extends JFrame {

    public DashboardFrame(String username) {

        setTitle("ICMS - Internet Cafe Management System");
        setSize(1100, 700);
        setMinimumSize(new java.awt.Dimension(900, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // TOP HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(30, 45, 65));
        header.setBorder(
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        );

        JLabel title = new JLabel(
            "INTERNET CAFE MANAGEMENT SYSTEM"
        );
        title.setForeground(Color.WHITE);
        title.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel welcome = new JLabel("Welcome, " + username);
        welcome.setForeground(Color.WHITE);
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(title, BorderLayout.WEST);
        header.add(welcome, BorderLayout.EAST);

        // SIDEBAR
        String[] menuItems = {
            "Dashboard",
            "Computer Units",
            "Customers",
            "Sessions",
            "Billing",
            "Payment History",
            "Daily Sales Reports",
            "Logout"
        };

        JPanel sidebar = new JPanel();
        sidebar.setLayout(
            new GridLayout(menuItems.length, 1, 5, 10)
        );
        sidebar.setBackground(new Color(40, 55, 75));
        sidebar.setBorder(
            BorderFactory.createEmptyBorder(20, 10, 20, 10)
        );

        for (String item : menuItems) {

            JButton button = new JButton(item);
            button.setFont(new Font("Arial", Font.BOLD, 13));
            button.setFocusPainted(false);

            sidebar.add(button);

            button.addActionListener(e -> {

                switch (item) {

                    case "Dashboard":
                        showDashboard();
                        break;

                    case "Computer Units":
                        showContent(new ComputerPanel());
                        break;

                    case "Customers":
                        showContent(new CustomerPanel());
                        break;

                    case "Billing":
                        showContent(new BillingPanel());
                        break;

                    case "Payment History":
                        showContent(new PaymentHistoryPanel());
                        break;

                    case "Daily Sales Reports":
                        showContent(new DailyReportPanel());
                        break;

                    case "Sessions":
                        JOptionPane.showMessageDialog(
                            this,
                            "Sessions module is not yet integrated.",
                            "ICMS",
                            JOptionPane.INFORMATION_MESSAGE
                        );
                        break;

                    case "Logout":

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

                        break;
                }
            });
        }

        add(header, BorderLayout.NORTH);
        add(sidebar, BorderLayout.WEST);

        showDashboard();
    }

    // DISPLAY DASHBOARD HOME
    private void showDashboard() {

        JPanel content = new JPanel(new GridBagLayout());
        content.setBackground(new Color(240, 244, 248));

        JLabel message = new JLabel(
            "<html><center>"
            + "<h1>Welcome to ICMS!</h1>"
            + "<p>Internet Cafe Management System</p>"
            + "<p>Manage computers, customers, sessions, and payments.</p>"
            + "</center></html>"
        );

        message.setFont(new Font("Arial", Font.PLAIN, 18));

        content.add(message);

        showContent(content);
    }

    // DISPLAY SELECTED MODULE
    private void showContent(Component content) {

        Component oldContent =
            ((BorderLayout) getContentPane().getLayout())
                .getLayoutComponent(BorderLayout.CENTER);

        if (oldContent != null) {
            remove(oldContent);
        }

        add(content, BorderLayout.CENTER);

        revalidate();
        repaint();
    }
}
