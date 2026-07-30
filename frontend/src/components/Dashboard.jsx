import React, { useState, useEffect, useMemo } from 'react';
import Heatmap from './Heatmap';
import OverviewCards from './OverviewCards';
import RankingsPanel from './RankingsPanel';
import AlertsPanel from './AlertsPanel';
import { getRecentAlerts } from '../services/api';
import './Dashboard.css';

function ndviColor(ndvi) {
  if (ndvi == null) return '#6b7280';
  if (ndvi >= 0.70) return '#22c55e';
  if (ndvi >= 0.50) return '#eab308';
  return '#ef4444';
}

export default function Dashboard({ districts, onDistrictSelect }) {
  const [alerts, setAlerts] = useState([]);

  useEffect(() => {
    getRecentAlerts(10)
      .then(setAlerts)
      .catch(err => console.error('Failed to load alerts:', err));
  }, []);

  const rankings = useMemo(() => {
    const toItem = (d, value) => ({ districtId: d.id, districtName: d.districtName, value, ndvi: d.latestNdvi });

    const sortedBy = (key, asc) => [...districts]
      .filter(d => d[key] != null)
      .sort((a, b) => asc ? a[key] - b[key] : b[key] - a[key])
      .slice(0, 5)
      .map(d => toItem(d, d[key]));

    const withChange = districts.filter(d => d.percentageChange != null);
    const topImproving = [...withChange]
      .filter(d => d.percentageChange > 0)
      .sort((a, b) => b.percentageChange - a.percentageChange)
      .slice(0, 5)
      .map(d => toItem(d, parseFloat(d.percentageChange.toFixed(2))));

    const topDeclining = [...withChange]
      .filter(d => d.percentageChange < 0)
      .sort((a, b) => a.percentageChange - b.percentageChange)
      .slice(0, 5)
      .map(d => toItem(d, parseFloat(d.percentageChange.toFixed(2))));

    return {
      highestNdvi: sortedBy('latestNdvi', false),
      lowestNdvi: sortedBy('latestNdvi', true),
      topImproving,
      topDeclining
    };
  }, [districts]);

  return (
    <div className="dashboard">
      <div className="dashboard-main">
        <div className="map-section">
          <Heatmap districts={districts} onDistrictSelect={onDistrictSelect} />
        </div>
        <div className="side-panel">
          <OverviewCards districts={districts} alerts={alerts} />
          <RankingsPanel rankings={rankings} districtColor={ndviColor} />
          <AlertsPanel alerts={alerts} onDistrictSelect={onDistrictSelect} />
        </div>
      </div>
    </div>
  );
}
