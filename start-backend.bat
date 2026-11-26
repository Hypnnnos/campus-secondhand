@echo off
chcp 65001 >nul
set JAVA_HOME=D:\Learn\tools\jdk-21.0.13.1+2
set PATH=%JAVA_HOME%\bin;D:\Learn\tools\apache-maven-3.9.16\bin;%PATH%
cd /d %~dp0backend
call mvn spring-boot:run
pause
