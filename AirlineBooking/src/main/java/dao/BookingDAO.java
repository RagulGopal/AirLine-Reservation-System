package dao;

import exception.DatabaseException;
import model.Booking;
import util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.*;

/**
 * Data Access Object for the bookings table.
 */
public class BookingDAO {

    private static final Logger logger = LoggerFactory.getLogger(BookingDAO.class);
    private final DBConnection dbPool = DBConnection.getInstance();

    // -------------------------------------------------------
    // INSERT a new booking
    // -------------------------------------------------------
    public void insertBooking(Booking b) {
        String sql = "INSERT INTO bookings (booking_id, flight_id, passenger_id, seat_number, booking_status, booking_date, total_price) " +
                     "VALUES (?,?,?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, b.getBookingId());
                ps.setString(2, b.getFlightId());
                ps.setString(3, b.getPassengerId());
                ps.setString(4, b.getSeatNumber());
                ps.setString(5, b.getBookingStatus());
                ps.setTimestamp(6, b.getBookingDate() != null ? Timestamp.valueOf(b.getBookingDate()) : Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.setDouble(7, b.getTotalPrice());
                ps.executeUpdate();
                logger.debug("Inserted booking: {}", b.getBookingId());
            }
        } catch (SQLException e) {
            logger.error("Failed to insert booking: {}", b.getBookingId(), e);
            throw new DatabaseException("Failed to insert booking " + b.getBookingId(), e);
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    // -------------------------------------------------------
    // FIND booking by primary key
    // -------------------------------------------------------
    public Booking findById(String id) {
        String sql = "SELECT * FROM bookings WHERE booking_id = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Booking b = mapResultSet(rs);
                        logger.debug("Found booking: {}", id);
                        return b;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to find booking: {}", id, e);
            throw new DatabaseException("Failed to find booking " + id, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return null;
    }

    // -------------------------------------------------------
    // CANCEL a booking (update status)
    // -------------------------------------------------------
    public void cancelBooking(String id) {
        String sql = "UPDATE bookings SET booking_status = 'CANCELLED' WHERE booking_id = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    logger.warn("No booking found to cancel: {}", id);
                }
                logger.debug("Cancelled booking: {}", id);
            }
        } catch (SQLException e) {
            logger.error("Failed to cancel booking: {}", id, e);
            throw new DatabaseException("Failed to cancel booking " + id, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    // -------------------------------------------------------
    // GET bookings by passenger
    // -------------------------------------------------------
    public List<Booking> getBookingsByPassenger(String passengerId) {
        String sql = "SELECT * FROM bookings WHERE passenger_id = ? ORDER BY booking_date DESC";
        List<Booking> bookings = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, passengerId);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        bookings.add(mapResultSet(rs));
                    }
                }
            }
            logger.debug("Bookings for passenger {}: {}", passengerId, bookings.size());
        } catch (SQLException e) {
            logger.error("Failed to get bookings for passenger: {}", passengerId, e);
            throw new DatabaseException("Failed to get bookings for passenger " + passengerId, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return bookings;
    }

    // -------------------------------------------------------
    // GET all confirmed bookings
    // -------------------------------------------------------
    public List<Booking> getAllConfirmedBookings() {
        String sql = "SELECT * FROM bookings WHERE booking_status = 'CONFIRMED' ORDER BY booking_date DESC";
        List<Booking> bookings = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    bookings.add(mapResultSet(rs));
                }
            }
            logger.debug("Confirmed bookings: {}", bookings.size());
        } catch (SQLException e) {
            logger.error("Failed to retrieve confirmed bookings", e);
            throw new DatabaseException("Failed to retrieve confirmed bookings", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return bookings;
    }

    // -------------------------------------------------------
    // CALCULATE total revenue from confirmed bookings
    // -------------------------------------------------------
    public double calculateTotalRevenue() {
        String sql = "SELECT COALESCE(SUM(total_price), 0) AS revenue FROM bookings WHERE booking_status = 'CONFIRMED'";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double revenue = rs.getDouble("revenue");
                    logger.debug("Total revenue: {}", revenue);
                    return revenue;
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to calculate total revenue", e);
            throw new DatabaseException("Failed to calculate total revenue", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return 0.0;
    }

    // -------------------------------------------------------
    // GET revenue grouped by route (JOIN flights + bookings)
    // -------------------------------------------------------
    public List<Map<String, Object>> getRevenueByRoute() {
        String sql = "SELECT f.source, f.destination, " +
                     "COUNT(b.booking_id) AS booking_count, " +
                     "COALESCE(SUM(b.total_price), 0) AS route_revenue " +
                     "FROM bookings b " +
                     "JOIN flights f ON b.flight_id = f.flight_id " +
                     "WHERE b.booking_status = 'CONFIRMED' " +
                     "GROUP BY f.source, f.destination " +
                     "ORDER BY route_revenue DESC";
        List<Map<String, Object>> results = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Map<String, Object> row = new LinkedHashMap<>();
                    row.put("source", rs.getString("source"));
                    row.put("destination", rs.getString("destination"));
                    row.put("route", rs.getString("source") + " → " + rs.getString("destination"));
                    row.put("bookingCount", rs.getInt("booking_count"));
                    row.put("routeRevenue", rs.getDouble("route_revenue"));
                    results.add(row);
                }
            }
            logger.debug("Revenue by route: {} routes", results.size());
        } catch (SQLException e) {
            logger.error("Failed to get revenue by route", e);
            throw new DatabaseException("Failed to get revenue by route", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return results;
    }

    // -------------------------------------------------------
    // GET count by status
    // -------------------------------------------------------
    public int getCountByStatus(String status) {
        String sql = "SELECT COUNT(*) AS cnt FROM bookings WHERE booking_status = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, status);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        return rs.getInt("cnt");
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to get count by status: {}", status, e);
            throw new DatabaseException("Failed to get count by status " + status, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return 0;
    }

    // -------------------------------------------------------
    // CALCULATE lost revenue (sum of cancelled bookings)
    // -------------------------------------------------------
    public double calculateLostRevenue() {
        String sql = "SELECT COALESCE(SUM(total_price), 0) AS lost FROM bookings WHERE booking_status = 'CANCELLED'";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getDouble("lost");
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to calculate lost revenue", e);
            throw new DatabaseException("Failed to calculate lost revenue", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return 0.0;
    }

    // -------------------------------------------------------
    // Private: map ResultSet row to Booking object
    // -------------------------------------------------------
    private Booking mapResultSet(ResultSet rs) throws SQLException {
        Booking b = new Booking();
        b.setBookingId(rs.getString("booking_id"));
        b.setFlightId(rs.getString("flight_id"));
        b.setPassengerId(rs.getString("passenger_id"));
        b.setSeatNumber(rs.getString("seat_number"));
        b.setBookingStatus(rs.getString("booking_status"));
        Timestamp bd = rs.getTimestamp("booking_date");
        b.setBookingDate(bd != null ? bd.toLocalDateTime() : null);
        b.setTotalPrice(rs.getDouble("total_price"));
        return b;
    }
}
