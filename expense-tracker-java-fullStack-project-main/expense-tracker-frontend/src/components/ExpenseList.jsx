import { useState } from "react";
import API from "../services/api";
import EditExpenseModal from "./EditExpenseModal";

function ExpenseList({ expenses, refresh }) {
  const [selectedExpense, setSelectedExpense] = useState(null);

  const deleteExpense = async (id) => {
    if (!window.confirm("Delete this expense?")) return;
    await API.delete(`/expenses/${id}`);
    refresh();
  };

  return (
    <div className="bg-white p-4 rounded shadow mt-5">
      <h2 className="text-lg font-semibold mb-3">Expenses</h2>

      <table className="w-full border">
        <thead className="bg-gray-200">
          <tr>
            <th>Date</th>
            <th>Description</th>
            <th>Category</th>
            <th>Amount</th>
            <th>Edit</th>
            <th>Delete</th>
          </tr>
        </thead>

        <tbody>
          {expenses.map((e) => (
            <tr key={e.id} className="border-t">
              <td>{e.expenseDate}</td>
              <td>{e.description}</td>
              <td>{e.category.name}</td>
              <td>₹{e.amount}</td>
              <td>
                <button
                  className="text-blue-600 hover:underline"
                  onClick={() => setSelectedExpense(e)}
                >
                  Edit
                </button>
              </td>
              <td>
                <button
                  className="text-red-600 hover:underline"
                  onClick={() => deleteExpense(e.id)}
                >
                  Delete
                </button>
              </td>
            </tr>
          ))}
        </tbody>
      </table>

      {selectedExpense && (
        <EditExpenseModal
          expense={selectedExpense}
          onClose={() => setSelectedExpense(null)}
          onUpdated={refresh}
        />
      )}
    </div>
  );
}

export default ExpenseList;
