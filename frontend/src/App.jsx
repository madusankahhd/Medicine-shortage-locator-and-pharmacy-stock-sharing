import React, { useState } from "react";
import Login from "./components/Login";
import PharmacyDashboard from "./components/PharmacyDashboard";

function App() {
  const [loginData, setLoginData] = useState(null);

  if (loginData) {
    return (
        <PharmacyDashboard
            loginData={loginData}
            onLogout={() => {
              localStorage.removeItem("loggedInUser");
              localStorage.removeItem("authToken");
              setLoginData(null);
            }}
        />
    );
  }

  return <Login onLoginSuccess={(data) => setLoginData(data)} />;
}

export default App;