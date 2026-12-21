
package com.icms.billing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;

public class BillingPanel extends JPanel {

    private final BillingDAO billingDAO = new BillingDAO();

    private JTable billingTable;
    private DefaultTableModel tableModel;

    private JTextField amountField;
    private JComboBox<String> paymentMethodCombo;

    private JLabel billCountLabel;
    private JLabel unpaidCountLabel;

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

    public BillingPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        buildHeader();
        buildBillingTable();
        buildPaymentSection();

        loadBills();
    }

    // HEADER
    private void buildHeader() {

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);

        JLabel titleLabel = new JLabel("Billing Management");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 25));
        titleLabel.setForeground(new Color(35, 45, 60));

        JLabel subtitleLabel = new JLabel(
            "View completed sessions and manage customer payments."
        );
        subtitleLabel.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitleLabel.setForeground(Color.GRAY);

        JPanel titleContainer = new JPanel();
        titleContainer.setLayout(new BoxLayout(
            titleContainer, BoxLayout.Y_AXIS
        ));
        titleContainer.setOpaque(false);

        titleContainer.add(titleLabel);
        titleContainer.add(Box.createVerticalStrut(5));
        titleContainer.add(subtitleLabel);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(e -> loadBills());

        headerPanel.add(titleContainer, BorderLayout.WEST);
        headerPanel.add(refreshButton, BorderLayout.EAST);

        add(headerPanel, BorderLayout.NORTH);
    }

    // BILLING TABLE
    private void buildBillingTable() {

        String[] columns = {
            "Session ID",
            "Customer",
            "Computer",
            "Start Time",
            "End Time",
            "Duration",
            "Amount Due",
            "Amount Paid",
            "Balance",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        billingTable = new JTable(tableModel);
        billingTable.setRowHeight(30);
        billingTable.setFont(new Font("Arial", Font.PLAIN, 12));
        billingTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );
        billingTable.setAutoCreateRowSorter(true);

        billingTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        billingTable.getTableHeader().setReorderingAllowed(false);

        TableColumnModel columnModel =
            billingTable.getColumnModel();

        columnModel.getColumn(0).setPreferredWidth(75);
        columnModel.getColumn(1).setPreferredWidth(140);
        columnModel.getColumn(2).setPreferredWidth(100);
        columnModel.getColumn(3).setPreferredWidth(145);
        columnModel.getColumn(4).setPreferredWidth(145);
        columnModel.getColumn(5).setPreferredWidth(80);
        columnModel.getColumn(6).setPreferredWidth(100);
        columnModel.getColumn(7).setPreferredWidth(100);
        columnModel.getColumn(8).setPreferredWidth(100);
        columnModel.getColumn(9).setPreferredWidth(90);

        JScrollPane scrollPane = new JScrollPane(billingTable);
        scrollPane.setBorder(
            BorderFactory.createTitledBorder("Completed Session Bills")
        );

        JPanel centerPanel = new JPanel(new BorderLayout(10, 10));
        centerPanel.setOpaque(false);

        JPanel summaryPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 20, 5)
        );
        summaryPanel.setOpaque(false);

        billCountLabel = new JLabel("Total Bills: 0");
        unpaidCountLabel = new JLabel("Unpaid Bills: 0");

        billCountLabel.setFont(new Font("Arial", Font.BOLD, 13));
        unpaidCountLabel.setFont(new Font("Arial", Font.BOLD, 13));

        summaryPanel.add(billCountLabel);
        summaryPanel.add(unpaidCountLabel);

        centerPanel.add(summaryPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
    }

    // PAYMENT SECTION
    private void buildPaymentSection() {

        JPanel paymentPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 10)
        );

        paymentPanel.setBackground(Color.WHITE);
        paymentPanel.setBorder(
            BorderFactory.createTitledBorder("Record Customer Payment")
        );

        JLabel amountLabel = new JLabel("Payment Amount (₱):");
        amountField = new JTextField(10);

        JLabel methodLabel = new JLabel("Payment Method:");

        paymentMethodCombo = new JComboBox<>(
            new String[]{"CASH", "GCASH", "OTHER"}
        );

        JButton payButton = new JButton("Record Payment");
        payButton.setBackground(new Color(40, 150, 90));
        payButton.setForeground(Color.WHITE);
        payButton.setFocusPainted(false);

        payButton.addActionListener(e -> recordPayment());

        paymentPanel.add(amountLabel);
        paymentPanel.add(amountField);
        paymentPanel.add(methodLabel);
        paymentPanel.add(paymentMethodCombo);
        paymentPanel.add(payButton);

        add(paymentPanel, BorderLayout.SOUTH);
    }

    // LOAD COMPLETED BILLS
    private void loadBills() {

        tableModel.setRowCount(0);

        try {

            List<Billing> bills = billingDAO.getCompletedBills();

            int unpaidCount = 0;

            for (Billing bill : bills) {

                if (!"PAID".equals(bill.getPaymentStatus())) {
                    unpaidCount++;
                }

                tableModel.addRow(new Object[]{
                    bill.getSessionId(),
                    bill.getCustomerName(),
                    bill.getComputerName(),
                    formatDate(bill.getStartTime()),
                    formatDate(bill.getEndTime()),
                    bill.getDurationMinutes() + " min",
                    formatMoney(bill.getAmountDue()),
                    formatMoney(bill.getAmountPaid()),
                    formatMoney(bill.getBalance()),
                    bill.getPaymentStatus()
                });
            }

            billCountLabel.setText(
                "Total Bills: " + bills.size()
            );

            unpaidCountLabel.setText(
                "Unpaid / Partial Bills: " + unpaidCount
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to load billing records:\n" + e.getMessage(),
                "Billing Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // RECORD PAYMENT
    private void recordPayment() {

        int selectedRow = billingTable.getSelectedRow();

        if (selectedRow == -1) {

            JOptionPane.showMessageDialog(
                this,
                "Please select a bill from the table first.",
                "No Bill Selected",
                JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        try {

            int modelRow =
                billingTable.convertRowIndexToModel(selectedRow);

            int sessionId =
                Integer.parseInt(
                    tableModel.getValueAt(modelRow, 0).toString()
                );

            String enteredAmount = amountField.getText().trim();

            if (enteredAmount.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "Please enter the payment amount."
                );
                return;
            }

            BigDecimal amount = new BigDecimal(enteredAmount);

            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(
                    this,
                    "Payment must be greater than zero."
                );
                return;
            }

            String paymentMethod =
                paymentMethodCombo.getSelectedItem().toString();

            int confirm = JOptionPane.showConfirmDialog(
                this,
                "Session ID: " + sessionId
                    + "\nPayment Amount: " + formatMoney(amount)
                    + "\nPayment Method: " + paymentMethod
                    + "\n\nConfirm this payment?",
                "Confirm Payment",
                JOptionPane.YES_NO_OPTION
            );

            if (confirm != JOptionPane.YES_OPTION) {
                return;
            }

            boolean success = billingDAO.recordPayment(
                sessionId,
                amount,
                paymentMethod,
                null
            );

            if (success) {

                JOptionPane.showMessageDialog(
                    this,
                    "Payment recorded successfully!",
                    "Payment Successful",
                    JOptionPane.INFORMATION_MESSAGE
                );

                amountField.setText("");
                loadBills();
            }

        } catch (NumberFormatException e) {

            JOptionPane.showMessageDialog(
                this,
                "Please enter a valid payment amount.\n"
                    + "Example: 150.00",
                "Invalid Amount",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to record payment:\n" + e.getMessage(),
                "Payment Error",
                JOptionPane.ERROR_MESSAGE
            );

        } catch (IllegalArgumentException e) {

            JOptionPane.showMessageDialog(
                this,
                e.getMessage(),
                "Invalid Payment",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // FORMAT DATE
    private String formatDate(LocalDateTime dateTime) {

        if (dateTime == null) {
            return "N/A";
        }

        return dateTime.format(DATE_FORMAT);
    }

    // FORMAT CURRENCY
    private String formatMoney(java.math.BigDecimal amount) {

        NumberFormat formatter =
            NumberFormat.getNumberInstance(Locale.US);

        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);

        return "₱" + formatter.format(amount);
    }
}
