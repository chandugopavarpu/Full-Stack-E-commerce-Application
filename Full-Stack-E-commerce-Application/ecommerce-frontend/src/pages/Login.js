import React from 'react';
import { useNavigate } from 'react-router-dom';
import { useState } from 'react';
import axios from '../api/axios';
const post = axios.post;
const Login = () => {
    const [email, setEmail] = React.useState('');
    const [password, setPassword] = React.useState('');
    const [error, setError] = React.useState('');
    const navigate = useNavigate();

    const handleLogin = async(e) => {
        e.preventDefault();
        setError('');

        // Simulate a login API call

        try {
            const response = await post('/auth/login', {
                email,
                password
            });
  let token = response.data.token || response.data;
             if (token && token.toLowerCase().startsWith("bearer ")) {
      token = token.substring(7);
    }

    if (!token) {
      alert("Login failed: Token missing");
      return;
    }

    localStorage.setItem('token', token);
    // Redirect or update UI...

            // Redirect to products page or handle successful login 
            navigate('/products');
        }
        catch (err) {
            setError('Login failed. Please check your credentials.');
        }   
    }   

    return(<div>
    <h2>Login Page</h2>
    <form onSubmit={handleLogin}> 

        <input 
            type="email"
            placeholder='Enter your email'
            value={email}
            onChange={(e)=>setEmail(e.target.value)}
            required
            />
             <input 
            type="password"
            placeholder='Enter your password'
            value={password}
            onChange={(e)=>setPassword(e.target.value)}
            required
            />  
        <button type="submit">Login</button>
        {error && <p style={{color: 'red'}}>{error}</p>}
        <p>
    Don’t have an account? <a href="/register">Register here</a>
</p>

        </form> 
    </div>

    );
};

export default Login;
