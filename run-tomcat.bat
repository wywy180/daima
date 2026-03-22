@echo off
set CATALINA_HOME=C:\tomcat\apache-tomcat-10.1.52
cd /d %CATALINA_HOME%\bin
call startup.bat
timeout /t 15
echo Tomcat should be running now. Check http://localhost:8080/CodeReviewPlatform/login
pause
