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

@WebServlet(name = "KnowledgeBaseServlet", urlPatterns = {"/knowledge", "/knowledge/add", "/knowledge/view"})
public class KnowledgeBaseServlet extends HttpServlet {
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
            if ("/knowledge".equals(path)) {
                listKnowledge(req, resp, context);
            } else if ("/knowledge/view".equals(path)) {
                viewKnowledge(req, resp, context);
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
        if ("/knowledge/add".equals(path)) {
            try {
                addKnowledge(req, resp);
            } catch (SQLException e) {
                e.printStackTrace();
                resp.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            }
        }
    }

    private void listKnowledge(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        List<KnowledgeItem> items = new ArrayList<>();
        String category = req.getParameter("category");
        
        String sql = "SELECT * FROM knowledge_base WHERE 1=1";
        if (category != null && !category.isEmpty() && !"all".equals(category)) {
            sql += " AND category = ?";
        }
        sql += " ORDER BY created_at DESC";

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (category != null && !category.isEmpty() && !"all".equals(category)) {
                stmt.setString(1, category);
            }

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                KnowledgeItem item = new KnowledgeItem();
                item.setId(rs.getInt("id"));
                item.setTitle(rs.getString("title"));
                item.setContent(rs.getString("content"));
                item.setCategory(rs.getString("category"));
                item.setTags(rs.getString("tags"));
                item.setAuthor(rs.getString("author"));
                item.setCreatedAt(rs.getTimestamp("created_at"));
                item.setViewCount(rs.getInt("view_count"));
                items.add(item);
            }
        }

        context.setVariable("knowledgeItems", items);
        context.setVariable("selectedCategory", category != null ? category : "all");
        templateEngine.process("knowledge_base", context, resp.getWriter());
    }

    private void viewKnowledge(HttpServletRequest req, HttpServletResponse resp, WebContext context) throws SQLException, IOException, ServletException {
        int id = Integer.parseInt(req.getParameter("id"));
        KnowledgeItem item = getKnowledgeById(id);
        
        if (item != null) {
            updateViewCount(id);
        }

        context.setVariable("item", item);
        templateEngine.process("knowledge_view", context, resp.getWriter());
    }

    private void addKnowledge(HttpServletRequest req, HttpServletResponse resp) throws SQLException, IOException {
        String title = req.getParameter("title");
        String content = req.getParameter("content");
        String category = req.getParameter("category");
        String tags = req.getParameter("tags");
        String author = SessionManager.getUsername(req);

        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "INSERT INTO knowledge_base (title, content, category, tags, author) VALUES (?, ?, ?, ?, ?)")) {

            stmt.setString(1, title);
            stmt.setString(2, content);
            stmt.setString(3, category);
            stmt.setString(4, tags);
            stmt.setString(5, author);
            stmt.executeUpdate();
        }

        resp.sendRedirect("/CodeReviewPlatform/knowledge");
    }

    private KnowledgeItem getKnowledgeById(int id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement("SELECT * FROM knowledge_base WHERE id = ?")) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                KnowledgeItem item = new KnowledgeItem();
                item.setId(rs.getInt("id"));
                item.setTitle(rs.getString("title"));
                item.setContent(rs.getString("content"));
                item.setCategory(rs.getString("category"));
                item.setTags(rs.getString("tags"));
                item.setAuthor(rs.getString("author"));
                item.setCreatedAt(rs.getTimestamp("created_at"));
                item.setViewCount(rs.getInt("view_count"));
                return item;
            }
        }
        return null;
    }

    private void updateViewCount(int id) throws SQLException {
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement stmt = conn.prepareStatement(
                 "UPDATE knowledge_base SET view_count = view_count + 1 WHERE id = ?")) {

            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public static class KnowledgeItem {
        private int id;
        private String title;
        private String content;
        private String category;
        private String tags;
        private String author;
        private java.sql.Timestamp createdAt;
        private int viewCount;

        public int getId() { return id; }
        public void setId(int id) { this.id = id; }
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        public String getContent() { return content; }
        public void setContent(String content) { this.content = content; }
        public String getCategory() { return category; }
        public void setCategory(String category) { this.category = category; }
        public String getTags() { return tags; }
        public void setTags(String tags) { this.tags = tags; }
        public String getAuthor() { return author; }
        public void setAuthor(String author) { this.author = author; }
        public java.sql.Timestamp getCreatedAt() { return createdAt; }
        public void setCreatedAt(java.sql.Timestamp createdAt) { this.createdAt = createdAt; }
        public int getViewCount() { return viewCount; }
        public void setViewCount(int viewCount) { this.viewCount = viewCount; }
    }
}
