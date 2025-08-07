import React from "react";
import axios from "../api/axios";
import { Link } from "react-router-dom";
import cartUtils from "../utils/cartUtils"; 
import placeOrder from "../utils/PlaceOrder";
const Products = () => {
  const [products, setProducts] = React.useState([]);
  const [error, setError] = React.useState("");

  const token = localStorage.getItem("token");
  React.useEffect(() => {
    const fetchProducts = async (e) => {
      try {
        // Simulate fetching products from an API
        const response = await fetch("http://localhost:8080/api/products/all");
        if (!response.ok) {
          throw new Error("Network response was not ok");
        }
        const data = await response.json();
        console.log("Fetched products:", data);
        setProducts(data);
      } catch (err) {
        setError("Failed to fetch products. Please try again later.");
      }
    };
    fetchProducts();
  }, []);

  return (
    <div>
      <h2>Products Page</h2>
      <div>
        {products.map((product, index) => (
          <p key={index}>
            <Link to={`/product/${product.id}`} key={product.id}>
              <div>
                <img
                  src={`http://localhost:8080${product.imageUrl}`}
                  alt={product.name}
                  width="150"
                />
                <h3>{product.name}</h3>
                <p>Price: ₹{product.price}</p>
              </div>
            </Link>
            <button onClick={() => cartUtils(product.id)}>
              Add to Cart
            </button>
            <button onClick={() => placeOrder(token,product.id)} style={{ marginTop: "20px" }}>
  🛒 Place Order
</button>
          </p>
        ))}
      </div>
    </div>
  );
};

export default Products;
