# Pharmacy Stock Sharing and Transfer Management

This folder contains the development work for the Pharmacy Stock Sharing and Transfer Management microservice.

## Completed work – 7 December 2026

- Spring Boot project setup using Java 21
- PharmacyStock Entity
- PharmacyStockRepository
- PharmacyStockService
- PharmacyStockController
- Basic CRUD REST API implementation
- Initial API testing using Postman

**Development status:** Work in progress.

Further development will include transfer requests, stock reservation, transfer approval, transaction history, validation and exception handling.


## Completed Work – 8 December 2026

- Created TransferRequest entity.
- Implemented TransferRequestRepository.
- Developed TransferRequestService.
- Implemented TransferRequestController.
- Added transfer request approval functionality.
- Added transfer request rejection functionality.
- Tested transfer request REST APIs using Postman.

**Development status:** Work in progress.

**Next development tasks:**
- Stock reservation and availability validation.
- Stock transfer processing.
- Transfer status history.
- Exception handling and improved validation.

- ## Completed Work – 9 December 2026

The Pharmacy Stock Sharing and Transfer Management microservice was further developed with additional functionality.

### 1. Stock Transfer Management
- Implemented the StockTransfer entity.
- Created StockTransferRepository for database operations.
- Developed StockTransferService to manage stock transfer completion.
- Created StockTransferController to expose REST API endpoints.
- Implemented transfer completion functionality for approved transfer requests.

### 2. Transfer Status History
- Implemented the TransferStatusHistory entity.
- Created TransferStatusHistoryRepository.
- Developed TransferStatusHistoryService to record transfer status changes.
- Created TransferStatusHistoryController to retrieve transfer history.
- Implemented status history recording when an approved transfer is completed.

### 3. Transfer Request Management
- Improved TransferRequestService to handle request approval and rejection.
- Implemented stock reservation during transfer request approval.
- Added validation to prevent processing requests that are not pending.

### 4. Stock Management Improvements
- Implemented stock reservation and quantity deduction.
- Added stock availability validation.
- Ensured that completed transfers update the available stock quantities.

### 5. API Testing
- Tested stock availability checking using Postman.
- Tested transfer request approval.
- Tested stock reservation.
- Tested transfer completion.
- Verified transfer status history records using the database.

### Development Status
The Pharmacy Stock Sharing and Transfer Management microservice is progressing. Core stock management, transfer request processing, stock reservation, transfer completion and status history functionalities have been implemented and tested.

Further development and integration testing will continue.

## Development Updates – 10 December 2026

### Completed Functionalities

- FEFO batch selection.
- Stock reservation during transfer approval.
- Stock release during transfer cancellation.
- Transfer completion and stock updates.
- Supplier OUT and receiver IN transaction recording.
- Transfer status history tracking.
- Insufficient-stock protection.
- Duplicate transfer prevention.
- Transfer request rejection.
- Quantity validation using Jakarta Validation.

### Postman Testing Results

- FEFO batch selection – Passed.
- Stock reservation and release – Passed.
- Transfer approval, rejection and cancellation – Passed.
- Transfer completion – Passed.
- Transaction recording – Passed.
- Transfer status history – Passed.
- Insufficient-stock protection – Passed.
- Zero-quantity validation (HTTP 400) – Passed.

### Technologies Used

- Java 21
- Spring Boot
- MySQL / MariaDB
- XAMPP
- IntelliJ IDEA
- Postman

- # MediCare – Pharmacy Stock Transfer Frontend 11-December-2026

## Project Overview

MediCare is the frontend application for the Pharmacy Stock Sharing and Transfer Management microservice. It provides a user interface for managing pharmacy medicine stock, monitoring stock availability, and handling stock transfers between pharmacies.

## Technologies Used

- React.js
- Vite
- JavaScript
- HTML5
- CSS3
- Axios
- React Router DOM

## Frontend Features

### 1. Dashboard
- Displays total stock batches.
- Shows available medicine quantities.
- Displays pending transfer requests.
- Displays completed stock transfers.

### 2. Pharmacy Stock Management
- View pharmacy stock records.
- Search and manage stock information.
- Add, edit and delete stock records.
- View batch numbers, quantities and expiry dates.

### 3. Backend API Integration
- Uses Axios to communicate with the Spring Boot backend.
- Connects to the Pharmacy Stock Transfer REST API.

## Project Structure

```text
frontend/
├── public/
├── src/
│   ├── assets/
│   ├── pages/
│   │   ├── Dashboard.jsx
│   │   └── PharmacyStock.jsx
│   ├── services/
│   │   └── api.js
│   ├── App.jsx
│   ├── App.css
│   ├── index.css
│   └── main.jsx
├── index.html
├── package.json
├── package-lock.json
├── vite.config.js
└── README.md
```

## Backend Connection

The frontend communicates with the Spring Boot backend through:

`http://localhost:8081/api`

The Axios configuration is maintained in `src/services/api.js`.

## How to Run the Frontend

1. Install Node.js.
2. Open the frontend folder in a terminal.
3. Install the dependencies:

```bash
npm install
```

4. Start the development server:

```bash
npm run dev
```

