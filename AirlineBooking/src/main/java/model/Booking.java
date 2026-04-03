package model;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents a flight booking with status lifecycle: PENDING → CONFIRMED → CANCELLED.
 */
public class Booking {

    private String bookingId;
    private String flightId;
    private String passengerId;
    private String seatNumber;
    private String bookingStatus; // CONFIRMED, CANCELLED, PENDING
    private LocalDateTime bookingDate;
    private double totalPrice;

    // -------------------------------------------------------
    // Constructors
    // -------------------------------------------------------
    public Booking() {}

    public Booking(String bookingId, String flightId, String passengerId, String seatNumber,
                   String bookingStatus, LocalDateTime bookingDate, double totalPrice) {
        this.bookingId = bookingId;
        this.flightId = flightId;
        this.passengerId = passengerId;
        this.seatNumber = seatNumber;
        this.bookingStatus = bookingStatus;
        this.bookingDate = bookingDate;
        this.totalPrice = totalPrice;
    }

    // -------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------
    public String getBookingId() { return bookingId; }
    public void setBookingId(String bookingId) { this.bookingId = bookingId; }

    public String getFlightId() { return flightId; }
    public void setFlightId(String flightId) { this.flightId = flightId; }

    public String getPassengerId() { return passengerId; }
    public void setPassengerId(String passengerId) { this.passengerId = passengerId; }

    public String getSeatNumber() { return seatNumber; }
    public void setSeatNumber(String seatNumber) { this.seatNumber = seatNumber; }

    public String getBookingStatus() { return bookingStatus; }
    public void setBookingStatus(String bookingStatus) { this.bookingStatus = bookingStatus; }

    public LocalDateTime getBookingDate() { return bookingDate; }
    public void setBookingDate(LocalDateTime bookingDate) { this.bookingDate = bookingDate; }

    public double getTotalPrice() { return totalPrice; }
    public void setTotalPrice(double totalPrice) { this.totalPrice = totalPrice; }

    // -------------------------------------------------------
    // JSON-compatible map representation
    // -------------------------------------------------------
    public Map<String, Object> toJsonObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("bookingId", bookingId);
        map.put("flightId", flightId);
        map.put("passengerId", passengerId);
        map.put("seatNumber", seatNumber);
        map.put("bookingStatus", bookingStatus);
        map.put("bookingDate", bookingDate != null ? bookingDate.toString() : null);
        map.put("totalPrice", totalPrice);
        return map;
    }

    @Override
    public String toString() {
        return "Booking{" +
                "bookingId='" + bookingId + '\'' +
                ", flightId='" + flightId + '\'' +
                ", passengerId='" + passengerId + '\'' +
                ", seatNumber='" + seatNumber + '\'' +
                ", bookingStatus='" + bookingStatus + '\'' +
                ", bookingDate=" + bookingDate +
                ", totalPrice=" + totalPrice +
                '}';
    }
}
