package com.example.servlet;

import com.example.config.DatabaseConfig;
import com.example.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "KanbanServlet", urlPatterns = {"/kanban", "/kanban/move"})
public class KanbanServlet extends HttpServlet {
    private TemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        super.init();
        WebApplicationTemplateResolver resolver = new WebApplicationTemplateResolver(
            JakartaServletWebApplication.buildApplication(getServletContext()));
        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML");
        resolver.setCharacterEncoding("UTF-8");
        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionManager.isLoggedIn(req)) {
            resp.sendRedirect("/CodeReviewPlatform/login");
            return;
        }

        String username = SessionManager.getUsername(req);
        String role = SessionManager.getUserRole(req);

        var webApplication = JakartaServletWebApplication.buildApplication(getServletContext());
        var exchange = webApplication.buildExchange(req, resp);
        WebContext context = new WebContext(exchange);
        context.setVariable("username", username);
        context.setVariable("role", role);

        try {
            Map<String, List<KanbanTask>> kanbanBoard = getKanbanBoard();
            context.setVariable("kanbanBoard", kanbanBoard);
            templateEngine.process("kanban", context, resp.getWriter());
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionManager.isLoggedIn(req)) {
            resp.sendRedirect("/CodeReviewPlatform/login");
            return;
        }

        String path = req.getServletPath();
        if ("/kanban/move".equals(path)) {
            try {
                moveTask(req, resp);
            } catch (SQLException e) {
                e.printStackTrace();
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        }
    }

    private Map<String, List<KanbanTask>> getKanbanBoard() throws SQLException {
        Map<String, List<KanbanTask>> board = new HashMap<>();
        board.put("todo", new ArrayList<>());
        board.put("in_progress", new ArrayList<>());
        board.put("review", new ArrayList<>());
        board.put("done", new ArrayList<>());

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "SELECT t.*, u.username as creator_name, a.username as assignee_name, " +
                 "cs.id as submission_id, cs.submit_time " +
                 "FROM tasks t " +
                 "LEFT JOIN users u ON t.creator_id = u.id " +
                 "LEFT JOIN users a ON t.assignee_id = a.id " +
                 "LEFT JOIN code_submissions cs ON t.id = cs.task_id " +
                 "ORDER BY t.created_at DESC")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                KanbanTask task = new KanbanTask();
                task.setId(rs.getInt("id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setStatus(rs.getString("status"));
                task.setCreatorName(rs.getString("creator_name"));
                task.setAssigneeName(rs.getString("assignee_name"));
                task.setAssigneeId(rs.getInt("assignee_id"));
                task.setCreatedAt(rs.getTimestamp("created_at"));
                task.setHasSubmission(rs.getInt("submission_id") > 0);
                task.setSubmissionId(rs.getInt("submission_id"));
                task.setSubmitTime(rs.getTimestamp("submit_time"));

                String status = task.getStatus();
                if (status == null) status = "todo";
                
                List<KanbanTask> column = board.get(status);
                if (column != null) {
                    column.add(task);
                }
            }
        }

        return board;
    }

    private void moveTask(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int taskId = Integer.parseInt(req.getParameter("task_id"));
        String newStatus = req.getParameter("new_status");
        int userId = SessionManager.getUserId(req);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE tasks SET status = ? WHERE id = ?")) {

            stmt.setString(1, newStatus);
            stmt.setInt(2, taskId);
            stmt.executeUpdate();
        }

        logAuditAction(userId, "MOVE_TASK", "Task ID: " + taskId + " to " + newStatus, req.getRemoteAddr());

        resp.sendRedirect("/CodeReviewPlatform/kanban");
    }

    private void logAuditAction(int userId, String actionType, String details, String ipAddress) {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO audit_logs (user_id, action_type, action_details, ip_address) VALUES (?, ?, ?, ?)")) {

            stmt.setInt(1, userId);
            stmt.setString(2, actionType);
            stmt.setString(3, details);
            stmt.setString(4, ipAddress);
            stmt.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static class KanbanTask {
        private int id;
        private String title;
        private String description;
        private String status;
        private String creatorName;
        private String assigneeName;
        private int assigneeId;
        private java.sql.Timestamp createdAt;
        private boolean hasSubmission;
        private int submissionId;
        private java.sql.Timestamp submitTime;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public String getCreatorName() { return creatorName; }
        public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
        public String getAssigneeName() { return assigneeName; }
        public void setAssigneeName(String assigneeName) { this.assigneeName = assigneeName; }
        public int getAssigneeId() { return assigneeId; }
        public void setAssigneeId(int assigneeId) { this.assigneeId = assigneeId; }
        public java.sql.Timestamp getCreatedAt() { return createdAt; }
        public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
        public boolean isHasSubmission() { return hasSubmission; }
        public void setHasSubmission(boolean hasSubmission) { this.hasSubmission = hasSubmission; }
        public int getSubmissionId() { return submissionId; }
        public void setSubmissionId(int submissionId) { this.submissionId = submissionId; }
        public java.sql.Timestamp getSubmitTime() { return submitTime; }
        public void setSubmitTime(java.sql.Timestamp submitTime) { this.submitTime = submitTime; }
    }
}
