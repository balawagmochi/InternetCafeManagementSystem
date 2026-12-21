package com.icms.computers;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ComputerPanel extends JPanel {

    private final ComputerDAO computerDAO = new ComputerDAO();

    private JTextField nameField;
    private JTextField specificationsField;
    private JTextField searchField;
    private JComboBox<String> statusCombo;

    private JTable computerTable;
    private DefaultTableModel tableModel;

    public ComputerPanel() {
        setLayout(new BorderLayout(10, 10));
        setBackground(new Color(240, 244, 248));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        createForm();
        createTable();
        loadComputers();
    }

    // FORM
    private void createForm() {

        JPanel formPanel = new JPanel(new GridLayout(2, 4, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder(
            "Computer Unit Information"
        ));

        nameField = new JTextField();
        specificationsField = new JTextField();

        statusCombo = new JComboBox<>(new String[]{
            "AVAILABLE",
            "IN_USE",
            "MAINTENANCE"
        });

        JButton addButton = new JButton("Add Computer");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");

        formPanel.add(new JLabel("Computer Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Specifications:"));
        formPanel.add(specificationsField);

        formPanel.add(new JLabel("Status:"));
        formPanel.add(statusCombo);
        formPanel.add(addButton);
        formPanel.add(updateButton);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(formPanel, BorderLayout.CENTER);
        topPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(topPanel, BorderLayout.NORTH);

        addButton.addActionListener(e -> addComputer());
        updateButton.addActionListener(e -> updateComputer());
        deleteButton.addActionListener(e -> deleteComputer());
        clearButton.addActionListener(e -> clearFields());
    }

    // TABLE
    private void createTable() {

        String[] columns = {
            "ID",
            "Computer Name",
            "Specifications",
            "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        computerTable = new JTable(tableModel);
        computerTable.setSelectionMode(
            ListSelectionModel.SINGLE_SELECTION
        );

        computerTable.setRowHeight(25);

        computerTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                selectComputer();
            }
        });

        JScrollPane scrollPane = new JScrollPane(computerTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder(
            "Computer Units List"
        ));

        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));

        searchField = new JTextField();

        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.add(new JLabel("Search: "), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        JPanel refreshPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        refreshPanel.add(refreshButton);

        centerPanel.add(searchPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(refreshPanel, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        searchButton.addActionListener(e ->
            searchComputers()
        );

        searchField.addActionListener(e ->
            searchComputers()
        );

        refreshButton.addActionListener(e -> {
            searchField.setText("");
            loadComputers();
        });
    }

    // LOAD ALL COMPUTERS
    private void loadComputers() {
        displayComputers(computerDAO.getAllComputers());
    }

    // DISPLAY RECORDS
    private void displayComputers(List<Computer> computers) {

        tableModel.setRowCount(0);

        for (Computer computer : computers) {
            tableModel.addRow(new Object[]{
                computer.getComputerId(),
                computer.getComputerName(),
                computer.getSpecifications(),
                computer.getStatus()
            });
        }
    }

    // ADD COMPUTER
    private void addComputer() {

        if (!validateFields()) {
            return;
        }

        Computer computer = new Computer(
            0,
            nameField.getText().trim(),
            specificationsField.getText().trim(),
            statusCombo.getSelectedItem().toString()
        );

        if (computerDAO.addComputer(computer)) {
            JOptionPane.showMessageDialog(
                this,
                "Computer added successfully!"
            );

            clearFields();
            loadComputers();

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Unable to add computer. Check if the computer name already exists.",
                "Database Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // UPDATE COMPUTER
    private void updateComputer() {

        int selectedRow = computerTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a computer to update."
            );
            return;
        }

        if (!validateFields()) {
            return;
        }

        int computerId = Integer.parseInt(
            tableModel.getValueAt(selectedRow, 0).toString()
        );

        Computer computer = new Computer(
            computerId,
            nameField.getText().trim(),
            specificationsField.getText().trim(),
            statusCombo.getSelectedItem().toString()
        );

        if (computerDAO.updateComputer(computer)) {
            JOptionPane.showMessageDialog(
                this,
                "Computer updated successfully!"
            );

            clearFields();
            loadComputers();

        } else {
            JOptionPane.showMessageDialog(
                this,
                "Unable to update computer. Check the database or computer name.",
                "Update Error",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    // DELETE COMPUTER
    private void deleteComputer() {

        int selectedRow = computerTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                this,
                "Please select a computer to delete."
            );
            return;
        }

        int computerId = Integer.parseInt(
            tableModel.getValueAt(selectedRow, 0).toString()
        );

        int confirmation = JOptionPane.showConfirmDialog(
            this,
            "Are you sure you want to delete this computer?",
            "Confirm Deletion",
            JOptionPane.YES_NO_OPTION
        );

        if (confirmation == JOptionPane.YES_OPTION) {

            if (computerDAO.deleteComputer(computerId)) {
                JOptionPane.showMessageDialog(
                    this,
                    "Computer deleted successfully!"
                );

                clearFields();
                loadComputers();

            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Unable to delete computer. It may be referenced by an existing session.",
                    "Delete Error",
                    JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // SEARCH COMPUTER
    private void searchComputers() {

        String keyword = searchField.getText().trim();

        displayComputers(
            computerDAO.searchComputers(keyword)
        );
    }

    // SELECT TABLE RECORD
    private void selectComputer() {

        int selectedRow = computerTable.getSelectedRow();

        if (selectedRow != -1) {

            nameField.setText(
                tableModel.getValueAt(selectedRow, 1).toString()
            );

            specificationsField.setText(
                tableModel.getValueAt(selectedRow, 2) == null
                    ? ""
                    : tableModel.getValueAt(selectedRow, 2).toString()
            );

            statusCombo.setSelectedItem(
                tableModel.getValueAt(selectedRow, 3).toString()
            );
        }
    }

    // VALIDATE INPUT
    private boolean validateFields() {

        if (nameField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(
                this,
                "Computer name is required."
            );
            nameField.requestFocus();
            return false;
        }

        return true;
    }

    // CLEAR FORM
    private void clearFields() {
        nameField.setText("");
        specificationsField.setText("");
        statusCombo.setSelectedIndex(0);
        computerTable.clearSelection();
        nameField.requestFocus();
    }
}