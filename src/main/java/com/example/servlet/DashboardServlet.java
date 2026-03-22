package com.example.servlet;

import com.example.util.SessionManager;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "DashboardServlet", urlPatterns = {"/dashboard"})
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (!SessionManager.isLoggedIn(req)) {
            resp.sendRedirect("/CodeReviewPlatform/login");
            return;
        }

        String username = SessionManager.getUsername(req);
        String role = SessionManager.getUserRole(req);

        resp.setContentType("text/html;charset=UTF-8");
        resp.getWriter().write("<!DOCTYPE html><html><head><meta charset='UTF-8'><title>仪表盘 - 代码审核平台</title><style>body{font-family:Arial,sans-serif;background:#f0f0f0;margin:0;padding:20px}nav{background:#333;padding:15px;color:white;margin-bottom:20px;border-radius:8px}nav a{color:white;text-decoration:none;margin-right:20px;padding:8px 15px}nav a:hover{text-decoration:underline;background:#555;border-radius:4px}.container{background:white;padding:30px;border-radius:8px;box-shadow:0 2px 10px rgba(0,0,0,0.1);margin-bottom:20px}h1{color:#333}h2{color:#555;margin-top:30px}.info{background:#e8f5e9;padding:15px;border-radius:4px;margin:20px 0}.quick-links{display:grid;grid-template-columns:repeat(auto-fit,minmax(250px,1fr));gap:15px;margin-top:20px}.link-card{background:#f8f9fa;padding:20px;border-radius:8px;text-decoration:none;color:#333;transition:transform 0.2s,box-shadow 0.2s}.link-card:hover{transform:translateY(-4px);box-shadow:0 4px 12px rgba(0,0,0,0.15)}.link-card h3{margin:0 0 10px 0;color:#007bff}.link-card p{margin:0;font-size:14px;color:#666}.role-badge{display:inline-block;padding:4px 12px;border-radius:12px;font-size:12px;margin-left:10px}.role-admin{background:#dc3545;color:white}.role-member{background:#28a745;color:white}</style></head><body><nav><a href='/CodeReviewPlatform/dashboard'>仪表盘</a><a href='/CodeReviewPlatform/tasks'>任务管理</a><a href='/CodeReviewPlatform/kanban'>任务看板</a><a href='/CodeReviewPlatform/submissions'>代码提交</a><a href='/CodeReviewPlatform/knowledge'>知识库</a><a href='/CodeReviewPlatform/logout'>退出</a></nav><div class='container'><h1>欢迎回来，" + username + "<span class='role-badge " + ("admin".equals(role) ? "role-admin" : "role-member") + "'>" + role + "</span></h1><div class='info'><p><strong>角色：</strong>" + role + "</p><p><strong>状态：</strong>已登录</p></div><h2>快速链接</h2><div class='quick-links'><a href='/CodeReviewPlatform/tasks' class='link-card'><h3>📋 任务管理</h3><p>创建和管理任务，跟踪进度</p></a><a href='/CodeReviewPlatform/kanban' class='link-card'><h3>📊 任务看板</h3><p>可视化任务状态，拖拽管理</p></a><a href='/CodeReviewPlatform/submissions' class='link-card'><h3>💻 代码提交</h3><p>提交代码，发起评审</p></a><a href='/CodeReviewPlatform/knowledge' class='link-card'><h3>📚 知识库</h3><p>浏览技术文档，沉淀知识</p></a></div></div></body></html>");
    }
}
