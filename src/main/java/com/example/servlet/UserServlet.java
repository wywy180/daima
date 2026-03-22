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

@WebServlet(name = "UserServlet", urlPatterns = {"/login", "/logout", "/register"})
public class UserServlet extends HttpServlet {
    private TemplateEngine templateEngine;

    @Override
    public void init() throws ServletException {
        super.init();
        WebApplicationTemplateResolver resolver = new WebApplicationTemplateResolver(JakartaServletWebApplication.buildApplication(getServletContext()));
        resolver.setPrefix("/WEB-INF/templates/");
        resolver.setSuffix(".html");
        resolver.setTemplateMode("HTML5");
        resolver.setCharacterEncoding("UTF-8");
        templateEngine = new TemplateEngine();
        templateEngine.setTemplateResolver(resolver);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();
        resp.setContentType("text/html;charset=UTF-8");
        
        if ("/login".equals(path)) {
            resp.getWriter().write("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>代码审核平台 - 登录</title><style>body{font-family:Arial,sans-serif;background:#f0f0f0;margin:0;padding:20px}.container{background:white;padding:40px;border-radius:8px;box-shadow:0 2px 10px rgba(0,0,0,0.1);width:400px;margin:100px auto}h1{text-align:center;color:#333;margin-bottom:30px}input{width:100%;padding:10px;margin:10px 0;border:1px solid #ddd;border-radius:4px;box-sizing:border-box}button{width:100%;padding:12px;background:#4CAF50;color:white;border:none;border-radius:4px;cursor:pointer;font-size:16px}button:hover{background:#45a049}.link{text-align:center;margin-top:20px}.link a{color:#4CAF50;text-decoration:none}.link a:hover{text-decoration:underline}nav{background:#333;padding:15px;color:white;margin-bottom:20px}nav a{color:white;text-decoration:none;margin-right:20px}nav a:hover{text-decoration:underline}</style></head><body><nav><a href='/CodeReviewPlatform/'>首页</a><a href='/CodeReviewPlatform/login'>登录</a><a href='/CodeReviewPlatform/register'>注册</a></nav><div class='container'><h1>代码审核平台</h1><form action='/CodeReviewPlatform/login' method='post'><input type='text' name='username' placeholder='用户名' required/><input type='password' name='password' placeholder='密码' required/><button type='submit'>登录</button></form><div class='link'><a href='/CodeReviewPlatform/register'>还没有账号？注册</a></div></div></body></html>");
        } else if ("/register".equals(path)) {
            resp.getWriter().write("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>代码审核平台 - 注册</title><style>body{font-family:Arial,sans-serif;background:#f0f0f0;margin:0;padding:20px}.container{background:white;padding:40px;border-radius:8px;box-shadow:0 2px 10px rgba(0,0,0,0.1);width:400px;margin:100px auto}h1{text-align:center;color:#333;margin-bottom:30px}input{width:100%;padding:10px;margin:10px 0;border:1px solid #ddd;border-radius:4px;box-sizing:border-box}button{width:100%;padding:12px;background:#4CAF50;color:white;border:none;border-radius:4px;cursor:pointer;font-size:16px}button:hover{background:#45a049}.link{text-align:center;margin-top:20px}.link a{color:#4CAF50;text-decoration:none}.link a:hover{text-decoration:underline}nav{background:#333;padding:15px;color:white;margin-bottom:20px}nav a{color:white;text-decoration:none;margin-right:20px}nav a:hover{text-decoration:underline}</style></head><body><nav><a href='/CodeReviewPlatform/'>首页</a><a href='/CodeReviewPlatform/login'>登录</a><a href='/CodeReviewPlatform/register'>注册</a></nav><div class='container'><h1>用户注册</h1><form action='/CodeReviewPlatform/register' method='post'><input type='text' name='username' placeholder='用户名' required/><input type='password' name='password' placeholder='密码' required/><button type='submit'>注册</button></form><div class='link'><a href='/CodeReviewPlatform/login'>已有账号？登录</a></div></div></body></html>");
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getServletPath();

        switch (path) {
            case "/login":
                handleLogin(req, resp);
                break;
            case "/register":
                handleRegister(req, resp);
                break;
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            DatabaseConfig.initializeDatabase();
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("SELECT id, username, role FROM users WHERE username = ? AND password = ?")) {

                stmt.setString(1, username);
                stmt.setString(2, password);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    int userId = rs.getInt("id");
                    String userRole = rs.getString("role");
                    SessionManager.login(req, userId, username, userRole);
                    resp.sendRedirect("/CodeReviewPlatform/dashboard");
                } else {
                    resp.setContentType("text/html;charset=UTF-8");
                    resp.getWriter().write("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>登录失败</title><style>body{font-family:Arial;background:#f0f0f0;padding:20px}.container{background:white;padding:40px;border-radius:8px;width:400px;margin:100px auto;text-align:center}button{background:#4CAF50;color:white;padding:10px 20px;border:none;border-radius:4px;cursor:pointer}</style></head><body><div class='container'><h2>用户名或密码错误</h2><p><a href='/CodeReviewPlatform/login'><button>返回登录</button></a></p></div></body></html>");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.setContentType("text/html;charset=UTF-8");
            resp.getWriter().write("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>错误</title><style>body{font-family:Arial;background:#f0f0f0;padding:20px}.container{background:white;padding:40px;border-radius:8px;width:400px;margin:100px auto;text-align:center}button{background:#4CAF50;color:white;padding:10px 20px;border:none;border-radius:4px;cursor:pointer}</style></head><body><div class='container'><h2>系统错误，请稍后重试</h2><p><a href='/CodeReviewPlatform/login'><button>返回登录</button></a></p></div></body></html>");
        }
    }

    private void handleRegister(HttpServletRequest req, HttpServletResponse resp) throws IOException, ServletException {
        String username = req.getParameter("username");
        String password = req.getParameter("password");

        try {
            DatabaseConfig.initializeDatabase();
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("INSERT INTO users (username, password, role) VALUES (?, ?, 'member')")) {

                stmt.setString(1, username);
                stmt.setString(2, password);
                stmt.executeUpdate();
                resp.sendRedirect("/CodeReviewPlatform/login");
            }
        } catch (Exception e) {
            e.printStackTrace();
            resp.setContentType("text/html;charset=UTF-8");
            resp.getWriter().write("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>注册失败</title><style>body{font-family:Arial;background:#f0f0f0;padding:20px}.container{background:white;padding:40px;border-radius:8px;width:400px;margin:100px auto;text-align:center}button{background:#4CAF50;color:white;padding:10px 20px;border:none;border-radius:4px;cursor:pointer}</style></head><body><div class='container'><h2>用户名已存在</h2><p><a href='/CodeReviewPlatform/register'><button>返回注册</button></a></p></div></body></html>");
        }
    }
}
