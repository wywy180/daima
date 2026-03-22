$env:CATALINA_HOME = "C:\tomcat\apache-tomcat-10.1.52"
$env:JAVA_HOME = "C:\Program Files\Java\jdk-25.0.2"
$env:PATH = "$env:JAVA_HOME\bin;$env:PATH"

Start-Process -FilePath "$env:CATALINA_HOME\bin\catalina.bat" -ArgumentList "start" -WorkingDirectory $env:CATALINA_HOME\bin -NoNewWindow
