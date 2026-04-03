package dao;

import exception.DatabaseException;
import model.Passenger;
import util.DBConnection;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for the passengers table.
 */
public class PassengerDAO {

    private static final Logger logger = LoggerFactory.getLogger(PassengerDAO.class);
    private final DBConnection dbPool = DBConnection.getInstance();

    // -------------------------------------------------------
    // INSERT a new passenger
    // -------------------------------------------------------
    public void insertPassenger(Passenger p) {
        String sql = "INSERT INTO passengers (passenger_id, name, email, phone, registered_at) VALUES (?,?,?,?,?)";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, p.getPassengerId());
                ps.setString(2, p.getName());
                ps.setString(3, p.getEmail());
                ps.setString(4, p.getPhone());
                ps.setTimestamp(5, p.getRegisteredAt() != null ? Timestamp.valueOf(p.getRegisteredAt()) : Timestamp.valueOf(java.time.LocalDateTime.now()));
                ps.executeUpdate();
                logger.debug("Inserted passenger: {}", p.getPassengerId());
            }
        } catch (SQLException e) {
            logger.error("Failed to insert passenger: {}", p.getPassengerId(), e);
            throw new DatabaseException("Failed to insert passenger " + p.getPassengerId(), e);
        } finally {
            dbPool.releaseConnection(conn);
        }
    }

    // -------------------------------------------------------
    // FIND passenger by primary key
    // -------------------------------------------------------
    public Passenger findById(String id) {
        String sql = "SELECT * FROM passengers WHERE passenger_id = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, id);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Passenger p = mapResultSet(rs);
                        logger.debug("Found passenger: {}", id);
                        return p;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to find passenger: {}", id, e);
            throw new DatabaseException("Failed to find passenger " + id, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return null;
    }

    // -------------------------------------------------------
    // FIND passenger by email
    // -------------------------------------------------------
    public Passenger findByEmail(String email) {
        String sql = "SELECT * FROM passengers WHERE email = ?";
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, email);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        Passenger p = mapResultSet(rs);
                        logger.debug("Found passenger by email: {}", email);
                        return p;
                    }
                }
            }
        } catch (SQLException e) {
            logger.error("Failed to find passenger by email: {}", email, e);
            throw new DatabaseException("Failed to find passenger by email " + email, e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return null;
    }

    // -------------------------------------------------------
    // GET all passengers
    // -------------------------------------------------------
    public List<Passenger> getAllPassengers() {
        String sql = "SELECT * FROM passengers ORDER BY registered_at DESC";
        List<Passenger> passengers = new ArrayList<>();
        Connection conn = null;
        try {
            conn = dbPool.getConnection();
            try (PreparedStatement ps = conn.prepareStatement(sql);
                 ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    passengers.add(mapResultSet(rs));
                }
            }
            logger.debug("Retrieved {} passengers", passengers.size());
        } catch (SQLException e) {
            logger.error("Failed to retrieve all passengers", e);
            throw new DatabaseException("Failed to retrieve all passengers", e);
        } finally {
            dbPool.releaseConnection(conn);
        }
        return passengers;
    }

    // -------------------------------------------------------
    // Private: map ResultSet row to Passenger object
    // -------------------------------------------------------
    private Passenger mapResultSet(ResultSet rs) throws SQLException {
        Passenger p = new Passenger();
        p.setPassengerId(rs.getString("passenger_id"));
        p.setName(rs.getString("name"));
        p.setEmail(rs.getString("email"));
        p.setPhone(rs.getString("phone"));
        Timestamp reg = rs.getTimestamp("registered_at");
        p.setRegisteredAt(reg != null ? reg.toLocalDateTime() : null);
        return p;
    }
}
