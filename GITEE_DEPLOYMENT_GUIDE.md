# 实验室代码审核平台 - Gitee 部署指南

## 📋 目录

1. [准备工作](#准备工作)
2. [在 Gitee 上创建仓库](#在-gitee-上创建仓库)
3. [配置 SSH 密钥](#配置-ssh-密钥)
4. [初始化 Git 仓库并推送代码](#初始化-git-仓库并推送代码)
5. [配置 Gitee CI/CD](#配置-gitee-cicd)
6. [配置分支保护规则](#配置分支保护规则)
7. [团队成员协作指南](#团队成员协作指南)

---

## 🛠️ 准备工作

### 需要的工具

1. **Git for Windows**
   - 下载地址：https://git-scm.com/download/win
   - 安装时选择 "Use Git from Bash Only"

2. **Gitee 账号**
   - 访问 https://gitee.com 注册账号
   - 建议使用机构邮箱注册

### 检查 Git 安装

```powershell
git --version
```

如果显示版本号，说明 Git 已安装。

---

## 🏠 在 Gitee 上创建仓库

### 步骤 1: 登录 Gitee

1. 访问 https://gitee.com
2. 点击右上角 "登录" 或 "注册"
3. 使用手机号/邮箱注册并登录

### 步骤 2: 创建新仓库

1. 点击右上角 "+" 按钮
2. 选择 "新建仓库"
3. 填写仓库信息：

```
仓库名称：lab-code-review-platform
选择语言：Java
开源许可证：MIT License
添加 .gitignore：选择 Maven
选择私有/公开：根据需要选择
勾选"使用 README 初始化仓库"：否（我们已有代码）
```

4. 点击 "创建"

### 步骤 3: 记录仓库地址

创建完成后，你会看到仓库地址，例如：

```
https://gitee.com/你的用户名/lab-code-review-platform.git
SSH 地址：
git@gitee.com:你的用户名/lab-code-review-platform.git
```

---

## 🔐 配置 SSH 密钥

### 步骤 1: 检查是否已有 SSH 密钥

```powershell
# 检查是否已有 SSH 密钥
cat ~/.ssh/id_rsa.pub
cat ~/.ssh/id_ed25519.pub
```

如果显示类似 `ssh-rsa AAAA...` 的内容，说明已有密钥，直接跳到步骤 3。

### 步骤 2: 生成新的 SSH 密钥

```powershell
# 生成 SSH 密钥（邮箱替换为你的邮箱）
ssh-keygen -t ed25519 -C "your_email@example.com"
```

或者使用 RSA 密钥（兼容性更好）：

```powershell
ssh-keygen -t rsa -C "your_email@example.com"
```

按提示操作：
- 询问保存位置：直接回车（默认位置）
- 询问密码：输入密码或直接回车（建议设置密码）
- 确认密码：再次输入密码或回车

### 步骤 3: 添加 SSH 密钥到 Gitee

1. 复制公钥内容：

```powershell
# 复制到剪贴板
Get-Content ~/.ssh/id_rsa.pub | Set-Clipboard
```

2. 登录 Gitee
3. 点击右上角头像 → "设置"
4. 选择左侧菜单 "SSH 公钥"
5. 点击 "添加公钥"
6. 粘贴公钥内容
7. 填写标题（例如：实验室电脑-Windows）
8. 点击 "确定"

### 步骤 4: 验证 SSH 连接

```powershell
ssh -T git@gitee.com
```

首次连接会提示：
```
The authenticity of host 'gitee.com (your_ip)' can't be established.
ECDSA key fingerprint is SHA256:xxxxx.
Are you sure you want to continue connecting (yes/no)?
```

输入 `yes` 并回车。

看到 `Hi [用户名]! You've successfully authenticated` 说明连接成功！

---

## 📤 初始化 Git 仓库并推送代码

### 步骤 1: 进入项目目录

```powershell
cd "c:\Users\Lenovo\Desktop\新建文件夹"
```

### 步骤 2: 初始化 Git 仓库

```powershell
git init
```

### 步骤 3: 配置用户信息

```powershell
# 配置用户名（替换为你的名字）
git config user.name "你的名字"

# 配置邮箱（替换为你的邮箱）
git config user.email "your_email@example.com"
```

### 步骤 4: 创建 .gitignore 文件

创建 `.gitignore` 文件，排除不需要提交的文件：

```
# Maven
target/
pom.xml.tag
pom.xml.releaseBackup
pom.xml.versionsBackup
pom.xml.next
release.properties
dependency-reduced-pom.xml
buildNumber.properties
.mvn/timing.properties
.mvn/wrapper/maven-wrapper.jar

# IDE
.idea/
*.iml
.vscode/
*.swp
*.swo
*~

# Logs
*.log
logs/

# OS
.DS_Store
Thumbs.db

# Tomcat
webapps/
temp/
work/

# Sensitive files
*.properties
!target/*.properties
```

### 步骤 5: 添加文件到暂存区

```powershell
# 添加所有文件
git add .

# 或者只添加特定文件
git add src/ pom.xml README.md
```

### 步骤 6: 提交代码

```powershell
git commit -m "feat: 初始化实验室代码审核平台

- 添加用户权限管理
- 添加任务管理和看板
- 添加代码评审功能
- 添加评审意见分级（必须改/建议改/表扬）
- 添加评审检查清单（17项）
- 添加快捷批注功能
- 添加知识库系统
- 配置CI/CD工作流
- 配置敏感信息扫描"
```

### 步骤 7: 添加远程仓库

```powershell
# 添加远程仓库（替换为你的仓库地址）
git remote add origin https://gitee.com/你的用户名/lab-code-review-platform.git

# 或者使用 SSH 地址（推荐）
git remote add origin git@gitee.com:你的用户名/lab-code-review-platform.git
```

### 步骤 8: 推送到 Gitee

```powershell
# 首次推送，设置上游分支
git push -u origin master

# 以后推送只需
git push
```

### 步骤 9: 创建开发分支

```powershell
# 创建 dev 分支
git checkout -b dev

# 推送到远程
git push -u origin dev
```

---

## ⚙️ 配置 Gitee CI/CD

### 步骤 1: 启用 Gitee Go

1. 进入仓库首页
2. 点击左侧菜单 "流水线" (CI/CD)
3. 点击 "立即体验" 或 "开启流水线"
4. 选择 "Gitee Go" 服务
5. 完成实名认证（如果需要）

### 步骤 2: 创建流水线配置文件

项目已有 `.gitee/workflows/ci.yml` 文件，包含了完整的 CI/CD 配置：

```yaml
name: CI 代码质量检查

on:
  push:
    branches:
      - main
      - dev
      - 'feature/**'
      - 'bugfix/**'
  pull_request:
    branches:
      - main
      - dev

jobs:
  code-quality:
    runs-on: ubuntu-latest
    steps:
      - name: 检出代码
        uses: actions/checkout@v3

      - name: 设置 JDK
        uses: actions/setup-java@v3
        with:
          java-version: '17'

      - name: 检查提交信息规范
        run: |
          # Conventional Commits 格式检查

      - name: 编译项目
        run: mvn clean compile

      - name: 运行单元测试
        run: mvn test

  security-scan:
    runs-on: ubuntu-latest
    steps:
      - name: 敏感信息扫描
        run: |
          # Gitleaks 扫描

  branch-check:
    runs-on: ubuntu-latest
    steps:
      - name: 检查分支命名规范
        run: |
          # 分支命名检查
```

### 步骤 3: 查看流水线

1. 每次 push 或 pull request 会自动触发流水线
2. 查看方式：点击 "流水线" → 选择具体的流水线运行
3. 可以查看构建日志、测试结果等

---

## 🛡️ 配置分支保护规则

### 为什么需要分支保护？

- 防止直接向 main/dev 分支提交代码
- 所有代码必须通过 Pull Request (PR) 审核后才能合并
- 强制执行 CI/CD 检查

### 步骤 1: 进入分支设置

1. 进入仓库首页
2. 点击左侧菜单 "设置"
3. 选择 "代码仓库" → "分支保护规则"
4. 点击 "添加保护规则"

### 步骤 2: 配置 main 分支保护

```
保护分支名称：main
● 允许合并，但需要通过所有流水线检查：✓
● 至少需要 1 个评审者通过才能合并：✓
● 禁止强制推送：✓
● 禁止删除分支：✓
● 仅限指定用户可合并（可选）：
  - 添加：实验室负责人
● 仅限指定用户可推送（可选）：
  - 添加：实验室负责人
```

### 步骤 3: 配置 dev 分支保护

```
保护分支名称：dev
● 允许合并，但需要通过所有流水线检查：✓
● 至少需要 1 个评审者通过才能合并：✓
● 禁止强制推送：✓
● 禁止删除分支：✓
● 仅限指定用户可合并：
  - 添加：核心成员
```

### 步骤 4: 允许功能分支名称模式

```
分支名称模式：feature/* | bugfix/*
允许推送：✓
允许创建：✓
```

---

## 👥 团队成员协作指南

### 添加团队成员

#### 方式一：通过仓库设置

1. 进入仓库 → "设置" → "仓库成员管理"
2. 点击 "添加成员"
3. 搜索用户名或邮箱
4. 选择角色权限：
   - **管理者**：全部权限
   - **开发者**：可提交代码、参与评审
   - **浏览者**：只能查看

#### 方式二：创建组织（推荐）

1. 点击右上角 "+" → "新建组织"
2. 填写组织信息
3. 邀请成员加入
4. 在组织下创建仓库

### 成员日常工作流程

#### 1. 克隆仓库（首次）

```powershell
git clone git@gitee.com:你的用户名/lab-code-review-platform.git
cd lab-code-review-platform
```

#### 2. 切换到开发分支

```powershell
git checkout dev
git pull origin dev
```

#### 3. 创建功能分支

```powershell
# 命名规范
git checkout -b feature/功能名称
git checkout -b bugfix/问题描述

# 示例
git checkout -b feature/user-authentication
git checkout -b bugfix/login-timeout
```

#### 4. 开发代码

按照实验室代码规范开发。

#### 5. 提交代码（遵循 Conventional Commits）

```powershell
# 添加文件
git add .

# 提交（必须使用规范格式）
git commit -m "feat(模块): 完成XXX功能

- 详细说明1
- 详细说明2

Closes #Issue编号"
```

#### 6. 推送到远程

```powershell
git push origin feature/功能名称
```

#### 7. 创建 Pull Request

1. 登录 Gitee，进入仓库
2. 点击 "Pull Requests" → "新建 Pull Request"
3. 选择源分支和目标分支：
   - 源分支：feature/功能名称
   - 目标分支：dev
4. 填写 PR 信息：
   - 标题：按照提交格式
   - 描述：包含功能说明、测试情况、评审要点
5. 指定评审人（1-2名核心成员）
6. 点击 "创建"

#### 8. 评审流程

评审人收到通知后：
1. 查看代码变更
2. 使用评审检查清单逐项检查
3. 添加评审意见（必须改/建议改/表扬）
4. 给出评审结论：
   - ✅ 评审通过
   - ❌ 需修改后重新评审
   - 🚫 驳回

#### 9. 合并代码

评审通过后：
1. 点击 "合并"
2. 自动删除功能分支
3. 自动关闭关联的 Issue

---

## 📊 仓库管理后台配置

### 1. 基本设置

进入 "设置" → "基本设置"：

```
仓库名称：lab-code-review-platform
仓库描述：实验室代码审核平台
官方网址：（可选）
默认分支：main
```

### 2. 功能设置

进入 "设置" → "功能设置"：

- ✅ 启用 Pull Request
- ✅ 启用 Issues
- ✅ 启用 Wiki
- ✅ 启用里程碑
- ✅ 启用标签

### 3. 导入导出

#### 导出仓库

1. "设置" → "高级设置" → "导出仓库"
2. 选择导出格式（ZIP/TAR.GZ）
3. 等待导出完成

#### 导入仓库

如果需要从 GitHub 导入：
1. 点击 "+" → "从外部导入"
2. 粘贴 GitHub 仓库地址
3. 点击 "导入"

### 4. WebHook 配置

用于集成飞书/钉钉通知：

1. "设置" → "WebHooks"
2. 点击 "添加 WebHook"
3. 配置信息：
   - URL：飞书/钉钉机器人地址
   - 触发条件：选择需要的事件
   - 密码：（可选）

---

## 🔧 常见问题

### Q1: 推送代码时提示认证失败

**解决方法：**

```powershell
# 清除旧的 SSH 密钥缓存
ssh-keygen -R gitee.com

# 重新测试连接
ssh -T git@gitee.com

# 如果使用了错误的远程地址，更正它
git remote set-url origin git@gitee.com:用户名/仓库名.git
```

### Q2: .gitignore 不生效

**解决方法：**

```powershell
# 清除 Git 缓存
git rm -r --cached .

# 重新添加文件
git add .

# 提交
git commit -m "fix: 更新 .gitignore"
```

### Q3: 合并冲突

**解决方法：**

```powershell
# 切换到目标分支
git checkout dev

# 更新最新代码
git pull origin dev

# 切换回功能分支
git checkout feature/功能名称

# 合并目标分支
git merge dev

# 手动解决冲突后
git add .
git commit -m "merge: 解决与 dev 的冲突"
```

### Q4: 忘记了分支保护规则密码

分支保护规则的密码是 Gitee 账户密码，不是仓库密码。

### Q5: CI/CD 流水线失败

查看构建日志：
1. 进入 "流水线" 页面
2. 点击失败的流水线
3. 查看具体的日志输出
4. 根据错误信息修复代码

---

## 🚀 后续维护

### 定期任务

1. **每周**
   - 更新依赖版本
   - 检查 CI/CD 日志
   - 评审知识库文章

2. **每月**
   - 更新评审知识库
   - 回顾和改进代码规范
   - 团队评审流程回顾

3. **每季度**
   - 安全漏洞扫描
   - 代码覆盖率检查
   - 文档更新

### 代码规范更新

如需更新代码规范：
1. 修改 `.gitee/workflows/ci.yml`
2. 更新评审检查清单
3. 更新 README.md
4. 提交并推送
5. 自动应用新规范

---

## 📞 技术支持

- **Gitee 官方文档**：https://gitee.com/help
- **Gitee 社区**：https://gitee.com/gitee-community
- **Git 学习资料**：https://git-scm.com/doc

---

## ✅ 清单

部署前请确认以下事项：

- [ ] Gitee 账号已注册并登录
- [ ] SSH 密钥已配置并添加到 Gitee
- [ ] Git 已安装并配置用户信息
- [ ] 仓库已在 Gitee 创建
- [ ] 代码已推送到 Gitee
- [ ] 分支保护规则已配置
- [ ] CI/CD 流水线已启用
- [ ] 团队成员已添加
- [ ] 所有人都了解了协作流程

---

**恭喜！你的代码审核平台已成功部署到 Gitee！** 🎉

现在你的团队可以开始使用完整的代码审核工作流程了。
