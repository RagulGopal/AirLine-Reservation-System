package util;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.LinkedBlockingQueue;

/**
 * Thread-safe singleton database connection pool.
 * Loads configuration from db.properties on the classpath.
 * Uses a LinkedBlockingQueue to manage pooled JDBC connections.
 */
public final class DBConnection {

    private static final Logger logger = LoggerFactory.getLogger(DBConnection.class);

    private static volatile DBConnection instance;

    private final LinkedBlockingQueue<Connection> connectionPool;
    private final String url;
    private final String username;
    private final String password;
    private final int maxConnections;

    // -------------------------------------------------------
    // Private constructor — loads properties, registers driver, fills pool
    // -------------------------------------------------------
    private DBConnection() {
        Properties props = new Properties();
        try (InputStream is = Thread.currentThread().getContextClassLoader().getResourceAsStream("db.properties")) {
            if (is == null) {
                throw new RuntimeException("db.properties not found on classpath");
            }
            props.load(is);
        } catch (IOException e) {
            logger.error("Failed to load db.properties", e);
            throw new RuntimeException("Failed to load db.properties", e);
        }

        this.url = props.getProperty("db.url");
        this.username = props.getProperty("db.username");
        this.password = props.getProperty("db.password");
        String driver = props.getProperty("db.driver");
        this.maxConnections = Integer.parseInt(props.getProperty("db.pool.maxConnections", "10"));

        // Register JDBC driver
        try {
            Class.forName(driver);
            logger.info("PostgreSQL JDBC driver registered: {}", driver);
        } catch (ClassNotFoundException e) {
            logger.error("JDBC driver class not found: {}", driver, e);
            throw new RuntimeException("JDBC driver not found: " + driver, e);
        }

        // Initialize connection pool
        this.connectionPool = new LinkedBlockingQueue<>(maxConnections);
        for (int i = 0; i < maxConnections; i++) {
            try {
                Connection conn = DriverManager.getConnection(url, username, password);
                connectionPool.offer(conn);
                logger.debug("Pooled connection {} of {} created", i + 1, maxConnections);
            } catch (SQLException e) {
                logger.error("Failed to create pooled connection {} of {}", i + 1, maxConnections, e);
                throw new RuntimeException("Unable to initialize connection pool", e);
            }
        }
        logger.info("Connection pool initialized with {} connections", connectionPool.size());
    }

    // -------------------------------------------------------
    // Double-checked locking singleton accessor
    // -------------------------------------------------------
    public static DBConnection getInstance() {
        if (instance == null) {
            synchronized (DBConnection.class) {
                if (instance == null) {
                    instance = new DBConnection();
                }
            }
        }
        return instance;
    }

    // -------------------------------------------------------
    // Borrow a connection from the pool (blocks if empty)
    // -------------------------------------------------------
    public Connection getConnection() {
        try {
            Connection conn = connectionPool.take();
            if (conn.isClosed()) {
                logger.warn("Stale connection detected — creating replacement");
                conn = DriverManager.getConnection(url, username, password);
            }
            logger.debug("Connection borrowed — pool size: {}", connectionPool.size());
            return conn;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            logger.error("Interrupted while waiting for connection", e);
            throw new RuntimeException("Interrupted while acquiring connection", e);
        } catch (SQLException e) {
            logger.error("Failed to validate/replace connection", e);
            throw new RuntimeException("Failed to acquire connection", e);
        }
    }

    // -------------------------------------------------------
    // Return a connection to the pool
    // -------------------------------------------------------
    public void releaseConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    connectionPool.offer(conn);
                    logger.debug("Connection returned — pool size: {}", connectionPool.size());
                } else {
                    logger.warn("Attempted to return a closed connection — creating replacement");
                    Connection replacement = DriverManager.getConnection(url, username, password);
                    connectionPool.offer(replacement);
                }
            } catch (SQLException e) {
                logger.error("Error returning connection to pool", e);
            }
        }
    }

    // -------------------------------------------------------
    // Close all connections and drain the pool
    // -------------------------------------------------------
    public void closeAll() {
        logger.info("Closing all {} pooled connections", connectionPool.size());
        for (Connection conn : connectionPool) {
            try {
                if (conn != null && !conn.isClosed()) {
                    conn.close();
                }
            } catch (SQLException e) {
                logger.error("Error closing pooled connection", e);
            }
        }
        connectionPool.clear();
        logger.info("All pooled connections closed");
    }
}
