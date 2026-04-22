package models;

public class Booking {
    private int bookingId;
    private int guestId;
    private int roomId;
    private String checkIn;
    private String checkOut;
    private double totalPrice;
    private String status;

    public Booking(int bookingId, int guestId, int roomId,
                   String checkIn, String checkOut, double totalPrice, String status) {
        this.bookingId  = bookingId;
        this.guestId    = guestId;
        this.roomId     = roomId;
        this.checkIn    = checkIn;
        this.checkOut   = checkOut;
        this.totalPrice = totalPrice;
        this.status     = status;
    }

    // Getters
    public int    getBookingId()  { return bookingId; }
    public int    getGuestId()    { return guestId; }
    public int    getRoomId()     { return roomId; }
    public String getCheckIn()    { return checkIn; }
    public String getCheckOut()   { return checkOut; }
    public double getTotalPrice() { return totalPrice; }
    public String getStatus()     { return status; }
}