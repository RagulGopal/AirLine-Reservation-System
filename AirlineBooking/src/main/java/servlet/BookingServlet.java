package servlet;

import dao.BookingDAO;
import dao.FlightDAO;
import dao.PassengerDAO;
import exception.BookingNotFoundException;
import exception.FlightFullException;
import model.Booking;
import service.BookingService;
import util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import java.util.Map;

/**
 * REST servlet for booking operations.
 * URL: /api/bookings/*
 */
public class BookingServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(BookingServlet.class);
    private BookingService bookingService;

    @Override
    public void init() throws ServletException {
        bookingService = new BookingService(new BookingDAO(), new FlightDAO(), new PassengerDAO());
        logger.info("BookingServlet initialized");
    }

    // -------------------------------------------------------
    // POST: Create a new booking
    // -------------------------------------------------------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            Map<String, String> params = JsonUtil.parseJsonBody(req);
            Booking booking = bookingService.createBooking(params);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.successResponse(booking.toJsonObject()));
        } catch (FlightFullException e) {
            logger.warn("Flight full: {}", e.getMessage());
            resp.setStatus(409); // Conflict
            resp.getWriter().print(JsonUtil.errorResponse(e.getMessage()));
        } catch (IllegalArgumentException e) {
            logger.warn("Bad request: {}", e.getMessage());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().print(JsonUtil.errorResponse(e.getMessage()));
        } catch (Exception e) {
            logger.error("Error creating booking", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().print(JsonUtil.errorResponse("Internal server error: " + e.getMessage()));
        }
    }

    // -------------------------------------------------------
    // PUT: Cancel a booking — /api/bookings/{id}/cancel
    // -------------------------------------------------------
    @Override
    protected void doPut(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            String pathInfo = req.getPathInfo();
            if (pathInfo == null || !pathInfo.endsWith("/cancel")) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorResponse("Invalid path. Use /api/bookings/{id}/cancel"));
                return;
            }

            // Extract booking ID: /BK12345/cancel → BK12345
            String bookingId = pathInfo.substring(1, pathInfo.lastIndexOf("/cancel"));
            Booking cancelled = bookingService.cancelBooking(bookingId);
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(JsonUtil.successResponse(cancelled.toJsonObject()));
        } catch (BookingNotFoundException e) {
            logger.warn("Booking not found: {}", e.getMessage());
            resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
            resp.getWriter().print(JsonUtil.errorResponse(e.getMessage()));
        } catch (IllegalStateException e) {
            logger.warn("Invalid cancel: {}", e.getMessage());
            resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            resp.getWriter().print(JsonUtil.errorResponse(e.getMessage()));
        } catch (Exception e) {
            logger.error("Error cancelling booking", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().print(JsonUtil.errorResponse("Internal server error: " + e.getMessage()));
        }
    }

    // -------------------------------------------------------
    // GET: Query bookings
    // -------------------------------------------------------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            String pathInfo = req.getPathInfo();
            String passengerId = req.getParameter("passengerId");
            String status = req.getParameter("status");

            // GET /api/bookings/{id}
            if (pathInfo != null && pathInfo.length() > 1 && !pathInfo.contains("/cancel")) {
                String bookingId = pathInfo.substring(1);
                BookingDAO dao = new BookingDAO();
                Booking booking = dao.findById(bookingId);
                if (booking != null) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.successResponse(booking.toJsonObject()));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(JsonUtil.errorResponse("Booking not found: " + bookingId));
                }
                return;
            }

            // GET /api/bookings?passengerId=X
            if (passengerId != null && !passengerId.isBlank()) {
                List<Booking> bookings = bookingService.getBookingsByPassenger(passengerId);
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.successResponse(bookings.stream().map(Booking::toJsonObject).toList()));
                return;
            }

            // GET /api/bookings?status=CONFIRMED
            if ("CONFIRMED".equalsIgnoreCase(status)) {
                List<Booking> bookings = bookingService.getAllConfirmedBookings();
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.successResponse(bookings.stream().map(Booking::toJsonObject).toList()));
                return;
            }

            // Default: all confirmed bookings
            List<Booking> bookings = bookingService.getAllConfirmedBookings();
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(JsonUtil.successResponse(bookings.stream().map(Booking::toJsonObject).toList()));

        } catch (Exception e) {
            logger.error("Error in BookingServlet.doGet", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().print(JsonUtil.errorResponse("Internal server error: " + e.getMessage()));
        }
    }

    @Override
    protected void doOptions(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setStatus(HttpServletResponse.SC_OK);
    }

    private void setCorsHeaders(HttpServletResponse resp) {
        resp.setHeader("Access-Control-Allow-Origin", "*");
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, PUT, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept");
    }
}
