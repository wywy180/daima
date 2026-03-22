package com.example.servlet;

import com.example.config.DatabaseConfig;
import com.example.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

@WebServlet(name = "ReviewServlet", urlPatterns = {"/review/submit"})
public class ReviewServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionManager.isLoggedIn(req)) {
            resp.sendRedirect("/login");
            return;
        }

        int submissionId = Integer.parseInt(req.getParameter("submission_id"));
        int reviewerId = SessionManager.getUserId(req);
        String comment = req.getParameter("comment");
        int rating = Integer.parseInt(req.getParameter("rating"));

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO reviews (submission_id, reviewer_id, comment, rating) VALUES (?, ?, ?, ?)")) {

            stmt.setInt(1, submissionId);
            stmt.setInt(2, reviewerId);
            stmt.setString(3, comment);
            stmt.setInt(4, rating);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            return;
        }

        resp.sendRedirect("/submission/view?id=" + submissionId);
    }
}
