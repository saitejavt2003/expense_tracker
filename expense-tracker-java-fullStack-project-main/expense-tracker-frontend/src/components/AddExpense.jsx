import { useState } from "react";
import API from "../services/api";

function AddExpense({ refresh }) {
  const [form, setForm] = useState({
    amount: "",
    description: "",
    expenseDate: ""
  });

  const handleChange = e =>
    setForm({ ...form, [e.target.name]: e.target.value });

    const submitExpense = async () => {
        try {
          console.log("Sending:", form);
      
          const res = await API.post("/expenses", form);
          console.log("Response:", res.data);
      
          setForm({ amount: "", description: "", expenseDate: "" });
          refresh();
        } catch (err) {
          console.error("ERROR:", err.response?.data || err.message);
          alert("Failed to add expense. Check console.");
        }
      };
      

  return (
    <div className="bg-white p-4 rounded shadow">
      <h2 className="text-lg font-semibold mb-3">Add Expense</h2>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
        <input
          name="amount"
          placeholder="Amount"
          className="border p-2 rounded"
          value={form.amount}
          onChange={handleChange}
        />
        <input
          name="description"
          placeholder="Description"
          className="border p-2 rounded"
          value={form.description}
          onChange={handleChange}
        />
        <input
          type="date"
          name="expenseDate"
          className="border p-2 rounded"
          value={form.expenseDate}
          onChange={handleChange}
        />
      </div>

      <button
        onClick={submitExpense}
        className="mt-3 bg-indigo-600 text-white px-4 py-2 rounded hover:bg-indigo-700"
      >
        Add
      </button>
    </div>
  );
}

export default AddExpense;
