package com.example;

import java.io.IOException;
import java.io.PrintWriter;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Servlet implementation class HelloServlet
 */
public class HelloServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    /**
     * @see HttpServlet#HttpServlet()
     */
    public HelloServlet() {
        super();
        // TODO Auto-generated constructor stub
    }

    /**
     * @see HttpServlet#doGet(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // 准备数据
        java.util.Map<String, Object> data = new java.util.HashMap<>();
        data.put("currentTime", new java.util.Date());
        
        // 设置响应内容类型
        response.setContentType("text/html;charset=UTF-8");
        
        // 使用模板引擎渲染页面
        try {
            org.thymeleaf.TemplateEngine templateEngine = com.example.config.ThymeleafConfig.getTemplateEngine();
            java.io.Writer writer = response.getWriter();
            templateEngine.process("hello", new org.thymeleaf.context.Context(java.util.Locale.CHINA, data), writer);
        } catch (Exception e) {
            e.printStackTrace();
            response.getWriter().write("Error: " + e.getMessage());
        }
    }

    /**
     * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // TODO Auto-generated method stub
        doGet(request, response);
    }

}