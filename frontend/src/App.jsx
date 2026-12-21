
import { useState } from "react";
import "./App.css";

function App() {
  const [ducks] = useState([
    {
      id: 1,
      color: "Red",
      size: "XLarge",
      price: 200,
      quantity: 10000,
    },
    {
      id: 2,
      color: "Green",
      size: "Medium",
      price: 100,
      quantity: 5000,
    },
    {
      id: 3,
      color: "Yellow",
      size: "Small",
      price: 50,
      quantity: 2500,
    },
  ]);

  return (
      <div className="container">
        <header className="header">
          <h1>Duck Warehouse</h1>
          <button className="add-button">+ Add Duck</button>
        </header>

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
                  <td>${duck.price.toFixed(2)}</td>
                  <td>{duck.quantity}</td>
                  <td>
                    <button className="edit-button">Edit</button>
                    <button className="delete-button">Delete</button>
                  </td>
                </tr>
            ))}
            </tbody>
          </table>
        </div>
      </div>
  );
}

export default App;
