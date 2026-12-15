import React, { useEffect, useState } from 'react';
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

// medicines = list already loaded by App.jsx ({ medicineId, name, ... })
function PharmacyStock({ medicines = [] }) {
    const [pharmacies, setPharmacies] = useState([]);
    const [pharmacyId, setPharmacyId] = useState('');
    const [stock, setStock] = useState([]);
    const [loading, setLoading] = useState(false);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');
    const [search, setSearch] = useState('');

    const [showForm, setShowForm] = useState(false);
    const [editing, setEditing] = useState(null);
    const [form, setForm] = useState(emptyForm);

    // Load pharmacies for the dropdown
    useEffect(() => {
        const loadPharmacies = async () => {
            try {
                const res = await fetch(PHARMACY_API);
                const data = await res.json();
                const list = Array.isArray(data) ? data : data.data || [];
                setPharmacies(list);
                if (list.length > 0) {
                    setPharmacyId(list[0].pharmacyId || list[0].id || list[0]._id || '');
                }
            } catch {
                setError('Could not load pharmacies from port 8081. You can type a pharmacy ID manually.');
            }
        };
        loadPharmacies();
    }, []);

    const loadStock = async (id) => {
        if (!id) {
            setStock([]);
            return;
        }
        setLoading(true);
        setError('');
        try {
            const res = await fetch(`${STOCK_API}/pharmacy/${id}`);
            if (!res.ok) throw new Error('Failed to load stock');
            setStock(await res.json());
        } catch {
            setStock([]);
            setError('Unable to load stock. Is the Pharmacy Stock Service running on port 8083?');
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        loadStock(pharmacyId);
    }, [pharmacyId]);

    const medicineName = (item) =>
        item.medicineName ||
        medicines.find((m) => m.medicineId === item.medicineId)?.name ||
        item.medicineId;

    const daysToExpiry = (date) =>
        Math.ceil((new Date(date) - new Date()) / (1000 * 60 * 60 * 24));

    const expiringCount = stock.filter((s) => daysToExpiry(s.expiryDate) <= 30).length;

    const filtered = stock.filter((s) =>
        medicineName(s).toLowerCase().includes(search.toLowerCase()) ||
        (s.batchNumber || '').toLowerCase().includes(search.toLowerCase())
    );

    const openAdd = () => {
        setEditing(null);
        setForm(emptyForm);
        setShowForm(true);
    };

    const openEdit = (item) => {
        setEditing(item);
        setForm({
            medicineId: item.medicineId,
            batchNumber: item.batchNumber,
            quantity: item.quantity,
            lowStockThreshold: item.lowStockThreshold,
            expiryDate: item.expiryDate,
        });
        setShowForm(true);
    };

    const closeForm = () => {
        setShowForm(false);
        setEditing(null);
    };

    const handleChange = (e) => setForm({ ...form, [e.target.name]: e.target.value });

    const readError = async (res, fallback) => {
        const data = await res.json().catch(() => ({}));
        if (data.fields) return Object.values(data.fields).join(', ');
        return data.error || fallback;
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setError('');
        setMessage('');

        try {
            let res;
            if (editing) {
                // PUT only needs the fields that can change
                res = await fetch(`${STOCK_API}/${editing.id}`, {
                    method: 'PUT',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        quantity: Number(form.quantity),
                        lowStockThreshold: form.lowStockThreshold === '' ? undefined : Number(form.lowStockThreshold),
                        expiryDate: form.expiryDate,
                    }),
                });
            } else {
                const medicine = medicines.find((m) => m.medicineId === form.medicineId);
                res = await fetch(STOCK_API, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        pharmacyId,
                        medicineId: form.medicineId,
                        medicineName: medicine?.name || '',
                        batchNumber: form.batchNumber.trim(),
                        quantity: Number(form.quantity),
                        lowStockThreshold: form.lowStockThreshold === '' ? undefined : Number(form.lowStockThreshold),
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
            loadStock(pharmacyId);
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
            loadStock(pharmacyId);
        } catch {
            setError('Error connecting to the Pharmacy Stock Service (port 8083).');
        }
    };

    return (
        <>
            <header className="header">
                <div>
                    <h1>Pharmacy Stock</h1>
                    <p>Manage medicine stock levels, batches and expiry dates</p>
                </div>

                <button className="save-button" onClick={openAdd} disabled={!pharmacyId}>
                    + Add Stock Batch
                </button>
            </header>

            <section className="stats-container">
                <div className="stat-card">
                    <h3>Total Batches</h3>
                    <h2>{stock.length}</h2>
                    <p>Stock entries</p>
                </div>
                <div className="stat-card">
                    <h3>Low Stock</h3>
                    <h2>{stock.filter((s) => s.status === 'LOW_STOCK').length}</h2>
                    <p>Need attention</p>
                </div>
                <div className="stat-card">
                    <h3>Out of Stock</h3>
                    <h2>{stock.filter((s) => s.status === 'OUT_OF_STOCK').length}</h2>
                    <p>Need restocking</p>
                </div>
                <div className="stat-card">
                    <h3>Expiring Soon</h3>
                    <h2>{expiringCount}</h2>
                    <p>Within 30 days</p>
                </div>
            </section>

            <section className="medicine-list-card">
                <div className="medicine-list-heading">
                    <div>
                        <h2>Stock Inventory</h2>
                        <p>{stock.length} batches for the selected pharmacy</p>
                    </div>
                </div>

                {message && <div className="stock-alert stock-success">{message}</div>}
                {error && <div className="stock-alert stock-error">{error}</div>}

                <div className="medicine-filters">
                    {pharmacies.length > 0 ? (
                        <select
                            className="category-filter"
                            value={pharmacyId}
                            onChange={(e) => setPharmacyId(e.target.value)}
                        >
                            {pharmacies.map((p) => {
                                const id = p.pharmacyId || p.id || p._id;
                                return (
                                    <option key={id} value={id}>
                                        {p.pharmacyName || id}
                                    </option>
                                );
                            })}
                        </select>
                    ) : (
                        <input
                            type="text"
                            className="medicine-search"
                            placeholder="Pharmacy ID"
                            value={pharmacyId}
                            onChange={(e) => setPharmacyId(e.target.value)}
                        />
                    )}

                    <input
                        type="text"
                        className="medicine-search"
                        placeholder="Search by medicine or batch number..."
                        value={search}
                        onChange={(e) => setSearch(e.target.value)}
                    />
                </div>

                <div className="table-container">
                    <table>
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
                            <tr><td colSpan="7" className="no-results">Loading stock...</td></tr>
                        ) : filtered.length === 0 ? (
                            <tr><td colSpan="7" className="no-results">No stock entries found.</td></tr>
                        ) : (
                            filtered.map((item) => (
                                <tr key={item.id}>
                                    <td>{medicineName(item)}</td>
                                    <td>{item.batchNumber}</td>
                                    <td>{item.quantity}</td>
                                    <td>{item.lowStockThreshold}</td>
                                    <td>{item.expiryDate}</td>
                                    <td>
                      <span className={`stock-badge stock-${item.status}`}>
                        {statusLabel[item.status] || item.status}
                      </span>
                                    </td>
                                    <td className="medicine-actions">
                                        <button className="edit-medicine-button" title="Edit stock" onClick={() => openEdit(item)}>✏️</button>
                                        <button className="delete-medicine-button" title="Delete stock" onClick={() => handleDelete(item)}>🗑️</button>
                                    </td>
                                </tr>
                            ))
                        )}
                        </tbody>
                    </table>
                </div>
            </section>

            {showForm && (
                <div className="modal-overlay">
                    <div className="medicine-form-modal">
                        <div className="form-header">
                            <div>
                                <h2>{editing ? 'Update Stock' : 'Add Stock Batch'}</h2>
                                <p>{editing ? 'Change quantity, threshold or expiry date' : 'Enter the stock batch details'}</p>
                            </div>
                            <button className="close-button" type="button" onClick={closeForm}>×</button>
                        </div>

                        <form onSubmit={handleSubmit}>
                            <div className="form-grid">
                                <div className="form-group">
                                    <label>Medicine *</label>
                                    <select name="medicineId" value={form.medicineId} onChange={handleChange} required disabled={Boolean(editing)}>
                                        <option value="" disabled>Select medicine</option>
                                        {medicines.map((m) => (
                                            <option key={m.medicineId} value={m.medicineId}>{m.name}</option>
                                        ))}
                                    </select>
                                </div>

                                <div className="form-group">
                                    <label>Batch Number *</label>
                                    <input type="text" name="batchNumber" value={form.batchNumber} onChange={handleChange} required disabled={Boolean(editing)} />
                                </div>

                                <div className="form-group">
                                    <label>Quantity *</label>
                                    <input type="number" min="0" name="quantity" value={form.quantity} onChange={handleChange} required />
                                </div>

                                <div className="form-group">
                                    <label>Low Stock Threshold</label>
                                    <input type="number" min="0" name="lowStockThreshold" value={form.lowStockThreshold} onChange={handleChange} placeholder="Default: 10" />
                                </div>

                                <div className="form-group">
                                    <label>Expiry Date *</label>
                                    <input type="date" name="expiryDate" value={form.expiryDate} onChange={handleChange} required />
                                </div>
                            </div>

                            <div className="form-actions">
                                <button type="button" className="cancel-button" onClick={closeForm}>Cancel</button>
                                <button type="submit" className="save-button">{editing ? 'Update Stock' : 'Save Stock'}</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </>
    );
}

export default PharmacyStock;
