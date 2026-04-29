import React, { useState, useEffect } from 'react';
import { BrowserRouter as Router, Routes, Route, Navigate } from 'react-router-dom';
import Login from './pages/Login';
import MainLayout from './components/Layout';
import NotificationProvider from './components/NotificationProvider';
import Dashboard from './pages/Dashboard';
import ShipManagement from './pages/ShipManagement';
import ShipMonitoring from './pages/ShipMonitoring';
import Maintenance from './pages/Maintenance';
import CertificateAlert from './pages/CertificateAlert';
import CrewAssignment from './pages/CrewAssignment';
import VoyageLog from './pages/VoyageLog';
import FuelManagement from './pages/FuelManagement';
import InventoryManagement from './pages/InventoryManagement';
import VoyagePlanManagement from './pages/VoyagePlanManagement';
import WeatherAlert from './pages/WeatherAlert';
import SafetyInspectionManagement from './pages/SafetyInspectionManagement';

const App = () => {
  const [isAuthenticated, setIsAuthenticated] = useState(false);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    const token = localStorage.getItem('token');
    const user = localStorage.getItem('user');
    setIsAuthenticated(!!(token && user));
    setLoading(false);
  }, []);

  if (loading) {
    return <div style={{ display: 'flex', justifyContent: 'center', alignItems: 'center', height: '100vh' }}>加载中...</div>;
  }

  return (
    <Router>
      <Routes>
        <Route
          path="/login"
          element={
            isAuthenticated ? (
              <Navigate to="/dashboard" replace />
            ) : (
              <Login onLogin={() => setIsAuthenticated(true)} />
            )
          }
        />
        <Route
          path="/*"
          element={
            isAuthenticated ? (
              <NotificationProvider>
                <MainLayout onLogout={() => setIsAuthenticated(false)}>
                  <Routes>
                    <Route path="/" element={<Navigate to="/dashboard" replace />} />
                    <Route path="/dashboard" element={<Dashboard />} />
                    <Route path="/ships" element={<ShipManagement />} />
                    <Route path="/monitoring" element={<ShipMonitoring />} />
                    <Route path="/maintenance" element={<Maintenance />} />
                    <Route path="/certificates" element={<CertificateAlert />} />
                    <Route path="/crew" element={<CrewAssignment />} />
                    <Route path="/voyage-logs" element={<VoyageLog />} />
                    <Route path="/voyage-plans" element={<VoyagePlanManagement />} />
                    <Route path="/fuel" element={<FuelManagement />} />
                    <Route path="/inventory" element={<InventoryManagement />} />
                    <Route path="/weather" element={<WeatherAlert />} />
                    <Route path="/safety-inspections" element={<SafetyInspectionManagement />} />
                  </Routes>
                </MainLayout>
              </NotificationProvider>
            ) : (
              <Navigate to="/login" replace />
            )
          }
        />
      </Routes>
    </Router>
  );
};

export default App;