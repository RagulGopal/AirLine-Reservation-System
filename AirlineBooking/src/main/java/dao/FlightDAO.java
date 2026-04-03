package dao;

import exception.DatabaseException;
import model.Flight;
import util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the flights table.
 * All SQL is confined to this class — no raw SQL escapes to the service or servlet layer.
 */
public class FlightDAO {

    private static final Logger logger = LoggerFactory.getLogger(FlightDAO.class);
    private final DBConnection dbPool = DBConnection.getInstance();

    // -------------------------------------------------------
    // INSERT a new flight
    // -------------------------------------------------------
    public void insertFlight(Flight f) {
        String sql = "INSERT INTO flights (flight_id, flight_number, source, destination, departure_time, " +
                     "arrival_time, price, total_seats, available_seats, status) VALUES (?,?,?,?,?,?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, f.getFlightId());
                ps.setString(2, f.getFlightNumber());
                ps.setString(3, f.getSource());
                ps.setString(4, f.getDestination());
                ps.setTimestamp(5, Timestamp.valueOf(f.getDepartureTime()));
                ps.setTimestamp(6, Timestamp.valueOf(f.getArrivalTime()));
                ps.setDouble(7, f.getPrice());
                ps.setInt(8, f.getTotalSeats());
                ps.setInt(9, f.getAvailableSeats());
                ps.setString(10, f.getStatus());
                ps.executeUpdate();
                logger.debug("Inserted flight: {}", f.getFlightId());
            }
        } catch (SQLException e) {
            logger.error("Failed to insert flight: {}", f.getFlightId(), e);
            throw new DatabaseException("Failed to insert flight " + f.getFlightId(), e);
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    // -------------------------------------------------------
    // FIND flight by primary key
    // -------------------------------------------------------
    public Flight findById(String id) {
        String sql = "SELECT * FROM flights WHERE flight_id = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Flight flight = mapResultSet(rs);
                        logger.debug("Found flight: {}", id);
                        return flight;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to find flight: {}", id, e);
            throw new DatabaseException("Failed to find flight " + id, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return null;
    }

    // -------------------------------------------------------
    // GET all flights
    // -------------------------------------------------------
    public List<Flight> getAllFlights() {
        String sql = "SELECT * FROM flights ORDER BY departure_time ASC";
        List<Flight> flights = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSet(rs));
                }
            }
            logger.debug("Retrieved {} flights", flights.size());
        } catch (SQLException e) {
            logger.error("Failed to retrieve all flights", e);
            throw new DatabaseException("Failed to retrieve all flights", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return flights;
    }

    // -------------------------------------------------------
    // SEARCH by route (source → destination)
    // -------------------------------------------------------
    public List<Flight> searchByRoute(String source, String destination) {
        String sql = "SELECT * FROM flights WHERE LOWER(source) = LOWER(?) AND LOWER(destination) = LOWER(?) ORDER BY departure_time ASC";
        List<Flight> flights = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, source);
                ps.setString(2, destination);
                try (ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        flights.add(mapResultSet(rs));
                    }
                }
            }
            logger.debug("Route search {}→{}: {} results", source, destination, flights.size());
        } catch (SQLException e) {
            logger.error("Failed to search flights by route {}→{}", source, destination, e);
            throw new DatabaseException("Failed to search flights by route", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return flights;
    }

    // -------------------------------------------------------
    // GET available flights (seats > 0)
    // -------------------------------------------------------
    public List<Flight> getAvailableFlights() {
        String sql = "SELECT * FROM flights WHERE available_seats > 0 ORDER BY departure_time ASC";
        List<Flight> flights = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSet(rs));
                }
            }
            logger.debug("Available flights: {}", flights.size());
        } catch (SQLException e) {
            logger.error("Failed to retrieve available flights", e);
            throw new DatabaseException("Failed to retrieve available flights", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return flights;
    }

    // -------------------------------------------------------
    // SORT flights by price ascending
    // -------------------------------------------------------
    public List<Flight> sortByPrice() {
        String sql = "SELECT * FROM flights ORDER BY price ASC";
        List<Flight> flights = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    flights.add(mapResultSet(rs));
                }
            }
            logger.debug("Flights sorted by price: {}", flights.size());
        } catch (SQLException e) {
            logger.error("Failed to sort flights by price", e);
            throw new DatabaseException("Failed to sort flights by price", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return flights;
    }

    // -------------------------------------------------------
    // UPDATE available seats for a flight
    // -------------------------------------------------------
    public void updateAvailableSeats(String flightId, int seats) {
        String sql = "UPDATE flights SET available_seats = ? WHERE flight_id = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, seats);
                ps.setString(2, flightId);
                int rows = ps.executeUpdate();
                if (rows == 0) {
                    logger.warn("No flight found to update seats: {}", flightId);
                }
                logger.debug("Updated available seats for flight {} to {}", flightId, seats);
            }
        } catch (SQLException e) {
            logger.error("Failed to update available seats for flight: {}", flightId, e);
            throw new DatabaseException("Failed to update seats for flight " + flightId, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    // -------------------------------------------------------
    // Private: map a ResultSet row to a Flight object
    // -------------------------------------------------------
    private Flight mapResultSet(ResultSet rs) throws SQLException {
        Flight f = new Flight();
        f.setFlightId(rs.getString("flight_id"));
        f.setFlightNumber(rs.getString("flight_number"));
        f.setSource(rs.getString("source"));
        f.setDestination(rs.getString("destination"));
        Timestamp dep = rs.getTimestamp("departure_time");
        f.setDepartureTime(dep != null ? dep.toLocalDateTime() : null);
        Timestamp arr = rs.getTimestamp("arrival_time");
        f.setArrivalTime(arr != null ? arr.toLocalDateTime() : null);
        f.setPrice(rs.getDouble("price"));
        f.setTotalSeats(rs.getInt("total_seats"));
        f.setAvailableSeats(rs.getInt("available_seats"));
        f.setStatus(rs.getString("status"));
        return f;
    }
}
