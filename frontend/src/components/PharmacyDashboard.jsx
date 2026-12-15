import React, { useEffect, useState } from "react";
import "./PharmacyDashboard.css";

const API_BASE_URL = "http://localhost:8081";

function PharmacyDashboard({ loginData, onLogout, onOpenLocator, onBack }) {
    const user = loginData?.user || loginData || {};
    const [pharmacies, setPharmacies] = useState([]);
    const [loading, setLoading] = useState(true);
    const [message, setMessage] = useState("");
    const [error, setError] = useState("");

    const [formData, setFormData] = useState({
        pharmacyName: "",
        licenseNumber: "",
        contactPhone: "",
        contactEmail: "",
        ownerId: user.userId || "",
        street: "",
        city: "",
        district: "",
        postalCode: "",
    });

    const fetchPharmacies = async () => {
        setLoading(true);
        setError("");
        try {
            const res = await fetch(`${API_BASE_URL}/api/pharmacies`);
            const data = await res.json();
            if (!res.ok) {
                setError(data.message || "Failed to load pharmacies.");
                return;
            }
            setPharmacies(Array.isArray(data) ? data : data.data || []);
        } catch {
            setError("Could not load pharmacies from port 8081.");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchPharmacies();
    }, []);

    const handleChange = (e) => {
        setFormData({ ...formData, [e.target.name]: e.target.value });
    };

    const handleAddPharmacy = async (e) => {
        e.preventDefault();
        setMessage("");
        setError("");

        const payload = {
            pharmacyName: formData.pharmacyName,
            licenseNumber: formData.licenseNumber,
            contactPhone: formData.contactPhone,
            contactEmail: formData.contactEmail,
            ownerId: formData.ownerId || user.userId,
            address: {
                street: formData.street,
                city: formData.city,
                district: formData.district,
                postalCode: formData.postalCode,
            },
        };

        try {
            const res = await fetch(`${API_BASE_URL}/api/pharmacies`, {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify(payload),
            });
            const data = await res.json().catch(() => ({}));
            if (!res.ok) {
                setError(data.message || "Failed to add pharmacy.");
                return;
            }
            setMessage("Pharmacy added successfully!");
            setFormData({
                pharmacyName: "",
                licenseNumber: "",
                contactPhone: "",
                contactEmail: "",
                ownerId: user.userId || "",
                street: "",
                city: "",
                district: "",
                postalCode: "",
            });
            fetchPharmacies();
        } catch {
            setError("Error connecting to backend while saving pharmacy.");
        }
    };

    const handleStatusChange = async (pharmacy, newStatus) => {
        setMessage("");
        setError("");
        const id = pharmacy.id || pharmacy._id;
        try {
            const res = await fetch(`${API_BASE_URL}/api/pharmacies/${id}`, {
                method: "PUT",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    ...pharmacy,
                    verificationStatus: newStatus,
                }),
            });
            if (!res.ok) {
                setError("Failed to update verification status.");
                return;
            }
            setMessage(`Status updated to ${newStatus}`);
            fetchPharmacies();
        } catch {
            setError("Error updating verification status.");
        }
    };

    return (
        <div className="dashboard-page">
            <header className="topbar">
                <div>
                    <h1>Pharmacy Management</h1>
                    <span className="topbar-user">
            {user.fullName || "User"} ({user.roleName || "MEMBER"})
          </span>
                </div>
                <div className="topbar-actions">
                    <button className="nav-btn" onClick={onBack}>
                        ← Dashboard
                    </button>
                    <button className="nav-btn" onClick={onOpenLocator}>
                        Find Medicine
                    </button>
                    <button className="logout-btn" onClick={onLogout}>
                        Logout
                    </button>
                </div>
            </header>

            <main className="dashboard-container">
                {message && <div className="alert-success">{message}</div>}
                {error && <div className="alert-error">{error}</div>}

                <section className="card">
                    <h2>Add New Pharmacy</h2>
                    <form className="pharmacy-form" onSubmit={handleAddPharmacy}>
                        <input
                            name="pharmacyName"
                            placeholder="Pharmacy Name"
                            value={formData.pharmacyName}
                            onChange={handleChange}
                            required
                        />
                        <input
                            name="licenseNumber"
                            placeholder="License Number (e.g. LIC-2026-003)"
                            value={formData.licenseNumber}
                            onChange={handleChange}
                            required
                        />
                        <input
                            name="contactPhone"
                            placeholder="Contact Phone"
                            value={formData.contactPhone}
                            onChange={handleChange}
                            required
                        />
                        <input
                            type="email"
                            name="contactEmail"
                            placeholder="Contact Email"
                            value={formData.contactEmail}
                            onChange={handleChange}
                            required
                        />
                        <input
                            name="street"
                            placeholder="Street"
                            value={formData.street}
                            onChange={handleChange}
                        />
                        <input
                            name="city"
                            placeholder="City"
                            value={formData.city}
                            onChange={handleChange}
                        />
                        <input
                            name="district"
                            placeholder="District"
                            value={formData.district}
                            onChange={handleChange}
                        />
                        <input
                            name="postalCode"
                            placeholder="Postal Code"
                            value={formData.postalCode}
                            onChange={handleChange}
                        />
                        <button type="submit" className="primary-btn form-submit">
                            Save Pharmacy
                        </button>
                    </form>
                </section>

                <section className="card">
                    <div className="list-header">
                        <h2>Registered Pharmacies ({pharmacies.length})</h2>
                        <button className="secondary-btn" onClick={fetchPharmacies}>
                            Refresh
                        </button>
                    </div>

                    {loading ? (
                        <p className="muted-text">Loading pharmacies...</p>
                    ) : pharmacies.length === 0 ? (
                        <p className="muted-text">No pharmacies found.</p>
                    ) : (
                        <div className="pharmacy-grid">
                            {pharmacies.map((p) => {
                                const id = p.id || p._id;
                                const status = p.verificationStatus || "PENDING";
                                return (
                                    <div key={id} className="pharmacy-item">
                                        <div className="item-top">
                                            <h3>{p.pharmacyName}</h3>
                                            <span className={`badge badge-${status.toLowerCase()}`}>
                        {status}
                      </span>
                                        </div>
                                        <p><strong>License:</strong> {p.licenseNumber}</p>
                                        <p><strong>Email:</strong> {p.contactEmail}</p>
                                        <p><strong>Phone:</strong> {p.contactPhone}</p>
                                        {p.address && (
                                            <p>
                                                <strong>Location:</strong>{" "}
                                                {[p.address.city, p.address.district].filter(Boolean).join(", ")}
                                            </p>
                                        )}
                                        <div className="item-actions">
                                            <select
                                                value={status}
                                                onChange={(e) => handleStatusChange(p, e.target.value)}
                                            >
                                                <option value="PENDING">PENDING</option>
                                                <option value="VERIFIED">VERIFIED</option>
                                                <option value="REJECTED">REJECTED</option>
                                            </select>
                                        </div>
                                    </div>
                                );
                            })}
                        </div>
                    )}
                </section>
            </main>
        </div>
    );
}

export default PharmacyDashboard;