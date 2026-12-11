@echo off
for %%S in (discovery-server auth-service movie-service theater-service notification-service show-service booking-service chatbot-service api-gateway) do (
  taskkill /F /T /FI "WINDOWTITLE eq %%S*" >nul 2>&1
)
echo All services stopped.
