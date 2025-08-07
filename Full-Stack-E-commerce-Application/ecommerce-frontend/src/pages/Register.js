import React, { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import axios from '../api/axios';
const post = axios.post;

const Register = () => {
    const [username, setUsername] = useState('');
    const [email, setEmail] = useState('');
    const [password, setPassword] = useState('');
    const [message, setMessage] = useState('');
    const [error, setError] = useState('');
    const navigate = useNavigate();
    

    const handleRegister = async (e) => {
        e.preventDefault();
        setMessage('');
        setError('');

        try {
            const response = await post('/auth/register', {
                username,
                email,
                password
            });

            setMessage(response.data); // Should be "User registered successfully!"
            // Redirect to login page after registration
            setTimeout(() => navigate('/login'), 1500);
        } catch (err) {
            setError('Registration failed. User might already exist.');
        }
    };

    return (
        <div>
            <h2>Register</h2>
<form onSubmit={handleRegister}>
    <input 
        type="text"
        placeholder="Enter your username"
        value={username}
        onChange={(e) => setUsername(e.target.value)}
        required
    />
    <input 
        type="email"
        placeholder="Enter your email"
        value={email}
        onChange={(e) => setEmail(e.target.value)}
        required
    />
    <input 
        type="password"
        placeholder="Enter your password"
        value={password}
        onChange={(e) => setPassword(e.target.value)}
        required
    />
    <button type="submit">Register</button>
</form>

            {message && <p style={{ color: 'green' }}>{message}</p>}
            {error && <p style={{ color: 'red' }}>{error}</p>}
            <p>
    Already have an account? <a href="/login">Login here</a>
</p>

        </div>
    );
};

export default Register;
