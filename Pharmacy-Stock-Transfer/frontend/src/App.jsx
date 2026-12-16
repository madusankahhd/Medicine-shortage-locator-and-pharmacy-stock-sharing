
import React from "react";

import {
    BrowserRouter,
    Routes,
    Route,
    Navigate
} from "react-router-dom";

// Import all application pages
import Dashboard from "./pages/Dashboard";
import PharmacyStock from "./pages/PharmacyStock";
import TransferRequests from "./pages/TransferRequests";
import StockTransfers from "./pages/StockTransfers";
import TransactionHistory from "./pages/TransactionHistory";

// Import application styling
import "./App.css";

function App() {
    return (
        <BrowserRouter>
            <Routes>

                {/* 1. Dashboard */}
                <Route
                    path="/"
                    element={<Dashboard />}
                />

                {/* 2. Pharmacy Stock Management */}
                <Route
                    path="/stock"
                    element={<PharmacyStock />}
                />

                {/* 3. Transfer Requests */}
                <Route
                    path="/transfer-requests"
                    element={<TransferRequests />}
                />

                {/* 4. Stock Transfers */}
                <Route
                    path="/transfers"
                    element={<StockTransfers />}
                />

                {/* 5. Transaction History */}
                <Route
                    path="/history"
                    element={<TransactionHistory />}
                />

                {/* Redirect unknown URLs to Dashboard */}
                <Route
                    path="*"
                    element={<Navigate to="/" replace />}
                />

            </Routes>
        </BrowserRouter>
    );
}

export default App;
