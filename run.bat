@echo off
echo Starting Food Delivery Application...
echo.
echo Database Status: MySQL Running
echo Opening browser at http://localhost:8080/fooddelivery_modern/
echo.
echo Starting Tomcat server...
cd /d "%~dp0"

REM Try to find and use Tomcat
set CATALINA_HOME=
for /d %%i in ("C:\Program Files\Apache\Tomcat*") do set CATALINA_HOME=%%i
for /d %%i in ("C:\apache-tomcat*") do set CATALINA_HOME=%%i
for /d %%i in ("C:\tomcat*") do set CATALINA_HOME=%%i

if defined CATALINA_HOME (
    echo Found Tomcat at: %CATALINA_HOME%
    REM Copy WAR to Tomcat webapps
    copy target\fooddelivery_modern.war "%CATALINA_HOME%\webapps\" /Y
    call "%CATALINA_HOME%\bin\startup.bat"
    timeout /t 5 /nobreak >nul
    start http://localhost:8080/fooddelivery_modern/
) else (
    echo Tomcat not found. Please install Tomcat or use an IDE to run the application.
    echo.
    echo Alternative: Import this project in Eclipse/IntelliJ IDEA and run on Tomcat server.
    pause
)
