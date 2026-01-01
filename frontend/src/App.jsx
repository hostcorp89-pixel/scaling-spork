import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, useNavigate } from 'react-router-dom';
import axios from 'axios';
import Login from './Login';
import Dashboard from './Dashboard';

// API base URL - in production, this should be configured via environment variables
const API_BASE_URL = '/api'; // Using proxy in development

// Create axios instance with default config
const api = axios.create({
  baseURL: API_BASE_URL,
});

// Context to share session data across components
const AppContext = React.createContext();

function App() {
  const [sessionToken, setSessionToken] = useState(null);
  const [userData, setUserData] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // Check if we have a session token in localStorage on app start
  useEffect(() => {
    const token = localStorage.getItem('ig26_session_token');
    if (token) {
      setSessionToken(token);
      // Set default auth header for all requests
      api.defaults.headers.common['Authorization'] = `Bearer ${token}`;
    }
  }, []);

  const login = async (login, password) => {
    setLoading(true);
    setError(null);
    
    try {
      const response = await api.post('/login', { login, password });
      const { session_id, profile } = response.data;
      
      // Store session token in localStorage
      localStorage.setItem('ig26_session_token', session_id);
      setSessionToken(session_id);
      
      // Set auth header for future requests
      api.defaults.headers.common['Authorization'] = `Bearer ${session_id}`;
      
      setUserData(profile);
      return { success: true };
    } catch (err) {
      console.error('Login error:', err);
      setError(err.response?.data?.detail || 'Login failed');
      return { success: false, error: err.response?.data?.detail || 'Login failed' };
    } finally {
      setLoading(false);
    }
  };

  const logout = () => {
    // Remove session token from localStorage
    localStorage.removeItem('ig26_session_token');
    delete api.defaults.headers.common['Authorization'];
    setSessionToken(null);
    setUserData(null);
  };

  const value = {
    sessionToken,
    userData,
    setUserData,
    loading,
    error,
    login,
    logout,
    api
  };

  return (
    <AppContext.Provider value={value}>
      <Router>
        <div className="min-h-screen bg-gray-50">
          <Routes>
            <Route path="/login" element={<Login />} />
            <Route path="/" element={sessionToken ? <Dashboard /> : <Login />} />
            <Route path="*" element={sessionToken ? <Dashboard /> : <Login />} />
          </Routes>
        </div>
      </Router>
    </AppContext.Provider>
  );
}

export default App;
export { AppContext };