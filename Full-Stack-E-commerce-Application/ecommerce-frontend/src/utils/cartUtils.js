import axios from "../api/axios";

const cartUtils = async (productId) => {
    const token = localStorage.getItem("token");
    try {
      await axios.post(
        `http://localhost:8080/api/cart/add?productId=${productId}&quantity=1`,
        {}, // empty body
        { headers: { Authorization: `Bearer ${token}` } }
      );
      console.log("Product added to cart:", productId);
      alert("Product added to cart!");
    } catch (err) {
      console.error("Error adding product to cart:", err);
      alert("Failed to add product to cart.");
    }
  };
  export default cartUtils;   