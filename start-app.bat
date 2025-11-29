@echo off
echo ========================================
echo  CloudEagle Integration Builder
echo ========================================
echo.
echo Setting up Maven...
set PATH=%PATH%;%USERPROFILE%\apache-maven-3.9.9\bin
cd /d "%~dp0"
echo.
echo Starting application on http://localhost:8080
echo Press Ctrl+C to stop the server
echo.
echo ========================================
echo.
call mvn spring-boot:run "-Dspring-boot.run.profiles=h2"
