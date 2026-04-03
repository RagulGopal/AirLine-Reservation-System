package model;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Represents an airline flight with route, schedule, pricing, and seat information.
 */
public class Flight {

    private String flightId;
    private String flightNumber;
    private String source;
    private String destination;
    private LocalDateTime departureTime;
    private LocalDateTime arrivalTime;
    private double price;
    private int totalSeats;
    private int availableSeats;
    private String status;

    // -------------------------------------------------------
    // Constructors
    // -------------------------------------------------------
    public Flight() {}

    public Flight(String flightId, String flightNumber, String source, String destination,
                  LocalDateTime departureTime, LocalDateTime arrivalTime, double price,
                  int totalSeats, int availableSeats, String status) {
        this.flightId = flightId;
        this.flightNumber = flightNumber;
        this.source = source;
        this.destination = destination;
        this.departureTime = departureTime;
        this.arrivalTime = arrivalTime;
        this.price = price;
        this.totalSeats = totalSeats;
        this.availableSeats = availableSeats;
        this.status = status;
    }

    // -------------------------------------------------------
    // Getters and Setters
    // -------------------------------------------------------
    public String getFlightId() { return flightId; }
    public void setFlightId(String flightId) { this.flightId = flightId; }

    public String getFlightNumber() { return flightNumber; }
    public void setFlightNumber(String flightNumber) { this.flightNumber = flightNumber; }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public LocalDateTime getDepartureTime() { return departureTime; }
    public void setDepartureTime(LocalDateTime departureTime) { this.departureTime = departureTime; }

    public LocalDateTime getArrivalTime() { return arrivalTime; }
    public void setArrivalTime(LocalDateTime arrivalTime) { this.arrivalTime = arrivalTime; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public int getAvailableSeats() { return availableSeats; }
    public void setAvailableSeats(int availableSeats) { this.availableSeats = availableSeats; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    // -------------------------------------------------------
    // JSON-compatible map representation
    // -------------------------------------------------------
    public Map<String, Object> toJsonObject() {
        Map<String, Object> map = new LinkedHashMap<>();
        map.put("flightId", flightId);
        map.put("flightNumber", flightNumber);
        map.put("source", source);
        map.put("destination", destination);
        map.put("departureTime", departureTime != null ? departureTime.toString() : null);
        map.put("arrivalTime", arrivalTime != null ? arrivalTime.toString() : null);
        map.put("price", price);
        map.put("totalSeats", totalSeats);
        map.put("availableSeats", availableSeats);
        map.put("status", status);
        return map;
    }

    @Override
    public String toString() {
        return "Flight{" +
                "flightId='" + flightId + '\'' +
                ", flightNumber='" + flightNumber + '\'' +
                ", source='" + source + '\'' +
                ", destination='" + destination + '\'' +
                ", departureTime=" + departureTime +
                ", arrivalTime=" + arrivalTime +
                ", price=" + price +
                ", totalSeats=" + totalSeats +
                ", availableSeats=" + availableSeats +
                ", status='" + status + '\'' +
                '}';
    }
}
