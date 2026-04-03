package service;

import dao.BookingDAO;
import dao.FlightDAO;
import dao.PassengerDAO;
import exception.BookingNotFoundException;
import exception.FlightFullException;
import model.Booking;
import model.Flight;
import model.Passenger;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.*;

/**
 * Business service layer for booking operations.
 * Handles booking creation with thread-safe seat allocation, cancellation with seat restoration,
 * and revenue analytics.
 */
public class BookingService {

    private static final Logger logger = LoggerFactory.getLogger(BookingService.class);

    private final BookingDAO bookingDAO;
    private final FlightDAO flightDAO;
    private final PassengerDAO passengerDAO;

    // Lock object for synchronized seat allocation
    private static final Object SEAT_LOCK = new Object();

    // Constructor injection
    public BookingService(BookingDAO bookingDAO, FlightDAO flightDAO, PassengerDAO passengerDAO) {
        this.bookingDAO = bookingDAO;
        this.flightDAO = flightDAO;
        this.passengerDAO = passengerDAO;
    }

    // -------------------------------------------------------
    // CREATE a new booking (thread-safe)
    // -------------------------------------------------------
    public Booking createBooking(Map<String, String> params) {
        String passengerId = params.get("passengerId");
        String flightId = params.get("flightId");
        String seatNumber = params.get("seatNumber");

        // Validate passenger exists
        Passenger passenger = passengerDAO.findById(passengerId);
        if (passenger == null) {
            throw new IllegalArgumentException("Passenger not found: " + passengerId);
        }

        synchronized (SEAT_LOCK) {
            // Validate flight exists and has available seats
            Flight flight = flightDAO.findById(flightId);
            if (flight == null) {
                throw new IllegalArgumentException("Flight not found: " + flightId);
            }
            if (flight.getAvailableSeats() <= 0) {
                throw new FlightFullException(flightId, flight.getAvailableSeats());
            }

            // Generate booking ID
            String bookingId = "BK" + System.currentTimeMillis();

            // Auto-assign seat if not provided
            if (seatNumber == null || seatNumber.isBlank()) {
                seatNumber = generateSeatNumber(flight.getTotalSeats(), flight.getAvailableSeats());
            }

            // Build Booking object
            Booking booking = new Booking();
            booking.setBookingId(bookingId);
            booking.setFlightId(flightId);
            booking.setPassengerId(passengerId);
            booking.setSeatNumber(seatNumber);
            booking.setBookingStatus("CONFIRMED");
            booking.setBookingDate(LocalDateTime.now());
            booking.setTotalPrice(flight.getPrice());

            // Persist booking
            bookingDAO.insertBooking(booking);

            // Atomically decrement available seats
            flightDAO.updateAvailableSeats(flightId, flight.getAvailableSeats() - 1);

            logger.info("✅ Booking {} confirmed — Flight: {}, Passenger: {}, Seat: {}",
                    bookingId, flightId, passengerId, seatNumber);

            if (flight.getAvailableSeats() - 1 < 10) {
                logger.warn("⚠ Flight {} now has only {} seats remaining after booking {}",
                        flightId, flight.getAvailableSeats() - 1, bookingId);
            }

            return booking;
        }
    }

    // -------------------------------------------------------
    // CANCEL a booking and restore seat
    // -------------------------------------------------------
    public Booking cancelBooking(String bookingId) {
        Booking booking = bookingDAO.findById(bookingId);
        if (booking == null) {
            throw new BookingNotFoundException(bookingId);
        }
        if ("CANCELLED".equals(booking.getBookingStatus())) {
            throw new IllegalStateException("Booking " + bookingId + " is already cancelled");
        }

        synchronized (SEAT_LOCK) {
            // Cancel the booking
            bookingDAO.cancelBooking(bookingId);

            // Restore seat on the flight
            Flight flight = flightDAO.findById(booking.getFlightId());
            if (flight != null) {
                flightDAO.updateAvailableSeats(flight.getFlightId(), flight.getAvailableSeats() + 1);
                logger.info("Seat restored on flight {} — now {} available", flight.getFlightId(), flight.getAvailableSeats() + 1);
            }
        }

        booking.setBookingStatus("CANCELLED");
        logger.info("❌ Booking {} cancelled", bookingId);
        return booking;
    }

    // -------------------------------------------------------
    // GET bookings by passenger
    // -------------------------------------------------------
    public List<Booking> getBookingsByPassenger(String passengerId) {
        if (passengerId == null || passengerId.isBlank()) {
            throw new IllegalArgumentException("Passenger ID is required");
        }
        return bookingDAO.getBookingsByPassenger(passengerId.trim());
    }

    // -------------------------------------------------------
    // GET all confirmed bookings
    // -------------------------------------------------------
    public List<Booking> getAllConfirmedBookings() {
        return bookingDAO.getAllConfirmedBookings();
    }

    // -------------------------------------------------------
    // CALCULATE total revenue
    // -------------------------------------------------------
    public double calculateTotalRevenue() {
        return bookingDAO.calculateTotalRevenue();
    }

    // -------------------------------------------------------
    // GET comprehensive revenue stats
    // -------------------------------------------------------
    public Map<String, Object> getRevenueStats() {
        Map<String, Object> stats = new LinkedHashMap<>();
        stats.put("totalRevenue", bookingDAO.calculateTotalRevenue());
        stats.put("confirmedCount", bookingDAO.getCountByStatus("CONFIRMED"));
        stats.put("cancelledCount", bookingDAO.getCountByStatus("CANCELLED"));
        stats.put("lostRevenue", bookingDAO.calculateLostRevenue());
        stats.put("revenueByRoute", bookingDAO.getRevenueByRoute());
        logger.info("Revenue stats generated: total=₹{}, confirmed={}, cancelled={}",
                stats.get("totalRevenue"), stats.get("confirmedCount"), stats.get("cancelledCount"));
        return stats;
    }

    // -------------------------------------------------------
    // Private: generate seat number based on row/column logic
    // -------------------------------------------------------
    private String generateSeatNumber(int totalSeats, int availableSeats) {
        int bookedCount = totalSeats - availableSeats;
        int seatsPerRow = 6; // A B C D E F
        int row = (bookedCount / seatsPerRow) + 1;
        int col = bookedCount % seatsPerRow;
        char colLetter = (char) ('A' + col);
        return row + "" + colLetter;
    }
}
