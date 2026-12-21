
package com.icms.billing;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

public class PaymentHistoryPanel extends JPanel {

    private final PaymentHistoryDAO historyDAO =
        new PaymentHistoryDAO();

    private JTable transactionTable;
    private DefaultTableModel tableModel;

    private JLabel transactionCountLabel;
    private JLabel totalPaymentsLabel;

    private static final DateTimeFormatter DATE_FORMAT =
        DateTimeFormatter.ofPattern("MMM dd, yyyy hh:mm a");

    public PaymentHistoryPanel() {

        setLayout(new BorderLayout(15, 15));
        setBackground(new Color(245, 247, 250));

        setBorder(
            BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        buildHeader();
        buildTable();
        loadTransactions();
    }

    // HEADER
    private void buildHeader() {

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );
        titlePanel.setOpaque(false);

        JLabel title = new JLabel("Payment Transaction History");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(35, 45, 60));

        JLabel subtitle = new JLabel(
            "View all recorded customer payments."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);

        JButton refreshButton = new JButton("Refresh");
        refreshButton.setFocusPainted(false);
        refreshButton.addActionListener(
            e -> loadTransactions()
        );

        header.add(titlePanel, BorderLayout.WEST);
        header.add(refreshButton, BorderLayout.EAST);

        add(header, BorderLayout.NORTH);
    }

    // TABLE
    private void buildTable() {

        String[] columns = {
            "Payment ID",
            "Session ID",
            "Customer",
            "Amount Paid",
            "Payment Method",
            "Payment Date",
            "Received By"
        };

        tableModel = new DefaultTableModel(columns, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        transactionTable = new JTable(tableModel);
        transactionTable.setRowHeight(30);
        transactionTable.setFont(
            new Font("Arial", Font.PLAIN, 12)
        );

        transactionTable.setAutoCreateRowSorter(true);

        transactionTable.getTableHeader().setFont(
            new Font("Arial", Font.BOLD, 12)
        );

        transactionTable.getTableHeader()
            .setReorderingAllowed(false);

        JScrollPane scrollPane =
            new JScrollPane(transactionTable);

        scrollPane.setBorder(
            BorderFactory.createTitledBorder(
                "Recorded Payment Transactions"
            )
        );

        JPanel centerPanel = new JPanel(
            new BorderLayout(10, 10)
        );

        centerPanel.setOpaque(false);

        JPanel summaryPanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 20, 5)
        );

        summaryPanel.setOpaque(false);

        transactionCountLabel =
            new JLabel("Total Transactions: 0");

        totalPaymentsLabel =
            new JLabel("Total Payments: ₱0.00");

        transactionCountLabel.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        totalPaymentsLabel.setFont(
            new Font("Arial", Font.BOLD, 13)
        );

        summaryPanel.add(transactionCountLabel);
        summaryPanel.add(totalPaymentsLabel);

        centerPanel.add(
            summaryPanel,
            BorderLayout.NORTH
        );

        centerPanel.add(
            scrollPane,
            BorderLayout.CENTER
        );

        add(centerPanel, BorderLayout.CENTER);
    }

    // LOAD TRANSACTIONS
    private void loadTransactions() {

        tableModel.setRowCount(0);

        try {

            List<PaymentTransaction> transactions =
                historyDAO.getAllTransactions();

            BigDecimal totalPayments = BigDecimal.ZERO;

            for (PaymentTransaction transaction : transactions) {

                totalPayments = totalPayments.add(
                    transaction.getAmountPaid()
                );

                String paymentDate = "N/A";

                if (transaction.getPaymentDate() != null) {
                    paymentDate = transaction.getPaymentDate()
                        .format(DATE_FORMAT);
                }

                tableModel.addRow(new Object[]{

                    transaction.getPaymentId(),

                    transaction.getSessionId(),

                    transaction.getCustomerName(),

                    formatMoney(
                        transaction.getAmountPaid()
                    ),

                    transaction.getPaymentMethod(),

                    paymentDate,

                    transaction.getReceivedBy()
                });
            }

            transactionCountLabel.setText(
                "Total Transactions: " + transactions.size()
            );

            totalPaymentsLabel.setText(
                "Total Payments: " + formatMoney(totalPayments)
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to load payment history:\n"
                    + e.getMessage(),
                "Transaction History Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // CURRENCY FORMAT
    private String formatMoney(BigDecimal amount) {

        NumberFormat formatter =
            NumberFormat.getNumberInstance(Locale.US);

        formatter.setMinimumFractionDigits(2);
        formatter.setMaximumFractionDigits(2);

        return "₱" + formatter.format(amount);
    }
}
