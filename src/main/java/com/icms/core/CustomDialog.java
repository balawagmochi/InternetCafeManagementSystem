
package com.icms.core;

import java.awt.*;
import java.awt.event.*;
import java.awt.geom.Path2D;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class CustomDialog {

    private static final Color DARK = new Color(30, 41, 59);
    private static final Color MUTED = new Color(107, 114, 128);
    private static final Color WHITE = Color.WHITE;

    private static final Color GREEN = new Color(22, 163, 74);
    private static final Color RED = new Color(220, 38, 38);
    private static final Color ORANGE = new Color(217, 119, 6);
    private static final Color BLUE = new Color(37, 99, 235);

    private static final String FONT = getFontFamily();

    public static void showSuccess(Component parent, String title, String message) {
        showDialog(parent, title, message, "success",
                new Color(220, 252, 231), GREEN);
    }

    public static void showError(Component parent, String title, String message) {
        showDialog(parent, title, message, "error",
                new Color(254, 226, 226), RED);
    }

    public static void showWarning(Component parent, String title, String message) {
        showDialog(parent, title, message, "warning",
                new Color(254, 243, 199), ORANGE);
    }

    public static void showInfo(Component parent, String title, String message) {
        showDialog(parent, title, message, "info",
                new Color(219, 234, 254), BLUE);
    }

    private static void showDialog(
            Component parent,
            String title,
            String message,
            String type,
            Color iconBackground,
            Color accent) {

        Window owner = parent == null
                ? null
                : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
                owner, title, Dialog.ModalityType.APPLICATION_MODAL);

        dialog.setUndecorated(true);
        dialog.setBackground(new Color(0, 0, 0, 0));

        JPanel mainPanel = new JPanel(new BorderLayout(0, 12)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(WHITE);
                g2.fillRoundRect(
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 24, 24);

                g2.setColor(new Color(229, 231, 235));
                g2.drawRoundRect(
                        0, 0, getWidth() - 1,
                        getHeight() - 1, 24, 24);

                g2.dispose();
            }
        };

        mainPanel.setOpaque(false);
        mainPanel.setBorder(new EmptyBorder(15, 30, 25, 30));

        // Close button
        JButton closeButton = new JButton("×");
        closeButton.setFont(new Font(FONT, Font.PLAIN, 23));
        closeButton.setForeground(MUTED);
        closeButton.setBorderPainted(false);
        closeButton.setContentAreaFilled(false);
        closeButton.setFocusPainted(false);
        closeButton.setCursor(new Cursor(Cursor.HAND_CURSOR));

        closeButton.addActionListener(e -> dialog.dispose());

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setOpaque(false);
        topPanel.add(closeButton, BorderLayout.EAST);

        
// Custom drawn centered icon
JPanel iconCircle = new JPanel() {

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON);

        int size = 72;
        int x = (getWidth() - size) / 2;
        int y = (getHeight() - size) / 2;

        g2.setColor(iconBackground);
        g2.fillOval(x, y, size, size);

        g2.setColor(accent);
        g2.setStroke(new BasicStroke(
                4f,
                BasicStroke.CAP_ROUND,
                BasicStroke.JOIN_ROUND));

        int cx = x + size / 2;
        int cy = y + size / 2;

        if (type.equals("success")) {

            Path2D path = new Path2D.Float();
            path.moveTo(cx - 13, cy);
            path.lineTo(cx - 4, cy + 9);
            path.lineTo(cx + 14, cy - 11);
            g2.draw(path);

        } else if (type.equals("error")) {

            g2.drawLine(cx - 10, cy - 10, cx + 10, cy + 10);
            g2.drawLine(cx + 10, cy - 10, cx - 10, cy + 10);

        } else if (type.equals("warning")) {

            Path2D triangle = new Path2D.Float();
            triangle.moveTo(cx, cy - 15);
            triangle.lineTo(cx + 16, cy + 13);
            triangle.lineTo(cx - 16, cy + 13);
            triangle.closePath();

            g2.draw(triangle);
            g2.drawLine(cx, cy - 5, cx, cy + 4);
            g2.fillOval(cx - 2, cy + 8, 4, 4);

        } else {

            g2.drawOval(cx - 13, cy - 13, 26, 26);
            g2.setFont(new Font(FONT, Font.BOLD, 20));

            FontMetrics fm = g2.getFontMetrics();
            g2.drawString("i",
                    cx - fm.stringWidth("i") / 2,
                    cy + fm.getAscent() / 2 - 2);
        }

        g2.dispose();
    }
};

           iconCircle.setOpaque(false);
           iconCircle.setPreferredSize(new Dimension(72, 72));
           iconCircle.setMinimumSize(new Dimension(72, 72));
           iconCircle.setMaximumSize(new Dimension(72, 72));
           iconCircle.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font(FONT, Font.BOLD, 21));
        titleLabel.setForeground(DARK);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Message
        JTextArea messageLabel = new JTextArea(message);
        messageLabel.setFont(new Font(FONT, Font.PLAIN, 13));
        messageLabel.setForeground(MUTED);
        messageLabel.setEditable(false);
        messageLabel.setFocusable(false);
        messageLabel.setOpaque(false);
        messageLabel.setLineWrap(true);
        messageLabel.setWrapStyleWord(true);
        messageLabel.setHighlighter(null);
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Content
        JPanel contentPanel = new JPanel();
        contentPanel.setOpaque(false);
        contentPanel.setLayout(
                new BoxLayout(contentPanel, BoxLayout.Y_AXIS));

        contentPanel.add(iconCircle);
        contentPanel.add(Box.createVerticalStrut(18));
        contentPanel.add(titleLabel);
        contentPanel.add(Box.createVerticalStrut(10));
        contentPanel.add(messageLabel);

        // Okay button
        JButton okButton = new JButton("Okay") {

            private boolean hovered = false;

            {
                setFont(new Font(FONT, Font.BOLD, 13));
                setForeground(WHITE);
                setFocusPainted(false);
                setBorderPainted(false);
                setContentAreaFilled(false);
                setCursor(new Cursor(Cursor.HAND_CURSOR));

                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }

                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 = (Graphics2D) g.create();

                g2.setRenderingHint(
                        RenderingHints.KEY_ANTIALIASING,
                        RenderingHints.VALUE_ANTIALIAS_ON);

                g2.setColor(
                        hovered ? accent.darker() : accent);

                g2.fillRoundRect(
                        0, 0, getWidth(), getHeight(), 12, 12);

                g2.dispose();

                super.paintComponent(g);
            }
        };

        okButton.setPreferredSize(new Dimension(125, 43));
        okButton.setMaximumSize(new Dimension(125, 43));
        okButton.addActionListener(e -> dialog.dispose());

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonPanel.setOpaque(false);
        buttonPanel.add(okButton);

        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        dialog.setContentPane(mainPanel);
        dialog.setSize(400, 310);
        dialog.setLocationRelativeTo(parent);

        dialog.getRootPane().setDefaultButton(okButton);

        dialog.getRootPane().registerKeyboardAction(
                e -> dialog.dispose(),
                KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0),
                JComponent.WHEN_IN_FOCUSED_WINDOW);

        dialog.setVisible(true);
    }

    private static String getFontFamily() {

        String[] fonts = GraphicsEnvironment
                .getLocalGraphicsEnvironment()
                .getAvailableFontFamilyNames();

        for (String font : fonts) {
            if (font.equalsIgnoreCase("Poppins")) {
                return "Poppins";
            }
        }

        for (String font : fonts) {
            if (font.equalsIgnoreCase("Segoe UI")) {
                return "Segoe UI";
            }
        }

        return "Arial";
    }
}
