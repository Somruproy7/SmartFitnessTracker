package servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import utils.DBUtils;
import java.sql.*;
import ml.ActivityClassifier;

public class AddWorkoutServlet extends HttpServlet {
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("userId") == null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        int userId = (int) session.getAttribute("userId");
        String durationStr = request.getParameter("duration");
        String distanceStr = request.getParameter("distance");
        String caloriesStr = request.getParameter("calories");
        String notes = request.getParameter("notes");
        String typeOverride = request.getParameter("typeOverride");

        if (durationStr == null || distanceStr == null || caloriesStr == null ||
            durationStr.trim().isEmpty() || distanceStr.trim().isEmpty() || caloriesStr.trim().isEmpty()) {
            request.setAttribute("error", "Duration, distance, and calories are required.");
            request.getRequestDispatcher("/addWorkout.jsp").forward(request, response);
            return;
        }

        double duration, distance, calories;
        try {
            duration = Double.parseDouble(durationStr);
            distance = Double.parseDouble(distanceStr);
            calories = Double.parseDouble(caloriesStr);
        } catch (NumberFormatException nfe) {
            request.setAttribute("error", "Please enter valid numbers for duration, distance, and calories.");
            request.getRequestDispatcher("/addWorkout.jsp").forward(request, response);
            return;
        }
        if (duration <= 0) {
            request.setAttribute("error", "Duration must be greater than 0.");
            request.getRequestDispatcher("/addWorkout.jsp").forward(request, response);
            return;
        }
        if (distance < 0) {
            request.setAttribute("error", "Distance cannot be negative.");
            request.getRequestDispatcher("/addWorkout.jsp").forward(request, response);
            return;
        }
        if (calories < 0) {
            request.setAttribute("error", "Calories cannot be negative.");
            request.getRequestDispatcher("/addWorkout.jsp").forward(request, response);
            return;
        }

        String predicted = "Unknown";
        try {
            String arff = getServletContext().getRealPath("/WEB-INF/dataset.arff");
            ActivityClassifier clf = new ActivityClassifier(arff);
            predicted = clf.predict(duration, distance, calories);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Heuristic correction layer to improve obvious cases
        try {
            if (distance == 0 && calories > 0) {
                predicted = "Gym";
            } else if (distance >= 10 || calories >= 450) {
                predicted = "Cycling";
            } else if (distance <= 1.2 && duration >= 25 && calories <= 250) {
                predicted = "Walking";
            } else if (duration >= 15 && distance >= 2.5) {
                predicted = "Running";
            }
        } catch (Exception ignored) {}

        // If user explicitly chose a type, respect it over ML
        if (typeOverride != null && !typeOverride.trim().isEmpty()) {
            predicted = typeOverride.trim();
        }

        try (Connection conn = DBUtils.getConnection()) {
            String sql = "INSERT INTO workouts(user_id,type,duration,distance,calories,notes,date) VALUES(?,?,?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, predicted);
            ps.setInt(3, (int) duration);
            ps.setDouble(4, distance);
            ps.setInt(5, (int) calories);
            ps.setString(6, notes);
            ps.setDate(7, new java.sql.Date(System.currentTimeMillis()));
            ps.executeUpdate();
            request.setAttribute("predictedType", predicted);
            request.getRequestDispatcher("/dashboard").forward(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "DB error saving workout.");
            request.getRequestDispatcher("/addWorkout.jsp").forward(request, response);
        }
    }

    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        req.getRequestDispatcher("/addWorkout.jsp").forward(req, resp);
    }
}
