#!/usr/bin/env bash
# Mac/Linux/Git-Bash launcher. Needs JDK 21 + Maven. Optional: export LLM_API_KEY=... (free AI key for the chatbot).  Usage: ./run-all.sh [nobuild]   (Ctrl+C stops everything)
cd "$(dirname "$0")"
[ "$1" != "nobuild" ] && { mvn -q -DskipTests clean package || exit 1; }
mkdir -p logs
trap 'kill $(jobs -p) 2>/dev/null' EXIT
run(){ java -jar "$1/target/$1-1.0.0.jar" > "logs/$1.log" 2>&1 & echo "started $1"; }
run discovery-server; sleep 25
for s in auth-service movie-service theater-service notification-service; do run $s; done; sleep 20
for s in show-service booking-service chatbot-service; do run $s; done; sleep 25
run api-gateway
echo "Gateway: http://localhost:9090   Eureka: http://localhost:8765   Frontend: cd frontend && npm install && npm run dev  (http://localhost:3000)"
wait
