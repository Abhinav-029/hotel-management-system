package ui;

import dao.RoomDAO;
import models.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class RoomFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JTextField roomNumberField, priceField;
    private JComboBox<String> typeCombo, statusCombo;
    private RoomDAO roomDAO = new RoomDAO();

    public RoomFrame() {
        setTitle("Manage Rooms");
        setSize(800, 550);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Table
        String[] columns = {"ID", "Room No.", "Type", "Price", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        JScrollPane scrollPane = new JScrollPane(table);

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Add New Room"));
        formPanel.setPreferredSize(new Dimension(250, 200));

        roomNumberField = new JTextField();
        priceField      = new JTextField();
        typeCombo       = new JComboBox<>(new String[]{"Single", "Double", "Suite"});
        statusCombo     = new JComboBox<>(new String[]{"Available", "Booked", "Maintenance"});

        formPanel.add(new JLabel("Room Number:")); formPanel.add(roomNumberField);
        formPanel.add(new JLabel("Type:"));        formPanel.add(typeCombo);
        formPanel.add(new JLabel("Price/Night:")); formPanel.add(priceField);

        JButton addBtn    = new JButton("Add Room");
        JButton deleteBtn = new JButton("Delete Room");
        JButton backBtn   = new JButton("← Back");

        addBtn.setBackground(new Color(46, 139, 87));
        addBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(178, 34, 34));
        deleteBtn.setForeground(Color.WHITE);

        formPanel.add(addBtn);
        formPanel.add(deleteBtn);

        // Status update
        JPanel statusPanel = new JPanel(new FlowLayout());
        statusPanel.add(new JLabel("Update Status:"));
        statusPanel.add(statusCombo);
        JButton updateBtn = new JButton("Update");
        updateBtn.setBackground(new Color(70, 130, 180));
        updateBtn.setForeground(Color.WHITE);
        statusPanel.add(updateBtn);
        statusPanel.add(backBtn);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(formPanel, BorderLayout.NORTH);
        rightPanel.add(statusPanel, BorderLayout.SOUTH);

        add(scrollPane, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        loadRooms();

        // Add room
        addBtn.addActionListener(e -> {
            String roomNo = roomNumberField.getText().trim();
            String type   = (String) typeCombo.getSelectedItem();
            String priceStr = priceField.getText().trim();

            if (roomNo.isEmpty() || priceStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }
            try {
                double price = Double.parseDouble(priceStr);
                if (roomDAO.addRoom(roomNo, type, price)) {
                    JOptionPane.showMessageDialog(this, "Room added successfully!");
                    roomNumberField.setText(""); priceField.setText("");
                    loadRooms();
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Enter a valid price.");
            }
        });

        // Delete room
        deleteBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a room to delete."); return; }
            int roomId = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Delete this room?");
            if (confirm == 0) {
                roomDAO.deleteRoom(roomId);
                loadRooms();
            }
        });

        // Update status
        updateBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a room to update."); return; }
            int roomId = (int) tableModel.getValueAt(row, 0);
            String status = (String) statusCombo.getSelectedItem();
            roomDAO.updateRoomStatus(roomId, status);
            JOptionPane.showMessageDialog(this, "Status updated!");
            loadRooms();
        });

        backBtn.addActionListener(e -> this.dispose());
    }

    private void loadRooms() {
        tableModel.setRowCount(0);
        List<Room> rooms = roomDAO.getAllRooms();
        for (Room r : rooms) {
            tableModel.addRow(new Object[]{
                    r.getRoomId(), r.getRoomNumber(), r.getType(), r.getPrice(), r.getStatus()
            });
        }
    }
}