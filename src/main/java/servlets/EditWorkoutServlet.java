package servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import utils.DBUtils;
import java.sql.*;
import models.Workout;

public class EditWorkoutServlet extends HttpServlet {
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session==null || session.getAttribute("userId")==null) {
            resp.sendRedirect(req.getContextPath()+"/login.jsp");
            return;
        }
        String id = req.getParameter("id");
        if (id==null) { resp.sendRedirect(req.getContextPath()+"/dashboard"); return; }
        try (Connection conn = DBUtils.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM workouts WHERE id=?");
            ps.setInt(1, Integer.parseInt(id));
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Workout w = new Workout();
                w.setId(rs.getInt("id"));
                w.setUserId(rs.getInt("user_id"));
                w.setType(rs.getString("type"));
                w.setDuration(rs.getInt("duration"));
                w.setDistance(rs.getDouble("distance"));
                w.setCalories(rs.getInt("calories"));
                w.setNotes(rs.getString("notes"));
                w.setDate(rs.getDate("date"));
                req.setAttribute("workout", w);
            }
        } catch (Exception e) { e.printStackTrace(); }
        req.getRequestDispatcher("/editWorkout.jsp").forward(req, resp);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        if (session==null || session.getAttribute("userId")==null) {
            resp.sendRedirect(req.getContextPath()+"/login.jsp");
            return;
        }
        String id = req.getParameter("id");
        String duration = req.getParameter("duration");
        String distance = req.getParameter("distance");
        String calories = req.getParameter("calories");
        String notes = req.getParameter("notes");
        if (id==null) { resp.sendRedirect(req.getContextPath()+"/dashboard"); return; }
        try {
            int d = Integer.parseInt(duration);
            double dist = Double.parseDouble(distance);
            int cal = Integer.parseInt(calories);
            if (d <= 0) {
                req.setAttribute("error", "Duration must be greater than 0.");
                req.getRequestDispatcher("/editWorkout.jsp").forward(req, resp);
                return;
            }
            if (dist < 0) {
                req.setAttribute("error", "Distance cannot be negative.");
                req.getRequestDispatcher("/editWorkout.jsp").forward(req, resp);
                return;
            }
            if (cal < 0) {
                req.setAttribute("error", "Calories cannot be negative.");
                req.getRequestDispatcher("/editWorkout.jsp").forward(req, resp);
                return;
            }
        } catch (NumberFormatException nfe) {
            req.setAttribute("error", "Please enter valid numbers for duration, distance, and calories.");
            req.getRequestDispatcher("/editWorkout.jsp").forward(req, resp);
            return;
        }
        try (Connection conn = DBUtils.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("UPDATE workouts SET duration=?,distance=?,calories=?,notes=? WHERE id=?");
            ps.setInt(1, Integer.parseInt(duration));
            ps.setDouble(2, Double.parseDouble(distance));
            ps.setInt(3, Integer.parseInt(calories));
            ps.setString(4, notes);
            ps.setInt(5, Integer.parseInt(id));
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
        resp.sendRedirect(req.getContextPath()+"/dashboard");
    }
}
