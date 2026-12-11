@echo off
REM ===== Movie Booking Platform - start ALL backend services (Windows) =====
REM Needs: JDK 21 + Maven on PATH.  Optional AI key for the chatbot:  set LLM_API_KEY=gsk_xxx   (before running this file)   Usage: run-all.bat [nobuild]
setlocal
cd /d "%~dp0"

if /I not "%1"=="nobuild" (
  echo [1/4] Building all modules ^(first build downloads dependencies, please wait^)...
  call mvn -q -DskipTests clean package
  if errorlevel 1 ( echo BUILD FAILED - see errors above. & pause & exit /b 1 )
)

echo [2/4] Starting discovery-server ^(8765^)...
start "discovery-server" cmd /k java -jar discovery-server\target\discovery-server-1.0.0.jar
timeout /t 25 /nobreak >nul

echo [3/4] Starting microservices...
start "auth-service"         cmd /k java -jar auth-service\target\auth-service-1.0.0.jar
start "movie-service"        cmd /k java -jar movie-service\target\movie-service-1.0.0.jar
start "theater-service"      cmd /k java -jar theater-service\target\theater-service-1.0.0.jar
start "notification-service" cmd /k java -jar notification-service\target\notification-service-1.0.0.jar
timeout /t 20 /nobreak >nul
start "show-service"         cmd /k java -jar show-service\target\show-service-1.0.0.jar
start "booking-service"      cmd /k java -jar booking-service\target\booking-service-1.0.0.jar
start "chatbot-service"      cmd /k java -jar chatbot-service\target\chatbot-service-1.0.0.jar
timeout /t 25 /nobreak >nul

echo [4/4] Starting api-gateway ^(9090^)...
start "api-gateway"          cmd /k java -jar api-gateway\target\api-gateway-1.0.0.jar

echo.
echo ===================================================================
echo  Backend gateway : http://localhost:9090      Eureka: http://localhost:8765
echo  Swagger UIs     : http://localhost:9001/swagger-ui.html  (auth)  9002 movie  9003 theater
echo                    9004 show   9005 booking   9006 notification   9007 chatbot
echo  Frontend        : open a NEW terminal ->  cd frontend ^&^& npm install ^&^& npm run dev
echo                    then http://localhost:3000
echo  Logins          : user@movies.com / User@123     admin@movies.com / Admin@123
echo  Stop all        : stop-all.bat
echo ===================================================================
