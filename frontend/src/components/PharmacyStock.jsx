import React, { Component, useCallback, useEffect, useState } from 'react';
import './PharmacyStock.css';

// Pharmacy Stock Service (Spring Boot, port 8083)
const STOCK_API = 'http://localhost:8083/api/stock';
// Pharmacy Management service (port 8081) - used to list pharmacies
const PHARMACY_API = 'http://localhost:8081/api/pharmacies';

const emptyForm = {
    medicineId: '',
    batchNumber: '',
    quantity: '',
    lowStockThreshold: '',
    expiryDate: '',
};

const statusLabel = {
    IN_STOCK: 'In Stock',
    LOW_STOCK: 'Low Stock',
    OUT_OF_STOCK: 'Out of Stock',
};

const alertLabel = {
    LOW_STOCK: 'Low Stock',
    OUT_OF_STOCK: 'Out of Stock',
    EXPIRING_SOON: 'Expiring Soon',
    EXPIRED: 'Expired',
};

// ---------- safe helpers: a bad API response must never crash the page ----------
const asArray = (value) => (Array.isArray(value) ? value : []);
const text = (value) => (value === null || value === undefined ? '' : String(value));
const pharmacyKey = (p) => text(p?.pharmacyId || p?.id || p?._id);

const formatDateTime = (value) => {
    if (!value) return '-';
    const d = new Date(value);
    return Number.isNaN(d.getTime()) ? text(value) : d.toLocaleString();
};

const daysToExpiry = (date) => {
    const d = new Date(date);
    if (Number.isNaN(d.getTime())) return Infinity;
    return Math.ceil((d - new Date()) / (1000 * 60 * 60 * 24));
};

const getJson = async (url) => {
    const res = await fetch(url);
    if (!res.ok) throw new Error(`Request failed (${res.status})`);
    return res.json();
};

const readError = async (res, fallback) => {
    const data = await res.json().catch(() => ({}));
    if (data && data.fields) return Object.values(data.fields).join(', ');
    return (data && (data.error || data.message)) || fallback;
};

// ---------- Error boundary: shows a message (and Back button) instead of a blank page ----------
class StockErrorBoundary extends Component {
    constructor(props) {
        super(props);
        this.state = { error: null };
    }

    static getDerivedStateFromError(error) {
        return { error };
    }

    componentDidCatch(error, info) {
        console.error('Stock Management page crashed:', error, info);
    }

    render() {
        if (this.state.error) {
            return (
                <div className="stk-page">
                    <div className="stk-container">
                        <div className="stk-alert stk-error">
                            <strong>The Stock Management page hit an error.</strong>
                            <div>{String(this.state.error.message || this.state.error)}</div>
                            <div className="stk-row">
                                <button className="stk-btn stk-primary" onClick={() => this.setState({ error: null })}>
                                    Try again
                                </button>
                                <button className="stk-btn" onClick={this.props.onBack}>
                                    ← Back to Dashboard
                                </button>
                            </div>
                        </div>
                    </div>
                </div>
            );
        }
        return this.props.children;
    }
}

