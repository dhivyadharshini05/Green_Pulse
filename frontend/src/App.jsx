import React, { useState, useEffect, useCallback } from 'react';
import Dashboard from './components/Dashboard';
import DistrictAnalytics from './components/DistrictAnalytics';
import { getDistricts } from './services/api';
import './App.css';

export default function App() {
  const [districts, setDistricts] = useState([]);
  const [selectedDistrict, setSelectedDistrict] = useState(null);
  const [loading, setLoading] = useState(true);
  const [searchQuery, setSearchQuery] = useState('');

  useEffect(() => {
    getDistricts()
      .then(setDistricts)
      .catch(console.error)
      .finally(() => setLoading(false));
  }, []);

  const handleDistrictSelect = useCallback((district) => {
    setSelectedDistrict(district);
  }, []);

  const handleBack = useCallback(() => {
    setSelectedDistrict(null);
  }, []);

  const handleSearch = useCallback((query) => {
    setSearchQuery(query);
    if (!query.trim()) return;
    const match = districts.find(d =>
      d.districtName.toLowerCase() === query.toLowerCase()
    );
    if (match) {
      setSelectedDistrict(match);
      setSearchQuery('');
    }
  }, [districts]);

  if (loading) {
    return (
      <div className="app-loading">
        <div className="loading-spinner" />
        <p>Loading GreenPulse environmental data...</p>
      </div>
    );
  }

  return (
    <div className="app">
      <header className="app-header">
        <div className="header-left">
          <h1 className="app-title" onClick={handleBack}>
            <span className="title-icon">GreenPulse</span>
          </h1>
          <span className="title-sub">Tamil Nadu Environmental Analytics</span>
        </div>
        <div className="header-center">
          <div className="search-container">
            <span className="search-icon">Search</span>
            <input
              type="text"
              className="search-input"
              placeholder="Search district..."
              value={searchQuery}
              onChange={e => handleSearch(e.target.value)}
              onKeyDown={e => e.key === 'Enter' && handleSearch(searchQuery)}
            />
          </div>
        </div>
        <div className="header-right">
          <span className="header-badge">MODIS MOD13Q1</span>
          <span className="header-badge">2025-2026</span>
        </div>
      </header>
      <main className="app-main">
        {selectedDistrict ? (
          <DistrictAnalytics
            district={selectedDistrict}
            onBack={handleBack}
          />
        ) : (
          <Dashboard
            districts={districts}
            onDistrictSelect={handleDistrictSelect}
          />
        )}
      </main>
    </div>
  );
}
