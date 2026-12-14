@echo off
rem Starts every service in its own window. Eureka goes first.
cd /d "%~dp0.."
start "eureka-server" cmd /k mvn -q -pl eureka-server spring-boot:run
timeout /t 20 >nul
start "api-gateway" cmd /k mvn -q -pl api-gateway spring-boot:run
start "user-pharmacy-service" cmd /k mvn -q -pl user-pharmacy-service spring-boot:run
start "medicine-catalogue-service" cmd /k mvn -q -pl medicine-catalogue-service spring-boot:run
start "pharmacy-stock-service" cmd /k mvn -q -pl pharmacy-stock-service spring-boot:run
start "shortage-locator-service" cmd /k mvn -q -pl shortage-locator-service spring-boot:run
start "stock-sharing-service" cmd /k mvn -q -pl stock-sharing-service spring-boot:run
start "notification-service" cmd /k mvn -q -pl notification-service spring-boot:run
