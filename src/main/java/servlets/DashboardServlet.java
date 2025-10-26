package servlets;

import java.io.IOException;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import utils.DBUtils;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DashboardServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session==null || session.getAttribute("userId")==null) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        int userId = (int) session.getAttribute("userId");

        // Load workouts for display and aggregate for charts
        List<String[]> rows = new ArrayList<>();
        int runningCal=0, walkingCal=0, cyclingCal=0, gymCal=0;
        int[] weeklyDur = new int[4];

        String q = request.getParameter("q");
        String typeFilter = request.getParameter("type");
        String from = request.getParameter("from"); // yyyy-MM-dd
        String to = request.getParameter("to");     // yyyy-MM-dd
        String durMin = request.getParameter("durMin");
        String durMax = request.getParameter("durMax");
        try (Connection conn = DBUtils.getConnection()) {
            StringBuilder sql = new StringBuilder("SELECT * FROM workouts WHERE user_id=?");
            if (typeFilter != null && !typeFilter.isEmpty()) {
                sql.append(" AND type=?");
            }
            if (q != null && !q.trim().isEmpty()) {
                sql.append(" AND (notes LIKE ? OR type LIKE ?)");
            }
            if (from != null && !from.isEmpty()) {
                sql.append(" AND date >= ?");
            }
            if (to != null && !to.isEmpty()) {
                sql.append(" AND date <= ?");
            }
            if (durMin != null && !durMin.isEmpty()) {
                sql.append(" AND duration >= ?");
            }
            if (durMax != null && !durMax.isEmpty()) {
                sql.append(" AND duration <= ?");
            }
            sql.append(" ORDER BY date ASC");
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            int idx = 1;
            ps.setInt(idx++, userId);
            if (typeFilter != null && !typeFilter.isEmpty()) {
                ps.setString(idx++, typeFilter);
            }
            if (q != null && !q.trim().isEmpty()) {
                String like = "%" + q.trim() + "%";
                ps.setString(idx++, like);
                ps.setString(idx++, like);
            }
            if (from != null && !from.isEmpty()) {
                ps.setDate(idx++, java.sql.Date.valueOf(from));
            }
            if (to != null && !to.isEmpty()) {
                ps.setDate(idx++, java.sql.Date.valueOf(to));
            }
            if (durMin != null && !durMin.isEmpty()) {
                ps.setInt(idx++, Integer.parseInt(durMin));
            }
            if (durMax != null && !durMax.isEmpty()) {
                ps.setInt(idx++, Integer.parseInt(durMax));
            }
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new String[] {
                    rs.getString("type"),
                    String.valueOf(rs.getInt("duration")),
                    String.valueOf(rs.getDouble("distance")),
                    String.valueOf(rs.getInt("calories")),
                    rs.getString("notes"),
                    String.valueOf(rs.getDate("date")),
                    String.valueOf(rs.getInt("id"))
                });
                String type = rs.getString("type");
                int dur = rs.getInt("duration");
                int cal = rs.getInt("calories");
                java.sql.Date date = rs.getDate("date");
                if (type.equalsIgnoreCase("Running")) runningCal += cal;
                else if (type.equalsIgnoreCase("Walking")) walkingCal += cal;
                else if (type.equalsIgnoreCase("Cycling")) cyclingCal += cal;
                else if (type.equalsIgnoreCase("Gym")) gymCal += cal;
                int day = date.toLocalDate().getDayOfMonth();
                if (day <= 7) weeklyDur[0] += dur;
                else if (day <= 14) weeklyDur[1] += dur;
                else if (day <= 21) weeklyDur[2] += dur;
                else weeklyDur[3] += dur;
            }
            rs.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }

        request.setAttribute("workouts", rows);
        request.setAttribute("runningCal", runningCal);
        request.setAttribute("walkingCal", walkingCal);
        request.setAttribute("cyclingCal", cyclingCal);
        request.setAttribute("gymCal", gymCal);
        request.setAttribute("weeklyDur", weeklyDur);
        request.getRequestDispatcher("/dashboard.jsp").forward(request, response);
    }

    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        doGet(req, resp);
    }
}
