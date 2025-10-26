package servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import utils.DBUtils;
import java.sql.*;

public class DeleteWorkoutServlet extends HttpServlet {
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session==null || session.getAttribute("userId")==null) {
            resp.sendRedirect(req.getContextPath()+"/login.jsp");
            return;
        }
        String id = req.getParameter("id");
        if (id != null) {
            try (Connection conn = DBUtils.getConnection()) {
                PreparedStatement ps = conn.prepareStatement("DELETE FROM workouts WHERE id=?");
                ps.setInt(1, Integer.parseInt(id));
                ps.executeUpdate();
            } catch (Exception e) { e.printStackTrace(); }
        }
        resp.sendRedirect(req.getContextPath()+"/dashboard");
    }
}
