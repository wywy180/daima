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
import java.util.List;

@WebServlet(name = "EnhancedReviewServlet", urlPatterns = {
    "/review/submit", 
    "/review/view",
    "/review/comments",
    "/review/checklist",
    "/review/quick-comments",
    "/review/templates"
})
public class EnhancedReviewServlet extends HttpServlet {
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

        String path = req.getServletPath();
        var webApplication = JakartaServletWebApplication.buildApplication(getServletContext());
        var exchange = webApplication.buildExchange(req, resp);
        WebContext context = new WebContext(exchange);
        context.setVariable("username", SessionManager.getUsername(req));
        context.setVariable("role", SessionManager.getUserRole(req));

        try {
            switch (path) {
                case "/review/quick-comments":
                    getQuickComments(req, resp, context);
                    break;
                case "/review/templates":
                    getReviewTemplates(req, resp, context);
                    break;
            }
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

        try {
            switch (path) {
                case "/review/submit":
                    submitEnhancedReview(req, resp);
                    break;
                case "/review/comments":
                    addReviewComment(req, resp);
                    break;
                case "/review/checklist":
                    updateChecklistItem(req, resp);
                    break;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void submitEnhancedReview(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int submissionId = Integer.parseInt(req.getParameter("submission_id"));
        int reviewerId = SessionManager.getUserId(req);
        String comment = req.getParameter("comment");
        String commentType = req.getParameter("comment_type");
        int rating = Integer.parseInt(req.getParameter("rating"));
        boolean checklistCompleted = "true".equals(req.getParameter("checklist_completed"));

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO reviews (submission_id, reviewer_id, comment, comment_type, rating, checklist_completed) VALUES (?, ?, ?, ?, ?, ?)")) {

            stmt.setInt(1, submissionId);
            stmt.setInt(2, reviewerId);
            stmt.setString(3, comment);
            stmt.setString(4, commentType);
            stmt.setInt(5, rating);
            stmt.setBoolean(6, checklistCompleted);
            stmt.executeUpdate();
        }

        logAuditAction(reviewerId, "SUBMIT_REVIEW", "Submission ID: " + submissionId, req.getRemoteAddr());

        resp.sendRedirect("/CodeReviewPlatform/submission/view?id=" + submissionId);
    }

    private void addReviewComment(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int submissionId = Integer.parseInt(req.getParameter("submission_id"));
        int reviewerId = SessionManager.getUserId(req);
        String commentType = req.getParameter("comment_type");
        String commentContent = req.getParameter("comment_content");
        String lineNumber = req.getParameter("line_number");
        String filePath = req.getParameter("file_path");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO review_comments (submission_id, reviewer_id, comment_type, comment_content, line_number, file_path) VALUES (?, ?, ?, ?, ?, ?)")) {

            stmt.setInt(1, submissionId);
            stmt.setInt(2, reviewerId);
            stmt.setString(3, commentType);
            stmt.setString(4, commentContent);
            if (lineNumber != null && !lineNumber.isEmpty()) {
                stmt.setInt(5, Integer.parseInt(lineNumber));
            } else {
                stmt.setNull(5, java.sql.Types.INTEGER);
            }
            stmt.setString(6, filePath);
            stmt.executeUpdate();
        }

        logAuditAction(reviewerId, "ADD_COMMENT", "Submission ID: " + submissionId + ", Type: " + commentType, req.getRemoteAddr());

        resp.sendRedirect("/CodeReviewPlatform/submission/view?id=" + submissionId);
    }

    private void updateChecklistItem(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int checklistId = Integer.parseInt(req.getParameter("checklist_id"));
        boolean isChecked = "true".equals(req.getParameter("is_checked"));
        int reviewerId = SessionManager.getUserId(req);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE review_checklists SET is_checked = ?, checked_at = CURRENT_TIMESTAMP WHERE id = ? AND reviewer_id = ?")) {

            stmt.setBoolean(1, isChecked);
            stmt.setInt(2, checklistId);
            stmt.setInt(3, reviewerId);
            stmt.executeUpdate();
        }

        int submissionId = Integer.parseInt(req.getParameter("submission_id"));
        resp.sendRedirect("/CodeReviewPlatform/submission/view?id=" + submissionId);
    }

    private void getQuickComments(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        List<QuickComment> quickComments = new ArrayList<>();
        String filterType = req.getParameter("type");

        String sql = "SELECT * FROM quick_comments";
        if (filterType != null && !filterType.isEmpty()) {
            sql += " WHERE template_type = ?";
        }
        sql += " ORDER BY display_order";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (filterType != null && !filterType.isEmpty()) {
                stmt.setString(1, filterType);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                QuickComment qc = new QuickComment();
                qc.setId(rs.getInt("id"));
                qc.setTemplateType(rs.getString("template_type"));
                qc.setContent(rs.getString("content"));
                qc.setDisplayOrder(rs.getInt("display_order"));
                quickComments.add(qc);
            }
        }

        context.setVariable("quickComments", quickComments);
        templateEngine.process("quick_comments", context, resp.getWriter());
    }

    private void getReviewTemplates(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        List<ReviewTemplate> templates = new ArrayList<>();

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM review_templates ORDER BY category, template_name")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                ReviewTemplate template = new ReviewTemplate();
                template.setId(rs.getInt("id"));
                template.setTemplateName(rs.getString("template_name"));
                template.setCategory(rs.getString("category"));
                template.setChecklistItems(rs.getString("checklist_items"));
                template.setCreatedAt(rs.getTimestamp("created_at"));
                templates.add(template);
            }
        }

        context.setVariable("templates", templates);
        templateEngine.process("review_templates", context, resp.getWriter());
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

    public static class QuickComment {
        private int id;
        private String templateType;
        private String content;
        private int displayOrder;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTemplateType() { return templateType; }
        public void setTemplateType(String templateType) { this.templateType = templateType; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public int getDisplayOrder() { return displayOrder; }
        public void setDisplayOrder(int displayOrder) { this.displayOrder = displayOrder; }
    }

    public static class ReviewTemplate {
        private int id;
        private String templateName;
        private String category;
        private String checklistItems;
        private java.sql.Timestamp createdAt;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTemplateName() { return templateName; }
        public void setTemplateName(String templateName) { this.templateName = templateName; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getChecklistItems() { return checklistItems; }
        public void setChecklistItems(String checklistItems) { this.checklistItems = checklistItems; }
        public java.sql.Timestamp getCreatedAt() { return createdAt; }
        public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
    }
}
