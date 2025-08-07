import React, { useEffect, useState } from 'react';
import { Link } from "react-router-dom";
import axios from '../api/axios'; // Adjust this path as needed

function Orders() {
  const [orders, setOrders] = useState([]); // initialize with empty array
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const fetchOrders = async () => {
      try {
        const response = await axios.get('http://localhost:8080/api/orders/user', {
          headers: {
            Authorization: `Bearer ${localStorage.getItem('token')}`,
          },
        });
        console.log(response.data); // Debugging
        setOrders(response.data);
      } catch (error) {
        console.error('Failed to fetch orders:', error);
      } finally {
        setLoading(false);
      }
    };

    fetchOrders();
  }, []);

  if (loading) return <p>Loading...</p>;

  if (!Array.isArray(orders)) {
    return <p>Unexpected response format</p>;
  }

  return (
    <div>
      <h2>Your Orders</h2>
      {orders.length === 0 ? (
        <p>No orders found.</p>
      ) : (
        orders.map((order) => (
          <div key={order.id} style={{ border: '1px solid gray', margin: '10px', padding: '10px' }}>
            <p><strong>Order Date:</strong> {order.orderDate}</p>
            <p><strong>Total:</strong> ₹{order.totalAmount}</p>
            <h4>Items:</h4>
            <ul>
              {order.items?.map((item) => (
                <li key={item.id}>
                  {item.product.name} - Qty: {item.quantity} - Price: ₹{item.product.price}
              
                </li>
                
              ))}
            </ul>
                <Link to={`/orders/${order.id}`}>View Details</Link>
            
          </div>
        ))
      )}
    </div>
  );
}

export default Orders;
