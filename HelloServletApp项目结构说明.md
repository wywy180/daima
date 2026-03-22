# HelloServletApp项目结构说明

## 项目文件结构

```
HelloServletApp/
├── .classpath            # 类路径配置文件
├── .project              # 项目配置文件
├── .settings/
│   └── org.eclipse.wst.common.project.facet.core.xml  # 项目facet配置
├── JavaResources/
│   └── src/
│       └── com/
│           └── example/
│               └── HelloServlet.java  # Servlet类
└── WebContent/
    ├── index.jsp         # 欢迎页面
    └── WEB-INF/
        ├── web.xml       # Web应用配置文件
        └── lib/          # 依赖库目录
```

## 如何在Eclipse中导入此项目

1. **启动Eclipse IDE**
2. **选择工作空间**：选择一个合适的工作空间位置
3. **导入项目**：
   - 点击菜单栏的「File」→「Import...」
   - 选择「General」→「Existing Projects into Workspace」
   - 点击「Next」按钮
   - 点击「Browse...」按钮，选择包含HelloServletApp项目文件的目录
   - 勾选「HelloServletApp」项目
   - 点击「Finish」按钮完成导入

4. **配置Tomcat服务器**：
   - 如果还没有配置Tomcat服务器，按照之前的指南配置
   - 确保Tomcat 10.1已正确配置

5. **运行项目**：
   - 在「Project Explorer」视图中，右键点击「HelloServletApp」项目
   - 选择「Run As」→「Run on Server」
   - 选择配置好的Tomcat服务器
   - 点击「Finish」按钮

6. **访问应用**：
   - 浏览器会自动打开，显示index.jsp页面
   - 点击页面中的链接访问HelloServlet
   - 或直接访问：`http://localhost:8080/HelloServletApp/hello`

## 项目说明

- **HelloServlet.java**：简单的Servlet类，输出「Hello, World! - Servlet」和当前时间
- **index.jsp**：欢迎页面，包含访问Servlet的链接
- **web.xml**：配置Servlet映射，将「/hello」路径映射到HelloServlet

## 注意事项

- 确保使用Java 19或更高版本
- 确保使用Tomcat 10.1，因为代码使用了jakarta.servlet包
- 如果遇到编译错误，检查是否正确配置了Tomcat运行时

## 验证

成功运行后，访问Servlet应该看到：
- 标题：Hello Servlet
- 内容：Hello, World! - Servlet
- 显示当前时间

如果看到上述内容，说明Servlet运行成功。