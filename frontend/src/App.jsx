import React, { useState } from "react";
import Login from "./components/Login";
import PharmacyDashboard from "./components/PharmacyDashboard";
import MedicineLocator from "./components/MedicineLocator";

function App() {
  const [loginData, setLoginData] = useState(null);
  const [page, setPage] = useState("pharmacies");

  const handleLogout = () => {
    localStorage.removeItem("loggedInUser");
    localStorage.removeItem("authToken");
    setLoginData(null);
    setPage("pharmacies");
  };

  if (loginData) {
    if (page === "locator") {
      return (
          <MedicineLocator
              loginData={loginData}
              onBack={() => setPage("pharmacies")}
              onLogout={handleLogout}
          />
      );
    }
    return (
        <PharmacyDashboard
            loginData={loginData}
            onOpenLocator={() => setPage("locator")}
            onLogout={handleLogout}
        />
    );
  }

  return <Login onLoginSuccess={(data) => setLoginData(data)} />;
}

export default App;
