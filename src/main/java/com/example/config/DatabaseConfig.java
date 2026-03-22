package com.example.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConfig {
    private static final String JDBC_URL = "jdbc:h2:mem:code_review_db;DB_CLOSE_DELAY=-1";
    private static final String USER = "sa";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(JDBC_URL, USER, PASSWORD);
    }

    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {

            // 创建用户表
            stmt.execute("CREATE TABLE IF NOT EXISTS users (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(100) NOT NULL," +
                "role VARCHAR(20) NOT NULL" +
            ")");

            // 创建任务表
            stmt.execute("CREATE TABLE IF NOT EXISTS tasks (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "title VARCHAR(100) NOT NULL," +
                "description TEXT," +
                "creator_id INT NOT NULL," +
                "assignee_id INT," +
                "status VARCHAR(20) NOT NULL DEFAULT 'pending'," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (creator_id) REFERENCES users(id)," +
                "FOREIGN KEY (assignee_id) REFERENCES users(id)" +
            ")");

            // 创建代码提交表
            stmt.execute("CREATE TABLE IF NOT EXISTS code_submissions (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "task_id INT NOT NULL," +
                "submitter_id INT NOT NULL," +
                "file_name VARCHAR(100) NOT NULL," +
                "file_content TEXT NOT NULL," +
                "submit_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (task_id) REFERENCES tasks(id)," +
                "FOREIGN KEY (submitter_id) REFERENCES users(id)" +
            ")");

            // 创建评审表（增强版）
            stmt.execute("CREATE TABLE IF NOT EXISTS reviews (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "submission_id INT NOT NULL," +
                "reviewer_id INT NOT NULL," +
                "comment TEXT," +
                "comment_type VARCHAR(20) NOT NULL DEFAULT 'suggestion'," +
                "rating INT," +
                "checklist_completed BOOLEAN DEFAULT FALSE," +
                "review_time TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (submission_id) REFERENCES code_submissions(id)," +
                "FOREIGN KEY (reviewer_id) REFERENCES users(id)" +
            ")");

            // 创建评审意见表（支持分级）
            stmt.execute("CREATE TABLE IF NOT EXISTS review_comments (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "submission_id INT NOT NULL," +
                "reviewer_id INT NOT NULL," +
                "comment_type VARCHAR(20) NOT NULL," +
                "comment_content TEXT NOT NULL," +
                "line_number INT," +
                "file_path VARCHAR(255)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (submission_id) REFERENCES code_submissions(id)," +
                "FOREIGN KEY (reviewer_id) REFERENCES users(id)" +
            ")");

            // 创建评审检查清单表
            stmt.execute("CREATE TABLE IF NOT EXISTS review_checklists (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "submission_id INT NOT NULL," +
                "reviewer_id INT NOT NULL," +
                "category VARCHAR(50) NOT NULL," +
                "item_text TEXT NOT NULL," +
                "is_checked BOOLEAN DEFAULT FALSE," +
                "checked_at TIMESTAMP," +
                "FOREIGN KEY (submission_id) REFERENCES code_submissions(id)," +
                "FOREIGN KEY (reviewer_id) REFERENCES users(id)" +
            ")");

            // 创建快捷批注模板表
            stmt.execute("CREATE TABLE IF NOT EXISTS quick_comments (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "template_type VARCHAR(20) NOT NULL," +
                "content TEXT NOT NULL," +
                "display_order INT DEFAULT 0," +
                "created_by INT," +
                "FOREIGN KEY (created_by) REFERENCES users(id)" +
            ")");

            // 创建评审模板表
            stmt.execute("CREATE TABLE IF NOT EXISTS review_templates (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "template_name VARCHAR(100) NOT NULL," +
                "category VARCHAR(50) NOT NULL," +
                "checklist_items TEXT NOT NULL," +
                "created_by INT," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (created_by) REFERENCES users(id)" +
            ")");

            // 创建审计日志表
            stmt.execute("CREATE TABLE IF NOT EXISTS audit_logs (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "user_id INT NOT NULL," +
                "action_type VARCHAR(50) NOT NULL," +
                "action_details TEXT," +
                "ip_address VARCHAR(45)," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "FOREIGN KEY (user_id) REFERENCES users(id)" +
            ")");

            // 创建知识库表
            stmt.execute("CREATE TABLE IF NOT EXISTS knowledge_base (" +
                "id INT AUTO_INCREMENT PRIMARY KEY," +
                "title VARCHAR(200) NOT NULL," +
                "content TEXT NOT NULL," +
                "category VARCHAR(50) NOT NULL," +
                "tags VARCHAR(255)," +
                "author VARCHAR(50) NOT NULL," +
                "view_count INT DEFAULT 0," +
                "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
            ")");

            // 插入默认快捷批注
            stmt.execute("INSERT INTO quick_comments (template_type, content, display_order) VALUES " +
                "('required', '[必须改] 变量命名不规范，请使用有意义的名称', 1), " +
                "('required', '[必须改] 缺少必要的错误处理', 2), " +
                "('required', '[必须改] 代码逻辑与Issue验收标准不符', 3), " +
                "('suggestion', '[建议改] 可以使用更高效的实现方式', 4), " +
                "('suggestion', '[建议改] 建议添加更多注释说明', 5), " +
                "('praise', '[表扬] 代码结构清晰，易于维护', 6), " +
                "('praise', '[表扬] 算法实现巧妙，效率很高', 7)" +
                " ON DUPLICATE KEY UPDATE id=id");

            // 插入默认评审模板
            stmt.execute("INSERT INTO review_templates (template_name, category, checklist_items, created_by) VALUES " +
                "('功能符合性检查', '功能', '完全匹配Issue验收标准|边界场景已处理|代码运行正常', 1), " +
                "('算法严谨性检查', '学术', '算法逻辑与论文一致|数据精度符合要求|关键步骤有注释', 1), " +
                "('代码质量检查', '质量', '命名规范|无冗余代码|逻辑清晰|单元测试覆盖', 1), " +
                "('文档完整性检查', '文档', '接口文档完整|代码注释完整|MR描述清晰', 1), " +
                "('安全规范检查', '安全', '无敏感信息|分支命名规范|无语法错误', 1)" +
                " ON DUPLICATE KEY UPDATE id=id");


            // 插入默认管理员用户
            stmt.execute("INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'admin') ON DUPLICATE KEY UPDATE id=id");
            stmt.execute("INSERT INTO users (username, password, role) VALUES ('user1', 'user123', 'member') ON DUPLICATE KEY UPDATE id=id");
            stmt.execute("INSERT INTO users (username, password, role) VALUES ('user2', 'user123', 'member') ON DUPLICATE KEY UPDATE id=id");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
