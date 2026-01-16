import { useState } from "react";
import API from "../services/api";

function EditExpenseModal({ expense, onClose, onUpdated }) {
  const [form, setForm] = useState({
    amount: expense.amount,
    description: expense.description,
    expenseDate: expense.expenseDate,
  });

  const handleChange = (e) =>
    setForm({ ...form, [e.target.name]: e.target.value });

  const updateExpense = async () => {
    await API.put(`/expenses/${expense.id}`, form);
    onUpdated();
    onClose();
  };

  return (
    <div className="fixed inset-0 bg-black bg-opacity-40 flex justify-center items-center">
      <div className="bg-white p-6 rounded w-full max-w-md">
        <h2 className="text-lg font-semibold mb-4">Edit Expense</h2>

        <input
          className="border p-2 w-full mb-3 rounded"
          name="amount"
          value={form.amount}
          onChange={handleChange}
        />

        <input
          className="border p-2 w-full mb-3 rounded"
          name="description"
          value={form.description}
          onChange={handleChange}
        />

        <input
          type="date"
          className="border p-2 w-full mb-4 rounded"
          name="expenseDate"
          value={form.expenseDate}
          onChange={handleChange}
        />

        <div className="flex justify-end gap-3">
          <button
            onClick={onClose}
            className="px-4 py-2 border rounded"
          >
            Cancel
          </button>

          <button
            onClick={updateExpense}
            className="px-4 py-2 bg-indigo-600 text-white rounded hover:bg-indigo-700"
          >
            Save
          </button>
        </div>
      </div>
    </div>
  );
}

export default EditExpenseModal;
