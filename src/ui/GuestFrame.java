package ui;

import dao.GuestDAO;
import models.Guest;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class GuestFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField nameField, phoneField, emailField, addressField, searchField;
    private GuestDAO guestDAO = new GuestDAO();

    public GuestFrame() {
        setTitle("Manage Guests");
        setSize(850, 550);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Table
        String[] columns = {"ID", "Full Name", "Phone", "Email", "Address"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(table);

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(20);
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        searchPanel.add(new JLabel("Search by Name:"));
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(searchPanel, BorderLayout.CENTER);

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Guest"));
        formPanel.setPreferredSize(new Dimension(260, 220));

        nameField    = new JTextField();
        phoneField   = new JTextField();
        emailField   = new JTextField();
        addressField = new JTextField();

        formPanel.add(new JLabel("Full Name:"));  formPanel.add(nameField);
        formPanel.add(new JLabel("Phone:"));      formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));      formPanel.add(emailField);
        formPanel.add(new JLabel("Address:"));    formPanel.add(addressField);

        JButton addBtn    = new JButton("Add Guest");
        JButton deleteBtn = new JButton("Delete Guest");
        JButton backBtn   = new JButton("← Back");

        addBtn.setBackground(new Color(46, 139, 87));
        addBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(178, 34, 34));
        deleteBtn.setForeground(Color.WHITE);

        formPanel.add(addBtn);
        formPanel.add(deleteBtn);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(formPanel, BorderLayout.NORTH);
        JPanel backPanel = new JPanel();
        backPanel.add(backBtn);
        rightPanel.add(backPanel, BorderLayout.SOUTH);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.add(topPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        loadGuests();

        // Add guest
        addBtn.addActionListener(e -> {
            String name    = nameField.getText().trim();
            String phone   = phoneField.getText().trim();
            String email   = emailField.getText().trim();
            String address = addressField.getText().trim();

            if (name.isEmpty() || phone.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Name and Phone are required.");
                return;
            }
            int id = guestDAO.addGuest(name, phone, email, address);
            if (id != -1) {
                JOptionPane.showMessageDialog(this, "Guest added! ID: " + id);
                nameField.setText(""); phoneField.setText("");
                emailField.setText(""); addressField.setText("");
                loadGuests();
            }
        });

        // Delete guest
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a guest to delete."); return; }
            int guestId = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this guest?");
            if (confirm == 0) { guestDAO.deleteGuest(guestId); loadGuests(); }
        });

        // Search
        searchBtn.addActionListener(e -> {
            String name = searchField.getText().trim();
            if (name.isEmpty()) { loadGuests(); return; }
            tableModel.setRowCount(0);
            for (Guest g : guestDAO.searchGuest(name)) {
                tableModel.addRow(new Object[]{g.getGuestId(), g.getFullName(), g.getPhone(), g.getEmail(), g.getAddress()});
            }
        });

        showAllBtn.addActionListener(e -> { searchField.setText(""); loadGuests(); });
        backBtn.addActionListener(e -> this.dispose());
    }

    private void loadGuests() {
        tableModel.setRowCount(0);
        for (Guest g : guestDAO.getAllGuests()) {
            tableModel.addRow(new Object[]{g.getGuestId(), g.getFullName(), g.getPhone(), g.getEmail(), g.getAddress()});
        }
    }
}