package com.example.servlet;

import com.example.config.DatabaseConfig;
import com.example.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.WebContext;
import org.thymeleaf.templateresolver.WebApplicationTemplateResolver;
import org.thymeleaf.web.servlet.JakartaServletWebApplication;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

@WebServlet(name = "CodeSubmissionServlet", urlPatterns = {"/submissions", "/submission/upload", "/submission/view"})
@MultipartConfig
public class CodeSubmissionServlet extends HttpServlet {
    private TemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        super.init();
        WebApplicationTemplateResolver resolver = new WebApplicationTemplateResolver(JakartaServletWebApplication.buildApplication(getServletContext()));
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
            resp.sendRedirect("/login");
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
                case "/submissions":
                    listSubmissions(req, resp, context);
                    break;
                case "/submission/upload":
                    showUploadForm(req, resp, context);
                    break;
                case "/submission/view":
                    viewSubmission(req, resp, context);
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
            resp.sendRedirect("/login");
            return;
        }

        String path = req.getServletPath();

        try {
            if ("/submission/upload".equals(path)) {
                uploadSubmission(req, resp);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void listSubmissions(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        List<CodeSubmission> submissions = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT cs.*, t.title as task_title, u.username as submitter_name FROM code_submissions cs LEFT JOIN tasks t ON cs.task_id = t.id LEFT JOIN users u ON cs.submitter_id = u.id")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                CodeSubmission submission = new CodeSubmission();
                submission.setId(rs.getInt("id"));
                submission.setTaskId(rs.getInt("task_id"));
                submission.setSubmitterId(rs.getInt("submitter_id"));
                submission.setFileName(rs.getString("file_name"));
                submission.setFileContent(rs.getString("file_content"));
                submission.setSubmitTime(rs.getTimestamp("submit_time"));
                submission.setTaskTitle(rs.getString("task_title"));
                submission.setSubmitterName(rs.getString("submitter_name"));
                submissions.add(submission);
            }
        }

        context.setVariable("submissions", submissions);
        templateEngine.process("submissions", context, resp.getWriter());
    }

    private void showUploadForm(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        List<TaskServlet.Task> tasks = getTasks();
        context.setVariable("tasks", tasks);
        templateEngine.process("upload_submission", context, resp.getWriter());
    }

    private void viewSubmission(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        int submissionId = Integer.parseInt(req.getParameter("id"));
        CodeSubmission submission = getSubmissionById(submissionId);
        List<Review> reviews = getReviewsBySubmissionId(submissionId);
        context.setVariable("submission", submission);
        context.setVariable("reviews", reviews);
        templateEngine.process("view_submission", context, resp.getWriter());
    }

    private void uploadSubmission(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException, ServletException {
        int taskId = Integer.parseInt(req.getParameter("task_id"));
        int submitterId = SessionManager.getUserId(req);
        Part filePart = req.getPart("file");
        String fileName = filePart.getSubmittedFileName();

        try (InputStream inputStream = filePart.getInputStream()) {
            byte[] bytes = inputStream.readAllBytes();
            String fileContent = new String(bytes);

            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO code_submissions (task_id, submitter_id, file_name, file_content) VALUES (?, ?, ?, ?)")) {

                stmt.setInt(1, taskId);
                stmt.setInt(2, submitterId);
                stmt.setString(3, fileName);
                stmt.setString(4, fileContent);
                stmt.executeUpdate();
            }
        }

        resp.sendRedirect("/submissions");
    }

    private CodeSubmission getSubmissionById(int submissionId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT cs.*, t.title as task_title, u.username as submitter_name FROM code_submissions cs LEFT JOIN tasks t ON cs.task_id = t.id LEFT JOIN users u ON cs.submitter_id = u.id WHERE cs.id = ?")) {

            stmt.setInt(1, submissionId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                CodeSubmission submission = new CodeSubmission();
                submission.setId(rs.getInt("id"));
                submission.setTaskId(rs.getInt("task_id"));
                submission.setSubmitterId(rs.getInt("submitter_id"));
                submission.setFileName(rs.getString("file_name"));
                submission.setFileContent(rs.getString("file_content"));
                submission.setSubmitTime(rs.getTimestamp("submit_time"));
                submission.setTaskTitle(rs.getString("task_title"));
                submission.setSubmitterName(rs.getString("submitter_name"));
                return submission;
            }
        }
        return null;
    }

    private List<Review> getReviewsBySubmissionId(int submissionId) throws SQLException {
        List<Review> reviews = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT r.*, u.username as reviewer_name FROM reviews r LEFT JOIN users u ON r.reviewer_id = u.id WHERE r.submission_id = ?")) {

            stmt.setInt(1, submissionId);
            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Review review = new Review();
                review.setId(rs.getInt("id"));
                review.setSubmissionId(rs.getInt("submission_id"));
                review.setReviewerId(rs.getInt("reviewer_id"));
                review.setComment(rs.getString("comment"));
                review.setRating(rs.getInt("rating"));
                review.setReviewTime(rs.getTimestamp("review_time"));
                review.setReviewerName(rs.getString("reviewer_name"));
                reviews.add(review);
            }
        }
        return reviews;
    }

    private List<TaskServlet.Task> getTasks() throws SQLException {
        List<TaskServlet.Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT id, title FROM tasks")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                TaskServlet.Task task = new TaskServlet.Task();
                task.setId(rs.getInt("id"));
                task.setTitle(rs.getString("title"));
                tasks.add(task);
            }
        }
        return tasks;
    }

    // 内部类
    public static class CodeSubmission {
        private int id;
        private int taskId;
        private int submitterId;
        private String fileName;
        private String fileContent;
        private java.sql.Timestamp submitTime;
        private String taskTitle;
        private String submitterName;

        // getters and setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public int getTaskId() { return taskId; }
        public void setTaskId(int taskId) { this.taskId = taskId; }
        public int getSubmitterId() { return submitterId; }
        public void setSubmitterId(int submitterId) { this.submitterId = submitterId; }
        public String getFileName() { return fileName; }
        public void setFileName(String fileName) { this.fileName = fileName; }
        public String getFileContent() { return fileContent; }
        public void setFileContent(String fileContent) { this.fileContent = fileContent; }
        public java.sql.Timestamp getSubmitTime() { return submitTime; }
        public void setSubmitTime(java.sql.Timestamp submitTime) { this.submitTime = submitTime; }
        public String getTaskTitle() { return taskTitle; }
        public void setTaskTitle(String taskTitle) { this.taskTitle = taskTitle; }
        public String getSubmitterName() { return submitterName; }
        public void setSubmitterName(String submitterName) { this.submitterName = submitterName; }
    }

    public static class Review {
        private int id;
        private int submissionId;
        private int reviewerId;
        private String comment;
        private int rating;
        private java.sql.Timestamp reviewTime;
        private String reviewerName;

        // getters and setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public int getSubmissionId() { return submissionId; }
        public void setSubmissionId(int submissionId) { this.submissionId = submissionId; }
        public int getReviewerId() { return reviewerId; }
        public void setReviewerId(int reviewerId) { this.reviewerId = reviewerId; }
        public String getComment() { return comment; }
        public void setComment(String comment) { this.comment = comment; }
        public int getRating() { return rating; }
        public void setRating(int rating) { this.rating = rating; }
        public java.sql.Timestamp getReviewTime() { return reviewTime; }
        public void setReviewTime(java.sql.Timestamp reviewTime) { this.reviewTime = reviewTime; }
        public String getReviewerName() { return reviewerName; }
        public void setReviewerName(String reviewerName) { this.reviewerName = reviewerName; }
    }
}
