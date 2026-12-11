#!/usr/bin/env bash
# Rebuild and restart ONLY the API gateway (Linux/EC2). Run from the project root.
cd "$(dirname "$0")"
mvn -q -DskipTests -pl api-gateway package || exit 1
pkill -f 'api-gateway-1.0.0.jar' 2>/dev/null; sleep 2
mkdir -p logs
nohup java -jar api-gateway/target/api-gateway-1.0.0.jar > logs/api-gateway.log 2>&1 &
echo "gateway restarted (log: logs/api-gateway.log)"
