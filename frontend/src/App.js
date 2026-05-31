import React, { useState } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import Register from './pages/Register';
import AdminDashboard from './pages/AdminDashboard';
import UserDashboard from './pages/UserDashboard';
import './App.css';

function App() {
  const [user, setUser] = useState(JSON.parse(localStorage.getItem('user')) || null);

  const handleLogin = (userData) => {
    localStorage.setItem('user', JSON.stringify(userData));
    setUser(userData);
  };

  const handleLogout = () => {
    localStorage.removeItem('user');
    setUser(null);
  };

  return (
    <Router>
      <Routes>
        <Route path="/" element={
          user ? <Navigate to={user.role === 'ADMIN' ? '/admin' : '/dashboard'} /> : <Login onLogin={handleLogin} />
        } />
        <Route path="/register" element={<Register />} />
        <Route path="/admin" element={
          user && user.role === 'ADMIN'
            ? <AdminDashboard user={user} onLogout={handleLogout} />
            : <Navigate to="/" />
        } />
        <Route path="/dashboard" element={
          user ? <UserDashboard user={user} onLogout={handleLogout} /> : <Navigate to="/" />
        } />
      </Routes>
    </Router>
  );
}

export default App;
