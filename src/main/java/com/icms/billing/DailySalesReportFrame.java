
package com.icms.billing;

import com.icms.core.DBConnection;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;

public class DailySalesReportFrame extends JFrame {

    private JTable salesTable;
    private DefaultTableModel tableModel;
    private JLabel totalSalesLabel;

    public DailySalesReportFrame() {

        setTitle("Internet Cafe - Daily Sales Report");
        setSize(750, 450);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        String[] columns = {
            "Date",
            "Number of Transactions",
            "Total Sales"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        salesTable = new JTable(tableModel);
        salesTable.setRowHeight(25);

        totalSalesLabel = new JLabel("Total Sales: ₱0.00");
        totalSalesLabel.setFont(new Font("Arial", Font.BOLD, 16));

        JButton refreshButton = new JButton("Refresh");
        refreshButton.addActionListener(e -> loadDailySales());

        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        bottomPanel.add(totalSalesLabel);
        bottomPanel.add(refreshButton);

        add(new JScrollPane(salesTable), BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);

        loadDailySales();
    }

    private void loadDailySales() {

        tableModel.setRowCount(0);

        String sql = """
            SELECT DATE(payment_date) AS sales_date,
                   COUNT(payment_id) AS transactions,
                   SUM(amount_paid) AS daily_sales
            FROM payments
            GROUP BY DATE(payment_date)
            ORDER BY sales_date DESC
            """;

        BigDecimal grandTotal = BigDecimal.ZERO;

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {

                BigDecimal dailySales = result.getBigDecimal("daily_sales");
                grandTotal = grandTotal.add(dailySales);

                Object[] row = {
                    result.getDate("sales_date"),
                    result.getInt("transactions"),
                    "₱" + dailySales
                };

                tableModel.addRow(row);
            }

            totalSalesLabel.setText(
                    "Total Sales: ₱" + grandTotal.setScale(2)
            );

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(this,
                    "Unable to load daily sales: " + e.getMessage());
        }
    }
}
