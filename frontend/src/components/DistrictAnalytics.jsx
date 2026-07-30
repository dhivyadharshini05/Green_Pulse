import React, { useState, useEffect } from 'react';
import TrendChart from './TrendChart';
import MonthComparison from './MonthComparison';
import YearComparison from './YearComparison';
import AlertHistory from './AlertHistory';
import EnvironmentalSummary from './EnvironmentalSummary';
import {
  getDistrict, getDistrictHistory, getMonthComparison, getYearComparison,
  getDistrictAlerts, getDistrictSummary
} from '../services/api';
import './DistrictAnalytics.css';

export default function DistrictAnalytics({ district, onBack }) {
  const [districtData, setDistrictData] = useState(null);
  const [history, setHistory] = useState([]);
  const [monthComp, setMonthComp] = useState(null);
  const [yearComp, setYearComp] = useState(null);
  const [alerts, setAlerts] = useState([]);
  const [summary, setSummary] = useState(null);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    setLoading(true);
    const id = district.id;
    Promise.all([
      getDistrict(id),
      getDistrictHistory(id),
      getMonthComparison(id),
      getYearComparison(id),
      getDistrictAlerts(id),
      getDistrictSummary(id)
    ])
      .then(([d, h, mc, yc, a, s]) => {
        setDistrictData(d);
        setHistory(h);
        setMonthComp(mc);
        setYearComp(yc);
        setAlerts(a);
        setSummary(s);
      })
      .catch(console.error)
      .finally(() => setLoading(false));
  }, [district.id]);

  if (loading) {
    return (
      <div className="analytics-loading">
        <div className="loading-spinner" />
        <p>Loading district analytics...</p>
      </div>
    );
  }

  const latestNdvi = districtData?.latestNdvi;

  return (
    <div className="district-analytics">
      <div className="analytics-header">
        <button className="back-btn" onClick={onBack}>
          Back to Dashboard
        </button>
        <h2 className="analytics-title">{district.districtName}</h2>
        {latestNdvi != null && (
          <div className="latest-ndvi-badge">
            <span className="ndvi-label">Latest NDVI</span>
            <span className={`ndvi-value ${latestNdvi >= 0.70 ? 'green' : latestNdvi >= 0.50 ? 'yellow' : 'red'}`}>
              {latestNdvi.toFixed(2)}
            </span>
          </div>
        )}
      </div>

      <div className="analytics-content">
        <div className="analytics-main">
          <TrendChart history={history} districtName={district.districtName} />
          <div className="comparisons-grid">
            <MonthComparison data={monthComp} />
            <YearComparison data={yearComp} />
          </div>
        </div>
        <div className="analytics-sidebar">
          {summary && <EnvironmentalSummary summary={summary} />}
          <AlertHistory alerts={alerts} />
        </div>
      </div>
    </div>
  );
}
