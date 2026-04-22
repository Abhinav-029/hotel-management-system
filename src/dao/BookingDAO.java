package dao;

import db.DBConnection;
import models.Booking;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    // Get all bookings
    public List<Object[]> getAllBookings() {
        List<Object[]> bookings = new ArrayList<>();
        String sql = "SELECT * FROM booking_details";

        try (Connection con = DBConnection.getConnection();
             Statement stmt = con.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                bookings.add(new Object[]{
                        rs.getInt("booking_id"),
                        rs.getString("guest_name"),
                        rs.getString("phone"),
                        rs.getString("room_number"),
                        rs.getString("room_type"),
                        rs.getString("check_in"),
                        rs.getString("check_out"),
                        rs.getInt("nights"),
                        rs.getDouble("total_price"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            System.out.println("Error fetching bookings: " + e.getMessage());
        }
        return bookings;
    }

    // Add a new booking
    public boolean addBooking(int guestId, int roomId, String checkIn, String checkOut, double totalPrice) {
        String sql = "INSERT INTO bookings (guest_id, room_id, check_in, check_out, total_price) VALUES (?, ?, ?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, guestId);
            ps.setInt(2, roomId);
            ps.setString(3, checkIn);
            ps.setString(4, checkOut);
            ps.setDouble(5, totalPrice);
            ps.executeUpdate();

            // Mark room as Booked
            new RoomDAO().updateRoomStatus(roomId, "Booked");
            return true;

        } catch (Exception e) {
            System.out.println("Error adding booking: " + e.getMessage());
            return false;
        }
    }

    // Check in
    public boolean checkIn(int bookingId) {
        String sql = "UPDATE bookings SET status = 'Checked-In' WHERE booking_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.executeUpdate();
            return true;

        } catch (Exception e) {
            System.out.println("Error checking in: " + e.getMessage());
            return false;
        }
    }

    // Check out — also frees the room
    public boolean checkOut(int bookingId, int roomId) {
        String sql = "UPDATE bookings SET status = 'Checked-Out' WHERE booking_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.executeUpdate();

            // Free the room
            new RoomDAO().updateRoomStatus(roomId, "Available");
            return true;

        } catch (Exception e) {
            System.out.println("Error checking out: " + e.getMessage());
            return false;
        }
    }

    // Cancel booking
    public boolean cancelBooking(int bookingId, int roomId) {
        String sql = "UPDATE bookings SET status = 'Cancelled' WHERE booking_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.executeUpdate();

            // Free the room
            new RoomDAO().updateRoomStatus(roomId, "Available");
            return true;

        } catch (Exception e) {
            System.out.println("Error cancelling booking: " + e.getMessage());
            return false;
        }
    }
}