5. Open the local URL displayed in the terminal, usually:

`http://localhost:5173`

## Development Status

The React frontend has been created and connected to the Spring Boot backend. Dashboard statistics and pharmacy stock records are retrieved from the backend API.

**Project:** Medicine Shortage Locator and Pharmacy Stock Sharing  
**Module:** PUSL2109 – Advanced Software Engineering

## Completed Work – 12 December 2026

### 1. Backend Development
Updated and uploaded the Pharmacy Stock Sharing and Transfer Management backend components.

- Updated Pharmacy Stock entity and related entity classes.
- Updated repository interfaces for pharmacy stock, stock transfers, transfer requests and transfer status history.
- Added `StockTransactionRepository`.
- Updated service classes to support pharmacy stock management, stock transfers, transfer requests and status history.
- Added `StockTransactionService`.
- Updated and uploaded the main Spring Boot application class: `PharmacyStockTransferApplication.java`.
- Updated the backend database configuration using environment variables.

### 2. Database Configuration
- Uploaded the `schema.sql` database schema.
- Added shared Spring Boot database configuration in `application.properties`.
- Configured the MariaDB connection.
- Configured the backend server to run on port `8081`.

### 3. Frontend Development
Updated and uploaded the React frontend components.

**New frontend pages:**
- `TransferRequests.jsx`
- `StockTransfers.jsx`
- `TransactionHistory.jsx`

**Updated frontend pages:**
- `Dashboard.jsx`
- `PharmacyStock.jsx`

**Other frontend updates:**
- Updated `api.js` for backend API communication.
- Updated `App.jsx` with application routing.
- Updated `App.css` and `index.css` for frontend styling.
- Updated `main.jsx`.
- Updated frontend configuration files, including `package.json`, `package-lock.json`, `vite.config.js`, `index.html` and `eslint.config.js`.
- Checked existing frontend assets and configuration.

### 4. Project Configuration and GitHub
- Uploaded Maven wrapper scripts (`mvnw` and `mvnw.cmd`).
- Added the root `.gitignore` file.
- Uploaded and updated the project files to the `feature/pharmacy-stock-transfer` branch.
- Organised the backend, database and frontend project files within the `Pharmacy-Stock-Transfer` directory.

**Development Status:** Backend and frontend implementation files have been uploaded to the feature branch. Further build verification, integration testing and final validation are pending.


## Completed Work – 13 December 2026

### Backend Development
- Completed Pharmacy Stock CRUD operations.
- Implemented stock availability checking.
- Implemented stock reservation and release functionality.
- Developed transfer request creation, approval, rejection and cancellation.
- Implemented stock transfer completion.
- Implemented automatic stock quantity updates between pharmacies.
- Developed stock transaction recording and filtering.
- Implemented transfer status history and audit tracking.
- Configured database connection using environment variables.

### Frontend Development
- Developed the React frontend using Vite.
- Created the Pharmacy Stock Management dashboard.
- Implemented Pharmacy Stock management interface.
- Developed Transfer Requests management interface.
- Created Stock Transfers page.
- Developed Transaction History page.
- Integrated frontend with Spring Boot REST APIs using Axios.
- Implemented search, filtering and refresh functionality.

### Testing Results
- Tested Pharmacy Stock CRUD APIs using Postman.
- Tested stock availability and transaction filtering.
- Tested transfer request creation and approval.
- Successfully completed Transfer Request ID 17 (Transfer ID 12).
- Verified stock deduction from the supplying pharmacy.
- Verified stock addition to the receiving pharmacy.
- Verified transfer status history.
- Verified incoming and outgoing stock transactions.
- Successfully built the React frontend for production.
- Tested all major frontend pages.

### Technologies Used
- Java

- # Pharmacy Stock Transfer Management – Frontend

## Project Overview

This is the frontend application for the Pharmacy Stock Sharing and Transfer Management system.

The application provides a user-friendly interface for managing pharmacy medicine stock, handling stock transfer requests and monitoring stock movements between pharmacies.

## Technologies Used

- React.js
- Vite
- JavaScript
- Axios
- React Router DOM
- CSS

## Main Features

### 1. Dashboard
- View total stock batches.
- Monitor available medicine quantities.
- View pending transfer requests.
- Track completed transfers.

### 2. Pharmacy Stock Management
- View pharmacy stock records.
- Add new medicine stock.
- Update existing stock details.
- Search stock by pharmacy, medicine or batch.
- Monitor available and reserved quantities.

### 3. Transfer Requests
- Create new stock transfer requests.
- View transfer request records.
- Monitor request statuses.
- Refresh request information.

### 4. Stock Transfers
- View completed stock transfers.
- Monitor supplying and requesting pharmacies.
- View transferred quantities and batch details.
- Track transfer statuses.

### 5. Transaction History
- View incoming and outgoing stock transactions.
- Search transaction records.
- Filter transactions by type.
- Monitor stock movements.

## Backend Integration

The frontend communicates with the Spring Boot REST API using Axios.

Backend base URL:

`http://localhost:8081/api`

## How to Run the Frontend

### Prerequisites
- Node.js and npm
- Backend Spring Boot application running
