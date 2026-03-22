# Gitee 快速部署指南（无 Git 工具版）

如果你的电脑上还没有安装 Git，可以按照以下步骤手动将代码上传到 Gitee。

---

## 📝 第一步：在 Gitee 创建仓库

### 1. 登录 Gitee

访问 https://gitee.com 并登录你的账号（如果没有，请先注册）

### 2. 创建新仓库

点击右上角的 **+** 按钮 → **新建仓库**

### 3. 填写仓库信息

```
仓库名称：lab-code-review-platform
路径：自动生成（可修改）
选择语言：Java
开源许可证：MIT License
添加 .gitignore：选择 Maven
是否私有：根据需要选择（建议私有）
使用 README 初始化仓库：否
```

点击 **创建**

---

## 📁 第二步：下载并安装 Git（重要）

### 为什么需要 Git？

Git 是版本控制工具，可以：
- 追踪代码变更
- 多人协作开发
- 连接到 Gitee/GitHub

### 安装步骤

1. **下载 Git for Windows**
   
   访问：https://git-scm.com/download/win
   
   页面会自动检测你的系统，下载对应的安装包（约 45MB）

2. **运行安装程序**

   双击下载的 `.exe` 文件，开始安装

3. **安装选项设置**（保持默认即可）

   - Select Components：保持默认
   - Choosing the default editor used by Git：选择 Notepad++ 或 Use Vim
   - Adjusting the name of the initial branch：保持默认 (master)
   - Adjusting your PATH environment：选择 "Git from the command line and also from 3rd-party software"
   - Choosing the HTTPS transport backend：Use OpenSSL library
   - Configuring the line ending conversions：Checkout Windows-style, commit Unix-style
   - Configuring the terminal emulator：Use MinTTY
   - Choose the default behavior of 'git pull'：Default (fast-forward or merge)

4. **完成安装**

   点击 "Install"，等待安装完成

5. **验证安装**

   打开 PowerShell 或 CMD，输入：
   ```powershell
   git --version
   ```
   
   如果显示类似 `git version 2.x.x` 说明安装成功！

---

## 💻 第三步：配置 Git

### 1. 打开 PowerShell

按 `Win + X` → 选择 "Windows PowerShell"

### 2. 配置用户信息

```powershell
# 配置你的名字（替换为你的真实姓名）
git config --global user.name "你的名字"

# 配置你的邮箱（替换为你的邮箱）
git config --global user.email "your_email@example.com"
```

### 3. 生成 SSH 密钥（用于连接 Gitee）

```powershell
# 生成 SSH 密钥（直接按回车跳过密码）
ssh-keygen -t rsa -C "your_email@example.com"
```

会看到提示：
```
Generating public/private rsa key pair.
Enter file in which to save the key (C:\Users\你的用户名/.ssh/id_rsa):
```

直接按 **回车**

然后提示输入密码，可以直接按 **回车**（跳过密码）

### 4. 查看并复制公钥

```powershell
# 查看公钥
cat ~/.ssh/id_rsa.pub
```

会显示类似内容：
```
ssh-rsa AAAAB3NzaC1yc2EAAAADAQABAAABAQD... 你的邮箱
```

**复制整个公钥内容**（从 `ssh-rsa` 开始到邮箱结束）

### 5. 将公钥添加到 Gitee

1. 登录 Gitee
2. 点击右上角头像 → **设置**
3. 选择左侧菜单 **SSH 公钥**
4. 点击 **添加公钥**
5. 粘贴刚才复制的公钥
6. 标题填写（如：实验室电脑）
7. 点击 **确定**

### 6. 验证连接

```powershell
ssh -T git@gitee.com
```

首次连接会提示：
```
The authenticity of host 'gitee.com (xx.xx.xx.xx)' can't be established.
ECDSA key fingerprint is SHA256:xxxxx.
Are you sure you want to continue connecting (yes/no)?
```

输入 **yes** 并回车

如果看到 `Hi 用户名! You've successfully authenticated` 说明连接成功！

---

## 📤 第四步：初始化本地仓库并推送

### 1. 打开项目目录

```powershell
# 进入项目目录
cd "C:\Users\Lenovo\Desktop\新建文件夹"
```

