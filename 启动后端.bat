@echo off
chcp 65001 >nul
title PetMall Backend (8081)
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "PATH=%JAVA_HOME%\bin;%PATH%"
rem clear sandbox-injected port overrides so application.yml takes effect
set "SERVER__PORT="
set "SERVER_PORT="
cd /d %~dp0pet-mall-server
if not exist target\pet-mall-server-1.0.0.jar (
  echo [INFO] JAR not found, building...
  set "MAVEN_HOME=C:\Users\admin\.workbuddy\tools\apache-maven-3.9.16"
  set "PATH=%MAVEN_HOME%\bin;%PATH%"
  call mvn.cmd -q package -DskipTests
)
java -jar target\pet-mall-server-1.0.0.jar
pause
