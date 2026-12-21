package com.icms.customers;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerPanel extends JPanel {

    private final CustomerDAO customerDAO = new CustomerDAO();

    private JTextField nameField;
    private JTextField contactField;
    private JTextField emailField;
    private JTextField searchField;

    private JTable customerTable;
    private DefaultTableModel tableModel;

    public CustomerPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createHeader(), BorderLayout.NORTH);
        add(createMainContent(), BorderLayout.CENTER);

        loadCustomers();
    }

    private JPanel createHeader() {
        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("CUSTOMER MANAGEMENT");
        title.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(title, BorderLayout.WEST);

        return panel;
    }

    private JPanel createMainContent() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.add(createForm(), BorderLayout.NORTH);
        panel.add(createTableSection(), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createForm() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Customer Information"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        nameField = new JTextField(20);
        contactField = new JTextField(20);
        emailField = new JTextField(20);

        addFormRow(panel, gbc, 0, "Full Name:", nameField);
        addFormRow(panel, gbc, 1, "Contact Number:", contactField);
        addFormRow(panel, gbc, 2, "Email:", emailField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton addButton = new JButton("Add Customer");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearFields());

        buttons.add(addButton);
        buttons.add(updateButton);
        buttons.add(deleteButton);
        buttons.add(clearButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(buttons, gbc);

        return panel;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc,
                            int row, String label, JTextField field) {

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private JPanel createTableSection() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));

        searchField = new JTextField(20);
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        searchButton.addActionListener(e -> searchCustomers());
        refreshButton.addActionListener(e -> loadCustomers());

        searchPanel.add(new JLabel("Search:"));
        searchPanel.add(searchField);
        searchPanel.add(searchButton);
        searchPanel.add(refreshButton);

        String[] columns = {
                "Customer ID", "Full Name",
                "Contact Number", "Email"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        customerTable = new JTable(tableModel);
        customerTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        customerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectCustomer();
            }
        });

        JScrollPane scrollPane = new JScrollPane(customerTable);

        panel.add(searchPanel, BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    private void addCustomer() {
        if (!validateFields()) {
            return;
        }

        Customer customer = new Customer(
                nameField.getText().trim(),
                contactField.getText().trim(),
                emailField.getText().trim()
        );

        if (customerDAO.addCustomer(customer)) {
            JOptionPane.showMessageDialog(this,
                    "Customer registered successfully!");
            clearFields();
            loadCustomers();
        } else {
            JOptionPane.showMessageDialog(this,
                    "Unable to register customer. Check if the contact number already exists.",
                    "Registration Error",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateCustomer() {
        int row = customerTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a customer first.");
            return;
        }

        if (!validateFields()) {
            return;
        }

        int customerId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        Customer customer = new Customer(
                customerId,
                nameField.getText().trim(),
                contactField.getText().trim(),
                emailField.getText().trim()
        );

        int choice = JOptionPane.showConfirmDialog(this,
                "Update this customer's information?",
                "Confirm Update",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            if (customerDAO.updateCustomer(customer)) {
                JOptionPane.showMessageDialog(this,
                        "Customer updated successfully!");
                clearFields();
                loadCustomers();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Unable to update customer.",
                        "Update Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteCustomer() {
        int row = customerTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this,
                    "Please select a customer first.");
            return;
        }

        int customerId = Integer.parseInt(
                tableModel.getValueAt(row, 0).toString()
        );

        int choice = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this customer?",
                "Confirm Delete",
                JOptionPane.YES_NO_OPTION);

        if (choice == JOptionPane.YES_OPTION) {
            if (customerDAO.deleteCustomer(customerId)) {
                JOptionPane.showMessageDialog(this,
                        "Customer deleted successfully!");
                clearFields();
                loadCustomers();
            } else {
                JOptionPane.showMessageDialog(this,
                        "Unable to delete customer. This customer may have existing sessions.",
                        "Delete Error",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void loadCustomers() {
        displayCustomers(customerDAO.getAllCustomers());
    }

    private void searchCustomers() {
        String keyword = searchField.getText().trim();

        if (keyword.isEmpty()) {
            loadCustomers();
        } else {
            displayCustomers(customerDAO.searchCustomers(keyword));
        }
    }

    private void displayCustomers(List<Customer> customers) {
        tableModel.setRowCount(0);

        for (Customer customer : customers) {
            tableModel.addRow(new Object[]{
                    customer.getCustomerId(),
                    customer.getFullName(),
                    customer.getContactNumber(),
                    customer.getEmail()
            });
        }
    }

    private void selectCustomer() {
        int row = customerTable.getSelectedRow();

        if (row >= 0) {
            nameField.setText(tableModel.getValueAt(row, 1).toString());
            contactField.setText(tableModel.getValueAt(row, 2) == null
                    ? "" : tableModel.getValueAt(row, 2).toString());
            emailField.setText(tableModel.getValueAt(row, 3) == null
                    ? "" : tableModel.getValueAt(row, 3).toString());
        }
    }

    private boolean validateFields() {
        String name = nameField.getText().trim();
        String contact = contactField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Full name is required.");
            nameField.requestFocus();
            return false;
        }

        if (!name.matches("[a-zA-Z .'-]+")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid name.");
            nameField.requestFocus();
            return false;
        }

        if (!contact.isEmpty() && !contact.matches("[0-9+() -]{7,20}")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid contact number.");
            contactField.requestFocus();
            return false;
        }

        if (!email.isEmpty() &&
                !email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            JOptionPane.showMessageDialog(this,
                    "Please enter a valid email address.");
            emailField.requestFocus();
            return false;
        }

        return true;
    }

    private void clearFields() {
        nameField.setText("");
        contactField.setText("");
        emailField.setText("");

        customerTable.clearSelection();
        nameField.requestFocus();
    }
}