package ui;

import dao.BookingDAO;
import dao.GuestDAO;
import dao.RoomDAO;
import models.Guest;
import models.Room;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BookingFrame extends JFrame {

    private JTable table;
    private DefaultTableModel tableModel;
    private JComboBox<String> guestCombo, roomCombo;
    private JTextField checkInField, checkOutField;
    private BookingDAO bookingDAO = new BookingDAO();
    private GuestDAO guestDAO     = new GuestDAO();
    private RoomDAO roomDAO       = new RoomDAO();
    private List<Guest> guestList;
    private List<Room> roomList;

    public BookingFrame() {
        setTitle("Manage Bookings");
        setSize(1000, 580);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setLocationRelativeTo(null);

        // Table
        String[] columns = {"ID", "Guest", "Phone", "Room", "Type", "Check-In", "Check-Out", "Nights", "Total (₹)", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(tableModel);
        table.setRowHeight(25);
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        JScrollPane scrollPane = new JScrollPane(table);

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(7, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("New Booking"));
        formPanel.setPreferredSize(new Dimension(280, 260));

        guestCombo    = new JComboBox<>();
        roomCombo     = new JComboBox<>();
        checkInField  = new JTextField("YYYY-MM-DD");
        checkOutField = new JTextField("YYYY-MM-DD");

        loadGuestCombo();
        loadRoomCombo();

        formPanel.add(new JLabel("Guest:"));      formPanel.add(guestCombo);
        formPanel.add(new JLabel("Room:"));       formPanel.add(roomCombo);
        formPanel.add(new JLabel("Check-In:"));   formPanel.add(checkInField);
        formPanel.add(new JLabel("Check-Out:"));  formPanel.add(checkOutField);

        JButton bookBtn    = new JButton("Book Now");
        JButton checkInBtn = new JButton("Check-In");
        JButton checkOutBtn = new JButton("Check-Out");
        JButton cancelBtn  = new JButton("Cancel Booking");
        JButton backBtn    = new JButton("← Back");

        bookBtn.setBackground(new Color(46, 139, 87));     bookBtn.setForeground(Color.WHITE);
        checkInBtn.setBackground(new Color(70, 130, 180)); checkInBtn.setForeground(Color.WHITE);
        checkOutBtn.setBackground(new Color(255, 140, 0)); checkOutBtn.setForeground(Color.WHITE);
        cancelBtn.setBackground(new Color(178, 34, 34));   cancelBtn.setForeground(Color.WHITE);

        formPanel.add(bookBtn);
        formPanel.add(checkInBtn);

        JPanel actionPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        actionPanel.add(checkOutBtn);
        actionPanel.add(cancelBtn);
        actionPanel.add(backBtn);

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.add(formPanel, BorderLayout.NORTH);
        rightPanel.add(actionPanel, BorderLayout.SOUTH);

        add(scrollPane, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);

        loadBookings();

        // Book
        bookBtn.addActionListener(e -> {
            int guestIdx = guestCombo.getSelectedIndex();
            int roomIdx  = roomCombo.getSelectedIndex();
            String checkIn  = checkInField.getText().trim();
            String checkOut = checkOutField.getText().trim();

            if (guestIdx < 0 || roomIdx < 0 || checkIn.isEmpty() || checkOut.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.");
                return;
            }

            int guestId = guestList.get(guestIdx).getGuestId();
            Room room   = roomList.get(roomIdx);
            int roomId  = room.getRoomId();

            // Calculate total price
            try {
                long days = java.time.temporal.ChronoUnit.DAYS.between(
                        java.time.LocalDate.parse(checkIn),
                        java.time.LocalDate.parse(checkOut));
                if (days <= 0) { JOptionPane.showMessageDialog(this, "Check-out must be after check-in."); return; }
                double total = days * room.getPrice();

                if (bookingDAO.addBooking(guestId, roomId, checkIn, checkOut, total)) {
                    JOptionPane.showMessageDialog(this, "Booking confirmed! Total: ₹" + total);
                    checkInField.setText("YYYY-MM-DD"); checkOutField.setText("YYYY-MM-DD");
                    loadBookings(); loadRoomCombo();
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD");
            }
        });

        // Check-In
        checkInBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a booking."); return; }
            int bookingId = (int) tableModel.getValueAt(row, 0);
            bookingDAO.checkIn(bookingId);
            JOptionPane.showMessageDialog(this, "Checked-In successfully!");
            loadBookings();
        });

        // Check-Out
        checkOutBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a booking."); return; }
            int bookingId = (int) tableModel.getValueAt(row, 0);
            // Get room id from booking details (column index 3 = room number, need room_id)
            // We'll use a separate query via simple re-fetch
            bookingDAO.checkOut(bookingId, getRoomIdFromRow(row));
            JOptionPane.showMessageDialog(this, "Checked-Out successfully!");
            loadBookings(); loadRoomCombo();
        });

        // Cancel
        cancelBtn.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row == -1) { JOptionPane.showMessageDialog(this, "Select a booking."); return; }
            int bookingId = (int) tableModel.getValueAt(row, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Cancel this booking?");
            if (confirm == 0) {
                bookingDAO.cancelBooking(bookingId, getRoomIdFromRow(row));
                loadBookings(); loadRoomCombo();
            }
        });

        backBtn.addActionListener(e -> this.dispose());
    }

    private void loadBookings() {
        tableModel.setRowCount(0);
        for (Object[] row : bookingDAO.getAllBookings()) {
            tableModel.addRow(row);
        }
    }

    private void loadGuestCombo() {
        guestList = guestDAO.getAllGuests();
        guestCombo.removeAllItems();
        for (Guest g : guestList) {
            guestCombo.addItem(g.getGuestId() + " - " + g.getFullName());
        }
    }

    private void loadRoomCombo() {
        roomList = roomDAO.getAvailableRooms();
        roomCombo.removeAllItems();
        for (Room r : roomList) {
            roomCombo.addItem(r.getRoomNumber() + " (" + r.getType() + ") - ₹" + r.getPrice());
        }
    }

    // Helper: get room_id for selected booking row using room number
    private int getRoomIdFromRow(int row) {
        String roomNumber = (String) tableModel.getValueAt(row, 3);
        for (Room r : roomDAO.getAllRooms()) {
            if (r.getRoomNumber().equals(roomNumber)) return r.getRoomId();
        }
        return -1;
    }
}