package servlet;

import dao.PassengerDAO;
import model.Passenger;
import util.JsonUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * REST servlet for passenger operations.
 * URL: /api/passengers/*
 */
public class PassengerServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(PassengerServlet.class);
    private PassengerDAO passengerDAO;

    @Override
    public void init() throws ServletException {
        passengerDAO = new PassengerDAO();
        logger.info("PassengerServlet initialized");
    }

    // -------------------------------------------------------
    // POST: Register a new passenger
    // -------------------------------------------------------
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            Map<String, String> params = JsonUtil.parseJsonBody(req);

            String passengerId = params.get("passengerId");
            if (passengerId == null || passengerId.isBlank()) {
                passengerId = "PX" + System.currentTimeMillis();
            }

            String name = params.get("name");
            String email = params.get("email");
            String phone = params.get("phone");

            if (name == null || name.isBlank() || email == null || email.isBlank()) {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorResponse("Name and email are required"));
                return;
            }

            // Check if email already registered
            Passenger existing = passengerDAO.findByEmail(email);
            if (existing != null) {
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.successResponse(existing.toJsonObject()));
                return;
            }

            Passenger passenger = new Passenger(passengerId, name.trim(), email.trim(),
                    phone != null ? phone.trim() : null, LocalDateTime.now());
            passengerDAO.insertPassenger(passenger);

            resp.setStatus(HttpServletResponse.SC_CREATED);
            out.print(JsonUtil.successResponse(passenger.toJsonObject()));
            logger.info("Registered passenger: {} ({})", passengerId, email);

        } catch (Exception e) {
            logger.error("Error registering passenger", e);
            resp.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            resp.getWriter().print(JsonUtil.errorResponse("Internal server error: " + e.getMessage()));
        }
    }

    // -------------------------------------------------------
    // GET: Find passenger by ID
    // -------------------------------------------------------
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            String pathInfo = req.getPathInfo();

            if (pathInfo != null && pathInfo.length() > 1) {
                String passengerId = pathInfo.substring(1);
                Passenger passenger = passengerDAO.findById(passengerId);
                if (passenger != null) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.successResponse(passenger.toJsonObject()));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(JsonUtil.errorResponse("Passenger not found: " + passengerId));
                }
            } else {
                resp.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                out.print(JsonUtil.errorResponse("Passenger ID is required in the path"));
            }
        } catch (Exception e) {
            logger.error("Error in PassengerServlet.doGet", e);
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
        resp.setHeader("Access-Control-Allow-Methods", "GET, POST, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept");
    }
}
