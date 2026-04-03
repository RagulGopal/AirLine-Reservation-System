package service;

import dao.FlightDAO;
import model.Flight;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;

/**
 * Business service layer for flight operations.
 * Wraps DAO calls with business logic, validation, and context-rich error messages.
 */
public class FlightService {

    private static final Logger logger = LoggerFactory.getLogger(FlightService.class);
    private final FlightDAO flightDAO;

    // Constructor injection
    public FlightService(FlightDAO flightDAO) {
        this.flightDAO = flightDAO;
    }

    // -------------------------------------------------------
    // GET all flights
    // -------------------------------------------------------
    public List<Flight> getAllFlights() {
        try {
            List<Flight> flights = flightDAO.getAllFlights();
            flights.forEach(this::logLowSeatWarning);
            logger.info("Retrieved {} total flights", flights.size());
            return flights;
        } catch (Exception e) {
            logger.error("Error retrieving all flights", e);
            throw new RuntimeException("Unable to retrieve flights: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // SEARCH flights by route
    // -------------------------------------------------------
    public List<Flight> searchByRoute(String source, String destination) {
        if (source == null || source.isBlank() || destination == null || destination.isBlank()) {
            throw new IllegalArgumentException("Source and destination are required for route search");
        }
        try {
            List<Flight> flights = flightDAO.searchByRoute(source.trim(), destination.trim());
            flights.forEach(this::logLowSeatWarning);
            logger.info("Route search {}→{}: {} results", source, destination, flights.size());
            return flights;
        } catch (Exception e) {
            logger.error("Error searching flights by route {}→{}", source, destination, e);
            throw new RuntimeException("Unable to search flights: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // GET available flights (seats > 0)
    // -------------------------------------------------------
    public List<Flight> getAvailableFlights() {
        try {
            List<Flight> flights = flightDAO.getAvailableFlights();
            flights.forEach(this::logLowSeatWarning);
            logger.info("Available flights: {}", flights.size());
            return flights;
        } catch (Exception e) {
            logger.error("Error retrieving available flights", e);
            throw new RuntimeException("Unable to retrieve available flights: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // SORT flights by price
    // -------------------------------------------------------
    public List<Flight> sortByPrice() {
        try {
            List<Flight> flights = flightDAO.sortByPrice();
            logger.info("Flights sorted by price: {} results", flights.size());
            return flights;
        } catch (Exception e) {
            logger.error("Error sorting flights by price", e);
            throw new RuntimeException("Unable to sort flights: " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // FIND flight by ID
    // -------------------------------------------------------
    public Flight findById(String flightId) {
        if (flightId == null || flightId.isBlank()) {
            throw new IllegalArgumentException("Flight ID is required");
        }
        try {
            Flight flight = flightDAO.findById(flightId.trim());
            if (flight != null) {
                logLowSeatWarning(flight);
            }
            return flight;
        } catch (Exception e) {
            logger.error("Error finding flight: {}", flightId, e);
            throw new RuntimeException("Unable to find flight " + flightId + ": " + e.getMessage(), e);
        }
    }

    // -------------------------------------------------------
    // Business rule: warn if seats are running low
    // -------------------------------------------------------
    private void logLowSeatWarning(Flight flight) {
        if (flight.getAvailableSeats() < 10 && flight.getAvailableSeats() > 0) {
            logger.warn("⚠ Flight {} ({}) has only {} seats remaining!",
                    flight.getFlightId(), flight.getFlightNumber(), flight.getAvailableSeats());
        }
    }
}
