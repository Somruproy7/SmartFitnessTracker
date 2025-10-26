package servlets;

import java.io.IOException;
import java.io.PrintWriter;
import javax.servlet.ServletException;
import javax.servlet.http.*;
import utils.DBUtils;
import ml.ActivityClassifier;
import java.sql.*;

public class TestServlet extends HttpServlet {
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html");
        PrintWriter out = response.getWriter();
        out.println("<html><body>");
        out.println("<h2>System Test</h2>");
        
        // Test 1: Database Connection
        out.println("<h3>1. Database Connection Test</h3>");
        try (Connection conn = DBUtils.getConnection()) {
            out.println("<p style='color:green'>✓ Database connected successfully!</p>");
            
            // Check tables
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM users");
            if (rs.next()) {
                out.println("<p>Users table: " + rs.getInt("cnt") + " records</p>");
            }
            rs = stmt.executeQuery("SELECT COUNT(*) as cnt FROM workouts");
            if (rs.next()) {
                out.println("<p>Workouts table: " + rs.getInt("cnt") + " records</p>");
            }
        } catch (Exception e) {
            out.println("<p style='color:red'>✗ Database error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        }
        
        // Test 2: ML Classifier
        out.println("<h3>2. ML Classifier Test</h3>");
        try {
            String arffPath = getServletContext().getRealPath("/WEB-INF/dataset.arff");
            out.println("<p>ARFF Path: " + arffPath + "</p>");
            
            ActivityClassifier clf = new ActivityClassifier(arffPath);
            String prediction = clf.predict(30, 5.2, 320);
            out.println("<p style='color:green'>✓ ML Prediction works!</p>");
            out.println("<p>Test prediction (30 mins, 5.2 km, 320 cal): <b>" + prediction + "</b></p>");
        } catch (Exception e) {
            out.println("<p style='color:red'>✗ ML Classifier error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        }
        
        out.println("</body></html>");
    }
}
