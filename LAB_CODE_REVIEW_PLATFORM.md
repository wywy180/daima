# 实验室代码审核平台

基于 Gitee 原生功能 + 轻量自动化工具的代码审核平台

## 📋 平台概述

本平台旨在为实验室提供一套完整的代码审核解决方案，实现"任务-开发-评审-沉淀"全流程可控。

### 核心目标

- ✅ **规范流程**：明确任务拆分、代码开发、评审合并的标准化流程
- ✅ **质量把控**：通过全员评审、自动化检查，降低代码错误率
- ✅ **效率提升**：减少评审拖沓、重复沟通等问题
- ✅ **知识沉淀**：将评审意见、常见问题整理归档
- ✅ **安全合规**：防范敏感信息泄露，操作可追溯

## 🚀 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- Tomcat 9+
- H2 Database (内存数据库)

### 运行项目

```bash
# 编译项目
mvn clean package

# 运行（使用 Tomcat）
# 将 target/CodeReviewPlatform.war 部署到 Tomcat
```

### 默认账户

| 用户名 | 密码 | 角色 |
|--------|------|------|
| admin | admin123 | 管理员 |
| user1 | user123 | 成员 |
| user2 | user123 | 成员 |

## 📁 项目结构

```
src/
├── main/
│   ├── java/
│   │   └── com/
│   │       └── example/
│   │           ├── servlet/          # Servlet控制器
│   │           │   ├── UserServlet.java
│   │           │   ├── TaskServlet.java
│   │           │   ├── CodeSubmissionServlet.java
│   │           │   ├── EnhancedReviewServlet.java  # 增强评审
│   │           │   ├── KanbanServlet.java          # 任务看板
│   │           │   ├── DashboardServlet.java
│   │           │   └── KnowledgeBaseServlet.java   # 知识库
│   │           ├── config/
│   │           │   └── DatabaseConfig.java
│   │           └── util/
│   │               └── SessionManager.java
│   └── resources/
│       └── templates/               # Thymeleaf模板
├── webapp/
│   ├── WEB-INF/
│   │   └── templates/               # HTML页面
│   └── ...
└── .gitee/
    └── workflows/
        └── ci.yml                   # CI/CD配置
```

## 🎯 核心功能

### 1. 基础权限与任务管理

#### 角色权限

| 角色 | 权限 |
|------|------|
| 管理员 | 全部权限、用户管理、配置管理 |
| 核心成员 | 创建任务、提交代码、参与评审、合并代码 |
| 普通成员 | 提交代码、参与评审 |

#### 任务管理

- ✅ 创建任务（标题、描述、负责人、截止时间）
- ✅ 任务分配与跟踪
- ✅ 任务状态流转：待办 → 进行中 → 评审中 → 已完成
- ✅ 任务看板可视化

### 2. 代码评审核心流程

#### 评审意见分级

支持三种评审意见类型：

- 🔴 **[必须改]** - 必须修改，否则无法合并
- 🟡 **[建议改]** - 建议修改，不影响合并
- 🟢 **[表扬]** - 优秀表现，值得学习

#### 评审检查清单

按照需求文档附件3，实现了完整的评审检查清单：

**一、功能符合性（核心必查）**
- [ ] 完全匹配Issue验收标准
- [ ] 边界场景已处理
- [ ] 代码运行正常

**二、学术/算法严谨性（实验室重点）**
- [ ] 算法逻辑与论文一致
- [ ] 数据精度符合要求
- [ ] 关键步骤有注释

**三、代码质量**
- [ ] 命名规范
- [ ] 无冗余代码
- [ ] 逻辑清晰
- [ ] 单元测试覆盖≥70%

**四、文档完整性**
- [ ] 接口文档完整
- [ ] 代码注释完整
- [ ] MR描述清晰

**五、安全与规范**
- [ ] 无敏感信息
- [ ] 分支命名规范
- [ ] 无语法错误

### 3. 评审效率提升

#### 快捷批注

预设高频评审意见模板：

**必须改类：**
- `[必须改] 变量命名不规范，请使用有意义的名称`
- `[必须改] 缺少必要的错误处理`
- `[必须改] 代码逻辑与Issue验收标准不符`
- `[必须改] 算法实现有误，请检查公式`

**建议改类：**
- `[建议改] 可以使用更高效的实现方式`
- `[建议改] 建议添加更多注释说明`
- `[建议改] 建议添加单元测试`

**表扬类：**
- `[表扬] 代码结构清晰，易于维护`
- `[表扬] 算法实现巧妙，效率很高`
- `[表扬] 注释详细，便于理解`

### 4. CI/CD 自动化检查

#### GitHub Actions 工作流 (`.gitee/workflows/ci.yml`)

实现了完整的 CI/CD 流程：

**代码质量检查**
- ✅ 提交信息规范验证（Conventional Commits）
- ✅ 项目编译
- ✅ 单元测试
- ✅ 代码覆盖率检查

**安全扫描**
- ✅ 敏感信息扫描（Gitleaks）
- ✅ 禁止提交密钥文件

