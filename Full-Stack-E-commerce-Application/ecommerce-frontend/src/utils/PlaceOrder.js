import axios from "../api/axios";

const PlaceOrder = async (token, productId) => {
  try {
    const response = await axios.post("http://localhost:8080/api/orders/place-product", null, {
  params: { productId },
  headers: {
    Authorization: `Bearer ${token}`,
  },
});

    alert("✅ Order placed: " + response.data);
  } catch (err) {
    alert("❌ Failed to place order.");
  }
};

export default PlaceOrder;
