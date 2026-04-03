package exception;

/**
 * Thrown when a booking is attempted on a flight with zero available seats.
 */
public class FlightFullException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final String flightId;
    private final int availableSeats;

    public FlightFullException(String flightId, int availableSeats) {
        super("Flight " + flightId + " is full — available seats: " + availableSeats);
        this.flightId = flightId;
        this.availableSeats = availableSeats;
    }

    public String getFlightId() { return flightId; }
    public int getAvailableSeats() { return availableSeats; }

    @Override
    public String getMessage() {
        return super.getMessage();
    }

    @Override
    public Throwable getCause() {
        return super.getCause();
    }
}
