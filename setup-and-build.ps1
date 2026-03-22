# 实验室代码审核平台 - 启动脚本
Write-Host "========================================" -ForegroundColor Cyan
Write-Host "  实验室代码审核平台启动脚本" -ForegroundColor Cyan
Write-Host "========================================" -ForegroundColor Cyan
Write-Host ""

# 检查 Java
Write-Host "[1/4] 检查 Java 环境..." -ForegroundColor Yellow
$javaVersion = java -version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误: 未找到 Java" -ForegroundColor Red
    exit 1
}
Write-Host "Java 版本: $($javaVersion[0])" -ForegroundColor Green

# 检查 Maven
Write-Host "[2/4] 检查 Maven 环境..." -ForegroundColor Yellow
$mvnVersion = & "C:\Users\Lenovo\Desktop\新建文件夹\apache-maven-3.9.6\bin\mvn.cmd" -version 2>&1
if ($LASTEXITCODE -ne 0) {
    Write-Host "错误: Maven 未配置" -ForegroundColor Red
    exit 1
}
Write-Host "Maven 配置成功" -ForegroundColor Green

# 编译项目
Write-Host "[3/4] 编译项目..." -ForegroundColor Yellow
Set-Location "C:\Users\Lenovo\Desktop\新建文件夹"
& "C:\Users\Lenovo\Desktop\新建文件夹\apache-maven-3.9.6\bin\mvn.cmd" clean package -DskipTests

if ($LASTEXITCODE -ne 0) {
    Write-Host "错误: 编译失败" -ForegroundColor Red
    exit 1
}
Write-Host "编译成功!" -ForegroundColor Green

# 检查 Tomcat
Write-Host "[4/4] 检查 Tomcat..." -ForegroundColor Yellow
if (Test-Path "C:\tomcat\apache-tomcat-10.1.52") {
    Write-Host "Tomcat 已配置" -ForegroundColor Green
    
    # 启动 Tomcat
    Write-Host ""
    Write-Host "启动 Tomcat 服务器..." -ForegroundColor Cyan
    & "C:\tomcat\apache-tomcat-10.1.52\bin\startup.bat"
    
    Write-Host ""
    Write-Host "========================================" -ForegroundColor Cyan
    Write-Host "  平台已启动!" -ForegroundColor Green
    Write-Host "  访问地址: http://localhost:8080/CodeReviewPlatform" -ForegroundColor Cyan
    Write-Host "  登录账户: admin / admin123" -ForegroundColor Yellow
    Write-Host "========================================" -ForegroundColor Cyan
} else {
    Write-Host "警告: 未找到 Tomcat" -ForegroundColor Red
    Write-Host "请手动部署编译后的 WAR 文件到 Tomcat" -ForegroundColor Yellow
    Write-Host "WAR 文件位置: target/CodeReviewPlatform-1.0.0.war" -ForegroundColor Cyan
}

Start-Sleep -Seconds 3
