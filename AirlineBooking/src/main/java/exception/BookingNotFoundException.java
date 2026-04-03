package exception;

/**
 * Thrown when a booking ID is not found in the database.
 */
public class BookingNotFoundException extends RuntimeException {

    private static final long serialVersionUID = 2L;

    private final String bookingId;

    public BookingNotFoundException(String bookingId) {
        super("Booking not found: " + bookingId);
        this.bookingId = bookingId;
    }

    public String getBookingId() { return bookingId; }

    @Override
    public String getMessage() {
        return super.getMessage();
    }

    @Override
    public Throwable getCause() {
        return super.getCause();
    }
}
