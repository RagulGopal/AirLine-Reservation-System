package servlet;

import dao.BookingDAO;
import dao.FlightDAO;
import dao.PassengerDAO;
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
import java.util.Map;

/**
 * REST servlet for revenue analytics.
 * URL: /api/revenue
 */
public class RevenueServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final Logger logger = LoggerFactory.getLogger(RevenueServlet.class);
    private BookingService bookingService;

    @Override
    public void init() throws ServletException {
        bookingService = new BookingService(new BookingDAO(), new FlightDAO(), new PassengerDAO());
        logger.info("RevenueServlet initialized");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        setCorsHeaders(resp);
        resp.setContentType("application/json;charset=UTF-8");

        try (PrintWriter out = resp.getWriter()) {
            Map<String, Object> stats = bookingService.getRevenueStats();
            resp.setStatus(HttpServletResponse.SC_OK);
            out.print(JsonUtil.successResponse(stats));
            logger.info("Revenue stats served");
        } catch (Exception e) {
            logger.error("Error fetching revenue stats", e);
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
