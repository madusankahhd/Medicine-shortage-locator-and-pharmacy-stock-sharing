import React, { useState } from "react";
import "./PharmacyDashboard.css";
import "./MedicineLocator.css";

const LOCATOR_API_URL = "http://localhost:8084";

const statusText = {
    IN_STOCK: "In stock",
    LOW_STOCK: "Low stock",
    OUT_OF_STOCK: "Out of stock",
};

function formatDate(value) {
    if (!value) return "-";
    return new Date(value).toLocaleString();
}

function MedicineLocator({ loginData, onBack, onDashboard, onLogout }) {
    const user = loginData?.user || loginData || {};
    const [tab, setTab] = useState("search");

    const [form, setForm] = useState({ medicineName: "", city: "", district: "", minQuantity: "" });
    const [results, setResults] = useState([]);
    const [nearby, setNearby] = useState([]);
    const [shortages, setShortages] = useState([]);
    const [searched, setSearched] = useState(false);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState("");

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const changeTab = (newTab) => {
        setTab(newTab);
        setError("");
        setSearched(false);
    };

    // calls the locator service and returns the json
    const callApi = async (path, params) => {
        const query = new URLSearchParams();
        Object.keys(params).forEach((key) => {
            if (params[key]) query.append(key, params[key]);
        });

        const res = await fetch(`${LOCATOR_API_URL}${path}?${query.toString()}`);
        const data = await res.json().catch(() => ({}));
        if (!res.ok) {
            if (data.fields) throw new Error(Object.values(data.fields).join(", "));
            throw new Error(data.error || "Request failed.");
        }
        return data;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError("");
        setLoading(true);
        try {
            if (tab === "search") {
                setResults(await callApi("/api/locator/search", { ...form, userId: user.userId }));
            } else if (tab === "nearby") {
                setNearby(await callApi("/api/locator/nearby", {
                    city: form.city, district: form.district, userId: user.userId,
                }));
            } else {
                setShortages(await callApi("/api/locator/shortages", { city: form.city, district: form.district }));
            }
            setSearched(true);
        } catch (err) {
            if (err.message === "Failed to fetch") {
                setError("Cannot connect to the locator service on port 8084. Check if it is running.");
            } else {
                setError(err.message);
            }
        } finally {
            setLoading(false);
        }
    };

    return (
        <div className="dashboard-page locator-page">
            <header className="topbar">
                <div>
                    <h1>Medicine Locator</h1>
                    <span className="topbar-user">
                        {user.fullName || "User"} ({user.roleName || "MEMBER"})
                    </span>
                </div>
                <div className="topbar-actions">
                    <button className="nav-btn" onClick={onDashboard}>← Dashboard</button>
                    <button className="nav-btn" onClick={onBack}>Pharmacies</button>
                    <button className="logout-btn" onClick={onLogout}>Logout</button>
                </div>
            </header>

            <main className="dashboard-container">
                <div className="locator-tabs">
                    <button className={tab === "search" ? "locator-tab active" : "locator-tab"}
                            onClick={() => changeTab("search")}>Search Medicine</button>
                    <button className={tab === "nearby" ? "locator-tab active" : "locator-tab"}
                            onClick={() => changeTab("nearby")}>Nearby Pharmacies</button>
                    <button className={tab === "shortages" ? "locator-tab active" : "locator-tab"}
                            onClick={() => changeTab("shortages")}>Shortages</button>
                </div>

                <section className="card">
                    <h2>
                        {tab === "search" && "Find a Medicine"}
                        {tab === "nearby" && "Pharmacies Near You"}
                        {tab === "shortages" && "Medicine Shortages"}
                    </h2>
                    <form className="pharmacy-form" onSubmit={handleSubmit}>
                        {tab === "search" && (
                            <input name="medicineName" placeholder="Medicine name (e.g. Panadol)"
                                   value={form.medicineName} onChange={handleChange} required />
                        )}
                        <input name="city" placeholder="City" value={form.city} onChange={handleChange} />
                        <input name="district" placeholder="District" value={form.district} onChange={handleChange} />
                        {tab === "search" && (
                            <input name="minQuantity" type="number" min="0" placeholder="Minimum quantity"
                                   value={form.minQuantity} onChange={handleChange} />
                        )}
                        <button type="submit" className="primary-btn form-submit" disabled={loading}>
                            {loading ? "Loading..." : "Search"}
                        </button>
                    </form>
                </section>

                {error && <div className="alert-error">{error}</div>}

                {tab === "search" && searched && (
                    <section className="card">
                        <h2>Results ({results.length})</h2>
                        {results.length === 0 ? (
                            <p className="muted-text">No pharmacy has this medicine.</p>
                        ) : (
                            <div className="pharmacy-grid">
                                {results.map((r) => (
                                    <div key={r.pharmacyId + r.medicineId} className="pharmacy-item">
                                        <div className="item-top">
                                            <h3>{r.pharmacyName}</h3>
                                            <span className={`badge badge-${r.status.toLowerCase()}`}>
                                                {statusText[r.status]}
                                            </span>
                                        </div>
                                        <p className="locator-quantity">
                                            <strong>{r.availableQuantity}</strong> units of {r.medicineName}
                                        </p>
                                        <p><strong>Location:</strong> {r.address}</p>
                                        <p><strong>Phone:</strong> {r.contactPhone}</p>
                                        <p><strong>Email:</strong> {r.contactEmail}</p>
                                        <p><strong>Last updated:</strong> {formatDate(r.lastUpdated)}</p>
                                    </div>
                                ))}
                            </div>
                        )}
                    </section>
                )}

                {tab === "nearby" && searched && (
                    <section className="card">
                        <h2>Pharmacies ({nearby.length})</h2>
                        {nearby.length === 0 ? (
                            <p className="muted-text">No pharmacies found in this area.</p>
                        ) : (
                            <div className="pharmacy-grid">
                                {nearby.map((p) => (
                                    <div key={p.pharmacyId} className="pharmacy-item">
                                        <div className="item-top">
                                            <h3>{p.pharmacyName}</h3>
                                            <span className={`badge badge-${(p.verificationStatus || "pending").toLowerCase()}`}>
                                                {p.verificationStatus || "PENDING"}
                                            </span>
                                        </div>
                                        <p><strong>Location:</strong> {p.address}</p>
                                        <p><strong>Phone:</strong> {p.contactPhone}</p>
                                        <p><strong>Email:</strong> {p.contactEmail}</p>
                                        <p><strong>Medicines in stock:</strong> {p.medicinesInStock}</p>
                                        <p><strong>Low / out of stock:</strong> {p.medicinesLowOrOut}</p>
                                    </div>
                                ))}
                            </div>
                        )}
                    </section>
                )}

                {tab === "shortages" && searched && (
                    <section className="card">
                        <h2>Low and Out of Stock ({shortages.length})</h2>
                        {shortages.length === 0 ? (
                            <p className="muted-text">No shortages found.</p>
                        ) : (
                            <table className="locator-table">
                                <thead>
                                    <tr>
                                        <th>Medicine</th>
                                        <th>Pharmacy</th>
                                        <th>Location</th>
                                        <th>Phone</th>
                                        <th>Quantity</th>
                                        <th>Status</th>
                                        <th>Last updated</th>
                                    </tr>
                                </thead>
                                <tbody>
                                    {shortages.map((s, index) => (
                                        <tr key={index}>
                                            <td><strong>{s.medicineName}</strong></td>
                                            <td>{s.pharmacyName}</td>
                                            <td>{s.address}</td>
                                            <td>{s.contactPhone}</td>
                                            <td>{s.availableQuantity}</td>
                                            <td>
                                                <span className={`badge badge-${s.status.toLowerCase()}`}>
                                                    {statusText[s.status]}
                                                </span>
                                            </td>
                                            <td>{formatDate(s.lastUpdated)}</td>
                                        </tr>
                                    ))}
                                </tbody>
                            </table>
                        )}
                    </section>
                )}
            </main>
        </div>
    );
}

export default MedicineLocator;
