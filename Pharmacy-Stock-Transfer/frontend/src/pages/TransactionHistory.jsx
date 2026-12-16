
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";

function TransactionHistory() {
    const [transactions, setTransactions] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [search, setSearch] = useState("");
    const [typeFilter, setTypeFilter] = useState("ALL");

    const fetchTransactions = async () => {
        try {
            setLoading(true);

            const response = await api.get("/stock-transactions");

            setTransactions(
                Array.isArray(response.data) ? response.data : []
            );

            setError("");
        } catch (err) {
            console.error("Error loading transactions:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load transaction history."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchTransactions();
    }, []);

    const filteredTransactions = transactions.filter((transaction) => {
        const searchText = search.toLowerCase();

        const matchesSearch =
            String(transaction.transactionId ?? "").includes(searchText) ||
            String(transaction.pharmacyId ?? "").includes(searchText) ||
            String(transaction.medicineId ?? "").includes(searchText) ||
            String(transaction.stockId ?? "").includes(searchText) ||
            String(transaction.transferId ?? "").includes(searchText) ||
            String(transaction.transactionType ?? "").toLowerCase().includes(searchText);

        const matchesType =
            typeFilter === "ALL" ||
            transaction.transactionType === typeFilter;

        return matchesSearch && matchesType;
    });

    const inCount = transactions.filter(
        (t) => t.transactionType === "IN"
    ).length;

    const outCount = transactions.filter(
        (t) => t.transactionType === "OUT"
    ).length;

    const totalQuantity = transactions.reduce(
        (total, t) => total + Number(t.quantity || 0),
        0
    );

    const formatDate = (date) => {
        if (!date) return "-";
        return String(date).replace("T", " ");
    };

    return (
        <div className="dashboard">

            {/* Sidebar */}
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

                    <Link to="/transfers">
                        Stock Transfers
                    </Link>

                    <Link className="active" to="/history">
                        Transaction History
                    </Link>
                </nav>

                <div className="sidebar-footer">
                    Pharmacy Management System
                </div>
            </aside>

            {/* Main Content */}
            <main className="main-content">

                <header className="topbar">
                    <div>
                        <h1>Transaction History</h1>
                        <p>
                            Monitor incoming and outgoing pharmacy stock transactions.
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

                {/* Summary Cards */}
                <section className="request-summary">

                    <div className="request-summary-card">
                        <span>Total Transactions</span>
                        <h2>{transactions.length}</h2>
                    </div>

                    <div className="request-summary-card completed-card">
                        <span>Stock IN</span>
                        <h2>{inCount}</h2>
                    </div>

                    <div className="request-summary-card rejected-card">
                        <span>Stock OUT</span>
                        <h2>{outCount}</h2>
                    </div>

                    <div className="request-summary-card approved-card">
                        <span>Total Quantity</span>
                        <h2>{totalQuantity}</h2>
                    </div>

                </section>

                {/* Transaction Records */}
                <section className="content-card request-content">

                    <div className="request-heading">
                        <div>
                            <h2>Transaction Records</h2>
                            <p>
                                View all recorded stock movements.
                            </p>
                        </div>

                        <button
                            className="refresh-button"
                            onClick={fetchTransactions}
                        >
                            ↻ Refresh
                        </button>
                    </div>

                    {/* Search and Filter */}
                    <div className="history-toolbar">

                        <input
                            type="text"
                            placeholder="Search transaction, pharmacy, medicine or stock ID..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />

                        <select
                            value={typeFilter}
                            onChange={(e) => setTypeFilter(e.target.value)}
                        >
                            <option value="ALL">All Transactions</option>
                            <option value="IN">Stock IN</option>
                            <option value="OUT">Stock OUT</option>
                        </select>

                    </div>

                    {loading ? (
                        <p className="request-loading">
                            Loading transaction history...
                        </p>
                    ) : filteredTransactions.length === 0 ? (
                        <div className="request-empty">
                            <h3>No transactions found</h3>
                            <p>
                                No records match your search or filter.
                            </p>
                        </div>
                    ) : (

                        <div className="table-container">
                            <table className="request-table">

                                <thead>
                                <tr>
                                    <th>Transaction ID</th>
                                    <th>Pharmacy ID</th>
                                    <th>Medicine ID</th>
                                    <th>Stock ID</th>
                                    <th>Transfer ID</th>
                                    <th>Type</th>
                                    <th>Quantity</th>
                                    <th>Transaction Date</th>
                                </tr>
                                </thead>

                                <tbody>
                                {filteredTransactions.map((transaction) => (

                                    <tr key={transaction.transactionId}>

                                        <td className="request-id">
                                            #{transaction.transactionId}
                                        </td>

                                        <td>{transaction.pharmacyId}</td>

                                        <td>{transaction.medicineId}</td>

                                        <td>{transaction.stockId ?? "-"}</td>

                                        <td>{transaction.transferId ?? "-"}</td>

                                        <td>
                                                <span
                                                    className={`transaction-type ${
                                                        (transaction.transactionType || "").toLowerCase()
                                                    }`}
                                                >
                                                    {transaction.transactionType}
                                                </span>
                                        </td>

                                        <td>
                                            <strong>
                                                {transaction.quantity}
                                            </strong>
                                            {" units"}
                                        </td>

                                        <td>
                                            {formatDate(transaction.transactionDate)}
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

export default TransactionHistory;
