
package com.icms.reports;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Date;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerDateModel;
import javax.swing.border.EmptyBorder;

public class DailyReportPanel extends JPanel {

    private final DailyReportDAO reportDAO = new DailyReportDAO();

    private JSpinner dateSpinner;

    private JLabel dateLabel;
    private JLabel transactionLabel;
    private JLabel totalSalesLabel;
    private JLabel cashLabel;
    private JLabel gcashLabel;
    private JLabel otherLabel;

    public DailyReportPanel() {

        setLayout(new BorderLayout(20, 20));
        setBackground(new Color(245, 247, 250));

        setBorder(new EmptyBorder(20, 20, 20, 20));

        buildHeader();
        buildDateSelector();
        buildReportCards();

        generateReport();
    }

    // HEADER
    private void buildHeader() {

        JPanel header = new JPanel();
        header.setLayout(
            new BoxLayout(header, BoxLayout.Y_AXIS)
        );
        header.setOpaque(false);

        JLabel title = new JLabel("Daily Sales Reports");
        title.setFont(new Font("Arial", Font.BOLD, 25));
        title.setForeground(new Color(35, 45, 60));

        JLabel subtitle = new JLabel(
            "Review daily payments and sales collection."
        );
        subtitle.setFont(new Font("Arial", Font.PLAIN, 13));
        subtitle.setForeground(Color.GRAY);

        header.add(title);
        header.add(Box.createVerticalStrut(5));
        header.add(subtitle);

        add(header, BorderLayout.NORTH);
    }

    // DATE SELECTOR
    private void buildDateSelector() {

        JPanel datePanel = new JPanel(
            new FlowLayout(FlowLayout.LEFT, 12, 15)
        );

        datePanel.setBackground(Color.WHITE);
        datePanel.setBorder(
            BorderFactory.createTitledBorder("Select Report Date")
        );

        SpinnerDateModel dateModel = new SpinnerDateModel(
            new Date(),
            null,
            new Date(),
            java.util.Calendar.DAY_OF_MONTH
        );

        dateSpinner = new JSpinner(dateModel);

        dateSpinner.setEditor(
            new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd")
        );

        dateSpinner.setPreferredSize(new Dimension(130, 30));

        JButton generateButton = new JButton("Generate Report");
        generateButton.setBackground(new Color(40, 110, 190));
        generateButton.setForeground(Color.WHITE);
        generateButton.setFocusPainted(false);

        generateButton.addActionListener(
            e -> generateReport()
        );

        datePanel.add(new JLabel("Date:"));
        datePanel.add(dateSpinner);
        datePanel.add(generateButton);

        JPanel selectorContainer = new JPanel(new BorderLayout());
        selectorContainer.setOpaque(false);
        selectorContainer.add(datePanel, BorderLayout.CENTER);

        add(selectorContainer, BorderLayout.CENTER);
    }

    // REPORT CARDS
    private void buildReportCards() {

        JPanel cardsPanel = new JPanel(
            new GridLayout(3, 2, 15, 15)
        );

        cardsPanel.setOpaque(false);

        dateLabel = createValueLabel();
        transactionLabel = createValueLabel();
        totalSalesLabel = createValueLabel();
        cashLabel = createValueLabel();
        gcashLabel = createValueLabel();
        otherLabel = createValueLabel();

        cardsPanel.add(
            createCard("Report Date", dateLabel)
        );

        cardsPanel.add(
            createCard("Total Transactions", transactionLabel)
        );

        cardsPanel.add(
            createCard("Total Sales Collected", totalSalesLabel)
        );

        cardsPanel.add(
            createCard("Cash Payments", cashLabel)
        );

        cardsPanel.add(
            createCard("GCash Payments", gcashLabel)
        );

        cardsPanel.add(
            createCard("Other Payments", otherLabel)
        );

        add(cardsPanel, BorderLayout.SOUTH);
    }

    // CREATE CARD
    private JPanel createCard(String title, JLabel valueLabel) {

        JPanel card = new JPanel();
        card.setLayout(
            new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setBackground(Color.WHITE);
        card.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(225, 230, 235)
                ),
                new EmptyBorder(18, 18, 18, 18)
            )
        );

        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(
            new Font("Arial", Font.PLAIN, 13)
        );
        titleLabel.setForeground(Color.GRAY);

        valueLabel.setAlignmentX(Component.LEFT_ALIGNMENT);

        card.add(titleLabel);
        card.add(Box.createVerticalStrut(12));
        card.add(valueLabel);

        return card;
    }

    private JLabel createValueLabel() {

        JLabel label = new JLabel("₱0.00");

        label.setFont(
            new Font("Arial", Font.BOLD, 23)
        );

        label.setForeground(
            new Color(35, 45, 60)
        );

        return label;
    }

    // GENERATE REPORT
    private void generateReport() {

        try {

            Date selectedDate =
                (Date) dateSpinner.getValue();

            LocalDate reportDate = selectedDate.toInstant()
                .atZone(ZoneId.systemDefault())
                .toLocalDate();

            DailyReport report =
                reportDAO.getDailyReport(reportDate);

            dateLabel.setText(
                report.getReportDate().toString()
            );

            transactionLabel.setText(
                String.valueOf(report.getTransactionCount())
            );

            totalSalesLabel.setText(
                formatMoney(report.getTotalSales())
            );

            cashLabel.setText(
                formatMoney(report.getCashTotal())
            );

            gcashLabel.setText(
                formatMoney(report.getGcashTotal())
            );

            otherLabel.setText(
                formatMoney(report.getOtherTotal())
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                this,
                "Unable to generate daily report:\n"
                    + e.getMessage(),
                "Report Error",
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
