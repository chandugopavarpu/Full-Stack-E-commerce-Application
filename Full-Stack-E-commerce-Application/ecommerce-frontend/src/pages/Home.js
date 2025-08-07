import React, { use } from 'react';
import Login from './Login';  
import { Link } from 'react-router-dom';
import Products from './Products';
import { useEffect, useState } from 'react';
import Cart from './Cart';
const Home = () => {


  return (
    <div>
      <h1>Welcome to the E-commerce App</h1>
      <p>Explore our products and add them to your cart!</p> 
<Link to="/login"><button>Login</button></Link>
<Link to="/cart"><button>View Cart</button></Link>
<Link to="/orders"><button>View Your Orders</button></Link>
<Products />
    </div>)
};

export default Home;
