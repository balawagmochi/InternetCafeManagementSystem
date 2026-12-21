
package com.icms.core;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;

public class LoginFrame extends JFrame {

    private JTextField usernameField;
    private JPasswordField passwordField;

    public LoginFrame() {

        setTitle("ICMS - Login");
        setSize(420, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new GridBagLayout());
        mainPanel.setBackground(new Color(240, 244, 248));

        JPanel loginPanel = new JPanel();
        loginPanel.setLayout(new GridLayout(0, 1, 10, 10));
        loginPanel.setBorder(
                BorderFactory.createEmptyBorder(25, 35, 25, 35)
        );
        loginPanel.setBackground(Color.WHITE);

        JLabel titleLabel = new JLabel(
                "INTERNET CAFE MANAGEMENT SYSTEM",
                SwingConstants.CENTER
        );
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JLabel subtitleLabel = new JLabel(
                "Administrator / Staff Login",
                SwingConstants.CENTER
        );

        usernameField = new JTextField();
        passwordField = new JPasswordField();

        JButton loginButton = new JButton("LOGIN");
        loginButton.setBackground(new Color(30, 90, 160));
        loginButton.setForeground(Color.WHITE);
        loginButton.setFocusPainted(false);

        loginPanel.add(titleLabel);
        loginPanel.add(subtitleLabel);

        loginPanel.add(new JLabel("Username:"));
        loginPanel.add(usernameField);

        loginPanel.add(new JLabel("Password:"));
        loginPanel.add(passwordField);

        loginPanel.add(loginButton);

        mainPanel.add(loginPanel);
        add(mainPanel);

        loginButton.addActionListener(e -> login());

        getRootPane().setDefaultButton(loginButton);
    }

    private void login() {

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter your username and password.",
                    "Missing Information",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (AuthService.login(username, password)) {

            JOptionPane.showMessageDialog(
                    this,
                    "Login successful!",
                    "Welcome",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

            SwingUtilities.invokeLater(() -> {
                new DashboardFrame(username).setVisible(true);
            });

        } else {

            JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password.",
                    "Login Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            passwordField.setText("");
        }
    }

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}