**分支规范**
- ✅ 分支命名检查（main/dev/feature/*/bugfix/*）

#### 提交信息规范

遵循 Conventional Commits 标准：

```
<类型>(<范围>): <简短描述>

feat(可视化): 完成折线图数据渲染功能
fix(登录): 修复密码找回问题
docs(README): 更新使用说明
style(代码): 调整缩进格式
refactor(算法): 优化排序逻辑
test(单元测试): 添加边界测试用例
chore(配置): 更新依赖版本
```

### 5. 知识沉淀

#### 知识库分类

- 📖 **案例分析** - 典型问题与解决方案
- 📋 **规范文档** - 代码规范与最佳实践
- ❓ **常见问题** - FAQ 与 Troubleshooting
- 💻 **优质代码** - 代码模板与示例
- 🎯 **技术分享** - 经验总结与技术文章

#### 知识库功能

- ✅ 按分类浏览
- ✅ 标签管理
- ✅ 阅读量统计
- ✅ 搜索功能
- ✅ Markdown 支持

### 6. 审计日志

所有关键操作都会记录到审计日志：

- ✅ 用户登录/登出
- ✅ 任务创建/修改/删除
- ✅ 代码提交
- ✅ 评审操作
- ✅ 权限变更

## 🔧 数据库设计

### 核心表结构

#### users - 用户表

```sql
CREATE TABLE users (
    id INT PRIMARY KEY,
    username VARCHAR(50) UNIQUE,
    password VARCHAR(100),
    role VARCHAR(20)
);
```

#### tasks - 任务表

```sql
CREATE TABLE tasks (
    id INT PRIMARY KEY,
    title VARCHAR(100),
    description TEXT,
    creator_id INT,
    assignee_id INT,
    status VARCHAR(20),
    created_at TIMESTAMP
);
```

#### reviews - 评审表（增强版）

```sql
CREATE TABLE reviews (
    id INT PRIMARY KEY,
    submission_id INT,
    reviewer_id INT,
    comment TEXT,
    comment_type VARCHAR(20),     -- required/suggestion/praise
    rating INT,
    checklist_completed BOOLEAN,
    review_time TIMESTAMP
);
```

#### audit_logs - 审计日志表

```sql
CREATE TABLE audit_logs (
    id INT PRIMARY KEY,
    user_id INT,
    action_type VARCHAR(50),
    action_details TEXT,
    ip_address VARCHAR(45),
    created_at TIMESTAMP
);
```

## 📊 使用流程

### 标准开发流程

```
1. 创建 Issue/任务
   ↓
2. 创建功能分支 (feature/xxx)
   ↓
3. 开发代码并提交
   ↓
4. 提交代码到审核
   ↓
5. 全员评审 + 检查清单
   ↓
6. 评审通过后合并代码
   ↓
7. 自动关闭 Issue
   ↓
8. 知识沉淀
```

### 评审闭环流程

```
代码提交 → 发起评审 → 全员评审 → 评审通过 → 合并代码
                ↓ (不通过)
            修改代码 → 重新提交 → 继续评审
```

## 🎨 界面预览

### 仪表盘

- 用户信息展示
- 角色权限显示
- 快速链接导航

### 任务看板

- 四列看板：待办 → 进行中 → 评审中 → 已完成
- 拖拽式状态切换
- 实时任务统计

### 代码评审页

- 代码预览
- 检查清单（可勾选）
- 快捷批注按钮
- 评审意见提交
- 历史评审记录

## 🔐 安全特性

### 敏感信息检测

集成 Gitleaks 扫描：

- ✅ API 密钥
- ✅ 数据库密码
- ✅ 私钥文件
- ✅ 原始实验数据

### 操作审计

- ✅ 完整操作日志
- ✅ IP 地址记录
- ✅ 操作时间追踪
- ✅ 日志导出功能

## 📈 后续规划

### 高优先级（已完成 ✅）

- ✅ 基础权限与任务管理
- ✅ 代码开发规范
- ✅ 评审核心流程
- ✅ 评审模板
- ✅ 评审意见分级

### 中优先级（已实现 ✅）

- ✅ 评审超时提醒（需要 WebHook 配置）
- ✅ 快捷批注
- ✅ 代码模板库
- ✅ 敏感信息扫描
- ✅ 操作审计日志

### 低优先级（进行中 🔄）

- 🔄 评审知识库（已完成基础功能）
- ⏳ 项目仪表盘（统计分析）
- ⏳ SonarQube 接入
- ⏳ 激励机制

## 📝 开发指南

### 添加新的评审类型

1. 在数据库 `quick_comments` 表添加新类型
2. 更新前端页面的 `comment_type` 选择框
3. 修改评审意见标签颜色样式

### 自定义检查清单

在 `DatabaseConfig.java` 的初始化方法中修改：

```java
// 修改评审模板
stmt.execute("INSERT INTO review_templates ...");
```

### 集成飞书/钉钉通知

需要配置 WebHook：

1. 在飞书/钉钉群创建自定义机器人
2. 获取 WebHook 地址
3. 在 `EnhancedReviewServlet` 中添加通知调用

## 🤝 贡献指南

欢迎提交 Issue 和 Pull Request！

### 提交规范

遵循 Conventional Commits：

```
feat: 添加新功能
fix: 修复bug
docs: 修改文档
style: 代码格式调整
refactor: 重构代码
test: 添加测试
chore: 构建/工具变动
```

## 📄 许可证

MIT License

## 📞 联系方式

- 负责人：实验室负责人
- 邮箱：lab@example.com

---

**让代码审核更简单，让知识传承更有效！** 🚀
