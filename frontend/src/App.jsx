import React, { useState, useEffect } from 'react';
import './App.css';

import Login from './components/Login';
import PharmacyDashboard from './components/PharmacyDashboard';
import MedicineLocator from './components/MedicineLocator';
import StockManagement from './components/PharmacyStock.jsx';
import StockTransfers from './components/pages/StockTransfers';
import TransferRequests from './components/pages/TransferRequests';
import TransactionHistory from './components/pages/TransactionHistory';

const API_URL = 'http://localhost:8081/api/medicines';

function App() {
  const [currentPage, setCurrentPage] = useState('dashboard');

  // Login and navigation states
  const [loginData, setLoginData] = useState(null);
  const [page, setPage] = useState('catalogue');

  const handleLogout = () => {
    localStorage.removeItem('loggedInUser');
    localStorage.removeItem('authToken');
    setLoginData(null);
    setPage('catalogue');
  };

  // Medicine states
  const [medicines, setMedicines] = useState([]);
  const [loadingMedicines, setLoadingMedicines] = useState(true);
  const [medicineError, setMedicineError] = useState('');
  const [showMedicineForm, setShowMedicineForm] = useState(false);
  const [selectedMedicine, setSelectedMedicine] = useState(null);
  const [editingMedicine, setEditingMedicine] = useState(null);
  const [searchTerm, setSearchTerm] = useState('');
  const [selectedCategory, setSelectedCategory] = useState('All');

  // Supplier states
  const [suppliers, setSuppliers] = useState([
    {
      name: 'Healthguard Distributors',
      contactPerson: 'Kasun Perera',
      email: 'healthguard@example.com',
      phone: '0771234567',
      address: 'Colombo 05',
    },
    {
      name: 'Lanka Medical Supplies',
      contactPerson: 'Nimal Fernando',
      email: 'lankamedical@example.com',
      phone: '0712345678',
      address: 'Kandy',
    },
    {
      name: 'MediCare Pharmaceuticals',
      contactPerson: 'Amal Silva',
      email: 'medicare@example.com',
      phone: '0769876543',
      address: 'Gampaha',
    },
  ]);

  const [showSupplierForm, setShowSupplierForm] = useState(false);
  const [editingSupplier, setEditingSupplier] = useState(null);
  const [selectedSupplier, setSelectedSupplier] = useState(null);
  const [supplierSearch, setSupplierSearch] = useState('');

  const categories = [
    'Pain Relief',
    'Antibiotic',
    'Allergy',
    'Gastric',
    'Vitamins',
    'Other',
  ];

  const dosageForms = [
    'Tablet',
    'Capsule',
    'Syrup',
    'Injection',
    'Cream',
    'Drops',
    'Other',
  ];

  // Convert backend medicine properties to frontend properties
  const formatMedicine = (medicine) => ({
    medicineId: medicine.medicineId,
    name: medicine.medicineName,
    genericName: medicine.genericName,
    brandName: medicine.brandName || '',
    category: medicine.category,
    strength: medicine.strength,
    dosageForm: medicine.dosageForm,
    description: medicine.description || '',
  });

  // LOAD MEDICINES FROM BACKEND
  useEffect(() => {
    const fetchMedicines = async () => {
      try {
        const response = await fetch(API_URL);

        if (!response.ok) {
          throw new Error('Failed to load medicines');
        }

        const data = await response.json();
        setMedicines(data.map(formatMedicine));
        setMedicineError('');
      } catch (error) {
        console.error('Medicine loading error:', error);
        setMedicineError('Unable to load medicines from the server.');
      } finally {
        setLoadingMedicines(false);
      }
    };

    fetchMedicines();
  }, []);

  // MEDICINE FUNCTIONS
  const openAddForm = () => {
    setEditingMedicine(null);
    setShowMedicineForm(true);
  };

  const openEditForm = (medicine) => {
    setEditingMedicine(medicine);
    setShowMedicineForm(true);
  };

  // ADD AND EDIT MEDICINE
  const handleMedicineSubmit = async (event) => {
    event.preventDefault();

    const formData = new FormData(event.currentTarget);

    const medicineData = {
      medicineName: formData.get('medicineName').trim(),
      genericName: formData.get('genericName').trim(),
      brandName: formData.get('brandName').trim(),
      category: formData.get('category'),
      strength: formData.get('strength').trim(),
      dosageForm: formData.get('dosageForm'),
      description: formData.get('description').trim(),
    };

    try {
      const isEditing = Boolean(editingMedicine);

      const url = isEditing
          ? `${API_URL}/${editingMedicine.medicineId}`
          : API_URL;

      const response = await fetch(url, {
        method: isEditing ? 'PUT' : 'POST',
        headers: {
          'Content-Type': 'application/json',
        },
        body: JSON.stringify(medicineData),
      });

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Failed to save medicine');
      }

      const savedMedicine = await response.json();
      const formattedMedicine = formatMedicine(savedMedicine);

      if (isEditing) {
        setMedicines((previous) =>
            previous.map((medicine) =>
                medicine.medicineId === formattedMedicine.medicineId
                    ? formattedMedicine
                    : medicine
            )
        );

        if (
            selectedMedicine?.medicineId === formattedMedicine.medicineId
        ) {
          setSelectedMedicine(formattedMedicine);
        }
      } else {
        setMedicines((previous) => [formattedMedicine, ...previous]);
      }

      setShowMedicineForm(false);
      setEditingMedicine(null);

      window.alert(
          isEditing
              ? 'Medicine updated successfully!'
              : 'Medicine added successfully!'
      );
    } catch (error) {
      console.error('Medicine save error:', error);
      window.alert(
          'Unable to save medicine. Please check the backend server and try again.'
      );
    }
  };

  // DELETE MEDICINE
  const handleDeleteMedicine = async (medicineToDelete) => {
    const confirmDelete = window.confirm(
        `Are you sure you want to delete ${medicineToDelete.name}?`
    );

    if (!confirmDelete) return;

    try {
      const response = await fetch(
          `${API_URL}/${medicineToDelete.medicineId}`,
          {
            method: 'DELETE',
          }
      );

      if (!response.ok) {
        const errorText = await response.text();
        throw new Error(errorText || 'Failed to delete medicine');
      }

      setMedicines((previous) =>
          previous.filter(
              (medicine) => medicine.medicineId !== medicineToDelete.medicineId
          )
      );

      if (
          selectedMedicine?.medicineId === medicineToDelete.medicineId
      ) {
        setSelectedMedicine(null);
      }

      window.alert('Medicine deleted successfully!');
    } catch (error) {
      console.error('Medicine delete error:', error);
      window.alert(
          error.message ||
          'Unable to delete medicine. Please check the backend server and try again.'
      );
    }
  };

  // FILTER MEDICINES
  const filteredMedicines = medicines.filter((medicine) => {
    const search = searchTerm.toLowerCase();

    const matchesSearch =
        (medicine.name || '').toLowerCase().includes(search) ||
        (medicine.genericName || '').toLowerCase().includes(search) ||
        (medicine.brandName || '').toLowerCase().includes(search);

    const matchesCategory =
        selectedCategory === 'All' ||
        medicine.category === selectedCategory;

    return matchesSearch && matchesCategory;
  });

  // SUPPLIER FUNCTIONS
  const openAddSupplierForm = () => {
    setEditingSupplier(null);
    setShowSupplierForm(true);
  };

  const openEditSupplierForm = (supplier) => {
    setEditingSupplier(supplier);
    setShowSupplierForm(true);
  };

  const handleSupplierSubmit = (event) => {
    event.preventDefault();

    const formData = new FormData(event.currentTarget);

    const supplierData = {
      name: formData.get('supplierName').trim(),
      contactPerson: formData.get('contactPerson').trim(),
      email: formData.get('email').trim(),
      phone: formData.get('phone').trim(),
      address: formData.get('address').trim(),
    };

    if (editingSupplier) {
      setSuppliers((previous) =>
          previous.map((supplier) =>
              supplier === editingSupplier ? supplierData : supplier
          )
      );

      if (selectedSupplier === editingSupplier) {
        setSelectedSupplier(supplierData);
      }
    } else {
      setSuppliers((previous) => [supplierData, ...previous]);
    }

    setShowSupplierForm(false);
    setEditingSupplier(null);
  };

  const handleDeleteSupplier = (supplierToDelete) => {
    const confirmDelete = window.confirm(
        `Are you sure you want to delete ${supplierToDelete.name}?`
    );

    if (confirmDelete) {
      setSuppliers((previous) =>
          previous.filter((supplier) => supplier !== supplierToDelete)
      );

      if (selectedSupplier === supplierToDelete) {
        setSelectedSupplier(null);
      }
    }
  };

  // FILTER SUPPLIERS
  const filteredSuppliers = suppliers.filter((supplier) => {
    const search = supplierSearch.toLowerCase();

    return (
        supplier.name.toLowerCase().includes(search) ||
        supplier.contactPerson.toLowerCase().includes(search) ||
        supplier.email.toLowerCase().includes(search) ||
        supplier.phone.toLowerCase().includes(search)
    );
  });

  // REPORT CALCULATIONS
  const categoryCounts = categories.map((category) => ({
    name: category,
    count: medicines.filter(
        (medicine) => medicine.category === category
    ).length,
  }));

  const dosageCounts = dosageForms.map((form) => ({
    name: form,
    count: medicines.filter(
        (medicine) => medicine.dosageForm === form
    ).length,
  }));

  const getPercentage = (count) => {
    if (medicines.length === 0) return 0;
    return Math.round((count / medicines.length) * 100);
  };

  const handlePrintReport = () => {
    window.print();
  };
  // SHOW LOGIN PAGE
  if (!loginData) {
    return (
        <Login
            onLoginSuccess={(data) => {
              setLoginData(data);
              setPage('catalogue');
            }}
        />
    );
  }

  // SHOW MEDICINE LOCATOR
  if (page === 'locator') {
    return (
        <MedicineLocator
            loginData={loginData}
            onBack={() => setPage('pharmacies')}
            onLogout={handleLogout}
        />
    );
  }

  // SHOW PHARMACY DASHBOARD
  if (page === 'pharmacies') {
    return (
        <PharmacyDashboard
            loginData={loginData}
            onOpenLocator={() => setPage('locator')}
            onLogout={handleLogout}
        />
    );
  }
  // SHOW STOCK MANAGEMENT
  if (page === 'stock') {
    return (
        <StockManagement
            medicines={medicines}
            loginData={loginData}
            onBack={() => {
              setCurrentPage('dashboard');
              setPage('catalogue');
            }}
            onLogout={handleLogout}
        />
    );
  }

  // SHOW MEDICINE CATALOGUE
  return (
      <div className="dashboard">

        {/* SIDEBAR */}
        <aside className="sidebar">
          <div className="sidebar-brand">
            <div className="brand-icon">✚</div>
            <div>
              <h2>MediCare</h2>
              <p>PHARMACY SYSTEM</p>
            </div>
          </div>

          <div className="nav-section-title">WORKSPACE</div>

          <nav className="sidebar-nav">
            <a
                className={currentPage === 'dashboard' ? 'active' : ''}
                onClick={() => setCurrentPage('dashboard')}
            >
              <span className="nav-icon">▦</span>
              Dashboard
            </a>

            <a
                className={currentPage === 'medicines' ? 'active' : ''}
                onClick={() => setCurrentPage('medicines')}
            >
              <span className="nav-icon">💊</span>
              Medicines
            </a>

            <a>
              <span className="nav-icon">▤</span>
              Categories
            </a>

            <a
                className={currentPage === 'reports' ? 'active' : ''}
                onClick={() => setCurrentPage('reports')}
            >
              <span className="nav-icon">▥</span>
              Reports
            </a>

            <a
                className={currentPage === 'suppliers' ? 'active' : ''}
                onClick={() => setCurrentPage('suppliers')}
            >
              <span className="nav-icon">♧</span>
              Suppliers
            </a>

            {/* PHARMACY DASHBOARD */}
            <a
                className={page === 'pharmacies' ? 'active' : ''}
                onClick={() => setPage('pharmacies')}
            >
              <span className="nav-icon">🏥</span>
              Pharmacy Dashboard
            </a>
            {/* STOCK MANAGEMENT */}
            <a
                className={page === 'stock' ? 'active' : ''}
                onClick={() => setPage('stock')}
            >
              <span className="nav-icon">📦</span>
              Stock Management
            </a>

            {/* MEDICINE LOCATOR */}
            <a
                className={page === 'locator' ? 'active' : ''}
                onClick={() => setPage('locator')}
            >
              <span className="nav-icon">📍</span>
              Medicine Locator
            </a>

            {/* PHARMACY STOCK TRANSFER MODULE */}
            <a
              className={currentPage === 'stockTransfers' ? 'active' : ''}
              onClick={() => setCurrentPage('stockTransfers')}
            >
              <span className="nav-icon">🔄</span>
              Stock Transfers
            </a>

            <a
              className={currentPage === 'transferRequests' ? 'active' : ''}
              onClick={() => setCurrentPage('transferRequests')}
            >
              <span className="nav-icon">📋</span>
              Transfer Requests
            </a>

            <a
              className={currentPage === 'transactionHistory' ? 'active' : ''}
              onClick={() => setCurrentPage('transactionHistory')}
            >
              <span className="nav-icon">📊</span>
              Transaction History
            </a>
          </nav>

          <div className="sidebar-info">
            <div className="info-icon">✚</div>
            <h3>Pharmacy Management</h3>
            <p>Manage your medicine catalogue efficiently.</p>
          </div>

          <div className="sidebar-bottom">
            <div className="admin-profile">
              <div className="admin-avatar">A</div>
              <div>
                <h4>Administrator</h4>
                <p>System Admin</p>
              </div>
            </div>

            <a className="logout" onClick={handleLogout}>
              <span>⏻</span>
              Logout
            </a>
          </div>
        </aside>

        {/* MAIN CONTENT */}
        <main className="main-content">

          {/* PHARMACY STOCK TRANSFER MODULE PAGES */}
          {currentPage === 'stockTransfers' && <StockTransfers />}
          {currentPage === 'transferRequests' && <TransferRequests />}
          {currentPage === 'transactionHistory' && <TransactionHistory />}

          {/* DASHBOARD */}
          {currentPage === 'dashboard' && (
              <>
                <header className="header">
                  <div>
                    <h1>Medicine Catalogue</h1>
                    <p>Manage and organise medicine information</p>
                  </div>
                </header>

                <section className="stats-container">
                  <div className="stat-card">
                    <h3>Total Medicines</h3>
                    <h2>{medicines.length}</h2>
                    <p>Registered medicines</p>
                  </div>

                  <div className="stat-card">
                    <h3>In Stock</h3>
                    <h2>842</h2>
                    <p>Available medicines</p>
                  </div>

                  <div className="stat-card">
                    <h3>Low Stock</h3>
                    <h2>96</h2>
                    <p>Need attention</p>
                  </div>

                  <div className="stat-card">
                    <h3>Suppliers</h3>
                    <h2>{suppliers.length}</h2>
                    <p>Registered suppliers</p>
                  </div>
                </section>

                <section className="quick-actions">
                  <h2>Quick Actions</h2>
                  <p className="section-description">
                    Quickly access important features
                  </p>

                  <div className="actions-container">
                    <button className="action-button" onClick={openAddForm}>
                      <span>＋</span>
                      Add New Medicine
                    </button>

                    <button
                        className="action-button"
                        onClick={() => setCurrentPage('medicines')}
                    >
                      <span>💊</span>
                      Browse Medicines
                    </button>

                    <button
                        className="action-button"
                        onClick={() => setCurrentPage('reports')}
                    >
                      <span>▥</span>
                      View Reports
                    </button>

                    <button
                        className="action-button"
                        onClick={() => setCurrentPage('suppliers')}
                    >
                      <span>♧</span>
                      Manage Suppliers
                    </button>
                  </div>
                </section>

                <section className="recent-medicines">
                  <div className="section-header">
                    <div>
                      <h2>Recent Medicines</h2>
                      <p>Recently added medicines in the catalogue</p>
                    </div>

                    <button
                        className="view-all-button"
                        onClick={() => setCurrentPage('medicines')}
                    >
                      View All
                    </button>
                  </div>

                  <div className="table-container">
                    <table>
                      <thead>
                      <tr>
                        <th>Medicine Name</th>
                        <th>Generic Name</th>
                        <th>Brand Name</th>
                        <th>Category</th>
                        <th>Strength</th>
                        <th>Dosage Form</th>
                      </tr>
                      </thead>

                      <tbody>
                      {loadingMedicines ? (
                          <tr>
                            <td colSpan="6" className="no-results">
                              Loading medicines...
                            </td>
                          </tr>
                      ) : medicineError ? (
                          <tr>
                            <td colSpan="6" className="no-results">
                              {medicineError}
                            </td>
                          </tr>
                      ) : medicines.length > 0 ? (
                          medicines.slice(0, 4).map((medicine, index) => (
                              <tr key={medicine.medicineId || index}>
                                <td>{medicine.name}</td>
                                <td>{medicine.genericName}</td>
                                <td>{medicine.brandName}</td>
                                <td>{medicine.category}</td>
                                <td>{medicine.strength}</td>
                                <td>{medicine.dosageForm}</td>
                              </tr>
                          ))
                      ) : (
                          <tr>
                            <td colSpan="6" className="no-results">
                              No medicines available.
                            </td>
                          </tr>
                      )}
                      </tbody>
                    </table>
                  </div>
                </section>

                <section className="bottom-sections">
                  <div className="stock-overview">
                    <h2>Stock Overview</h2>
                    <p className="section-description">
                      Medicine stock distribution
                    </p>

                    <div className="stock-content">
                      <div className="stock-chart">
                        <div className="chart-inner">
                          <h3>100%</h3>
                          <p>Total Stock</p>
                        </div>
                      </div>

                      <div className="stock-legend">
                        <div className="legend-item">
                          <span className="legend-dot available-dot"></span>
                          <div>
                            <h4>Available Stock</h4>
                            <p>67%</p>
                          </div>
                        </div>

                        <div className="legend-item">
                          <span className="legend-dot low-dot"></span>
                          <div>
                            <h4>Low Stock</h4>
                            <p>23%</p>
                          </div>
                        </div>

                        <div className="legend-item">
                          <span className="legend-dot out-dot"></span>
                          <div>
                            <h4>Out of Stock</h4>
                            <p>10%</p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </div>

                  <div className="help-card">
                    <div className="help-icon">?</div>
                    <h2>Need Help?</h2>
                    <p>
                      Contact our support team for assistance with medicine
                      catalogue management.
                    </p>
                    <button className="help-button">Contact Support</button>
                  </div>
                </section>
              </>
          )}
          {/* ALL MEDICINES PAGE */}
          {currentPage === 'medicines' && (
              <>
                <header className="header">
                  <div>
                    <h1>All Medicines</h1>
                    <p>View and manage your medicine catalogue</p>
                  </div>

                  <button className="save-button" onClick={openAddForm}>
                    + Add New Medicine
                  </button>
                </header>

                <section className="medicine-list-card">
                  <div className="medicine-list-heading">
                    <div>
                      <h2>Medicine Catalogue</h2>
                      <p>{medicines.length} medicines registered</p>
                    </div>
                  </div>

                  <div className="medicine-filters">
                    <input
                        type="text"
                        className="medicine-search"
                        placeholder="Search by medicine, generic or brand name..."
                        value={searchTerm}
                        onChange={(event) => setSearchTerm(event.target.value)}
                    />

                    <select
                        className="category-filter"
                        value={selectedCategory}
                        onChange={(event) =>
                            setSelectedCategory(event.target.value)
                        }
                    >
                      <option value="All">All Categories</option>
                      {categories.map((category) => (
                          <option key={category} value={category}>
                            {category}
                          </option>
                      ))}
                    </select>
                  </div>

                  <div className="table-container">
                    <table>
                      <thead>
                      <tr>
                        <th>Medicine Name</th>
                        <th>Generic Name</th>
                        <th>Brand Name</th>
                        <th>Category</th>
                        <th>Strength</th>
                        <th>Dosage Form</th>
                        <th>Actions</th>
                      </tr>
                      </thead>

                      <tbody>
                      {loadingMedicines ? (
                          <tr>
                            <td colSpan="7" className="no-results">
                              Loading medicines...
                            </td>
                          </tr>
                      ) : medicineError ? (
                          <tr>
                            <td colSpan="7" className="no-results">
                              {medicineError}
                            </td>
                          </tr>
                      ) : filteredMedicines.length > 0 ? (
                          filteredMedicines.map((medicine, index) => (
                              <tr key={medicine.medicineId || index}>
                                <td>{medicine.name}</td>
                                <td>{medicine.genericName}</td>
                                <td>{medicine.brandName}</td>
                                <td>{medicine.category}</td>
                                <td>{medicine.strength}</td>
                                <td>{medicine.dosageForm}</td>

                                <td className="medicine-actions">
                                  <button
                                      className="view-medicine-button"
                                      title="View medicine"
                                      onClick={() => setSelectedMedicine(medicine)}
                                  >
                                    👁
                                  </button>

                                  <button
                                      className="edit-medicine-button"
                                      title="Edit medicine"
                                      onClick={() => openEditForm(medicine)}
                                  >
                                    ✏️
                                  </button>

                                  <button
                                      className="delete-medicine-button"
                                      title="Delete medicine"
                                      onClick={() => handleDeleteMedicine(medicine)}
                                  >
                                    🗑️
                                  </button>
                                </td>
                              </tr>
                          ))
                      ) : (
                          <tr>
                            <td colSpan="7" className="no-results">
                              No medicines found.
                            </td>
                          </tr>
                      )}
                      </tbody>
                    </table>
                  </div>
                </section>
              </>
          )}

          {/* REPORTS PAGE */}
          {currentPage === 'reports' && (
              <>
                <header className="header reports-header">
                  <div>
                    <h1>Medicine Reports</h1>
                    <p>Overview and analysis of your medicine catalogue</p>
                  </div>

                  <button
                      className="save-button print-button"
                      onClick={handlePrintReport}
                  >
                    🖨 Print Report
                  </button>
                </header>

                <section className="stats-container reports-stats">
                  <div className="stat-card report-stat-card">
                    <div className="report-card-icon">💊</div>
                    <h3>Total Medicines</h3>
                    <h2>{medicines.length}</h2>
                    <p>Registered in catalogue</p>
                  </div>

                  <div className="stat-card report-stat-card">
                    <div className="report-card-icon">📂</div>
                    <h3>Categories</h3>
                    <h2>
                      {new Set(medicines.map((medicine) => medicine.category)).size}
                    </h2>
                    <p>Categories in use</p>
                  </div>

                  <div className="stat-card report-stat-card">
                    <div className="report-card-icon">💉</div>
                    <h3>Dosage Forms</h3>
                    <h2>
                      {new Set(medicines.map((medicine) => medicine.dosageForm)).size}
                    </h2>
                    <p>Different dosage forms</p>
                  </div>

                  <div className="stat-card report-stat-card">
                    <div className="report-card-icon">📋</div>
                    <h3>Catalogue Status</h3>
                    <h2>{medicines.length > 0 ? 'Active' : 'Empty'}</h2>
                    <p>Current catalogue status</p>
                  </div>
                </section>

                <section className="report-card">
                  <div className="report-section-heading">
                    <div>
                      <h2>Medicines by Category</h2>
                      <p>Distribution of medicines across categories</p>
                    </div>
                  </div>

                  {medicines.length === 0 ? (
                      <p className="report-empty">
                        No medicine records available to generate this report.
                      </p>
                  ) : (
                      <div className="report-bars">
                        {categoryCounts
                            .filter((item) => item.count > 0)
                            .map((item) => (
                                <div className="report-bar-item" key={item.name}>
                                  <div className="report-bar-label">
                                    <span>{item.name}</span>
                                    <strong>
                                      {item.count} ({getPercentage(item.count)}%)
                                    </strong>
                                  </div>

                                  <div className="report-bar-background">
                                    <div
                                        className="report-bar-fill"
                                        style={{
                                          width: `${getPercentage(item.count)}%`,
                                        }}
                                    ></div>
                                  </div>
                                </div>
                            ))}
                      </div>
                  )}
                </section>

                <section className="report-card dosage-report">
                  <div className="report-section-heading">
                    <div>
                      <h2>Medicines by Dosage Form</h2>
                      <p>Number of medicines in each dosage form</p>
                    </div>
                  </div>

                  <div className="dosage-report-grid">
                    {dosageCounts.map((item) => (
                        <div className="dosage-report-item" key={item.name}>
                          <div className="dosage-report-icon">💊</div>
                          <div>
                            <h3>{item.count}</h3>
                            <p>{item.name}</p>
                          </div>
                        </div>
                    ))}
                  </div>
                </section>

                <section className="report-card">
                  <div className="report-section-heading">
                    <div>
                      <h2>Catalogue Summary</h2>
                      <p>Complete list of registered medicines</p>
                    </div>
                  </div>

                  <div className="table-container">
                    <table>
                      <thead>
                      <tr>
                        <th>Medicine Name</th>
                        <th>Generic Name</th>
                        <th>Brand Name</th>
                        <th>Category</th>
                        <th>Strength</th>
                        <th>Dosage Form</th>
                      </tr>
                      </thead>

                      <tbody>
                      {medicines.length > 0 ? (
                          medicines.map((medicine, index) => (
                              <tr key={medicine.medicineId || index}>
                                <td>{medicine.name}</td>
                                <td>{medicine.genericName}</td>
                                <td>{medicine.brandName}</td>
                                <td>{medicine.category}</td>
                                <td>{medicine.strength}</td>
                                <td>{medicine.dosageForm}</td>
                              </tr>
                          ))
                      ) : (
                          <tr>
                            <td colSpan="6" className="no-results">
                              No medicines available.
                            </td>
                          </tr>
                      )}
                      </tbody>
                    </table>
                  </div>

                  <div className="report-footer">
                    <span>Total registered medicines</span>
                    <strong>{medicines.length}</strong>
                  </div>
                </section>
              </>
          )}

          {/* SUPPLIER MANAGEMENT PAGE */}
          {currentPage === 'suppliers' && (
              <>
                <header className="header">
                  <div>
                    <h1>Supplier Management</h1>
                    <p>Register and manage your pharmacy suppliers</p>
                  </div>

                  <button className="save-button" onClick={openAddSupplierForm}>
                    + Add New Supplier
                  </button>
                </header>

                <section className="stats-container supplier-stats">
                  <div className="stat-card">
                    <h3>Total Suppliers</h3>
                    <h2>{suppliers.length}</h2>
                    <p>Registered suppliers</p>
                  </div>

                  <div className="stat-card">
                    <h3>Available Records</h3>
                    <h2>{suppliers.length}</h2>
                    <p>Supplier information</p>
                  </div>

                  <div className="stat-card">
                    <h3>Search Results</h3>
                    <h2>{filteredSuppliers.length}</h2>
                    <p>Matching suppliers</p>
                  </div>
                </section>

                <section className="medicine-list-card supplier-list-card">
                  <div className="medicine-list-heading">
                    <div>
                      <h2>All Suppliers</h2>
                      <p>View and manage registered suppliers</p>
                    </div>
                  </div>

                  <div className="medicine-filters">
                    <input
                        type="text"
                        className="medicine-search"
                        placeholder="Search by supplier name, contact person, email or phone..."
                        value={supplierSearch}
                        onChange={(event) => setSupplierSearch(event.target.value)}
                    />
                  </div>

                  <div className="table-container">
                    <table>
                      <thead>
                      <tr>
                        <th>Supplier Name</th>
                        <th>Contact Person</th>
                        <th>Email</th>
                        <th>Phone</th>
                        <th>Address</th>
                        <th>Actions</th>
                      </tr>
                      </thead>

                      <tbody>
                      {filteredSuppliers.length > 0 ? (
                          filteredSuppliers.map((supplier, index) => (
                              <tr key={index}>
                                <td>
                                  <strong>{supplier.name}</strong>
                                </td>
                                <td>{supplier.contactPerson}</td>
                                <td>{supplier.email}</td>
                                <td>{supplier.phone}</td>
                                <td>{supplier.address}</td>

                                <td className="medicine-actions">
                                  <button
                                      className="view-medicine-button"
                                      title="View supplier"
                                      onClick={() => setSelectedSupplier(supplier)}
                                  >
                                    👁
                                  </button>

                                  <button
                                      className="edit-medicine-button"
                                      title="Edit supplier"
                                      onClick={() => openEditSupplierForm(supplier)}
                                  >
                                    ✏️
                                  </button>

                                  <button
                                      className="delete-medicine-button"
                                      title="Delete supplier"
                                      onClick={() => handleDeleteSupplier(supplier)}
                                  >
                                    🗑️
                                  </button>
                                </td>
                              </tr>
                          ))
                      ) : (
                          <tr>
                            <td colSpan="6" className="no-results">
                              No suppliers found.
                            </td>
                          </tr>
                      )}
                      </tbody>
                    </table>
                  </div>
                </section>
              </>
          )}

          {/* ADD / EDIT MEDICINE MODAL */}
          {showMedicineForm && (
              <div className="modal-overlay">
                <div className="medicine-form-modal">
                  <div className="form-header">
                    <div>
                      <h2>
                        {editingMedicine ? 'Edit Medicine' : 'Add New Medicine'}
                      </h2>
                      <p>
                        {editingMedicine
                            ? 'Update the medicine information below'
                            : 'Enter the medicine details below'}
                      </p>
                    </div>

                    <button
                        className="close-button"
                        onClick={() => {
                          setShowMedicineForm(false);
                          setEditingMedicine(null);
                        }}
                        type="button"
                    >
                      ×
                    </button>
                  </div>

                  <form
                      key={editingMedicine ? editingMedicine.medicineId : 'new-medicine'}
                      onSubmit={handleMedicineSubmit}
                  >
                    <div className="form-grid">
                      <div className="form-group">
                        <label>Medicine Name *</label>
                        <input
                            type="text"
                            name="medicineName"
                            defaultValue={editingMedicine?.name || ''}
                            placeholder="Enter medicine name"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Generic Name *</label>
                        <input
                            type="text"
                            name="genericName"
                            defaultValue={editingMedicine?.genericName || ''}
                            placeholder="Enter generic name"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Brand Name *</label>
                        <input
                            type="text"
                            name="brandName"
                            defaultValue={editingMedicine?.brandName || ''}
                            placeholder="Enter brand name"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Category *</label>
                        <select
                            name="category"
                            required
                            defaultValue={editingMedicine?.category || ''}
                        >
                          <option value="" disabled>
                            Select category
                          </option>
                          {categories.map((category) => (
                              <option key={category} value={category}>
                                {category}
                              </option>
                          ))}
                        </select>
                      </div>

                      <div className="form-group">
                        <label>Strength *</label>
                        <input
                            type="text"
                            name="strength"
                            defaultValue={editingMedicine?.strength || ''}
                            placeholder="e.g. 500mg"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Dosage Form *</label>
                        <select
                            name="dosageForm"
                            required
                            defaultValue={editingMedicine?.dosageForm || ''}
                        >
                          <option value="" disabled>
                            Select dosage form
                          </option>
                          {dosageForms.map((form) => (
                              <option key={form} value={form}>
                                {form}
                              </option>
                          ))}
                        </select>
                      </div>

                      <div className="form-group full-width">
                        <label>Description</label>
                        <textarea
                            name="description"
                            defaultValue={editingMedicine?.description || ''}
                            placeholder="Enter medicine description"
                            rows="4"
                        />
                      </div>
                    </div>

                    <div className="form-actions">
                      <button
                          type="button"
                          className="cancel-button"
                          onClick={() => {
                            setShowMedicineForm(false);
                            setEditingMedicine(null);
                          }}
                      >
                        Cancel
                      </button>

                      <button type="submit" className="save-button">
                        {editingMedicine ? 'Update Medicine' : 'Save Medicine'}
                      </button>
                    </div>
                  </form>
                </div>
              </div>
          )}

          {/* VIEW MEDICINE DETAILS */}
          {selectedMedicine && (
              <div
                  className="modal-overlay"
                  onClick={() => setSelectedMedicine(null)}
              >
                <div
                    className="medicine-details-modal"
                    onClick={(event) => event.stopPropagation()}
                >
                  <div className="form-header">
                    <div>
                      <h2>Medicine Details</h2>
                      <p>Complete medicine information</p>
                    </div>

                    <button
                        className="close-button"
                        onClick={() => setSelectedMedicine(null)}
                        type="button"
                    >
                      ×
                    </button>
                  </div>

                  <div className="medicine-details-content">
                    <div className="medicine-details-icon">💊</div>

                    <h3>{selectedMedicine.name}</h3>
                    <p className="details-category">
                      {selectedMedicine.category}
                    </p>

                    <div className="details-grid">
                      <div className="detail-item">
                        <span>Generic Name</span>
                        <strong>{selectedMedicine.genericName}</strong>
                      </div>

                      <div className="detail-item">
                        <span>Brand Name</span>
                        <strong>{selectedMedicine.brandName}</strong>
                      </div>

                      <div className="detail-item">
                        <span>Strength</span>
                        <strong>{selectedMedicine.strength}</strong>
                      </div>

                      <div className="detail-item">
                        <span>Dosage Form</span>
                        <strong>{selectedMedicine.dosageForm}</strong>
                      </div>

                      <div className="detail-item full-width">
                        <span>Description</span>
                        <strong>
                          {selectedMedicine.description ||
                              'No description provided.'}
                        </strong>
                      </div>
                    </div>
                  </div>

                  <div className="form-actions">
                    <button
                        className="cancel-button"
                        onClick={() => setSelectedMedicine(null)}
                    >
                      Close
                    </button>
                  </div>
                </div>
              </div>
          )}

          {/* ADD / EDIT SUPPLIER MODAL */}
          {showSupplierForm && (
              <div className="modal-overlay">
                <div className="medicine-form-modal supplier-form-modal">
                  <div className="form-header">
                    <div>
                      <h2>
                        {editingSupplier ? 'Edit Supplier' : 'Add New Supplier'}
                      </h2>
                      <p>
                        {editingSupplier
                            ? 'Update supplier information'
                            : 'Enter the supplier details below'}
                      </p>
                    </div>

                    <button
                        className="close-button"
                        type="button"
                        onClick={() => {
                          setShowSupplierForm(false);
                          setEditingSupplier(null);
                        }}
                    >
                      ×
                    </button>
                  </div>

                  <form
                      key={editingSupplier ? editingSupplier.name : 'new-supplier'}
                      onSubmit={handleSupplierSubmit}
                  >
                    <div className="form-grid">
                      <div className="form-group full-width">
                        <label>Supplier Name *</label>
                        <input
                            type="text"
                            name="supplierName"
                            defaultValue={editingSupplier?.name || ''}
                            placeholder="Enter supplier company name"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Contact Person *</label>
                        <input
                            type="text"
                            name="contactPerson"
                            defaultValue={editingSupplier?.contactPerson || ''}
                            placeholder="Enter contact person's name"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Email Address *</label>
                        <input
                            type="email"
                            name="email"
                            defaultValue={editingSupplier?.email || ''}
                            placeholder="example@email.com"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Phone Number *</label>
                        <input
                            type="tel"
                            name="phone"
                            defaultValue={editingSupplier?.phone || ''}
                            placeholder="Enter phone number"
                            pattern="[0-9+\-\s]{7,15}"
                            title="Enter a valid phone number"
                            required
                        />
                      </div>

                      <div className="form-group">
                        <label>Address *</label>
                        <input
                            type="text"
                            name="address"
                            defaultValue={editingSupplier?.address || ''}
                            placeholder="Enter supplier address"
                            required
                        />
                      </div>
                    </div>

                    <div className="form-actions">
                      <button
                          type="button"
                          className="cancel-button"
                          onClick={() => {
                            setShowSupplierForm(false);
                            setEditingSupplier(null);
                          }}
                      >
                        Cancel
                      </button>

                      <button type="submit" className="save-button">
                        {editingSupplier ? 'Update Supplier' : 'Save Supplier'}
                      </button>
                    </div>
                  </form>
                </div>
              </div>
          )}

          {/* VIEW SUPPLIER DETAILS */}
          {selectedSupplier && (
              <div
                  className="modal-overlay"
                  onClick={() => setSelectedSupplier(null)}
              >
                <div
                    className="medicine-details-modal supplier-details-modal"
                    onClick={(event) => event.stopPropagation()}
                >
                  <div className="form-header">
                    <div>
                      <h2>Supplier Details</h2>
                      <p>Complete supplier information</p>
                    </div>

                    <button
                        className="close-button"
                        onClick={() => setSelectedSupplier(null)}
                        type="button"
                    >
                      ×
                    </button>
                  </div>

                  <div className="medicine-details-content">
                    <div className="supplier-details-icon">♧</div>

                    <h3>{selectedSupplier.name}</h3>
                    <p className="details-category">Registered Supplier</p>

                    <div className="details-grid">
                      <div className="detail-item full-width">
                        <span>Contact Person</span>
                        <strong>{selectedSupplier.contactPerson}</strong>
                      </div>

                      <div className="detail-item full-width">
                        <span>Email Address</span>
                        <strong>{selectedSupplier.email}</strong>
                      </div>

                      <div className="detail-item">
                        <span>Phone Number</span>
                        <strong>{selectedSupplier.phone}</strong>
                      </div>

                      <div className="detail-item">
                        <span>Address</span>
                        <strong>{selectedSupplier.address}</strong>
                      </div>
                    </div>
                  </div>

                  <div className="form-actions">
                    <button
                        className="cancel-button"
                        onClick={() => setSelectedSupplier(null)}
                    >
                      Close
                    </button>

                    <button
                        className="save-button"
                        onClick={() => {
                          setSelectedSupplier(null);
                          openEditSupplierForm(selectedSupplier);
                        }}
                    >
                      Edit Supplier
                    </button>
                  </div>
                </div>
              </div>
          )}
        </main>
      </div>
  );
}

export default App;
