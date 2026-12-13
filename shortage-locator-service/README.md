# Medicine Shortage Locator Service (Member 04)

Spring Boot 3.4 / Java 17 / MongoDB (`shortage_locator_db`), port 8084.

This service helps users find which pharmacies have a medicine. It does not store stock itself.
It gets pharmacy details from the pharmacy-management service (port 8081) and stock from the
pharmacy-stock-service (port 8083) using REST calls, and saves the searches in its own database.

Run: `mvn spring-boot:run` (MongoDB, and the services on 8081 and 8083 must be running). Tests: `mvn test`.

| Method | Path | Purpose |
|---|---|---|
| GET | /api/locator/search?medicineName=&city=&district=&minQuantity= | Pharmacies that have a medicine |
| GET | /api/locator/medicine/{medicineId}?city=&district= | Pharmacies that have a medicine id |
| GET | /api/locator/nearby?city=&district= | Pharmacies in a city / district |
| GET | /api/locator/shortages?city=&district= | Low stock and out of stock medicines |
| GET | /api/locator/history?userId= | Recent searches |

Notes:
- Batches of the same medicine in one pharmacy are added together. Expired batches are not counted.
- If the pharmacy or stock service is not running, the API returns 503.
