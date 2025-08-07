import React, { useEffect, useState } from "react";
import { useParams } from "react-router-dom";
import axios from "../api/axios";
import { useNavigate } from "react-router-dom";

const OrderDetails = () => {
  const { orderId } = useParams();
  const [order, setOrder] = useState(null);

  const navigate = useNavigate();

  useEffect(() => {
    const fetchOrder = async () => {
      try {
        const response = await axios.get(`http://localhost:8080/api/orders/${orderId}`);
        console.log("Fetched order data:", response.data);
        setOrder(response.data);
      } catch (error) {
        console.error("Failed to fetch order details:", error.response?.data || error.message);
      }
    };
    fetchOrder();
  }, [orderId]);

const deleteOrderItem = async (itemId) => {
  try {
    await axios.delete(`http://localhost:8080/api/orders/item/${itemId}`);
    console.log("Order item deleted:", itemId);

    // Try to refetch the order
    const updatedOrderResponse = await axios.get(`http://localhost:8080/api/orders/${order.id}`);
    setOrder(updatedOrderResponse.data);
  } catch (error) {
    if (error.response && error.response.status === 404) {
      alert("Order has been deleted as all items were removed.");
      navigate("/orders"); // Redirect to order list page
    } else {
      console.error("Error deleting order item:", error);
    }
  }
};




  if (!order) return <p>Loading...</p>;

  return (
    <div>
      <h2>Order #{order.id}</h2>
      
      <p><strong>Date:</strong> {new Date(order.orderDate).toLocaleString()}</p>
      <p><strong>Total:</strong> ₹{order.totalAmount}</p>
      <h3>Items</h3>
    <ul>
  {order.items.map(item => (
    <li key={item.id} style={{ marginBottom: '20px' }}>
      <img
        src={`http://localhost:8080${item.product.imageUrl}`}
        alt={item.product.name}
        style={{ width: "100px", height: "100px", objectFit: "cover", marginRight: "10px" }}
      />
      <strong>{item.product.name}</strong> - ₹{item.product.price} × {item.quantity}
      <button
        onClick={() => deleteOrderItem(item.id)}
        style={{ marginLeft: "10px", backgroundColor: "#e67e22", color: "#fff", border: "none", padding: "6px 12px", borderRadius: "4px" }}
      >
        Cancel Item
      </button>
    </li>
  ))}
</ul>

    </div>
  );
};

export default OrderDetails;
