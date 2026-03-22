# Eclipse中编写和运行简单Servlet详细指南

## 前提条件
- 已安装Eclipse IDE for Enterprise Java and Web Developers
- 已在Eclipse中配置Tomcat 10.1.52服务器
- 已安装Java 19.0.2或更高版本

## 步骤1：创建动态Web项目

1. 打开Eclipse IDE
2. 点击菜单栏的「File」→「New」→「Dynamic Web Project」
3. 在「Project name」字段中输入项目名称，例如「HelloServletApp」
4. 在「Target runtime」下拉菜单中，选择配置好的Tomcat服务器（Apache Tomcat v10.1）
5. 点击「Next」按钮，保持默认设置
6. 再次点击「Next」按钮，在「Web Module」页面中：
   - 勾选「Generate web.xml deployment descriptor」选项
   - 点击「Finish」按钮创建项目

## 步骤2：创建Servlet类

1. 在「Project Explorer」视图中，展开刚创建的项目
2. 右键点击「Java Resources」→「src」目录
3. 选择「New」→「Servlet」
4. 在「Create Servlet」对话框中：
   - 「Java package」字段输入包名，例如「com.example」
   - 「Class name」字段输入类名，例如「HelloServlet」
   - 点击「Next」按钮
5. 保持默认设置，点击「Finish」按钮创建Servlet

## 步骤3：编写Servlet代码

1. 在生成的HelloServlet.java文件中，修改doGet方法：

```java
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
        // 设置响应内容类型
        response.setContentType("text/html;charset=UTF-8");
        
        // 获取输出流
        PrintWriter out = response.getWriter();
        
        // 输出HTML内容
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head>");
        out.println("<title>Hello Servlet</title>");
        out.println("</head>");
        out.println("<body>");
        out.println("<h3>Hello, World! - Servlet</h3>");
        out.println("<p>这是一个简单的Servlet示例</p>");
        out.println("<p>当前时间：" + new java.util.Date() + "</p>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * @see HttpServlet#doPost(HttpServletRequest request, HttpServletResponse response)
     */
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        // TODO Auto-generated method stub
        doGet(request, response);
    }

}
```

## 步骤4：配置web.xml文件

1. 在「Project Explorer」视图中，展开「WebContent」→「WEB-INF」目录
2. 双击打开「web.xml」文件
3. 确保web.xml文件包含以下配置：

```xml
<?xml version="1.0" encoding="UTF-8"?>
<web-app xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance" xmlns="http://xmlns.jcp.org/xml/ns/javaee" xsi:schemaLocation="http://xmlns.jcp.org/xml/ns/javaee http://xmlns.jcp.org/xml/ns/javaee/web-app_4_0.xsd" id="WebApp_ID" version="4.0">
  <display-name>HelloServletApp</display-name>
  <welcome-file-list>
    <welcome-file>index.html</welcome-file>
    <welcome-file>index.htm</welcome-file>
    <welcome-file>index.jsp</welcome-file>
    <welcome-file>default.html</welcome-file>
    <welcome-file>default.htm</welcome-file>
    <welcome-file>default.jsp</welcome-file>
  </welcome-file-list>
  <servlet>
    <servlet-name>HelloServlet</servlet-name>
    <servlet-class>com.example.HelloServlet</servlet-class>
  </servlet>
  <servlet-mapping>
    <servlet-name>HelloServlet</servlet-name>
    <url-pattern>/hello</url-pattern>
  </servlet-mapping>
</web-app>
```

## 步骤5：创建index.jsp文件（可选）

1. 在「WebContent」目录下，右键点击，选择「New」→「JSP File」
2. 输入文件名「index.jsp」，点击「Finish」
3. 修改index.jsp内容：

```jsp
<!DOCTYPE html>
<html>
<head>
<title>Hello Servlet App</title>
</head>
<body>
<h3>欢迎使用Servlet示例应用</h3>
<p><a href="hello">点击这里访问HelloServlet</a></p>
</body>
</html>
```

## 步骤6：运行Servlet

1. 在「Project Explorer」视图中，右键点击项目名称
2. 选择「Run As」→「Run on Server」
3. 在「Run on Server」对话框中，选择配置好的Tomcat服务器
4. 点击「Finish」按钮
5. Eclipse会启动Tomcat服务器并部署应用
6. 浏览器会自动打开，显示index.jsp页面
7. 点击页面中的链接访问HelloServlet，或直接在浏览器地址栏输入 `http://localhost:8080/HelloServletApp/hello`

## 步骤7：验证运行结果

1. 访问HelloServlet后，浏览器应显示：
   - 标题：Hello Servlet
   - 内容：Hello, World! - Servlet
   - 显示当前时间

2. 如果看到上述内容，说明Servlet运行成功

## 常见问题及解决方案

### 问题1：Servlet类编译错误
- **解决方案**：检查import语句是否正确，Tomcat 10使用jakarta.servlet包而不是javax.servlet包

### 问题2：404错误（找不到Servlet）
- **解决方案**：检查web.xml中的servlet-mapping配置是否正确，确保url-pattern与访问路径匹配

### 问题3：服务器启动失败
- **解决方案**：检查Tomcat端口是否被占用，可通过修改server.xml文件中的端口配置

### 问题4：Eclipse无法找到Tomcat服务器
- **解决方案**：重新配置Tomcat服务器，确保路径正确

## 注意事项
- Tomcat 10使用jakarta.servlet包，而不是旧版本的javax.servlet包
- 确保web.xml文件中的servlet配置正确
- 运行前确保Tomcat服务器已启动
- 部署后如果修改了代码，需要重新部署应用

## 验证配置
完成上述步骤后，您应该能够：
1. 成功创建动态Web项目
2. 编写和配置Servlet
3. 运行并访问Servlet
4. 看到Servlet的输出结果

如果遇到任何问题，请检查配置步骤是否正确执行，或参考Eclipse和Tomcat的官方文档。