
package com.icms.sessions;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.Timer;
import javax.swing.table.DefaultTableModel;

import com.icms.computers.Computer;
import com.icms.customers.Customer;
import com.icms.customers.CustomerDAO;

public class SessionPanel extends JPanel {

    private final SessionDAO sessionDAO = new SessionDAO();
    private final CustomerDAO customerDAO = new CustomerDAO();

    private JComboBox<Customer> customerCombo;
    private JComboBox<Computer> computerCombo;

    private JTable sessionTable;
    private DefaultTableModel tableModel;

    private List<Session> activeSessions = new ArrayList<>();

    private final DateTimeFormatter timeFormatter =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public SessionPanel() {

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Color.WHITE);

        add(createHeader(), BorderLayout.NORTH);
        add(createMainPanel(), BorderLayout.CENTER);

        loadCustomers();
        loadAvailableComputers();
        loadActiveSessions();

        // Update elapsed time every second
        Timer timer = new Timer(1000, e -> updateElapsedTimes());
        timer.start();
    }

    private JPanel createHeader() {

        JPanel panel = new JPanel(new BorderLayout());

        JLabel title = new JLabel("SESSION MANAGEMENT");

        title.setFont(new Font("Arial", Font.BOLD, 22));

        panel.add(title, BorderLayout.WEST);

        return panel;
    }

    private JPanel createMainPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));

        panel.add(createSessionForm(), BorderLayout.NORTH);
        panel.add(createSessionTable(), BorderLayout.CENTER);

        return panel;
    }

    private JPanel createSessionForm() {

        JPanel form = new JPanel(new GridBagLayout());

        form.setBorder(
                BorderFactory.createTitledBorder(
                        "Start New Computer Session"
                )
        );

        GridBagConstraints gbc = new GridBagConstraints();

        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        customerCombo = new JComboBox<>();
        computerCombo = new JComboBox<>();

        customerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus
                );

                if (value instanceof Customer) {
                    Customer customer = (Customer) value;

                    setText(
                            customer.getCustomerId()
                            + " - " + customer.getFullName()
                    );
                }

                return this;
            }
        });

        computerCombo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean selected, boolean focus) {

                super.getListCellRendererComponent(
                        list, value, index, selected, focus
                );

                if (value instanceof Computer) {
                    Computer computer = (Computer) value;

                    setText(
                            computer.getComputerId()
                            + " - " + computer.getComputerName()
                    );
                }

                return this;
            }
        });

        JButton startButton = new JButton("START SESSION");
        JButton refreshButton = new JButton("Refresh Lists");

        startButton.addActionListener(e -> startSession());
        refreshButton.addActionListener(e -> refreshLists());

        gbc.gridx = 0;
        gbc.gridy = 0;
        form.add(new JLabel("Select Customer:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 1;
        form.add(customerCombo, gbc);

        gbc.gridx = 2;
        gbc.weightx = 0;
        form.add(new JLabel("Select Computer:"), gbc);

        gbc.gridx = 3;
        gbc.weightx = 1;
        form.add(computerCombo, gbc);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT));

        buttons.add(refreshButton);
        buttons.add(startButton);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.gridwidth = 4;
        gbc.weightx = 1;

        form.add(buttons, gbc);

        return form;
    }

    private JPanel createSessionTable() {

        JPanel panel = new JPanel(new BorderLayout(5, 5));

        panel.setBorder(
                BorderFactory.createTitledBorder(
                        "Active Computer Sessions"
                )
        );

        String[] columns = {
                "Session ID",
                "Customer",
                "Computer",
                "Start Time",
                "Elapsed Time",
                "Hourly Rate",
                "Status"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        sessionTable = new JTable(tableModel);

        sessionTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        sessionTable.setRowHeight(25);

        panel.add(new JScrollPane(sessionTable), BorderLayout.CENTER);

        JPanel actions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT)
        );

        JButton endButton = new JButton("END SESSION");
        JButton cancelButton = new JButton("CANCEL SESSION");
        JButton refreshButton = new JButton("Refresh");

        endButton.addActionListener(e -> endSession());
        cancelButton.addActionListener(e -> cancelSession());
        refreshButton.addActionListener(e -> loadActiveSessions());

        actions.add(refreshButton);
        actions.add(endButton);
        actions.add(cancelButton);

        panel.add(actions, BorderLayout.SOUTH);

        return panel;
    }

    // LOAD CUSTOMERS
    private void loadCustomers() {

        customerCombo.removeAllItems();

        List<Customer> customers = customerDAO.getAllCustomers();

        for (Customer customer : customers) {
            customerCombo.addItem(customer);
        }
    }

    // LOAD AVAILABLE COMPUTERS
    private void loadAvailableComputers() {

        computerCombo.removeAllItems();

        List<Computer> computers =
                sessionDAO.getAvailableComputers();

        for (Computer computer : computers) {
            computerCombo.addItem(computer);
        }
    }

    // START SESSION
    private void startSession() {

        Customer customer =
                (Customer) customerCombo.getSelectedItem();

        Computer computer =
                (Computer) computerCombo.getSelectedItem();

        if (customer == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please register or select a customer first."
            );
            return;
        }

        if (computer == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "No available computers found."
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Start a session for " + customer.getFullName()
                + " on " + computer.getComputerName() + "?",
                "Confirm Session",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            boolean success = sessionDAO.startSession(
                    customer.getCustomerId(),
                    computer.getComputerId()
            );

            if (success) {

                JOptionPane.showMessageDialog(
                        this,
                        "Session started successfully!"
                );

                refreshLists();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to start session. "
                        + "The computer may no longer be available.",
                        "Session Error",
                        JOptionPane.ERROR_MESSAGE
                );

                refreshLists();
            }
        }
    }

    // END SESSION
    private void endSession() {

        int row = sessionTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an active session."
            );
            return;
        }

        Session session = activeSessions.get(row);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "End the selected computer session?",
                "Confirm End Session",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            if (sessionDAO.endSession(session.getSessionId())) {

                JOptionPane.showMessageDialog(
                        this,
                        "Session ended successfully. "
                        + "The final bill has been saved."
                );

                refreshLists();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to end session.",
                        "Session Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // CANCEL SESSION
    private void cancelSession() {

        int row = sessionTable.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an active session."
            );
            return;
        }

        Session session = activeSessions.get(row);

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Cancel this session? No charge will be recorded.",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice == JOptionPane.YES_OPTION) {

            if (sessionDAO.cancelSession(session.getSessionId())) {

                JOptionPane.showMessageDialog(
                        this,
                        "Session cancelled successfully."
                );

                refreshLists();

            } else {

                JOptionPane.showMessageDialog(
                        this,
                        "Unable to cancel session.",
                        "Session Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        }
    }

    // DISPLAY ACTIVE SESSIONS
    private void loadActiveSessions() {

        activeSessions = sessionDAO.getActiveSessions();

        tableModel.setRowCount(0);

        for (Session session : activeSessions) {

            tableModel.addRow(new Object[]{

                    session.getSessionId(),

                    session.getCustomerName(),

                    session.getComputerName(),

                    session.getStartTime().format(timeFormatter),

                    calculateElapsedTime(session.getStartTime()),

                    "₱" + session.getHourlyRate().toPlainString(),

                    session.getStatus()
            });
        }
    }

    // UPDATE TIMER DISPLAY
    private void updateElapsedTimes() {

        for (int i = 0; i < activeSessions.size(); i++) {

            Session session = activeSessions.get(i);

            tableModel.setValueAt(
                    calculateElapsedTime(session.getStartTime()),
                    i,
                    4
            );
        }
    }

    // CALCULATE ELAPSED TIME
    private String calculateElapsedTime(LocalDateTime startTime) {

        long seconds = Math.max(
                0,
                Duration.between(
                        startTime,
                        LocalDateTime.now()
                ).getSeconds()
        );

        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long remainingSeconds = seconds % 60;

        return String.format(
                "%02d:%02d:%02d",
                hours,
                minutes,
                remainingSeconds
        );
    }

    // REFRESH ALL DATA
    private void refreshLists() {

        loadCustomers();
        loadAvailableComputers();
        loadActiveSessions();
    }
}
