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

@WebServlet(name = "TaskServlet", urlPatterns = {"/tasks", "/task/create", "/task/edit", "/task/assign"})
public class TaskServlet extends HttpServlet {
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
                case "/tasks":
                    listTasks(req, resp, context);
                    break;
                case "/task/create":
                    showCreateTaskForm(req, resp, context);
                    break;
                case "/task/edit":
                    showEditTaskForm(req, resp, context);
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
            switch (path) {
                case "/task/create":
                    createTask(req, resp);
                    break;
                case "/task/edit":
                    updateTask(req, resp);
                    break;
                case "/task/assign":
                    assignTask(req, resp);
                    break;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
        }
    }

    private void listTasks(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        List<Task> tasks = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT t.*, u.username as creator_name, a.username as assignee_name FROM tasks t LEFT JOIN users u ON t.creator_id = u.id LEFT JOIN users a ON t.assignee_id = a.id")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setCreatorId(rs.getInt("creator_id"));
                task.setAssigneeId(rs.getInt("assignee_id"));
                task.setStatus(rs.getString("status"));
                task.setCreatedAt(rs.getTimestamp("created_at"));
                task.setCreatorName(rs.getString("creator_name"));
                task.setAssigneeName(rs.getString("assignee_name"));
                tasks.add(task);
            }
        }

        context.setVariable("tasks", tasks);
        templateEngine.process("tasks", context, resp.getWriter());
    }

    private void showCreateTaskForm(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        List<User> users = getUsers();
        context.setVariable("users", users);
        templateEngine.process("create_task", context, resp.getWriter());
    }

    private void showEditTaskForm(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        int taskId = Integer.parseInt(req.getParameter("id"));
        Task task = getTaskById(taskId);
        List<User> users = getUsers();
        context.setVariable("task", task);
        context.setVariable("users", users);
        templateEngine.process("edit_task", context, resp.getWriter());
    }

    private void createTask(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        int assigneeId = Integer.parseInt(req.getParameter("assignee_id"));
        int creatorId = SessionManager.getUserId(req);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("INSERT INTO tasks (title, description, creator_id, assignee_id, status) VALUES (?, ?, ?, ?, 'pending')")) {

            stmt.setString(1, title);
            stmt.setString(2, description);
            stmt.setInt(3, creatorId);
            stmt.setInt(4, assigneeId);
            stmt.executeUpdate();
        }

        resp.sendRedirect("/tasks");
    }

    private void updateTask(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int taskId = Integer.parseInt(req.getParameter("id"));
        String title = req.getParameter("title");
        String description = req.getParameter("description");
        String status = req.getParameter("status");

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE tasks SET title = ?, description = ?, status = ? WHERE id = ?")) {

            stmt.setString(1, title);
            stmt.setString(2, description);
            stmt.setString(3, status);
            stmt.setInt(4, taskId);
            stmt.executeUpdate();
        }

        resp.sendRedirect("/tasks");
    }

    private void assignTask(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        int taskId = Integer.parseInt(req.getParameter("id"));
        int assigneeId = Integer.parseInt(req.getParameter("assignee_id"));

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("UPDATE tasks SET assignee_id = ? WHERE id = ?")) {

            stmt.setInt(1, assigneeId);
            stmt.setInt(2, taskId);
            stmt.executeUpdate();
        }

        resp.sendRedirect("/tasks");
    }

    private Task getTaskById(int taskId) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT t.*, u.username as creator_name, a.username as assignee_name FROM tasks t LEFT JOIN users u ON t.creator_id = u.id LEFT JOIN users a ON t.assignee_id = a.id WHERE t.id = ?")) {

            stmt.setInt(1, taskId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                Task task = new Task();
                task.setId(rs.getInt("id"));
                task.setTitle(rs.getString("title"));
                task.setDescription(rs.getString("description"));
                task.setCreatorId(rs.getInt("creator_id"));
                task.setAssigneeId(rs.getInt("assignee_id"));
                task.setStatus(rs.getString("status"));
                task.setCreatedAt(rs.getTimestamp("created_at"));
                task.setCreatorName(rs.getString("creator_name"));
                task.setAssigneeName(rs.getString("assignee_name"));
                return task;
            }
        }
        return null;
    }

    private List<User> getUsers() throws SQLException {
        List<User> users = new ArrayList<>();
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT id, username FROM users")) {

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                users.add(user);
            }
        }
        return users;
    }

    // 内部类
    public static class Task {
        private int id;
        private String title;
        private String description;
        private int creatorId;
        private int assigneeId;
        private String status;
        private java.sql.Timestamp createdAt;
        private String creatorName;
        private String assigneeName;

        // getters and setters
        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        public int getCreatorId() { return creatorId; }
        public void setCreatorId(int creatorId) { this.creatorId = creatorId; }
        public int getAssigneeId() { return assigneeId; }
        public void setAssigneeId(int assigneeId) { this.assigneeId = assigneeId; }
        public String getStatus() { return status; }
        public void setStatus(String status) { this.status = status; }
        public java.sql.Timestamp getCreatedAt() { return createdAt; }
        public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
        public String getCreatorName() { return creatorName; }
        public void setCreatorName(String creatorName) { this.creatorName = creatorName; }
        public String getAssigneeName() { return assigneeName; }
        public void setAssigneeName(String assigneeName) { this.assigneeName = assigneeName; }
    }

    public static class User {
        private int id;
        private String username;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }
    }
}