// Props from App.jsx:
//   medicines  - medicine list already loaded by App ({ medicineId, name, ... })
//   loginData  - logged-in user
//   onBack     - go back to the Dashboard
//   onLogout   - log out
function StockManagementPage({ medicines = [], loginData, onBack, onLogout }) {
    const medicineList = asArray(medicines);
    const user = loginData?.user || loginData || {};

    const [tab, setTab] = useState('inventory'); // inventory | alerts | find
    const [view, setView] = useState('all'); // all | low | expiring

    const [pharmacies, setPharmacies] = useState([]);
    const [pharmacyId, setPharmacyId] = useState('');
    const [stock, setStock] = useState([]);
    const [alerts, setAlerts] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');
    const [search, setSearch] = useState('');

    const [showForm, setShowForm] = useState(false);
    const [editing, setEditing] = useState(null);
    const [form, setForm] = useState(emptyForm);

    const [historyFor, setHistoryFor] = useState(null);
    const [history, setHistory] = useState([]);

    const [findMedicineId, setFindMedicineId] = useState('');
    const [holders, setHolders] = useState([]);
    const [findLoading, setFindLoading] = useState(false);

    // ---------- load pharmacies ----------
    useEffect(() => {
        const loadPharmacies = async () => {
            try {
                const data = await getJson(PHARMACY_API);
                const list = asArray(Array.isArray(data) ? data : data?.data);
                setPharmacies(list);
                if (list.length > 0) setPharmacyId(pharmacyKey(list[0]));
            } catch {
                setError('Could not load pharmacies from port 8081. You can type a pharmacy ID manually.');
            }
        };
        loadPharmacies();
    }, []);

    const pharmacyName = (id) => {
        const found = pharmacies.find((p) => pharmacyKey(p) === id);
        return found?.pharmacyName || id;
    };

    const medicineName = (item) =>
        item?.medicineName ||
        medicineList.find((m) => m.medicineId === item?.medicineId)?.name ||
        text(item?.medicineId);

    // ---------- load stock (all / low / expiring) ----------
    const loadStock = useCallback(async () => {
        if (!pharmacyId) {
            setStock([]);
            return;
        }
        setLoading(true);
        setError('');
        try {
            let data;
            if (view === 'low') {
                data = await getJson(`${STOCK_API}/low-stock?pharmacyId=${encodeURIComponent(pharmacyId)}`);
            } else if (view === 'expiring') {
                const all = asArray(await getJson(`${STOCK_API}/expiring?days=30`));
                data = all.filter((s) => s.pharmacyId === pharmacyId);
            } else {
                data = await getJson(`${STOCK_API}/pharmacy/${encodeURIComponent(pharmacyId)}`);
            }
            setStock(asArray(data));
        } catch {
            setStock([]);
            setError('Unable to load stock. Is the Pharmacy Stock Service running on port 8083?');
        } finally {
            setLoading(false);
        }
    }, [pharmacyId, view]);

    const loadAlerts = useCallback(async () => {
        if (!pharmacyId) {
            setAlerts([]);
            return;
        }
        try {
            setAlerts(asArray(await getJson(`${STOCK_API}/alerts?pharmacyId=${encodeURIComponent(pharmacyId)}`)));
        } catch {
            setAlerts([]);
        }
    }, [pharmacyId]);

    useEffect(() => {
        loadStock();
        loadAlerts();
    }, [loadStock, loadAlerts]);

    // ---------- which pharmacies hold a medicine ----------
    useEffect(() => {
        if (!findMedicineId) {
            setHolders([]);
            return;
        }
        const run = async () => {
            setFindLoading(true);
            try {
                setHolders(asArray(await getJson(`${STOCK_API}/medicine/${encodeURIComponent(findMedicineId)}`)));
            } catch {
                setHolders([]);
                setError('Unable to search stock by medicine.');
            } finally {
                setFindLoading(false);
            }
        };
        run();
    }, [findMedicineId]);

    // ---------- add / edit ----------
    const openAdd = () => {
        setEditing(null);
        setForm(emptyForm);
        setShowForm(true);
    };

    const openEdit = (item) => {
        setEditing(item);
        setForm({
            medicineId: text(item.medicineId),
            batchNumber: text(item.batchNumber),
            quantity: text(item.quantity),
            lowStockThreshold: text(item.lowStockThreshold),
            expiryDate: text(item.expiryDate),
        });
        setShowForm(true);
    };

    const closeForm = () => {
        setShowForm(false);
        setEditing(null);
    };

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setMessage('');

        const threshold = form.lowStockThreshold === '' ? undefined : Number(form.lowStockThreshold);

        try {
            let res;
            if (editing) {
                res = await fetch(`${STOCK_API}/${editing.id}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        quantity: Number(form.quantity),
                        lowStockThreshold: threshold,
                        expiryDate: form.expiryDate,
                    }),
                });
            } else {
                const medicine = medicineList.find((m) => m.medicineId === form.medicineId);
                res = await fetch(STOCK_API, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        pharmacyId,
                        medicineId: form.medicineId,
                        medicineName: medicine?.name || '',
                        batchNumber: form.batchNumber.trim(),
                        quantity: Number(form.quantity),
                        lowStockThreshold: threshold,
                        expiryDate: form.expiryDate,
                    }),
                });
            }

            if (!res.ok) {
                setError(await readError(res, 'Failed to save stock.'));
                return;
            }
            setMessage(editing ? 'Stock updated successfully!' : 'Stock batch added successfully!');
            closeForm();
            loadStock();
            loadAlerts();
        } catch {
            setError('Error connecting to the Pharmacy Stock Service (port 8083).');
        }
    };

    const handleDelete = async (item) => {
        if (!window.confirm(`Delete batch ${item.batchNumber} of ${medicineName(item)}?`)) return;
        setError('');
        setMessage('');
        try {
            const res = await fetch(`${STOCK_API}/${item.id}`, { method: 'DELETE' });
            if (!res.ok) {
                setError(await readError(res, 'Failed to delete stock entry.'));
                return;
            }
            setMessage('Stock entry deleted.');
            loadStock();
            loadAlerts();
        } catch {
            setError('Error connecting to the Pharmacy Stock Service (port 8083).');
        }
    };

    const openHistory = async (item) => {
        setHistoryFor(item);
        setHistory([]);
        try {
            setHistory(asArray(await getJson(`${STOCK_API}/${item.id}/history`)));
        } catch {
            setError('Unable to load stock history.');
        }
    };

    // ---------- derived values ----------
    const q = search.toLowerCase();
    const filtered = stock.filter(
        (s) => medicineName(s).toLowerCase().includes(q) || text(s.batchNumber).toLowerCase().includes(q)
    );

    const lowCount = stock.filter((s) => s.status === 'LOW_STOCK').length;
    const outCount = stock.filter((s) => s.status === 'OUT_OF_STOCK').length;
    const expiringCount = stock.filter((s) => daysToExpiry(s.expiryDate) <= 30).length;

    const pharmacyPicker =
        pharmacies.length > 0 ? (
            <select className="stk-input" value={pharmacyId} onChange={(e) => setPharmacyId(e.target.value)}>
                {pharmacies.map((p) => (
                    <option key={pharmacyKey(p)} value={pharmacyKey(p)}>
                        {p.pharmacyName || pharmacyKey(p)}
                    </option>
                ))}
            </select>
        ) : (
            <input
                type="text"
                className="stk-input"
                placeholder="Pharmacy ID"
                value={pharmacyId}
                onChange={(e) => setPharmacyId(e.target.value)}
            />
        );

    return (
        <div className="stk-page">
            {/* TOP BAR with Back button */}
            <header className="stk-topbar">
                <div>
                    <h1>Stock Management</h1>
                    <span className="stk-topbar-user">
            {user.fullName || 'User'} ({user.roleName || 'MEMBER'})
          </span>
                </div>
                <div className="stk-row">
                    <button className="stk-btn stk-topbar-btn" onClick={onBack}>
                        ← Back to Dashboard
                    </button>
                    <button className="stk-btn stk-logout" onClick={onLogout}>
                        Logout
                    </button>
                </div>
            </header>

            <main className="stk-container">
                <div className="stk-heading">
                    <div>
                        <h2>Pharmacy Stock</h2>
                        <p>Manage medicine stock levels, batches, expiry dates and alerts</p>
                    </div>
                    <button className="stk-btn stk-primary" onClick={openAdd} disabled={!pharmacyId}>
                        + Add Stock Batch
                    </button>
                </div>

                <section className="stk-stats">
                    <div className="stk-stat">
                        <h3>Batches Shown</h3>
                        <strong>{stock.length}</strong>
                    </div>
                    <div className="stk-stat">
                        <h3>Low Stock</h3>
                        <strong>{lowCount}</strong>
                    </div>
                    <div className="stk-stat">
                        <h3>Out of Stock</h3>
                        <strong>{outCount}</strong>
                    </div>
                    <div className="stk-stat">
                        <h3>Expiring in 30 Days</h3>
                        <strong>{expiringCount}</strong>
                    </div>
                </section>

                <section className="stk-card">
                    <div className="stk-tabs">
                        <button className={tab === 'inventory' ? 'stk-tab active' : 'stk-tab'} onClick={() => setTab('inventory')}>
                            Inventory
                        </button>
                        <button className={tab === 'alerts' ? 'stk-tab active' : 'stk-tab'} onClick={() => setTab('alerts')}>
                            Alerts ({alerts.length})
                        </button>
                        <button className={tab === 'find' ? 'stk-tab active' : 'stk-tab'} onClick={() => setTab('find')}>
                            Find Medicine
                        </button>
                    </div>

                    {message && <div className="stk-alert stk-success">{message}</div>}
                    {error && <div className="stk-alert stk-error">{error}</div>}

                    {/* ---------------- INVENTORY ---------------- */}
                    {tab === 'inventory' && (
                        <>
                            <div className="stk-filters">
                                {pharmacyPicker}

                                <select className="stk-input" value={view} onChange={(e) => setView(e.target.value)}>
                                    <option value="all">All stock</option>
                                    <option value="low">Low / out of stock</option>
                                    <option value="expiring">Expired / expiring (30 days)</option>
                                </select>

                                <input
                                    type="text"
                                    className="stk-input"
                                    placeholder="Search by medicine or batch number..."
                                    value={search}
                                    onChange={(e) => setSearch(e.target.value)}
                                />
                            </div>

                            <div className="stk-table-wrap">
                                <table className="stk-table">
                                    <thead>
                                    <tr>
                                        <th>Medicine</th>
                                        <th>Batch</th>
                                        <th>Quantity</th>
                                        <th>Threshold</th>
                                        <th>Expiry Date</th>
                                        <th>Status</th>
                                        <th>Actions</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {loading ? (
                                        <tr><td colSpan="7" className="stk-empty">Loading stock...</td></tr>
                                    ) : filtered.length === 0 ? (
                                        <tr><td colSpan="7" className="stk-empty">No stock entries found.</td></tr>
                                    ) : (
                                        filtered.map((item) => (
                                            <tr key={item.id}>
                                                <td>{medicineName(item)}</td>
                                                <td>{text(item.batchNumber)}</td>
                                                <td>{text(item.quantity)}</td>
                                                <td>{text(item.lowStockThreshold)}</td>
                                                <td>{text(item.expiryDate)}</td>
                                                <td>
                            <span className={`stk-badge stk-s-${item.status}`}>
                              {statusLabel[item.status] || text(item.status)}
                            </span>
                                                </td>
                                                <td>
                                                    <div className="stk-row">
                                                        <button className="stk-icon-btn" title="View history" onClick={() => openHistory(item)}>🕘</button>
                                                        <button className="stk-icon-btn" title="Edit stock" onClick={() => openEdit(item)}>✏️</button>
                                                        <button className="stk-icon-btn" title="Delete stock" onClick={() => handleDelete(item)}>🗑️</button>
                                                    </div>
                                                </td>
                                            </tr>
                                        ))
                                    )}
                                    </tbody>
                                </table>
                            </div>
                        </>
                    )}

                    {/* ---------------- ALERTS ---------------- */}
                    {tab === 'alerts' && (
                        <>
                            <div className="stk-filters">{pharmacyPicker}</div>
                            <div className="stk-table-wrap">
                                <table className="stk-table">
                                    <thead>
                                    <tr>
                                        <th>Type</th>
                                        <th>Message</th>
                                        <th>Created</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {alerts.length === 0 ? (
                                        <tr><td colSpan="3" className="stk-empty">No open alerts for this pharmacy.</td></tr>
                                    ) : (
                                        alerts.map((a) => (
                                            <tr key={a.id}>
                                                <td><span className={`stk-badge stk-a-${a.type}`}>{alertLabel[a.type] || text(a.type)}</span></td>
                                                <td>{text(a.message)}</td>
                                                <td>{formatDateTime(a.createdAt)}</td>
                                            </tr>
                                        ))
                                    )}
                                    </tbody>
                                </table>
                            </div>
                        </>
                    )}

                    {/* ---------------- FIND MEDICINE ---------------- */}
                    {tab === 'find' && (
                        <>
                            <div className="stk-filters">
                                <select className="stk-input" value={findMedicineId} onChange={(e) => setFindMedicineId(e.target.value)}>
                                    <option value="">Select a medicine to see which pharmacies hold it</option>
                                    {medicineList.map((m) => (
                                        <option key={m.medicineId} value={m.medicineId}>{m.name}</option>
                                    ))}
                                </select>
                            </div>
                            <div className="stk-table-wrap">
                                <table className="stk-table">
                                    <thead>
                                    <tr>
                                        <th>Pharmacy</th>
                                        <th>Batch</th>
                                        <th>Quantity</th>
                                        <th>Expiry Date</th>
                                        <th>Status</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    {findLoading ? (
                                        <tr><td colSpan="5" className="stk-empty">Searching...</td></tr>
                                    ) : holders.length === 0 ? (
                                        <tr><td colSpan="5" className="stk-empty">{findMedicineId ? 'No pharmacy holds this medicine.' : 'Choose a medicine above.'}</td></tr>
                                    ) : (
                                        holders.map((h) => (
                                            <tr key={h.id}>
                                                <td>{pharmacyName(h.pharmacyId)}</td>
                                                <td>{text(h.batchNumber)}</td>
                                                <td>{text(h.quantity)}</td>
                                                <td>{text(h.expiryDate)}</td>
                                                <td><span className={`stk-badge stk-s-${h.status}`}>{statusLabel[h.status] || text(h.status)}</span></td>
                                            </tr>
                                        ))
                                    )}
                                    </tbody>
                                </table>
                            </div>
                        </>
                    )}
                </section>
            </main>

            {/* ---------------- ADD / EDIT MODAL ---------------- */}
            {showForm && (
                <div className="stk-overlay">
                    <div className="stk-modal">
                        <div className="stk-modal-head">
                            <div>
                                <h2>{editing ? 'Update Stock' : 'Add Stock Batch'}</h2>
                                <p>{editing ? 'Change quantity, threshold or expiry date' : `Adding to ${pharmacyName(pharmacyId)}`}</p>
                            </div>
                            <button className="stk-close" type="button" onClick={closeForm}>×</button>
                        </div>

                        <form onSubmit={handleSubmit}>
                            <div className="stk-form-grid">
                                <label>
                                    Medicine *
                                    <select className="stk-input" name="medicineId" value={form.medicineId} onChange={handleChange} required disabled={Boolean(editing)}>
                                        <option value="" disabled>Select medicine</option>
                                        {medicineList.map((m) => (
                                            <option key={m.medicineId} value={m.medicineId}>{m.name}</option>
                                        ))}
                                        {editing && !medicineList.some((m) => m.medicineId === form.medicineId) && (
                                            <option value={form.medicineId}>{medicineName(editing)}</option>
                                        )}
                                    </select>
                                </label>

                                <label>
                                    Batch Number *
                                    <input className="stk-input" type="text" name="batchNumber" value={form.batchNumber} onChange={handleChange} required disabled={Boolean(editing)} />
                                </label>

                                <label>
                                    Quantity *
                                    <input className="stk-input" type="number" min="0" name="quantity" value={form.quantity} onChange={handleChange} required />
                                </label>

                                <label>
                                    Low Stock Threshold
                                    <input className="stk-input" type="number" min="0" name="lowStockThreshold" value={form.lowStockThreshold} onChange={handleChange} placeholder="Default: 10" />
                                </label>

                                <label>
                                    Expiry Date *
                                    <input className="stk-input" type="date" name="expiryDate" value={form.expiryDate} onChange={handleChange} required />
                                </label>
                            </div>

                            <div className="stk-modal-actions">
                                <button type="button" className="stk-btn" onClick={closeForm}>Cancel</button>
                                <button type="submit" className="stk-btn stk-primary">{editing ? 'Update Stock' : 'Save Stock'}</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}

            {/* ---------------- HISTORY MODAL ---------------- */}
            {historyFor && (
                <div className="stk-overlay" onClick={() => setHistoryFor(null)}>
                    <div className="stk-modal" onClick={(e) => e.stopPropagation()}>
                        <div className="stk-modal-head">
                            <div>
                                <h2>Stock History</h2>
                                <p>{medicineName(historyFor)} - batch {text(historyFor.batchNumber)}</p>
                            </div>
                            <button className="stk-close" type="button" onClick={() => setHistoryFor(null)}>×</button>
                        </div>

                        <div className="stk-table-wrap">
                            <table className="stk-table">
                                <thead>
                                <tr>
                                    <th>When</th>
                                    <th>Action</th>
                                    <th>Old Qty</th>
                                    <th>New Qty</th>
                                </tr>
                                </thead>
                                <tbody>
                                {history.length === 0 ? (
                                    <tr><td colSpan="4" className="stk-empty">No history yet.</td></tr>
                                ) : (
                                    history.map((h) => (
                                        <tr key={h.id}>
                                            <td>{formatDateTime(h.timestamp)}</td>
                                            <td>{text(h.action)}</td>
                                            <td>{h.oldQuantity ?? '-'}</td>
                                            <td>{h.newQuantity ?? '-'}</td>
                                        </tr>
                                    ))
                                )}
                                </tbody>
                            </table>
                        </div>

                        <div className="stk-modal-actions">
                            <button className="stk-btn" onClick={() => setHistoryFor(null)}>Close</button>
                        </div>
                    </div>
                </div>
            )}
        </div>
    );
}

// Default export = page wrapped in the error boundary
export default function StockManagement(props) {
    return (
        <StockErrorBoundary onBack={props.onBack}>
            <StockManagementPage {...props} />
        </StockErrorBoundary>
    );
}
