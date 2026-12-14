#!/usr/bin/env bash
# Starts every service in the background. Logs go to logs/<service>.log. Stop with: pkill -f spring-boot:run
cd "$(dirname "$0")/.."
mkdir -p logs
mvn -q -pl eureka-server spring-boot:run > logs/eureka-server.log 2>&1 &
sleep 20
mvn -q -pl api-gateway spring-boot:run > logs/api-gateway.log 2>&1 &
mvn -q -pl user-pharmacy-service spring-boot:run > logs/user-pharmacy-service.log 2>&1 &
mvn -q -pl medicine-catalogue-service spring-boot:run > logs/medicine-catalogue-service.log 2>&1 &
mvn -q -pl pharmacy-stock-service spring-boot:run > logs/pharmacy-stock-service.log 2>&1 &
mvn -q -pl shortage-locator-service spring-boot:run > logs/shortage-locator-service.log 2>&1 &
mvn -q -pl stock-sharing-service spring-boot:run > logs/stock-sharing-service.log 2>&1 &
mvn -q -pl notification-service spring-boot:run > logs/notification-service.log 2>&1 &
echo "Started. Eureka dashboard: http://localhost:8761  Gateway: http://localhost:8080"
