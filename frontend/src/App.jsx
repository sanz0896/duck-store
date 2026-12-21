
import { useEffect, useState } from "react";
import "./App.css";

import {
  getDucks,
  addDuck,
  updateDuck,
  deleteDuck
} from "./services/duckService";

const initialForm = {
  color: "Red",
  size: "XLarge",
  price: "",
  quantity: ""
};

function App() {
  const [ducks, setDucks] = useState([]);
  const [loading, setLoading] = useState(true);
  const [saving, setSaving] = useState(false);
  const [error, setError] = useState("");
  const [formError, setFormError] = useState("");

  const [showForm, setShowForm] = useState(false);
  const [editingDuck, setEditingDuck] = useState(null);
  const [form, setForm] = useState(initialForm);

  useEffect(() => {
    fetchDucks();
  }, []);

  const fetchDucks = async () => {
    try {
      setError("");
      const data = await getDucks();
      setDucks(data);
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  };

  const openAddForm = () => {
    setEditingDuck(null);
    setForm(initialForm);
    setFormError("");
    setShowForm(true);
  };

  const openEditForm = (duck) => {
    setEditingDuck(duck);
    setForm({
      color: duck.color,
      size: duck.size,
      price: String(duck.price),
      quantity: String(duck.quantity)
    });
    setFormError("");
    setShowForm(true);
  };

  const closeForm = () => {
    setShowForm(false);
    setEditingDuck(null);
    setForm(initialForm);
    setFormError("");
  };

  const handleChange = (event) => {
    const { name, value } = event.target;

    setForm((previous) => ({
      ...previous,
      [name]: value
    }));
  };

  const handleSubmit = async (event) => {
    event.preventDefault();
    setFormError("");

    const price = Number(form.price);
    const quantity = Number(form.quantity);

    if (!Number.isFinite(price) || price < 0) {
      setFormError("Price must be zero or greater.");
      return;
    }

    if (!Number.isInteger(quantity) ||
        quantity < (editingDuck ? 0 : 1)) {
      setFormError(
          editingDuck
              ? "Quantity cannot be negative."
              : "Quantity must be greater than zero."
      );
      return;
    }

    const request = {
      price: price,
      quantity: quantity
    };

    try {
      setSaving(true);

      if (editingDuck) {
        await updateDuck(editingDuck.id, request);
      } else {
        await addDuck({
          color: form.color,
          size: form.size,
          ...request
        });
      }

      closeForm();
      await fetchDucks();

    } catch (err) {
      setFormError(err.message);
    } finally {
      setSaving(false);
    }
  };

  const handleDelete = async (duck) => {
    const confirmed = window.confirm(
        `Are you sure you want to delete duck #${duck.id}?`
    );

    if (!confirmed) {
      return;
    }

    try {
      setError("");
      await deleteDuck(duck.id);
      await fetchDucks();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
      <div className="container">

        <header className="header">
          <h1>Duck Warehouse</h1>

          <button
              className="add-button"
              onClick={openAddForm}
          >
            + Add Duck
          </button>
        </header>

        {error && (
            <p className="error-message">{error}</p>
        )}

        {loading ? (
            <p>Loading ducks...</p>
        ) : ducks.length === 0 ? (
            <p>No ducks available. Add your first duck.</p>
        ) : (
            <div className="table-container">
              <table>
                <thead>
                <tr>
                  <th>ID</th>
                  <th>COLOR</th>
                  <th>SIZE</th>
                  <th>PRICE</th>
                  <th>QUANTITY</th>
                  <th>ACTIONS</th>
                </tr>
                </thead>

                <tbody>
                {ducks.map((duck) => (
                    <tr key={duck.id}>
                      <td>{duck.id}</td>
                      <td>{duck.color}</td>
                      <td>{duck.size}</td>
                      <td>
                        ${Number(duck.price).toFixed(2)}
                      </td>
                      <td>{duck.quantity}</td>

                      <td>
                        <button
                            className="edit-button"
                            onClick={() => openEditForm(duck)}
                        >
                          Edit
                        </button>

                        <button
                            className="delete-button"
                            onClick={() => handleDelete(duck)}
                        >
                          Delete
                        </button>
                      </td>
                    </tr>
                ))}
                </tbody>
              </table>
            </div>
        )}

        {showForm && (
            <div className="modal-overlay">
              <div className="modal">

                <h2>
                  {editingDuck ? "Edit Duck" : "Add Duck"}
                </h2>

                <form onSubmit={handleSubmit}>

                  <div className="form-group">
                    <label>Color</label>

                    <select
                        name="color"
                        value={form.color}
                        onChange={handleChange}
                        disabled={!!editingDuck}
                    >
                      <option value="Red">Red</option>
                      <option value="Green">Green</option>
                      <option value="Yellow">Yellow</option>
                      <option value="Black">Black</option>
                    </select>
                  </div>

                  <div className="form-group">
                    <label>Size</label>

                    <select
                        name="size"
                        value={form.size}
                        onChange={handleChange}
                        disabled={!!editingDuck}
                    >
                      <option value="XLarge">XLarge</option>
                      <option value="Large">Large</option>
                      <option value="Medium">Medium</option>
                      <option value="Small">Small</option>
                      <option value="XSmall">XSmall</option>
                    </select>
                  </div>

                  <div className="form-group">
                    <label>Price (USD)</label>

                    <input
                        type="number"
                        name="price"
                        value={form.price}
                        onChange={handleChange}
                        min="0"
                        step="0.01"
                        required
                    />
                  </div>

                  <div className="form-group">
                    <label>Quantity</label>

                    <input
                        type="number"
                        name="quantity"
                        value={form.quantity}
                        onChange={handleChange}
                        min={editingDuck ? "0" : "1"}
                        step="1"
                        required
                    />
                  </div>

                  {formError && (
                      <p className="error-message">
                        {formError}
                      </p>
                  )}

                  <div className="form-actions">
                    <button
                        type="button"
                        className="cancel-button"
                        onClick={closeForm}
                        disabled={saving}
                    >
                      Cancel
                    </button>

                    <button
                        type="submit"
                        className="add-button"
                        disabled={saving}
                    >
                      {saving
                          ? "Saving..."
                          : editingDuck
                              ? "Update Duck"
                              : "Save Duck"}
                    </button>
                  </div>

                </form>
              </div>
            </div>
        )}

      </div>
  );
}

export default App;
