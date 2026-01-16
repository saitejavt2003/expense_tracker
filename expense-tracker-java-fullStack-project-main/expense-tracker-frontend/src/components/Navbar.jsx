function Navbar() {
    const handleLogout = () => {
      localStorage.removeItem("token");
      window.location.href = "/login";
    };
  
    return (
      <div className="bg-indigo-600 text-white p-4 flex justify-between items-center">
        <h1 className="font-bold text-lg">Smart Expense Tracker</h1>
  
        <button
          onClick={handleLogout}
          className="bg-red-500 hover:bg-red-600 px-4 py-1 rounded"
        >
          Logout
        </button>
      </div>
    );
  }
  
  export default Navbar;
  