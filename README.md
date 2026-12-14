# Medicine Shortage Locator and Pharmacy Stock Sharing

Six Spring Boot microservices plus an API Gateway and a Eureka service registry. Each service has its own database.

| Member | Service | Port | Database | Base path |
|---|---|---|---|---|
| 01 | `user-pharmacy-service` | 8081 | `user_pharmacy_db` | `/api/pharmacies`, `/api/auth` |
| 02 | `medicine-catalogue-service` | 8082 | `medicine_catalogue_db` | `/api/medicines` |
| 03 | `pharmacy-stock-service` | 8083 | `pharmacy_stock_db` | `/api/stock` |
| 04 | `shortage-locator-service` | 8084 | `shortage_locator_db` | `/api/locator` |
| 05 | `stock-sharing-service` | 8085 | `stock_sharing_db` | `/api/sharing` |
| 06 | `notification-service` | 8086 | `notification_db` | `/api/notifications` |
| 06 | `api-gateway` | 8080 | n/a | routes all of the above |
| 06 | `eureka-server` | 8761 | n/a | service discovery |

Everything is called through the gateway: `http://localhost:8080/api/...`

## Requirements
- JDK 17 or newer
- Maven 3.9+ (`mvn -v` must work)
- VS Code with the *Extension Pack for Java* and *Spring Boot Extension Pack* (suggested automatically). Add *REST Client* to run `api-tests.http`.

## Run (default: in-memory H2, no database install needed)
**VS Code:** open this folder, wait for Java to finish loading, press F5 and choose **Run ALL services**.
**Windows:** double-click `scripts/start-all.bat`. **Mac/Linux:** `./scripts/start-all.sh`.
**One service:** `mvn -pl pharmacy-stock-service spring-boot:run`

Start Eureka first (it is first in the scripts). Open http://localhost:8761 to see the registered services.
Then open `api-tests.http` and send the requests in order.

## Use MySQL instead of H2
Start MySQL on port 3306 (user `root`, password `root`, edit `application-mysql.yml` if different), then run a service with
`mvn -pl <service> spring-boot:run -Dspring-boot.run.profiles=mysql`. Each database is created automatically.
H2 console (default mode): `http://localhost:<port>/h2-console`, JDBC URL `jdbc:h2:mem:<database name>`, user `sa`.

## Demo data
- Admin login: `admin@pharmacy.lk` / `Admin@123`
- 3 verified pharmacies (Colombo, Negombo, Kandy) and 8 medicines.

## How the services work together
- **Locator** reads medicines from the catalogue, stock from the stock service and verified pharmacies from the user service. It only shows verified pharmacies.
- **Stock** checks that the pharmacy and medicine exist, raises low/out-of-stock/expiry alerts, and tells the locator when an item is restocked.
- **Locator** then notifies users who searched for that medicine when it was unavailable (send `userId` with the search).
- **Sharing** request flow: `PENDING -> ACCEPTED -> COMPLETED` or `PENDING -> REJECTED`. Completing a transfer calls the stock service to take stock from the supplier and add it to the requester.
- **Notification** stores everything with read/unread status and respects each recipient's preferences.

## Notes
- Login returns a demo token only. Add JWT validation at the gateway before real use.
- `/api/locator/internal/**` is blocked at the gateway (403); only services call it directly.
- Not for production as is: no authentication on the APIs, H2 data is lost on restart.
