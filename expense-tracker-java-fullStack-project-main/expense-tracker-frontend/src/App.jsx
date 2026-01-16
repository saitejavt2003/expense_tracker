import { useEffect, useState } from "react";
import Navbar from "./components/Navbar";
import AddExpense from "./components/AddExpense";
import ExpenseList from "./components/ExpenseList";
import PdfDownload from "./components/PdfDownload";
import Login from "./pages/Login";
import Signup from "./pages/Signup";
import API from "./services/api";

function App() {
  const [expenses, setExpenses] = useState([]);
  const [isAuthenticated, setIsAuthenticated] = useState(
    !!localStorage.getItem("token")
  );
  const [showSignup, setShowSignup] = useState(false);

  // 🔄 Load expenses after login
  const loadExpenses = async () => {
    try {
      const res = await API.get("/expenses");
      setExpenses(res.data);
    } catch (err) {
      console.error("Failed to load expenses", err);
    }
  };

  useEffect(() => {
    if (isAuthenticated) {
      loadExpenses();
    }
  }, [isAuthenticated]);

  // 🔐 LOGIN HANDLER
  const handleLogin = () => {
    setIsAuthenticated(true);
  };

  // 🚪 LOGOUT HANDLER
  const handleLogout = () => {
    localStorage.removeItem("token");
    setIsAuthenticated(false);
    setExpenses([]);
  };

  // 🟢 AUTH PAGES
  if (!isAuthenticated) {
    return showSignup ? (
      <Signup onSwitchToLogin={() => setShowSignup(false)} />
    ) : (
      <Login
        onLogin={handleLogin}
        onSwitchToSignup={() => setShowSignup(true)}
      />
    );
  }

  // 🟣 DASHBOARD
  return (
    <>
      <Navbar onLogout={handleLogout} />

      <div className="max-w-6xl mx-auto p-5 space-y-5">
        <AddExpense refresh={loadExpenses} />
        <PdfDownload />
        <ExpenseList expenses={expenses} refresh={loadExpenses} />
      </div>
    </>
  );
}

export default App;
