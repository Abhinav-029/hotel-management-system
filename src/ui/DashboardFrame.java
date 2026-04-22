package ui;

import javax.swing.*;
import java.awt.*;

public class DashboardFrame extends JFrame {

    public DashboardFrame(String username, String role) {
        setTitle("Dashboard - Hotel Booking System");
        setSize(600, 450);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Main panel
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(new Color(30, 30, 60));

        // Header
        JLabel header = new JLabel("🏨 Hotel Booking System", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 22));
        header.setForeground(Color.WHITE);
        header.setBorder(BorderFactory.createEmptyBorder(20, 0, 5, 0));
        panel.add(header, BorderLayout.NORTH);

        // Welcome label
        JLabel welcome = new JLabel("Welcome, " + username + " (" + role + ")", SwingConstants.CENTER);
        welcome.setForeground(new Color(180, 180, 255));
        welcome.setFont(new Font("Arial", Font.PLAIN, 14));

        // Button panel
        JPanel btnPanel = new JPanel(new GridLayout(2, 2, 20, 20));
        btnPanel.setBackground(new Color(30, 30, 60));
        btnPanel.setBorder(BorderFactory.createEmptyBorder(30, 60, 30, 60));

        JButton roomsBtn    = createMenuButton("🛏️ Manage Rooms");
        JButton guestsBtn   = createMenuButton("👤 Manage Guests");
        JButton bookingsBtn = createMenuButton("📋 Bookings");
        JButton logoutBtn   = createMenuButton("🚪 Logout");

        btnPanel.add(roomsBtn);
        btnPanel.add(guestsBtn);
        btnPanel.add(bookingsBtn);
        btnPanel.add(logoutBtn);

        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(new Color(30, 30, 60));
        centerPanel.add(welcome, BorderLayout.NORTH);
        centerPanel.add(btnPanel, BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);
        add(panel);

        // Button actions
        roomsBtn.addActionListener(e -> {
            new RoomFrame().setVisible(true);
            this.dispose();
        });

        guestsBtn.addActionListener(e -> {
            new GuestFrame().setVisible(true);
            this.dispose();
        });

        bookingsBtn.addActionListener(e -> {
            new BookingFrame().setVisible(true);
            this.dispose();
        });

        logoutBtn.addActionListener(e -> {
            new LoginFrame().setVisible(true);
            this.dispose();
        });
    }

    private JButton createMenuButton(String text) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Arial", Font.BOLD, 14));
        btn.setBackground(new Color(70, 130, 180));
        btn.setForeground(Color.WHITE);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setFocusPainted(false);
        return btn;
    }
}