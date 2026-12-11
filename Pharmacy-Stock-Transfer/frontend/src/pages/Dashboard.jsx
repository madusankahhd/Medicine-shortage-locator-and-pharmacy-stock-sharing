
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";

function Dashboard() {
    const [stocks, setStocks] = useState([]);
    const [requests, setRequests] = useState([]);
    const [transfers, setTransfers] = useState([]);

    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    useEffect(() => {
        fetchDashboardData();
    }, []);

    const fetchDashboardData = async () => {
        setLoading(true);
        setError("");

        const results = await Promise.allSettled([
            api.get("/pharmacy-stock"),
            api.get("/transfer-requests"),
            api.get("/stock-transfers")
        ]);

        let failed = false;

        if (results[0].status === "fulfilled") {
            setStocks(Array.isArray(results[0].value.data)
                ? results[0].value.data : []);
        } else {
            failed = true;
            console.error("Stock loading error:", results[0].reason);
        }

        if (results[1].status === "fulfilled") {
            setRequests(Array.isArray(results[1].value.data)
                ? results[1].value.data : []);
        } else {
            failed = true;
            console.error("Request loading error:", results[1].reason);
        }

        if (results[2].status === "fulfilled") {
            setTransfers(Array.isArray(results[2].value.data)
                ? results[2].value.data : []);
        } else {
            failed = true;
            console.error("Transfer loading error:", results[2].reason);
        }

        if (failed) {
            setError("Some dashboard information could not be loaded. Check the backend connection.");
        }

        setLoading(false);
    };

    const totalBatches = stocks.length;

    const availableQuantity = stocks.reduce((total, stock) => {
        const available =
            Number(stock.totalQuantity || 0) -
            Number(stock.reservedQuantity || 0);

        return total + (
            stock.availableForSharing
                ? Math.max(available, 0)
                : 0
        );
    }, 0);

    const pendingRequests = requests.filter(
        request => request.status === "PENDING"
    ).length;

    const completedTransfers = transfers.filter(
        transfer => transfer.status === "COMPLETED"
    ).length;

    return (
        <div className="dashboard">

            <aside className="sidebar">
                <h2>💊 MediCare</h2>
                <p className="subtitle">PHARMACY STOCK TRANSFER</p>

                <nav>
                    <Link className="active" to="/">
                        Dashboard
                    </Link>

                    <Link to="/stock">
                        Pharmacy Stock
                    </Link>

                    <Link to="/requests">
                        Transfer Requests
                    </Link>

                    <Link to="/transfers">
                        Stock Transfers
                    </Link>

                    <Link to="/transactions">
                        Transaction History
                    </Link>
                </nav>

                <div className="sidebar-footer">
                    Pharmacy Management System
                </div>
            </aside>

            <main className="main-content">

                <header className="topbar">
                    <div>
                        <h1>Pharmacy Stock Dashboard</h1>
                        <p>Manage pharmacy stock sharing and transfers</p>
                    </div>

                    <span className="admin">Administrator</span>
                </header>

                <section className="welcome">
                    <h2>Welcome to Pharmacy Stock Management</h2>

                    <p>
                        Monitor medicine stock, manage transfer requests
                        and track pharmacy stock movements.
                    </p>
                </section>

                {error && (
                    <div className="error-message">
                        {error}
                        <button onClick={fetchDashboardData}>
                            Retry
                        </button>
                    </div>
                )}

                <section className="stats">

                    <div className="stat-card">
                        <h3>Total Stock Batches</h3>
                        <strong>
                            {loading ? "..." : totalBatches}
                        </strong>
                        <p>Tracked stock records</p>
                    </div>

                    <div className="stat-card">
                        <h3>Available Quantity</h3>
                        <strong>
                            {loading ? "..." : availableQuantity}
                        </strong>
                        <p>Units available for sharing</p>
                    </div>

                    <div className="stat-card">
                        <h3>Pending Requests</h3>
                        <strong>
                            {loading ? "..." : pendingRequests}
                        </strong>
                        <p>Requests awaiting approval</p>
                    </div>

                    <div className="stat-card">
                        <h3>Completed Transfers</h3>
                        <strong>
                            {loading ? "..." : completedTransfers}
                        </strong>
                        <p>Successfully completed</p>
                    </div>

                </section>

                <section className="content-card">
                    <h2>Quick Actions</h2>

                    <div className="actions">
                        <Link to="/stock">
                            <button>View Pharmacy Stock</button>
                        </Link>

                        <Link to="/requests">
                            <button>Manage Transfer Requests</button>
                        </Link>

                        <Link to="/transfers">
                            <button>View Stock Transfers</button>
                        </Link>

                        <Link to="/transactions">
                            <button>View Transaction History</button>
                        </Link>
                    </div>
                </section>

                <section className="content-card">
                    <h2>Recent Stock Activity</h2>
                    <p>
                        View stock movements and transaction records
                        through the Transaction History section.
                    </p>

                    <Link to="/transactions">
                        View Transaction History
                    </Link>
                </section>

            </main>
        </div>
    );
}

export default Dashboard;
