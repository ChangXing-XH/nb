@echo off
setlocal

set "MAVEN_HOME=%~dp0.maven\apache-maven-3.9.14"
set "MAVEN_CMD=%MAVEN_HOME%\bin\mvn.cmd"

if not exist "%MAVEN_CMD%" (
  echo [ERROR] Maven not found at "%MAVEN_CMD%".
  echo Please re-run project setup to download local Maven.
  exit /b 1
)

call "%MAVEN_CMD%" %*
