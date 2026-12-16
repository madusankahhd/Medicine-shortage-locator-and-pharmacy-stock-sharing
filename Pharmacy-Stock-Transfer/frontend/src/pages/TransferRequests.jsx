
import React, { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import api from "../services/api";

function TransferRequests() {
    const [requests, setRequests] = useState([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");
    const [message, setMessage] = useState("");
    const [search, setSearch] = useState("");

    const [showForm, setShowForm] = useState(false);
    const [submitting, setSubmitting] = useState(false);

    const [formData, setFormData] = useState({
        requestingPharmacyId: "",
        supplyingPharmacyId: "",
        medicineId: "",
        requestedQuantity: ""
    });

    // Fetch transfer requests
    const fetchRequests = async () => {
        try {
            setLoading(true);

            const response = await api.get("/transfer-requests");

            setRequests(
                Array.isArray(response.data) ? response.data : []
            );

            setError("");
        } catch (err) {
            console.error("Error loading transfer requests:", err);

            setError(
                err.response?.data?.message ||
                "Unable to load transfer requests. Check the backend connection."
            );
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchRequests();
    }, []);

    // Handle form input changes
    const handleInputChange = (e) => {
        const { name, value } = e.target;

        setFormData((previous) => ({
            ...previous,
            [name]: value
        }));
    };

    // Reset create request form
    const resetForm = () => {
        setFormData({
            requestingPharmacyId: "",
            supplyingPharmacyId: "",
            medicineId: "",
            requestedQuantity: ""
        });

        setShowForm(false);
    };

    // Create new transfer request
    const handleCreateRequest = async (e) => {
        e.preventDefault();

        setMessage("");
        setError("");

        const requestingId = Number(formData.requestingPharmacyId);
        const supplyingId = Number(formData.supplyingPharmacyId);
        const medicineId = Number(formData.medicineId);
        const quantity = Number(formData.requestedQuantity);

        if (
            !Number.isInteger(requestingId) || requestingId <= 0 ||
            !Number.isInteger(supplyingId) || supplyingId <= 0 ||
            !Number.isInteger(medicineId) || medicineId <= 0 ||
            !Number.isInteger(quantity) || quantity <= 0
        ) {
            setError("Please enter valid positive whole numbers in all fields.");
            return;
        }

        if (requestingId === supplyingId) {
            setError(
                "Requesting and supplying pharmacies must be different."
            );
            return;
        }

        const requestData = {
            requestingPharmacyId: requestingId,
            supplyingPharmacyId: supplyingId,
            medicineId: medicineId,
            requestedQuantity: quantity
        };

        try {
            setSubmitting(true);

            await api.post("/transfer-requests", requestData);

            setMessage("Transfer request created successfully.");

            resetForm();

            await fetchRequests();

        } catch (err) {
            console.error("Error creating transfer request:", err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                "Unable to create transfer request. Please check the entered details and backend."
            );
        } finally {
            setSubmitting(false);
        }
    };

    // Approve, reject or cancel requests
    const performAction = async (requestId, action) => {
        try {
            setMessage("");
            setError("");

            if (action === "approve") {
                await api.put(`/transfer-requests/${requestId}/approve`);
            }

            if (action === "reject") {
                const reason = window.prompt(
                    "Enter the rejection reason:"
                );

                if (reason === null) return;

                if (!reason.trim()) {
                    setError("Please enter a rejection reason.");
                    return;
                }

                // Corrected API call: send reason as a request parameter
                await api.put(
                    `/transfer-requests/${requestId}/reject`,
                    null,
                    {
                        params: {
                            reason: reason.trim()
                        }
                    }
                );
            }

            if (action === "cancel") {
                await api.put(`/transfer-requests/${requestId}/cancel`);
            }

            setMessage(
                `Request #${requestId} ${action} action completed successfully.`
            );

            await fetchRequests();

        } catch (err) {
            console.error(`Unable to ${action} request:`, err);

            setError(
                err.response?.data?.message ||
                err.response?.data?.error ||
                `Unable to ${action} this request. Please check its status.`
            );
        }
    };

    const getStatusClass = (status) => {
        return `request-status ${(status || "unknown").toLowerCase()}`;
    };

    // Search requests
    const filteredRequests = requests.filter((request) => {
        const searchText = search.toLowerCase();

        return (
            String(request.requestId).includes(searchText) ||
            String(request.requestingPharmacyId).includes(searchText) ||
            String(request.supplyingPharmacyId).includes(searchText) ||
            String(request.medicineId).includes(searchText) ||
            String(request.status || "").toLowerCase().includes(searchText)
        );
    });

    // Request summary counts
    const pendingCount = requests.filter(
        (r) => r.status === "PENDING"
    ).length;

    const approvedCount = requests.filter(
        (r) => r.status === "APPROVED"
    ).length;

    const completedCount = requests.filter(
        (r) => r.status === "COMPLETED"
    ).length;

    const rejectedCount = requests.filter(
        (r) => r.status === "REJECTED"
    ).length;

    const cancelledCount = requests.filter(
        (r) => r.status === "CANCELLED"
    ).length;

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

                    <Link className="active" to="/transfer-requests">
                        Transfer Requests
                    </Link>

                    <Link to="/transfers">Stock Transfers</Link>

                    <Link to="/history">Transaction History</Link>
                </nav>

                <div className="sidebar-footer">
                    Pharmacy Management System
                </div>
            </aside>

            {/* Main Content */}
            <main className="main-content">

                <header className="topbar">
                    <div>
                        <h1>Transfer Requests</h1>
                        <p>
                            Manage medicine stock requests between pharmacies.
                        </p>
                    </div>

                    <span className="admin">
                        Administrator
                    </span>
                </header>

                {/* Notifications */}
                {message && (
                    <div className="request-success">
                        {message}
                    </div>
                )}

                {error && (
                    <div className="request-error">
                        {error}
                    </div>
                )}

                {/* Summary Cards */}
                <section className="request-summary">

                    <div className="request-summary-card">
                        <span>Total Requests</span>
                        <h2>{requests.length}</h2>
                    </div>

                    <div className="request-summary-card pending-card">
                        <span>Pending</span>
                        <h2>{pendingCount}</h2>
                    </div>

                    <div className="request-summary-card approved-card">
                        <span>Approved</span>
                        <h2>{approvedCount}</h2>
                    </div>

                    <div className="request-summary-card completed-card">
                        <span>Completed</span>
                        <h2>{completedCount}</h2>
                    </div>

                    <div className="request-summary-card rejected-card">
                        <span>Rejected</span>
                        <h2>{rejectedCount}</h2>
                    </div>

                    <div className="request-summary-card cancelled-card">
                        <span>Cancelled</span>
                        <h2>{cancelledCount}</h2>
                    </div>

                </section>

                {/* Request Records */}
                <section className="content-card request-content">

                    <div className="request-heading">
                        <div>
                            <h2>Transfer Request Records</h2>
                            <p>
                                View and manage pharmacy stock transfer requests.
                            </p>
                        </div>

                        <div style={{
                            display: "flex",
                            gap: "10px",
                            flexWrap: "wrap"
                        }}>
                            <button
                                type="button"
                                className="refresh-button"
                                onClick={() => {
                                    setMessage("");
                                    fetchRequests();
                                }}
                            >
                                ↻ Refresh
                            </button>

                            <button
                                type="button"
                                className="approve-button"
                                onClick={() => {
                                    setError("");
                                    setMessage("");
                                    setShowForm(!showForm);
                                }}
                            >
                                + Create New Request
                            </button>
                        </div>
                    </div>

                    {/* Create Request Form */}
                    {showForm && (
                        <div style={{
                            background: "#f8fafc",
                            border: "1px solid #dbe3ef",
                            borderRadius: "12px",
                            padding: "25px",
                            marginBottom: "25px"
                        }}>

                            <h2 style={{ marginTop: 0 }}>
                                Create New Transfer Request
                            </h2>

                            <p>
                                Enter the pharmacy and medicine details below.
                            </p>

                            <form onSubmit={handleCreateRequest}>

                                <div style={{
                                    display: "grid",
                                    gridTemplateColumns:
                                        "repeat(auto-fit, minmax(220px, 1fr))",
                                    gap: "18px"
                                }}>

                                    <div>
                                        <label>Requesting Pharmacy ID</label>
                                        <input
                                            type="number"
                                            name="requestingPharmacyId"
                                            min="1"
                                            required
                                            value={formData.requestingPharmacyId}
                                            onChange={handleInputChange}
                                            placeholder="Enter requesting pharmacy ID"
                                        />
                                    </div>

                                    <div>
                                        <label>Supplying Pharmacy ID</label>
                                        <input
                                            type="number"
                                            name="supplyingPharmacyId"
                                            min="1"
                                            required
                                            value={formData.supplyingPharmacyId}
                                            onChange={handleInputChange}
                                            placeholder="Enter supplying pharmacy ID"
                                        />
                                    </div>

                                    <div>
                                        <label>Medicine ID</label>
                                        <input
                                            type="number"
                                            name="medicineId"
                                            min="1"
                                            required
                                            value={formData.medicineId}
                                            onChange={handleInputChange}
                                            placeholder="Enter medicine ID"
                                        />
                                    </div>

                                    <div>
                                        <label>Requested Quantity</label>
                                        <input
                                            type="number"
                                            name="requestedQuantity"
                                            min="1"
                                            required
                                            value={formData.requestedQuantity}
                                            onChange={handleInputChange}
                                            placeholder="Enter required quantity"
                                        />
                                    </div>

                                </div>

                                <div style={{
                                    display: "flex",
                                    gap: "12px",
                                    marginTop: "22px"
                                }}>

                                    <button
                                        type="submit"
                                        className="approve-button"
                                        disabled={submitting}
                                    >
                                        {submitting
                                            ? "Creating..."
                                            : "Submit Request"}
                                    </button>

                                    <button
                                        type="button"
                                        className="cancel-button"
                                        onClick={resetForm}
                                        disabled={submitting}
                                    >
                                        Cancel
                                    </button>

                                </div>

                            </form>
                        </div>
                    )}

                    {/* Search */}
                    <div className="request-toolbar">
                        <input
                            type="text"
                            placeholder="Search by request ID, pharmacy, medicine or status..."
                            value={search}
                            onChange={(e) => setSearch(e.target.value)}
                        />
                    </div>

                    {/* Request Table */}
                    {loading ? (
                        <p className="request-loading">
                            Loading transfer requests...
                        </p>
                    ) : filteredRequests.length === 0 ? (
                        <div className="request-empty">
                            <h3>No transfer requests found</h3>
                            <p>
                                There are no records matching your search.
                            </p>
                        </div>
                    ) : (

                        <div className="table-container">
                            <table className="request-table">

                                <thead>
                                <tr>
                                    <th>Request ID</th>
                                    <th>Requesting Pharmacy</th>
                                    <th>Supplying Pharmacy</th>
                                    <th>Medicine ID</th>
                                    <th>Quantity</th>
                                    <th>Request Date</th>
                                    <th>Status</th>
                                    <th>Actions</th>
                                </tr>
                                </thead>

                                <tbody>
                                {filteredRequests.map((request) => (

                                    <tr key={request.requestId}>

                                        <td className="request-id">
                                            #{request.requestId}
                                        </td>

                                        <td>
                                            Pharmacy {request.requestingPharmacyId}
                                        </td>

                                        <td>
                                            Pharmacy {request.supplyingPharmacyId}
                                        </td>

                                        <td>
                                            {request.medicineId}
                                        </td>

                                        <td>
                                            <strong>
                                                {request.requestedQuantity}
                                            </strong>
                                            {" units"}
                                        </td>

                                        <td>
                                            {request.requestDate
                                                ? String(request.requestDate).replace("T", " ")
                                                : "-"}
                                        </td>

                                        <td>
                                                <span className={getStatusClass(request.status)}>
                                                    {request.status}
                                                </span>
                                        </td>

                                        <td>
                                            <div className="request-actions">

                                                {request.status === "PENDING" && (
                                                    <>
                                                        <button
                                                            className="approve-button"
                                                            onClick={() =>
                                                                performAction(
                                                                    request.requestId,
                                                                    "approve"
                                                                )
                                                            }
                                                        >
                                                            Approve
                                                        </button>

                                                        <button
                                                            className="reject-button"
                                                            onClick={() =>
                                                                performAction(
                                                                    request.requestId,
                                                                    "reject"
                                                                )
                                                            }
                                                        >
                                                            Reject
                                                        </button>
                                                    </>
                                                )}

                                                {request.status === "APPROVED" && (
                                                    <button
                                                        className="cancel-button"
                                                        onClick={() =>
                                                            performAction(
                                                                request.requestId,
                                                                "cancel"
                                                            )
                                                        }
                                                    >
                                                        Cancel
                                                    </button>
                                                )}

                                                {[
                                                    "COMPLETED",
                                                    "REJECTED",
                                                    "CANCELLED"
                                                ].includes(request.status) && (
                                                    <span className="no-action">
                                                            No actions
                                                        </span>
                                                )}

                                            </div>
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

export default TransferRequests;
