# Git 初始化脚本 - Gitee 部署
# 实验室代码审核平台

Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Git 初始化脚本" -ForegroundColor Cyan
Write-Host "  实验室代码审核平台" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Git 是否安装
Write-Host "[1/6] 检查 Git 安装..." -ForegroundColor Yellow
try {
    $gitVersion = git --version
    Write-Host "✓ Git 已安装: $gitVersion" -ForegroundColor Green
} catch {
    Write-Host "✗ Git 未安装！" -ForegroundColor Red
    Write-Host "请先安装 Git: https://git-scm.com/download/win" -ForegroundColor Yellow
    exit 1
}

# 配置用户信息
Write-Host ""
Write-Host "[2/6] 配置 Git 用户信息..." -ForegroundColor Yellow
Write-Host "请输入你的名字（用于提交记录）:"
$userName = Read-Host
if ([string]::IsNullOrWhiteSpace($userName)) {
    $userName = "实验室成员"
}
git config --global user.name $userName

Write-Host "请输入你的邮箱:"
$userEmail = Read-Host
if ([string]::IsNullOrWhiteSpace($userEmail)) {
    $userEmail = "user@example.com"
}
git config --global user.email $userEmail
Write-Host "✓ Git 用户信息已配置" -ForegroundColor Green

# 初始化仓库
Write-Host ""
Write-Host "[3/6] 初始化 Git 仓库..." -ForegroundColor Yellow
git init
Write-Host "✓ Git 仓库已初始化" -ForegroundColor Green

# 创建 .gitignore 文件
Write-Host ""
Write-Host "[4/6] 创建 .gitignore 文件..." -ForegroundColor Yellow
$gitignoreContent = @"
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

# Downloaded files
*.zip
apache-maven-*-bin.zip
"@

$gitignoreContent | Out-File -FilePath ".gitignore" -Encoding UTF8
Write-Host "✓ .gitignore 已创建" -ForegroundColor Green

# 添加所有文件
Write-Host ""
Write-Host "[5/6] 添加文件到 Git..." -ForegroundColor Yellow
git add .
Write-Host "✓ 文件已添加到暂存区" -ForegroundColor Green

# 初始提交
Write-Host ""
Write-Host "[6/6] 创建初始提交..." -ForegroundColor Yellow
$commitMessage = @"
feat: 初始化实验室代码审核平台

- 添加用户权限管理（管理员/核心成员/普通成员）
- 添加任务管理和看板功能
- 添加代码评审功能
- 添加评审意见分级（必须改/建议改/表扬）
- 添加评审检查清单（17项）
- 添加快捷批注功能（10个预设模板）
- 添加知识库系统
- 配置 CI/CD 工作流
- 配置敏感信息扫描
- 配置分支保护规则
"@

git commit -m $commitMessage
Write-Host "✓ 初始提交完成" -ForegroundColor Green

Write-Host ""
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  Git 仓库初始化完成！" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""
Write-Host "下一步操作：" -ForegroundColor Yellow
Write-Host "1. 在 Gitee 创建新仓库（https://gitee.com/projects/new）" -ForegroundColor White
Write-Host "2. 配置 SSH 密钥（如果还没有）" -ForegroundColor White
Write-Host "3. 运行以下命令关联远程仓库：" -ForegroundColor Yellow
Write-Host ""
Write-Host "   git remote add origin https://gitee.com/你的用户名/仓库名.git" -ForegroundColor Cyan
Write-Host "   git push -u origin master" -ForegroundColor Cyan
Write-Host "   git checkout -b dev" -ForegroundColor Cyan
Write-Host "   git push -u origin dev" -ForegroundColor Cyan
Write-Host ""
Write-Host "详细说明请查看: GITEE_DEPLOYMENT_GUIDE.md" -ForegroundColor Green
Write-Host "========================================" -ForegroundColor Cyan
