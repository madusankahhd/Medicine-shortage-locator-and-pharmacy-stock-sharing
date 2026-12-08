# Pharmacy Stock Management Service (Member 03)

Spring Boot 3.4 / Java 17 / MongoDB (`pharmacy_stock_db`), port 8083.

Run: `mvn spring-boot:run` (MongoDB must be running on localhost:27017). Tests: `mvn test`.

| Method | Path | Purpose |
|---|---|---|
| POST | /api/stock | Add medicine batch to a pharmacy's stock |
| GET | /api/stock/pharmacy/{pharmacyId} | All stock of a pharmacy |
| PUT | /api/stock/{id} | Update quantity / threshold / expiry |
| GET | /api/stock/low-stock[?pharmacyId=] | Low-stock and out-of-stock entries |
| GET | /api/stock/medicine/{medicineId} | Which pharmacies hold a medicine |
| DELETE | /api/stock/{id} | Remove discontinued entry |
| GET | /api/stock/expiring[?days=30] | Expired / expiring soon |
| GET | /api/stock/{id}/history | Stock history |
| GET | /api/stock/alerts[?pharmacyId=] | Open alerts |
