import React, { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import cartUtils from '../utils/cartUtils';

const ProductDetails = () => {
  const { id } = useParams(); // Get product ID from URL
  const [product, setProduct] = useState(null);
  const [error, setError] = useState('');

  useEffect(() => {
    const fetchProduct = async () => {
      try {
        const response = await fetch(`http://localhost:8080/api/products/${id}`);
        if (!response.ok) throw new Error('Failed to fetch product');
        const data = await response.json();
        setProduct(data);
      } catch (err) {
        setError('Product not found.');
      }
    };

    fetchProduct();
  }, [id]);

  if (error) return <p>{error}</p>;
  if (!product) return <p>Loading...</p>;

  return (
    <div>
      <h2>{product.name}</h2>
      <img src={`http://localhost:8080${product.imageUrl}`} alt={product.name} width="300" />
      <p><strong>Description:</strong> {product.description}</p>
      <p><strong>Price:</strong> ₹{product.price}</p>
            <p><strong>Quantity:</strong> ₹{product.quantity}</p>
            
      <p><strong>Category:</strong> {product.category}</p>
      <button onClick={() => cartUtils(product.id)}>
              Add to Cart
            </button>
    </div>
  );
};

export default ProductDetails;
