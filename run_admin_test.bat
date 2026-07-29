@echo off
"C:\Windows\System32\curl.exe" -v -X POST http://localhost:8081/auth/login -H "Content-Type: application/x-www-form-urlencoded" -d "username=admin&password=admin123" -c cookies.txt -L
if %errorlevel% neq 0 echo LOGIN_FAILED & exit /b %errorlevel%
echo ---
"C:\Windows\System32\curl.exe" -v http://localhost:8081/admin/dashboard -b cookies.txt -L
