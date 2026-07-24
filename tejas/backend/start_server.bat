@echo off
echo Starting Smart Helmet Backend Server...
echo.
echo Make sure your phone and laptop are on the same Wi-Fi network!
echo Server will run at: http://192.168.0.163:8080
echo.
echo Press Ctrl+C to stop the server
echo.
cd /d "%~dp0"
py -m uvicorn server:app --host 0.0.0.0 --port 8080
