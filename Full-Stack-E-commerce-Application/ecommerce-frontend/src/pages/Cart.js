import React, { useEffect, useState } from "react";
import axios from "../api/axios";

const Cart = () => {
  const [cartItems, setCartItems] = useState([]);
  const [error, setError] = useState("");
  const token = localStorage.getItem("token");

  // Fetch cart items
  useEffect(() => {
    const fetchCartItems = async () => {
      try {
        const response = await axios.get("/cart/all", {
          headers: {
            Authorization: `Bearer ${token}`,
          },
        });
        setCartItems(response.data);
      } catch (err) {
        setError("Failed to fetch cart items.");
      }
    };

    fetchCartItems();
  }, [token]);

  // Remove item from cart
  const handleRemove = async (itemId) => {
    try {
      await axios.delete(`http://localhost:8080/api/cart/remove`, {
        params: { productId: itemId },
        headers: {
          Authorization: `Bearer ${token}`,
        },
      });
      setCartItems(cartItems.filter((item) => item.product.id !== itemId));
    } catch (err) {
      alert("Failed to remove item.");
    }
  };

  const updateQuantity = async (productId, quantity) => {
  try {
    await axios.post(`http://localhost:8080/api/cart/update`, null, {
      params: { productId, quantity },
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    setCartItems((prevItems) =>
      prevItems.map((item) =>
        item.product.id === productId
          ? { ...item, quantity }
          : item
      )
    );
  } catch (err) {
    alert("Failed to update quantity");
  }
};

const increaseQuantity = (productId) => {
  const item = cartItems.find((item) => item.product.id === productId);
  const newQuantity = item.quantity + 1;
  updateQuantity(productId, newQuantity);
};

const decreaseQuantity = (productId) => {
  const item = cartItems.find((item) => item.product.id === productId);
  const newQuantity = item.quantity - 1;

  if (newQuantity <= 0) {
    handleRemove(productId);
  } else {
    updateQuantity(productId, newQuantity);
  }
};

const placeOrder = async () => {
  try {
    const response = await axios.post("http://localhost:8080/api/orders/place", {}, {
      headers: { Authorization: `Bearer ${token}` },
    });
    alert("✅ " + response.data);
    setCartItems([]); // Clear UI cart
  } catch (err) {
    alert("❌ Failed to place order.");
  }
};


 return (
  <div>
    <h2>Your Cart</h2>
    {error && <p style={{ color: "red" }}>{error}</p>}
    {cartItems.length === 0 ? (
      <p>Your cart is empty.</p>
    ) : (
      <div>
        {cartItems.map((item) => (
          <div
            key={item.id}
            style={{
              border: "1px solid #ccc",
              padding: "10px",
              margin: "10px",
            }}
          >
            <img
              src={`http://localhost:8080${item.product.imageUrl}`}
              alt={item.product.name}
              width="100"
            />
            <h3>{item.product.name}</h3>
            <p>Quantity: {item.quantity}</p>
            <p>Price: ₹{item.product.price}</p>
            <button
              onClick={() => decreaseQuantity(item.product.id)}
              disabled={item.quantity <= 1}
            >
              -
            </button>
            <button onClick={() => handleRemove(item.product.id)}>
              Remove
            </button>
            <button
              onClick={() => increaseQuantity(item.product.id)}
              disabled={item.quantity >= item.product.stockQuantity}
            >
              +
            </button>
          </div>
        ))}

        {/* ✅ Place Order Button — outside .map loop */}
        <button onClick={placeOrder} style={{ marginTop: "20px" }}>
          🛒 Place Order
        </button>
      </div>
    )}
  </div>
);

};

export default Cart;
