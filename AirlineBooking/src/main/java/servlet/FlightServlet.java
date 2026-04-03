package servlet;

import dao.FlightDAO;
import model.Flight;
import service.FlightService;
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

/**
 * REST servlet for flight operations.
 * URL: /api/flights/*
 */
public class FlightServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(FlightServlet.class);
    private FlightService flightService;

    @Override
    public void init() throws ServletException {
        flightService = new FlightService(new FlightDAO());
        logger.info("FlightServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            String pathInfo = req.getPathInfo();
            String source = req.getParameter("source");
            String destination = req.getParameter("destination");
            String available = req.getParameter("available");
            String sort = req.getParameter("sort");

            // Route: /api/flights/{id}
            if (pathInfo != null && pathInfo.length() > 1) {
                String flightId = pathInfo.substring(1);
                Flight flight = flightService.findById(flightId);
                if (flight != null) {
                    resp.setStatus(HttpServletResponse.SC_OK);
                    out.print(JsonUtil.successResponse(flight.toJsonObject()));
                } else {
                    resp.setStatus(HttpServletResponse.SC_NOT_FOUND);
                    out.print(JsonUtil.errorResponse("Flight not found: " + flightId));
                }
                return;
            }

            // Route search: /api/flights?source=X&destination=Y
            if (source != null && destination != null) {
                List<Flight> flights = flightService.searchByRoute(source, destination);
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.successResponse(flights.stream().map(Flight::toJsonObject).toList()));
                return;
            }

            // Available only: /api/flights?available=true
            if ("true".equalsIgnoreCase(available)) {
                List<Flight> flights = flightService.getAvailableFlights();
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.successResponse(flights.stream().map(Flight::toJsonObject).toList()));
                return;
            }

            // Sort by price: /api/flights?sort=price
            if ("price".equalsIgnoreCase(sort)) {
                List<Flight> flights = flightService.sortByPrice();
                resp.setStatus(HttpServletResponse.SC_OK);
                out.print(JsonUtil.successResponse(flights.stream().map(Flight::toJsonObject).toList()));
                return;
            }

            // Default: all flights
            List<Flight> flights = flightService.getAllFlights();
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(JsonUtil.successResponse(flights.stream().map(Flight::toJsonObject).toList()));

        } catch (Exception e) {
            logger.error("Error in FlightServlet.doGet", e);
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
        resp.setHeader("Access-Control-Allow-Methods", "GET, OPTIONS");
        resp.setHeader("Access-Control-Allow-Headers", "Content-Type, Accept");
    }
}
