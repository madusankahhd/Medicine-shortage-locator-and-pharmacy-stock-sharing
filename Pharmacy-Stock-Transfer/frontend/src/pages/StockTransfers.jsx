
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";

function StockTransfers() {
    const [transfers, setTransfers] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [search, setSearch] = useState("");

    const fetchTransfers = async () => {
        try {
            setLoading(true);

            const response = await api.get("/stock-transfers");

            setTransfers(
                Array.isArray(response.data) ? response.data : []
            );

            setError("");
        } catch (err) {
            console.error("Error loading stock transfers:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load stock transfers. Check the backend connection."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchTransfers();
    }, []);

    const filteredTransfers = transfers.filter((transfer) => {
        const searchText = search.toLowerCase();

        return (
            String(transfer.transferId ?? "").includes(searchText) ||
            String(transfer.requestId ?? "").includes(searchText) ||
            String(transfer.batchNumber ?? "").toLowerCase().includes(searchText) ||
            String(transfer.status ?? "").toLowerCase().includes(searchText)
        );
    });

    const completedCount = transfers.filter(
        (transfer) => transfer.status === "COMPLETED"
    ).length;

    const pendingCount = transfers.filter(
        (transfer) => transfer.status === "PENDING"
    ).length;

    const otherCount = transfers.length - completedCount - pendingCount;

    const formatDate = (date) => {
        if (!date) return "-";
        return String(date).replace("T", " ");
    };

    const getStatusClass = (status) => {
        return `transfer-status ${(status || "unknown").toLowerCase()}`;
    };

    return (
        <div className="dashboard">

            <aside className="sidebar">
                <h2>💊 MediCare</h2>

                <p className="subtitle">
                    PHARMACY STOCK TRANSFER
                </p>

                <nav>
                    <Link to="/">Dashboard</Link>

                    <Link to="/stock">Pharmacy Stock</Link>

                    <Link to="/transfer-requests">
                        Transfer Requests
                    </Link>

                    <Link className="active" to="/transfers">
                        Stock Transfers
                    </Link>

                    <Link to="/history">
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
                        <h1>Stock Transfers</h1>
                        <p>
                            Monitor medicine transfers between pharmacies.
                        </p>
                    </div>

                    <span className="admin">
                        Administrator
                    </span>
                </header>

                {error && (
                    <div className="request-error">
                        {error}
                    </div>
                )}

                <section className="request-summary">

                    <div className="request-summary-card">
                        <span>Total Transfers</span>
                        <h2>{transfers.length}</h2>
                    </div>

                    <div className="request-summary-card completed-card">
                        <span>Completed Transfers</span>
                        <h2>{completedCount}</h2>
                    </div>

                    <div className="request-summary-card pending-card">
                        <span>Pending Transfers</span>
                        <h2>{pendingCount}</h2>
                    </div>

                    <div className="request-summary-card cancelled-card">
                        <span>Other Statuses</span>
                        <h2>{otherCount}</h2>
                    </div>

                </section>

                <section className="content-card request-content">

                    <div className="request-heading">
                        <div>
                            <h2>Stock Transfer Records</h2>
                            <p>
                                View the details and status of stock transfers.
                            </p>
                        </div>

                        <button
                            className="refresh-button"
                            onClick={fetchTransfers}
                        >
                            ↻ Refresh
                        </button>
                    </div>

                    <div className="request-toolbar">
                        <input
                            type="text"
                            placeholder="Search by transfer ID, request ID, batch or status..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />
                    </div>

                    {loading ? (
                        <p className="request-loading">
                            Loading stock transfers...
                        </p>
                    ) : filteredTransfers.length === 0 ? (
                        <div className="request-empty">
                            <h3>No stock transfers found</h3>
                            <p>
                                No records match your search.
                            </p>
                        </div>
                    ) : (

                        <div className="table-container">
                            <table className="request-table">

                                <thead>
                                <tr>
                                    <th>Transfer ID</th>
                                    <th>Request ID</th>
                                    <th>Batch Number</th>
                                    <th>Quantity</th>
                                    <th>Dispatch Date</th>
                                    <th>Received Date</th>
                                    <th>Status</th>
                                </tr>
                                </thead>

                                <tbody>
                                {filteredTransfers.map((transfer) => (

                                    <tr key={transfer.transferId}>

                                        <td className="request-id">
                                            #{transfer.transferId}
                                        </td>

                                        <td>
                                            #{transfer.requestId ?? "-"}
                                        </td>

                                        <td>
                                            {transfer.batchNumber || "-"}
                                        </td>

                                        <td>
                                            <strong>
                                                {transfer.transferQuantity ?? "-"}
                                            </strong>
                                            {transfer.transferQuantity != null
                                                ? " units"
                                                : ""}
                                        </td>

                                        <td>
                                            {formatDate(transfer.dispatchDate)}
                                        </td>

                                        <td>
                                            {formatDate(transfer.receivedDate)}
                                        </td>

                                        <td>
                                                <span className={getStatusClass(transfer.status)}>
                                                    {transfer.status || "UNKNOWN"}
                                                </span>
                                        </td>

                                    </tr>

                                ))}
                                </tbody>

                            </table>
                        </div>
                    )}

                </section>

            </main>
        </div>
    );
}

export default StockTransfers;
