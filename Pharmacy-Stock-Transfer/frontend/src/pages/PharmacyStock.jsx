
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";

function PharmacyStock() {
    const [stocks, setStocks] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [search, setSearch] = useState("");
    const [showForm, setShowForm] = useState(false);
    const [editingId, setEditingId] = useState(null);

    const emptyForm = {
        pharmacyId: "",
        medicineId: "",
        batchNumber: "",
        totalQuantity: "",
        reservedQuantity: 0,
        expiryDate: "",
        availableForSharing: true
    };

    const [form, setForm] = useState(emptyForm);

    useEffect(() => {
        fetchStocks();
    }, []);

    const fetchStocks = async () => {
        try {
            setLoading(true);
            const response = await api.get("/pharmacy-stock");
            setStocks(Array.isArray(response.data) ? response.data : []);
            setError("");
        } catch (err) {
            console.error("Stock loading error:", err);
            setError("Unable to load pharmacy stock.");
        } finally {
            setLoading(false);
        }
    };

    const handleChange = (event) => {
        const { name, value, type, checked } = event.target;

        setForm({
            ...form,
            [name]: type === "checkbox" ? checked : value
        });
    };

    const handleSubmit = async (event) => {
        event.preventDefault();

        const stockData = {
            pharmacyId: Number(form.pharmacyId),
            medicineId: Number(form.medicineId),
            batchNumber: form.batchNumber.trim(),
            totalQuantity: Number(form.totalQuantity),
            reservedQuantity: Number(form.reservedQuantity),
            expiryDate: form.expiryDate || null,
            availableForSharing: form.availableForSharing
        };

        if (
            !stockData.pharmacyId ||
            !stockData.medicineId ||
            !stockData.batchNumber ||
            stockData.totalQuantity <= 0 ||
            stockData.reservedQuantity < 0 ||
            stockData.reservedQuantity > stockData.totalQuantity
        ) {
            alert("Please enter valid stock details.");
            return;
        }

        try {
            if (editingId !== null) {
                await api.put(`/pharmacy-stock/${editingId}`, stockData);
                alert("Stock updated successfully.");
            } else {
                await api.post("/pharmacy-stock", stockData);
                alert("Stock added successfully.");
            }

            setForm(emptyForm);
            setEditingId(null);
            setShowForm(false);
            await fetchStocks();
        } catch (err) {
            console.error("Saving stock error:", err);
            alert(
                err.response?.data?.message ||
                "Unable to save stock. Please check the entered details."
            );
        }
    };

    const handleEdit = (stock) => {
        setForm({
            pharmacyId: stock.pharmacyId ?? "",
            medicineId: stock.medicineId ?? "",
            batchNumber: stock.batchNumber ?? "",
            totalQuantity: stock.totalQuantity ?? "",
            reservedQuantity: stock.reservedQuantity ?? 0,
            expiryDate: stock.expiryDate ?? "",
            availableForSharing: stock.availableForSharing ?? false
        });

        setEditingId(stock.stockId);
        setShowForm(true);
    };

    const handleDelete = async (stockId) => {
        const confirmed = window.confirm(
            "Are you sure you want to delete this stock record?"
        );

        if (!confirmed) return;

        try {
            await api.delete(`/pharmacy-stock/${stockId}`);
            alert("Stock deleted successfully.");
            await fetchStocks();
        } catch (err) {
            console.error("Deleting stock error:", err);
            alert("Unable to delete stock record.");
        }
    };

    const filteredStocks = stocks.filter((stock) => {
        const searchText = search.toLowerCase();

        return (
            String(stock.stockId).includes(searchText) ||
            String(stock.pharmacyId).includes(searchText) ||
            String(stock.medicineId).includes(searchText) ||
            String(stock.batchNumber || "").toLowerCase().includes(searchText)
        );
    });

    return (
        <div className="dashboard">
            <aside className="sidebar">
                <h2>💊 MediCare</h2>
                <p className="subtitle">PHARMACY STOCK TRANSFER</p>

                <nav>
                    <Link to="/">Dashboard</Link>
                    <Link className="active" to="/stock">
                        Pharmacy Stock
                    </Link>
                    <Link to="/transfer-requests">
                        Transfer Requests
                    </Link>
                    <Link to="/transfers">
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
                        <h1>Pharmacy Stock Management</h1>
                        <p>Manage medicine stock across pharmacies</p>
                    </div>

                    <span className="admin">Administrator</span>
                </header>

                <section className="content-card">
                    <div className="stock-toolbar">
                        <input
                            type="text"
                            placeholder="Search by pharmacy, medicine or batch..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />

                        <button
                            onClick={() => {
                                setForm(emptyForm);
                                setEditingId(null);
                                setShowForm(!showForm);
                            }}
                        >
                            {showForm ? "Close Form" : "+ Add New Stock"}
                        </button>

                        <button onClick={fetchStocks}>
                            Refresh
                        </button>
                    </div>

                    {error && (
                        <div className="error-message">
                            {error}
                            <button onClick={fetchStocks}>Retry</button>
                        </div>
                    )}

                    {showForm && (
                        <form className="stock-form" onSubmit={handleSubmit}>
                            <h2>
                                {editingId !== null
                                    ? "Edit Stock Record"
                                    : "Add New Stock"}
                            </h2>

                            <div className="form-grid">
                                <label>
                                    Pharmacy ID
                                    <input
                                        type="number"
                                        name="pharmacyId"
                                        value={form.pharmacyId}
                                        onChange={handleChange}
                                        min="1"
                                        required
                                    />
                                </label>

                                <label>
                                    Medicine ID
                                    <input
                                        type="number"
                                        name="medicineId"
                                        value={form.medicineId}
                                        onChange={handleChange}
                                        min="1"
                                        required
                                    />
                                </label>

                                <label>
                                    Batch Number
                                    <input
                                        type="text"
                                        name="batchNumber"
                                        value={form.batchNumber}
                                        onChange={handleChange}
                                        required
                                    />
                                </label>

                                <label>
                                    Total Quantity
                                    <input
                                        type="number"
                                        name="totalQuantity"
                                        value={form.totalQuantity}
                                        onChange={handleChange}
                                        min="1"
                                        required
                                    />
                                </label>

                                <label>
                                    Reserved Quantity
                                    <input
                                        type="number"
                                        name="reservedQuantity"
                                        value={form.reservedQuantity}
                                        onChange={handleChange}
                                        min="0"
                                        required
                                    />
                                </label>

                                <label>
                                    Expiry Date
                                    <input
                                        type="date"
                                        name="expiryDate"
                                        value={form.expiryDate}
                                        onChange={handleChange}
                                    />
                                </label>
                            </div>

                            <label className="sharing-option">
                                <input
                                    type="checkbox"
                                    name="availableForSharing"
                                    checked={form.availableForSharing}
                                    onChange={handleChange}
                                />
                                Available for sharing
                            </label>

                            <div className="actions">
                                <button type="submit">
                                    {editingId !== null
                                        ? "Update Stock"
                                        : "Save Stock"}
                                </button>

                                <button
                                    type="button"
                                    onClick={() => {
                                        setShowForm(false);
                                        setEditingId(null);
                                        setForm(emptyForm);
                                    }}
                                >
                                    Cancel
                                </button>
                            </div>
                        </form>
                    )}

                    <h2>Pharmacy Stock Records</h2>

                    {loading ? (
                        <p>Loading stock records...</p>
                    ) : (
                        <div className="table-container">
                            <table className="stock-table">
                                <thead>
                                <tr>
                                    <th>Stock ID</th>
                                    <th>Pharmacy ID</th>
                                    <th>Medicine ID</th>
                                    <th>Batch Number</th>
                                    <th>Total</th>
                                    <th>Reserved</th>
                                    <th>Available</th>
                                    <th>Expiry Date</th>
                                    <th>Sharing</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>

                                <tbody>
                                {filteredStocks.length === 0 ? (
                                    <tr>
                                        <td colSpan="10">
                                            No stock records found.
                                        </td>
                                    </tr>
                                ) : (
                                    filteredStocks.map((stock) => (
                                        <tr key={stock.stockId}>
                                            <td>{stock.stockId}</td>
                                            <td>{stock.pharmacyId}</td>
                                            <td>{stock.medicineId}</td>
                                            <td>{stock.batchNumber}</td>
                                            <td>{stock.totalQuantity}</td>
                                            <td>{stock.reservedQuantity}</td>
                                            <td>
                                                {Math.max(
                                                    Number(stock.totalQuantity || 0) -
                                                    Number(stock.reservedQuantity || 0),
                                                    0
                                                )}
                                            </td>
                                            <td>{stock.expiryDate || "-"}</td>
                                            <td>
                                                {stock.availableForSharing
                                                    ? "Yes"
                                                    : "No"}
                                            </td>
                                            <td>
                                                <div className="action-buttons">
                                                    <button
                                                        onClick={() => handleEdit(stock)}
                                                    >
                                                        Edit
                                                    </button>

                                                    <button
                                                        onClick={() => handleDelete(stock.stockId)}
                                                    >
                                                        Delete
                                                    </button>
                                                </div>
                                            </td>
                                        </tr>
                                    ))
                                )}
                                </tbody>
                            </table>
                        </div>
                    )}
                </section>
            </main>
        </div>
    );
}

export default PharmacyStock;
