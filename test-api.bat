@echo off
echo Testing CloudEagle API...
echo.

timeout /t 2 /nobreak >nul

echo Testing Health Endpoint:
curl http://localhost:8080/api/configuration/health
echo.
echo.

echo Testing User Count:
curl http://localhost:8080/api/integrations/calendly/count
echo.
echo.

echo Done!
pause
