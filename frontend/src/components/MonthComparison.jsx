import React from 'react';
import './Comparison.css';

export default function MonthComparison({ data }) {
  if (!data || data.previousMonthNdvi == null) {
    return (
      <div className="comparison-card">
        <h4 className="comparison-title">Month-over-Month</h4>
        <p className="no-data">Insufficient data</p>
      </div>
    );
  }

  const isDecline = data.percentageChange < 0;
  const changeColor = isDecline ? 'var(--accent-red)' : 'var(--accent-green)';

  return (
    <div className="comparison-card">
      <h4 className="comparison-title">Month-over-Month</h4>
      <div className="comparison-values">
        <div className="comp-item">
          <span className="comp-label">{data.previousMonthLabel}</span>
          <span className="comp-value">{data.previousMonthNdvi.toFixed(2)}</span>
        </div>
        <span className="comp-arrow" style={{ color: changeColor }}>&#8595;</span>
        <div className="comp-item">
          <span className="comp-label">{data.currentMonthLabel}</span>
          <span className="comp-value">{data.currentMonthNdvi.toFixed(2)}</span>
        </div>
      </div>
      <div className="comp-change" style={{ color: changeColor }}>
        {data.percentageChange > 0 ? '+' : ''}{data.percentageChange.toFixed(2)}%
      </div>
      {isDecline && (
        <div className="comp-alert" style={{ color: changeColor }}>
          Vegetation decline detected
        </div>
      )}
    </div>
  );
}
