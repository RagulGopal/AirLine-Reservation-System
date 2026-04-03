package thread;

import exception.FlightFullException;
import model.Booking;
import service.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

/**
 * Runnable that simulates a concurrent booking attempt.
 * Used by the concurrent-test page to demonstrate race conditions and thread-safe seat allocation.
 */
public class BookingThread implements Runnable {

    private static final Logger logger = LoggerFactory.getLogger(BookingThread.class);

    private final String flightId;
    private final String passengerId;
    private final BookingService service;
    private final List<String> log;
    private final CountDownLatch latch;
    private final String threadName;

    public BookingThread(String flightId, String passengerId, BookingService service,
                         List<String> log, CountDownLatch latch) {
        this.flightId = flightId;
        this.passengerId = passengerId;
        this.service = service;
        this.log = log;
        this.latch = latch;
        this.threadName = Thread.currentThread().getName();
    }

    @Override
    public void run() {
        String name = Thread.currentThread().getName();
        log.add("[" + name + "] Attempting booking for flight " + flightId);
        logger.info("[{}] Attempting booking for flight {}", name, flightId);

        try {
            Map<String, String> params = Map.of(
                    "flightId", flightId,
                    "passengerId", passengerId
            );
            Booking booking = service.createBooking(params);
            String msg = "[" + name + "] ✅ Booking " + booking.getBookingId() +
                         " confirmed — Seat " + booking.getSeatNumber();
            log.add(msg);
            logger.info(msg);
        } catch (FlightFullException e) {
            String msg = "[" + name + "] ❌ Flight full — booking rejected";
            log.add(msg);
            logger.warn(msg);
        } catch (Exception e) {
            String msg = "[" + name + "] ⚠ Error: " + e.getMessage();
            log.add(msg);
            logger.error(msg, e);
        } finally {
            latch.countDown();
        }
    }
}
