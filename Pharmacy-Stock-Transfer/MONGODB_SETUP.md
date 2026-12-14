

# MongoDB Setup – Pharmacy Stock Transfer Management

## 1. Introduction

The Pharmacy Stock Sharing and Transfer Management microservice uses MongoDB as its database.

MongoDB is a NoSQL document-oriented database used to store pharmacy stock information, transfer requests, stock transfers, transaction records, and transfer status history.

The application is developed using Java 21 and Spring Boot.

## 2. Technologies Used

- Java 21
- Spring Boot 4.2.0
- Spring Data MongoDB
- MongoDB Community Server 8.0
- MongoDB Compass
- Maven
- React with Vite
- Axios
- Postman

## 3. Database Configuration

Database name:

`pharmacy_stock_transfer`

MongoDB connection URL:

`mongodb://localhost:27017/pharmacy_stock_transfer`

Backend port:

`8082`

The connection is configured in:

`src/main/resources/application.properties`

Configuration:

```properties
spring.application.name=pharmacy-stock-transfer
spring.mongodb.uri=mongodb://localhost:27017/pharmacy_stock_transfer
server.port=8082
```

## 4. MongoDB Collections

The application uses five main collections.

### 4.1 pharmacy_stock

Stores medicine stock information for each pharmacy.

Fields include:
- stockId
- pharmacyId
- medicineId
- batchNumber
- totalQuantity
- reservedQuantity
- expiryDate
- availableForSharing
- active

### 4.2 transfer_request

Stores stock transfer requests submitted by pharmacies.

Fields include:
- requestId
- requestingPharmacyId
- supplyingPharmacyId
- medicineId
- requestedQuantity
- requestDate
- status
- rejectionReason
- reservedStockId

### 4.3 stock_transfer

Stores completed stock transfer information.

Fields include:
- transferId
- requestId
- batchNumber
- transferQuantity
- dispatchDate
- receivedDate
- status

### 4.4 stock_transaction

Maintains incoming and outgoing stock transaction records.

Fields include:
- transactionId
- pharmacyId
- medicineId
- stockId
- transferId
- transactionType
- quantity
- transactionDate

Transaction types:
- IN – Stock received.
- OUT – Stock transferred out.

### 4.5 transfer_status_history

Maintains the status history of stock transfers.

Fields include:
- historyId
- transferId
- previousStatus
- newStatus
- changedAt
- changedBy

## 5. Automatic ID Generation

MongoDB document identifiers are generated using a custom `MongoSequenceService`.

The service uses the `database_sequences` collection to generate sequential integer identifiers for the application's main collections.

This allows the application to maintain readable integer IDs for stock, requests, transfers, transactions, and status history.

## 6. Installation and Setup

1. Install MongoDB Community Server.
2. Start the MongoDB Server service.
3. Install MongoDB Compass.
4. Connect using `mongodb://localhost:27017`.
5. Run the Spring Boot application.
6. MongoDB creates collections automatically when documents are first saved.

Database name:

`pharmacy_stock_transfer`

## 7. Testing

The backend REST APIs were tested using Postman.

The following operations were verified:

- Adding pharmacy stock.
- Retrieving stock records.
- Creating transfer requests.
- Approving transfer requests.
- Reserving stock quantities.
- Completing stock transfers.
- Recording incoming and outgoing transactions.
- Retrieving transfer history.

MongoDB Compass was used to verify the stored documents and stock quantity updates.

## 8. Database Design Reference

The original MariaDB relational database design is retained in `schema.sql` as a historical design reference.

The current application uses MongoDB collections instead of MariaDB tables.

`schema.sql` is not required to initialize the active MongoDB database.

## 9. Important Note

Each pharmacy stock transfer operation is implemented through the Spring Boot service layer.

The application uses separate MongoDB collections for stock management, transfer requests, completed transfers, transaction records, and status history.
