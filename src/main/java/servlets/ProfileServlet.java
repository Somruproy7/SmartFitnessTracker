package servlets;

import utils.DBUtils;
import utils.PasswordUtils;

import javax.servlet.ServletException;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

public class ProfileServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        int userId = (int) session.getAttribute("userId");
        try (Connection conn = DBUtils.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT name,email FROM users WHERE id=?");
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                req.setAttribute("name", rs.getString("name"));
                req.setAttribute("email", rs.getString("email"));
            }
        } catch (SQLException e) { e.printStackTrace(); }
        req.getRequestDispatcher("/profile.jsp").forward(req, resp);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect(req.getContextPath() + "/login.jsp");
            return;
        }
        int userId = (int) session.getAttribute("userId");
        String name = req.getParameter("name");
        String email = req.getParameter("email");
        String currentPw = req.getParameter("currentPassword");
        String newPw = req.getParameter("newPassword");
        String confirmPw = req.getParameter("confirmPassword");

        if (name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            req.setAttribute("error", "Name and email are required.");
            doGet(req, resp);
            return;
        }

        try (Connection conn = DBUtils.getConnection()) {
            // Verify current password only if a new one is requested
            boolean changePassword = newPw != null && !newPw.trim().isEmpty();
            if (changePassword) {
                PreparedStatement ps0 = conn.prepareStatement("SELECT password FROM users WHERE id=?");
                ps0.setInt(1, userId);
                ResultSet rs0 = ps0.executeQuery();
                if (!rs0.next() || !PasswordUtils.verify(currentPw, rs0.getString(1))) {
                    req.setAttribute("error", "Current password is incorrect.");
                    doGet(req, resp);
                    return;
                }
                if (!newPw.equals(confirmPw)) {
                    req.setAttribute("error", "New passwords do not match.");
                    doGet(req, resp);
                    return;
                }
            }

            if (changePassword) {
                PreparedStatement ps = conn.prepareStatement("UPDATE users SET name=?, email=?, password=? WHERE id=?");
                ps.setString(1, name.trim());
                ps.setString(2, email.trim());
                ps.setString(3, PasswordUtils.hash(newPw));
                ps.setInt(4, userId);
                ps.executeUpdate();
            } else {
                PreparedStatement ps = conn.prepareStatement("UPDATE users SET name=?, email=? WHERE id=?");
                ps.setString(1, name.trim());
                ps.setString(2, email.trim());
                ps.setInt(3, userId);
                ps.executeUpdate();
            }
            session.setAttribute("user", name.trim());
            req.setAttribute("success", "Profile updated successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
            req.setAttribute("error", "Could not update profile (email may already be used).");
        }
        doGet(req, resp);
    }
}
