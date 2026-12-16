
import React, { useState } from 'react';
import './StockTransfers.css';

function StockTransfers() {
  const [transfers, setTransfers] = useState([
    {
      id: 'TR001',
      medicine: 'Paracetamol 500mg',
      quantity: 100,
      from: 'Central Pharmacy',
      to: 'City Pharmacy',
      date: '2026-12-15',
      status: 'Pending'
    },
    {
      id: 'TR002',
      medicine: 'Amoxicillin 250mg',
      quantity: 50,
      from: 'City Pharmacy',
      to: 'Green Pharmacy',
      date: '2026-12-14',
      status: 'Approved'
    }
  ]);

  const [form, setForm] = useState({
    medicine: '',
    quantity: '',
    from: '',
    to: ''
  });

  const [message, setMessage] = useState('');

  const handleChange = (e) => {
    setForm({
      ...form,
      [e.target.name]: e.target.value
    });
  };

  const handleSubmit = (e) => {
    e.preventDefault();

    if (form.from === form.to) {
      setMessage('Source and destination pharmacies must be different.');
      return;
    }

    const newTransfer = {
      id: `TR${String(transfers.length + 1).padStart(3, '0')}`,
      medicine: form.medicine,
      quantity: Number(form.quantity),
      from: form.from,
      to: form.to,
      date: new Date().toISOString().split('T')[0],
      status: 'Pending'
    };

    setTransfers([newTransfer, ...transfers]);

    setForm({
      medicine: '',
      quantity: '',
      from: '',
      to: ''
    });

    setMessage('Transfer request created successfully!');
  };

  const updateStatus = (id, status) => {
    setTransfers((previous) =>
      previous.map((transfer) =>
        transfer.id === id
          ? { ...transfer, status }
          : transfer
      )
    );
  };

  const pending = transfers.filter(
    (item) => item.status === 'Pending'
  ).length;

  const approved = transfers.filter(
    (item) => item.status === 'Approved'
  ).length;

  return (
    <div className="stock-transfer-page">

      <div className="transfer-header">
        <div>
          <h1>Pharmacy Stock Transfers</h1>
          <p>Manage medicine stock transfers between pharmacies.</p>
        </div>
      </div>

      <div className="transfer-stats">
        <div className="transfer-stat-card">
          <span>Total Transfers</span>
          <h2>{transfers.length}</h2>
        </div>

        <div className="transfer-stat-card">
          <span>Pending Requests</span>
          <h2>{pending}</h2>
        </div>

        <div className="transfer-stat-card">
          <span>Approved Transfers</span>
          <h2>{approved}</h2>
        </div>
      </div>

      <div className="transfer-content">

        <section className="transfer-form-card">
          <h2>Create Transfer Request</h2>

          <form onSubmit={handleSubmit}>
            <label>Medicine Name</label>
            <input
              type="text"
              name="medicine"
              placeholder="Enter medicine name"
              value={form.medicine}
              onChange={handleChange}
              required
            />

            <label>Quantity</label>
            <input
              type="number"
              name="quantity"
              placeholder="Enter quantity"
              min="1"
              value={form.quantity}
              onChange={handleChange}
              required
            />

            <label>From Pharmacy</label>
            <input
              type="text"
              name="from"
              placeholder="Source pharmacy"
              value={form.from}
              onChange={handleChange}
              required
            />

            <label>To Pharmacy</label>
            <input
              type="text"
              name="to"
              placeholder="Destination pharmacy"
              value={form.to}
              onChange={handleChange}
              required
            />

            <button type="submit" className="transfer-submit-btn">
              Create Transfer
            </button>

            {message && (
              <p className="transfer-message">{message}</p>
            )}
          </form>
        </section>

        <section className="transfer-table-card">
          <h2>Transfer History</h2>

          <div className="transfer-table-wrapper">
            <table className="transfer-table">
              <thead>
                <tr>
                  <th>Transfer ID</th>
                  <th>Medicine</th>
                  <th>Quantity</th>
                  <th>From</th>
                  <th>To</th>
                  <th>Date</th>
                  <th>Status</th>
                  <th>Action</th>
                </tr>
              </thead>

              <tbody>
                {transfers.map((transfer) => (
                  <tr key={transfer.id}>
                    <td>{transfer.id}</td>
                    <td>{transfer.medicine}</td>
                    <td>{transfer.quantity}</td>
                    <td>{transfer.from}</td>
                    <td>{transfer.to}</td>
                    <td>{transfer.date}</td>

                    <td>
                      <span
                        className={`transfer-status ${transfer.status.toLowerCase()}`}
                      >
                        {transfer.status}
                      </span>
                    </td>

                    <td>
                      {transfer.status === 'Pending' ? (
                        <div className="transfer-actions">
                          <button
                            onClick={() =>
                              updateStatus(transfer.id, 'Approved')
                            }
                            className="approve-btn"
                          >
                            Approve
                          </button>

                          <button
                            onClick={() =>
                              updateStatus(transfer.id, 'Rejected')
                            }
                            className="reject-btn"
                          >
                            Reject
                          </button>
                        </div>
                      ) : (
                        <span className="action-completed">Completed</span>
                      )}
                    </td>
                  </tr>
                ))}

                {transfers.length === 0 && (
                  <tr>
                    <td colSpan="8" className="empty-transfers">
                      No transfer records available.
                    </td>
                  </tr>
                )}
              </tbody>
            </table>
          </div>
        </section>

      </div>
    </div>
  );
}

export default StockTransfers;