### 2. 初始化 Git 仓库

```powershell
git init
```

### 3. 创建 .gitignore 文件

在项目根目录创建一个新文件 `.gitignore`（注意前面有个点）

内容如下：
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
.mvn/
apache-maven-*-bin.zip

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
```

### 4. 添加文件到暂存区

```powershell
git add .
```

### 5. 提交代码

```powershell
git commit -m "feat: 初始化实验室代码审核平台

- 添加用户权限管理
- 添加任务管理和看板
- 添加代码评审功能
- 添加评审意见分级（必须改/建议改/表扬）
- 添加评审检查清单（17项）
- 添加快捷批注功能
- 添加知识库系统
- 配置CI/CD工作流"
```

### 6. 添加远程仓库

**注意：把下面的 `你的用户名` 替换为你的 Gitee 用户名**

```powershell
git remote add origin git@gitee.com:你的用户名/lab-code-review-platform.git
```

### 7. 推送到 Gitee

```powershell
git push -u origin master
```

如果提示输入密码，输入刚才设置的 SSH 密钥密码（如果没设密码，直接回车）

### 8. 创建开发分支

```powershell
git checkout -b dev
git push -u origin dev
```

---

## ✅ 第五步：验证部署

### 1. 刷新 Gitee 仓库页面

你应该能看到所有代码文件

### 2. 检查分支

点击仓库页面的 **分支** 标签，应该看到：
- master（主分支）
- dev（开发分支）

---

## 🛡️ 第六步：配置分支保护规则

### 1. 进入仓库设置

点击仓库页面右上角 **设置**（齿轮图标）

### 2. 配置分支保护

1. 左侧菜单选择 **代码仓库** → **分支保护规则**
2. 点击 **添加保护规则**

**配置 main 分支：**
```
保护分支名称：main
✓ 允许合并，但需要通过所有流水线检查
✓ 至少需要 1 个评审者通过才能合并
✓ 禁止强制推送
✓ 禁止删除分支
```

**配置 dev 分支：**
```
保护分支名称：dev
✓ 允许合并，但需要通过所有流水线检查
✓ 至少需要 1 个评审者通过才能合并
✓ 禁止强制推送
✓ 禁止删除分支
```

---

## ⚙️ 第七步：配置 CI/CD

### 1. 启用流水线

1. 进入仓库
2. 点击左侧菜单 **流水线**
3. 点击 **立即体验**
4. 完成实名认证（如果需要）

项目已包含 `.gitee/workflows/ci.yml` 配置文件，会自动：
- 检查代码质量
- 运行单元测试
- 扫描敏感信息
- 检查提交规范

---

## 👥 第八步：添加团队成员

### 1. 进入成员管理

**方式一：通过仓库设置**
1. 仓库 → **设置** → **仓库成员管理**
2. 点击 **添加成员**
3. 搜索用户名或邮箱
4. 选择权限：**开发者**（可提交代码、参与评审）

**方式二：创建组织（推荐）**
1. 点击右上角 **+** → **新建组织**
2. 填写信息
3. 邀请成员加入
4. 在组织下创建仓库

---

## 🚀 完成！

恭喜！你的代码审核平台已成功部署到 Gitee！

### 现在可以开始使用：

1. **团队成员克隆代码**
   ```powershell
   git clone git@gitee.com:你的用户名/lab-code-review-platform.git
   ```

2. **创建功能分支**
   ```powershell
   git checkout -b feature/新功能
   ```

3. **开发代码后提交**
   ```powershell
   git add .
   git commit -m "feat(模块): 完成XXX功能"
   git push origin feature/新功能
   ```

4. **在 Gitee 创建 Pull Request**
   - 进入仓库 → **Pull Requests** → **新建 Pull Request**
   - 选择源分支和目标分支
   - 填写评审信息
   - 指定评审人

5. **评审流程**
   - 评审人查看代码
   - 使用检查清单
   - 添加评审意见
   - 通过后合并代码

---

## 📞 帮助与支持

- **Gitee 帮助中心**：https://gitee.com/help
- **Git 教程**：https://git-scm.com/doc

---

**祝你使用愉快！🎉**
